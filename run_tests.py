#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Biên dịch, đóng gói CAP và chạy script APDU của các bài thực hành trên thẻ mô phỏng.

Mặc định dùng cref của Oracle: nạp đúng file CAP, có hoàn tác giao dịch và tường lửa.
cref không có RSA-1024 và AES-ECB, các script cần chúng khai báo /simulator jcardsim.

  python run_tests.py                                  chạy tất cả
  python run_tests.py BaiThucHanh4                     chạy một lab
  python run_tests.py BaiThucHanh1/Bai3                chạy script của một bài trong lab 1
  python run_tests.py BaiThucHanh4/scripts/test_diemthi.scr
  python run_tests.py --build BaiThucHanh6             chỉ biên dịch và tạo CAP
  python run_tests.py -v BaiThucHanh2                  in từng lệnh gửi, nhận

Mỗi lab khai báo package, AID và applet trong file card.json. File CAP nằm ở <lab>/dist.
Mỗi file scripts/test_*.scr chạy trên một thẻ mới. Cú pháp:

  /simulator jcardsim           chạy script này bằng jCardSim thay cho cref
  /install <package>.<Lớp> [aid=<AID thực thể>] [params=<dữ liệu applet>]
  /select <AID>
  /send <APDU>
  /reset                        ngắt nguồn rồi cấp nguồn lại, giữ nguyên EEPROM
  // Expected Data: <hex>       dữ liệu phản hồi
  // Expected SW: <hex>         mã trạng thái, mặc định 9000
  // Expected Length: <n>       chỉ kiểm tra độ dài phản hồi
  // Expected Different         phản hồi phải khác lệnh /send liền trước

Script không có /install thì mọi applet trong card.json được cài với AID mặc định.
"""
import argparse
import json
import os
import re
import shutil
import socket
import subprocess
import sys
import tempfile
import threading
import time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

ROOT = Path(__file__).resolve().parent
TOOLS = ROOT / "tools"
KIT = TOOLS / "sdks" / "jc222_kit"
CREF = TOOLS / "sdks" / "jc305u4_kit" / "bin" / "cref_t0.exe"
KIT_CP = os.pathsep.join(str(KIT / "lib" / j) for j in ("converter.jar", "offcardverifier.jar", "scriptgen.jar"))
INSTALLER = "A00000006203010801"
JCARDSIM = TOOLS / "jcardsim"
JCS_CP = [JCARDSIM / "jcardsim-3.0.6.0.jar", JCARDSIM / "classes"]
JCS_LOCK = threading.Lock()


def jdk8(tool):
    found = sorted((TOOLS / "jdk8").glob(f"*/bin/{tool}.exe"))
    if not found:
        sys.exit("Thiếu JDK 8 trong tools/jdk8, xem tools/README.md")
    return str(found[-1])


def run(cmd):
    r = subprocess.run([str(c) for c in cmd], capture_output=True, text=True, errors="replace")
    return r.returncode, r.stdout + r.stderr


def colon(aid):
    return ":".join("0x" + aid[i:i + 2] for i in range(0, len(aid), 2))


# ---------------------------------------------------------------- biên dịch

class Project:
    def __init__(self, path):
        self.path = path
        self.name = path.relative_to(ROOT).as_posix()
        self.packages = json.loads((path / "card.json").read_text(encoding="utf-8"))["packages"]
        self.build_dir = path / "build" / "card"
        self.dist = path / "dist"
        self.loads = []

    def applets(self):
        return {f"{p['name']}.{c}": aid for p in self.packages for c, aid in p["applets"].items()}

    def build(self):
        shutil.rmtree(self.build_dir, ignore_errors=True)
        classes = self.build_dir / "classes"
        exports = self.build_dir / "exp"
        classes.mkdir(parents=True)
        exports.mkdir()
        self.dist.mkdir(exist_ok=True)
        for p in self.packages:
            folder = Path(*p["name"].split("."))
            src = [f for f in (self.path / p.get("src", "src") / folder).glob("*.java") if f.name != "DebugRunner.java"]
            rc, out = run([jdk8("javac"), "-g", "-encoding", "UTF-8", "-Xlint:-options",
                           "-source", "1.3", "-target", "1.3",
                           "-classpath", os.pathsep.join([str(KIT / "lib" / "api.jar"), str(classes)]),
                           "-d", classes, *src])
            if rc:
                return f"javac {p['name']}:\n{out}"
            applets = [a for c, aid in p["applets"].items() for a in ("-applet", colon(aid), f"{p['name']}.{c}")]
            rc, out = run([jdk8("java"), "-cp", KIT_CP, "com.sun.javacard.converter.Converter", "-nobanner",
                           "-classdir", classes, "-exportpath",
                           os.pathsep.join([str(KIT / "api_export_files"), str(exports)]),
                           "-d", exports, "-out", "CAP", "EXP", *applets, p["name"], colon(p["aid"]), "1.0"])
            short = p["name"].split(".")[-1]
            cap = exports / folder / "javacard" / f"{short}.cap"
            if rc or not cap.exists():
                return f"converter {p['name']}:\n{out}"
            shutil.copy(cap, self.dist / cap.name)
            load = self.build_dir / f"{short}.load"
            rc, out = run([jdk8("java"), "-cp", KIT_CP, "com.sun.javacard.scriptgen.Main",
                           "-nobanner", "-o", load, cap])
            if rc:
                return f"scriptgen {p['name']}:\n{out}"
            # mỗi dòng "0x80 0xB4 ... Le;" thành một APDU, bỏ byte Le cuối
            self.loads.append([bytes(int(x, 16) for x in l.rstrip(";").split())[:-1]
                               for l in load.read_text().splitlines() if l.startswith("0x")])
        return None


# ---------------------------------------------------------------- script APDU

class Step:
    def __init__(self, kind, arg, line):
        self.kind, self.arg, self.line = kind, arg, line
        self.data = self.length = None
        self.sw = "9000"
        self.differs = False


def parse(script):
    steps, last = [], None
    for no, raw in enumerate(script.read_text(encoding="utf-8").splitlines(), 1):
        line = raw.strip()
        m = re.match(r"/(simulator|install|select|send|reset)\b\s*(.*)", line)
        if m:
            last = Step(m[1], m[2].split("//")[0].strip(), no)
            steps.append(last)
        elif last and line.startswith("//"):
            if m := re.search(r"Expected Data:(.*)", line):
                last.data = bytes.fromhex(m[1]).hex().upper()
            elif m := re.search(r"Expected SW:\s*([0-9A-Fa-f]{2}) ?([0-9A-Fa-f]{2})", line):
                last.sw = (m[1] + m[2]).upper()
            elif m := re.search(r"Expected Length:\s*(\d+)", line):
                last.length = int(m[1])
            elif "Expected Different" in line:
                last.differs = True
    return steps


def check_apdu(h):
    """Kiểm tra Lc khớp phần dữ liệu, trả về APDU dạng bytes."""
    raw = bytes.fromhex(h)
    if len(raw) >= 7 and raw[4] == 0:
        # APDU dài: 00 Le(2 byte) hoặc 00 Lc(2 byte) dữ liệu [Le 2 byte]
        lc = int.from_bytes(raw[5:7], "big")
        ok = len(raw) == 7 or len(raw) - 7 - lc in (0, 2)
    else:
        ok = len(raw) >= 4 and (len(raw) <= 5 or len(raw) - 5 - raw[4] in (0, 1))
    if not ok:
        raise ValueError(f"APDU sai độ dài: {h}")
    return raw


def install_params(project, arg):
    """Trả về (lớp, AID trong CAP, AID thực thể, bArray của install)."""
    name, *opts = arg.split()
    opts = dict(o.split("=") for o in opts)
    aid = project.applets()[name]
    inst, data = opts.get("aid", aid), opts.get("params", "")
    return name, aid, inst, f"{len(inst) // 2:02X}{inst}00{len(data) // 2:02X}{data}"


def select(aid):
    return bytes.fromhex(f"00A40400{len(aid) // 2:02X}{aid}")


class CrefCard:
    """Thẻ cref, giao tiếp T=0 qua khung TLP-224. EEPROM lưu ra file để giữ qua reset."""

    def __init__(self, project, tmp):
        self.project, self.eeprom = project, tmp / "eeprom"
        self.power_on()
        for apdu in [select(INSTALLER)] + [a for load in project.loads for a in load]:
            if (r := self.send(apdu))[1] != "9000":
                self.close()
                raise RuntimeError(f"nạp CAP lỗi {r[1]}: {apdu.hex()}")

    def power_on(self):
        with socket.socket() as s:
            s.bind(("127.0.0.1", 0))
            port = s.getsockname()[1]
        self.proc = subprocess.Popen([str(CREF), "-s", "-p", str(port), "-e2pfile", str(self.eeprom)],
                                     stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        for n in range(50):
            try:
                self.sock = socket.create_connection(("127.0.0.1", port), timeout=30)
                break
            except OSError:
                time.sleep(0.1)
        else:
            self.proc.kill()
            raise RuntimeError("không kết nối được cref")
        self.frame(b"\x6e\0\0\0")

    def frame(self, body):
        msg = bytes([0x60, len(body)]) + body
        lrc = 0
        for b in msg:
            lrc ^= b
        self.sock.sendall((msg + bytes([lrc])).hex().upper().encode() + b"\x03")
        buf = b""
        while not buf.endswith(b"\x03"):
            part = self.sock.recv(4096)
            if not part:
                raise RuntimeError("cref ngắt kết nối")
            buf += part
        reply = bytes.fromhex(buf[:-1].decode())
        if reply[2] not in (0, 0xE5, 0xE7):
            raise RuntimeError(f"lỗi đầu đọc 0x{reply[2]:02X}")
        return reply[3:-1]

    def send(self, apdu):
        if len(apdu) <= 5:
            head, p3 = apdu[:4], apdu[4:] or b"\0"
            r = self.frame(b"\xdb" + head + p3)
            if r[-2] == 0x6C:
                r = self.frame(b"\xdb" + head + r[-1:])
        else:
            r = self.frame(b"\xda" + apdu[:5 + apdu[4]])
        data = r[:-2]
        while r[-2] == 0x61:
            r = self.frame(b"\xdb" + apdu[:1] + b"\xc0\0\0" + r[-1:])
            data += r[:-2]
        return data.hex().upper(), r[-2:].hex().upper()

    def install(self, arg):
        _, aid, _, params = install_params(self.project, arg)
        body = f"{len(aid) // 2:02X}{aid}{len(params) // 2:02X}{params}"
        self.send(select(INSTALLER))
        return self.send(bytes.fromhex(f"80B80000{len(body) // 2:02X}{body}"))[1]

    def reset(self):
        self.close()
        self.power_on()

    def close(self):
        try:
            self.frame(b"\x4d")
            self.sock.close()
            self.proc.wait(timeout=20)
        finally:
            if self.proc.poll() is None:
                self.proc.kill()


class JcsCard:
    """Thẻ jCardSim, chạy file .class trong một tiến trình Java."""

    def __init__(self, project, tmp):
        self.project = project
        with JCS_LOCK:
            if not (JCARDSIM / "classes" / "JcsRunner.class").exists():
                (JCARDSIM / "classes").mkdir(exist_ok=True)
                rc, out = run([jdk8("javac"), "-encoding", "UTF-8", "-cp", JCS_CP[0], "-d", JCS_CP[1],
                               JCARDSIM / "JcsRunner.java"])
                if rc:
                    raise RuntimeError(out)
        cp = os.pathsep.join(str(x) for x in [*JCS_CP, project.build_dir / "classes"])
        self.proc = subprocess.Popen([jdk8("java"), "-cp", cp, "JcsRunner"], text=True,
                                     stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL)

    def ask(self, line):
        self.proc.stdin.write(line + "\n")
        self.proc.stdin.flush()
        r = self.proc.stdout.readline().strip().upper()
        return r[:-4], r[-4:]

    def send(self, apdu):
        return self.ask("SEND " + apdu.hex())

    def install(self, arg):
        name, _, inst, params = install_params(self.project, arg)
        return self.ask(f"INSTALL {inst} {name} {params}")[1]

    def reset(self):
        self.ask("RESET")

    def close(self):
        self.proc.stdin.close()
        self.proc.wait(timeout=20)


def run_script(project, script, verbose):
    steps = parse(script)
    if not any(s.kind == "send" for s in steps):
        return 0, 0, []
    if not any(s.kind == "install" for s in steps):
        steps = [Step("install", name, 0) for name in project.applets()] + steps
    for s in steps:
        if s.kind == "send":
            s.apdu = check_apdu(s.arg)
    out, ok, total, prev = [], 0, 0, None
    kind = JcsCard if any(s.kind == "simulator" for s in steps) else CrefCard
    with tempfile.TemporaryDirectory() as d:
        card = kind(project, Path(d))
        try:
            for s in steps:
                if s.kind == "simulator":
                    continue
                if s.kind == "reset":
                    card.reset()
                    continue
                if s.kind == "install":
                    data, sw = "", card.install(s.arg)
                else:
                    data, sw = card.send(select(s.arg) if s.kind == "select" else s.apdu)
                good = (sw == s.sw and (s.data is None or data == s.data)
                        and (s.length is None or len(data) == 2 * s.length)
                        and (not s.differs or data != prev))
                prev = data
                total += 1
                ok += good
                if verbose or not good:
                    note = "" if good else f"   (cần {s.data if s.data is not None else '*'} {s.sw})"
                    out.append(f"  {'đạt' if good else 'SAI'}  dòng {s.line:3}  /{s.kind} {s.arg}  ->  {data} {sw}{note}")
        finally:
            card.close()
    return ok, total, out


# ---------------------------------------------------------------- chương trình chính

def main():
    sys.stdout.reconfigure(encoding="utf-8")
    ap = argparse.ArgumentParser(description="Chạy test APDU trên thẻ mô phỏng")
    ap.add_argument("target", nargs="*", help="thư mục lab hoặc file .scr; bỏ trống là tất cả")
    ap.add_argument("--build", action="store_true", help="chỉ biên dịch và tạo CAP")
    ap.add_argument("-v", "--verbose", action="store_true", help="in mọi lệnh")
    a = ap.parse_args()

    targets = [Path(t).resolve() for t in a.target] or [ROOT]
    for t in targets:
        if not t.exists():
            sys.exit(f"Không thấy {t}")
    projects, scripts = {}, []
    for cfg in sorted(ROOT.glob("BaiThucHanh*/card.json")):
        for scr in sorted(cfg.parent.glob("**/scripts/test_*.scr")) + sorted(cfg.parent.glob("scripts/all_*.scr")):
            if any(t == scr or t in scr.parents for t in targets):
                projects.setdefault(cfg.parent, Project(cfg.parent))
                scripts.append((cfg.parent, scr))
    if not projects:
        sys.exit("Không có project nào khớp")

    with ThreadPoolExecutor(6) as pool:
        failed = {p for p, err in zip(projects, pool.map(Project.build, projects.values()))
                  if err and not print(f"LỖI BIÊN DỊCH {projects[p].name}\n{err}")}
        if a.build:
            for p in projects:
                if p not in failed:
                    print(f"Đã tạo CAP: {projects[p].name}/dist")
            sys.exit(bool(failed))

        def job(item):
            p, scr = item
            if p in failed:
                return 0, 1, ["  bỏ qua vì lỗi biên dịch"]
            try:
                return run_script(projects[p], scr, a.verbose)
            except Exception as e:
                return 0, 1, [f"  {type(e).__name__}: {e}"]

        passed = count = 0
        for (p, scr), (ok, total, lines) in zip(scripts, pool.map(job, scripts)):
            if not total:
                continue
            passed, count = passed + ok, count + total
            print(f"{'ĐẠT' if ok == total else 'SAI'}  {ok}/{total}  {scr.relative_to(ROOT).as_posix()}")
            for l in lines:
                print(l)
    print(f"\nTổng: {passed}/{count} lệnh đạt")
    sys.exit(passed != count)


if __name__ == "__main__":
    main()
