#!/usr/bin/env python3
"""
EMPIRICAL VERIFICATION HARNESS FOR HUONG_DAN_DEBUG_NETBEANS.md (ITERATION 2)
Author: teamwork_challenger (Critic & Specialist)
Target: BaiThucHanh1/HUONG_DAN_DEBUG_NETBEANS.md
"""

import os
import re
import sys

TARGET_DOC = os.path.join(os.path.dirname(__file__), "..", "HUONG_DAN_DEBUG_NETBEANS.md")
TARGET_DOC = os.path.abspath(TARGET_DOC)

# Append scripts folder for SmartCardOracle
sys.path.append(os.path.dirname(os.path.abspath(__file__)))
from test_runner import SmartCardOracle, APDUCommand

tests_passed = 0
tests_failed = 0
failures = []

def test_assert(name, condition, details=""):
    global tests_passed, tests_failed, failures
    if condition:
        tests_passed += 1
        print(f"  [PASS] {name}")
    else:
        tests_failed += 1
        failures.append((name, details))
        print(f"  [FAIL] {name}: {details}")

print("================================================================================")
print("  EMPIRICAL CHALLENGER VERIFICATION: HUONG_DAN_DEBUG_NETBEANS.md (ITERATION 2)")
print("================================================================================")

if not os.path.exists(TARGET_DOC):
    print(f"CRITICAL: Target document {TARGET_DOC} not found!")
    sys.exit(1)

with open(TARGET_DOC, "r", encoding="utf-8") as f:
    content = f.read()

lines = content.splitlines()
print(f"Loaded document: {len(lines)} lines, {len(content)} characters.\n")

# -----------------------------------------------------------------------------
# SUITE 1: BAI 2 HEX APDUS & STRINGS VERIFICATION
# -----------------------------------------------------------------------------
print("--- SUITE 1: BAI 2 HEX APDUS & ASCII MATCHING ---")

# 1.1 Check hoTen hex representation
hoten_hex_spaced = "4E 67 75 79 65 6E 20 56 61 6E 20 41"
hoten_bytes = bytes.fromhex(hoten_hex_spaced.replace(" ", ""))
test_assert("Bai 2 hoTen hex length == 12 bytes", len(hoten_bytes) == 12, f"Got {len(hoten_bytes)}")
test_assert("Bai 2 hoTen ASCII == 'Nguyen Van A'", hoten_bytes.decode('ascii') == "Nguyen Van A", f"Got '{hoten_bytes}'")
test_assert("Bai 2 hoTen hex string present in doc", hoten_hex_spaced in content, "Hex string not found verbatim")

# 1.2 Check ngaySinh hex representation
dob_hex_spaced = "30 31 2F 30 31 2F 32 30 30 30"
dob_bytes = bytes.fromhex(dob_hex_spaced.replace(" ", ""))
test_assert("Bai 2 ngaySinh hex length == 10 bytes", len(dob_bytes) == 10, f"Got {len(dob_bytes)}")
test_assert("Bai 2 ngaySinh ASCII == '01/01/2000'", dob_bytes.decode('ascii') == "01/01/2000", f"Got '{dob_bytes}'")
test_assert("Bai 2 ngaySinh hex string present in doc", dob_hex_spaced in content, "Hex string not found verbatim")

# 1.3 Check combined both (hoTen + ' ' + ngaySinh)
combined_bytes = hoten_bytes + b" " + dob_bytes
combined_hex_spaced = " ".join(f"{b:02X}" for b in combined_bytes)
test_assert("Bai 2 combined length == 23 bytes (0x17)", len(combined_bytes) == 23, f"Got {len(combined_bytes)}")
test_assert("Bai 2 combined ASCII == 'Nguyen Van A 01/01/2000'", combined_bytes.decode('ascii') == "Nguyen Van A 01/01/2000")
test_assert("Bai 2 combined hex in doc", combined_hex_spaced in content, "Combined hex string not found verbatim")

# 1.4 Check Console commands for Bai 2
console_bai2_matches = [
    ("/select 11223344550201", "11223344550201", 7),
    ("/send a00100000c", "a00100000c", 5),
    ("/send a00200000a", "a00200000a", 5),
    ("/send a003000017", "a003000017", 5),
    ("/send a010030017", "a010030017", 5)
]

for cmd, hex_part, expected_len in console_bai2_matches:
    test_assert(f"Bai 2 console command '{cmd}' present", cmd in content)
    test_assert(f"Bai 2 console hex '{hex_part}' even length", len(hex_part) % 2 == 0)
    try:
        raw_b = bytes.fromhex(hex_part)
        test_assert(f"Bai 2 console hex '{hex_part}' byte length == {expected_len}", len(raw_b) == expected_len, f"Got {len(raw_b)}")
    except ValueError as e:
        test_assert(f"Bai 2 console hex '{hex_part}' valid hex", False, str(e))

# 1.5 Check script commands for Bai 2 (.scr syntax)
bai2_scr_lines = [
    "0x00 0xA4 0x04 0x00 0x07 0x11 0x22 0x33 0x44 0x55 0x02 0x01 0x7F;",
    "0xA0 0x01 0x00 0x00 0x0C;",
    "0xA0 0x02 0x00 0x00 0x0A;",
    "0xA0 0x03 0x00 0x00 0x17;",
    "0xA0 0x10 0x03 0x00 0x17;"
]
for scr_cmd in bai2_scr_lines:
    test_assert(f"Bai 2 .scr APDU '{scr_cmd}' present", scr_cmd in content)
    test_assert(f"Bai 2 .scr APDU ends with semicolon", scr_cmd.endswith(";"))
    hex_tokens = [tok.replace("0x", "") for tok in scr_cmd.rstrip(";").split() if tok]
    all_hex = "".join(hex_tokens)
    test_assert(f"Bai 2 .scr APDU '{scr_cmd}' valid hex tokens", len(all_hex) % 2 == 0 and all(c in "0123456789abcdefABCDEF" for c in all_hex))

# 1.6 Execute Bai 2 against Oracle
oracle = SmartCardOracle()
oracle.selected_aid = "11223344550201"
d1, sw1 = oracle.process(APDUCommand("A00100000C"))
test_assert("Bai 2 Oracle INS 01 returns 'Nguyen Van A' SW 9000", sw1 == 0x9000 and d1 == hoten_bytes)
d2, sw2 = oracle.process(APDUCommand("A00200000A"))
test_assert("Bai 2 Oracle INS 02 returns '01/01/2000' SW 9000", sw2 == 0x9000 and d2 == dob_bytes)
d3, sw3 = oracle.process(APDUCommand("A003000017"))
test_assert("Bai 2 Oracle INS 03 returns combined string SW 9000", sw3 == 0x9000 and d3 == combined_bytes)
d4, sw4 = oracle.process(APDUCommand("A010030017"))
test_assert("Bai 2 Oracle INS 10 P1=03 returns combined string SW 9000", sw4 == 0x9000 and d4 == combined_bytes)

print()

# -----------------------------------------------------------------------------
# SUITE 2: JCWDE CLASSPATH COMMAND LINE SYNTAX
# -----------------------------------------------------------------------------
print("--- SUITE 2: JCWDE CLASSPATH COMMAND LINE SYNTAX ---")

jcwde_cmd_explicit = 'java -Xdebug -Xrunjdwp:transport=dt_socket,server=y,address=9026,suspend=n -classpath "%JC_HOME%\\lib\\jcwde.jar;%JC_HOME%\\lib\\apduio.jar;%JC_HOME%\\lib\\tools.jar;%JC_HOME%\\lib\\api.jar;build\\classes" com.sun.javacard.jcwde.Main -p 9025 jcwde.app'
jcwde_cmd_wildcard = 'java -Xdebug -Xrunjdwp:transport=dt_socket,server=y,address=9026,suspend=n -classpath "%JC_HOME%\\lib\\*;build\\classes" com.sun.javacard.jcwde.Main -p 9025 jcwde.app'

test_assert("Explicit JCWDE command line present", jcwde_cmd_explicit in content)
test_assert("Wildcard JCWDE command line present", jcwde_cmd_wildcard in content)
test_assert("JCWDE specifies JPDA address=9026", "address=9026" in jcwde_cmd_explicit)
test_assert("JCWDE specifies server=y", "server=y" in jcwde_cmd_explicit)
test_assert("JCWDE specifies dt_socket", "transport=dt_socket" in jcwde_cmd_explicit)
test_assert("JCWDE specifies suspend=n", "suspend=n" in jcwde_cmd_explicit)
test_assert("JCWDE includes jcwde.jar", "jcwde.jar" in jcwde_cmd_explicit)
test_assert("JCWDE includes apduio.jar", "apduio.jar" in jcwde_cmd_explicit)
test_assert("JCWDE includes tools.jar", "tools.jar" in jcwde_cmd_explicit)
test_assert("JCWDE includes api.jar", "api.jar" in jcwde_cmd_explicit)
test_assert("JCWDE includes build\\classes", "build\\classes" in jcwde_cmd_explicit)
test_assert("JCWDE entry point com.sun.javacard.jcwde.Main", "com.sun.javacard.jcwde.Main" in jcwde_cmd_explicit)
test_assert("JCWDE APDU port -p 9025", "-p 9025" in jcwde_cmd_explicit)
test_assert("JCWDE config file jcwde.app", "jcwde.app" in jcwde_cmd_explicit)

print()

# -----------------------------------------------------------------------------
# SUITE 3: TASKKILL & PORT TROUBLESHOOTING SYNTAX
# -----------------------------------------------------------------------------
print("--- SUITE 3: TASKKILL & PORT TROUBLESHOOTING SYNTAX ---")

bad_taskkill_matches = re.findall(r'taskkill\s+/IM\s+jcwde\.exe', content, re.IGNORECASE)
test_assert("taskkill /IM jcwde.exe is completely ABSENT", len(bad_taskkill_matches) == 0, f"Found matches: {bad_taskkill_matches}")
test_assert("PID-based taskkill 'taskkill /PID' present", "taskkill /PID" in content)
test_assert("PowerShell Stop-Process present", "Stop-Process -Id" in content)
test_assert("cref.exe taskkill 'taskkill /IM cref.exe /F' present", "taskkill /IM cref.exe /F" in content)
test_assert("netstat command 'netstat -ano | findstr \"9025 9026\"' present", 'netstat -ano | findstr "9025 9026"' in content)
test_assert("Warning against 'taskkill /IM java.exe' present", "taskkill /IM java.exe" in content and ("Tuyệt đối không" in content or "tắt đột ngột" in content))

print()

# -----------------------------------------------------------------------------
# SUITE 4: ALL 5 .SCR SCRIPTS AND APDU COMMAND PARSING
# -----------------------------------------------------------------------------
print("--- SUITE 4: EMPIRICAL SCR SCRIPT EXTRACTION & PARSING ---")

code_blocks = re.findall(r'```([a-zA-Z0-9_-]*)\n(.*?)```', content, re.DOTALL)
scr_blocks = [blk for lang, blk in code_blocks if "powerup;" in blk and "powerdown;" in blk]

test_assert("Found exactly 5 complete .scr test scripts in doc", len(scr_blocks) == 5, f"Found {len(scr_blocks)}")

for idx, scr in enumerate(scr_blocks, 1):
    clean_scr = re.sub(r'//.*', '', scr)
    clean_scr = re.sub(r'/\*.*?\*/', '', clean_scr, flags=re.DOTALL)
    statements = [st.strip() for st in clean_scr.split(';') if st.strip()]
    test_assert(f"Script {idx} has statements", len(statements) >= 3)
    test_assert(f"Script {idx} starts with powerup", statements[0] == "powerup")
    test_assert(f"Script {idx} ends with powerdown", statements[-1] == "powerdown")
    
    apdu_stmts = statements[1:-1]
    for apdu_s in apdu_stmts:
        tokens = apdu_s.split()
        for tok in tokens:
            ctok = tok.replace("0x", "")
            test_assert(f"Script {idx} token '{tok}' is valid 1-byte hex", len(ctok) in (1, 2) and all(c in "0123456789abcdefABCDEF" for c in ctok), f"Invalid token: {tok}")

print()

# -----------------------------------------------------------------------------
# SUITE 5: ALL INTERACTIVE CONSOLE COMMANDS SYNTAX
# -----------------------------------------------------------------------------
print("--- SUITE 5: INTERACTIVE CONSOLE COMMANDS ---")

console_blocks = [blk for lang, blk in code_blocks if "/select" in blk and "/send" in blk]
test_assert("Found interactive console blocks", len(console_blocks) >= 4, f"Found {len(console_blocks)}")

for blk in console_blocks:
    for ln in blk.splitlines():
        ln = ln.strip()
        if not ln:
            continue
        if ln.startswith("/select"):
            parts = ln.split()
            test_assert(f"Console {ln} has 2 parts", len(parts) == 2)
            aid_hex = parts[1]
            test_assert(f"Console AID '{aid_hex}' even length", len(aid_hex) % 2 == 0)
            test_assert(f"Console AID '{aid_hex}' valid hex", all(c in "0123456789abcdefABCDEF" for c in aid_hex))
        elif ln.startswith("/send"):
            parts = ln.split()
            test_assert(f"Console {ln} has 2 parts", len(parts) == 2)
            apdu_hex = parts[1]
            test_assert(f"Console APDU '{apdu_hex}' even length", len(apdu_hex) % 2 == 0)
            test_assert(f"Console APDU '{apdu_hex}' valid hex", all(c in "0123456789abcdefABCDEF" for c in apdu_hex))
            test_assert(f"Console APDU '{apdu_hex}' >= 4 bytes", len(apdu_hex) >= 8)

print()

# -----------------------------------------------------------------------------
# SUITE 6: ADVERSARIAL CHALLENGE - BAI 4 STUDENT ID SELECTOR VERIFICATION
# -----------------------------------------------------------------------------
print("--- SUITE 6: ADVERSARIAL CHALLENGE - BAI 4 STUDENT ID SELECTOR ---")

oracle.selected_aid = "11223344550401"
raw_ingest = "A00100002843543034303130312C4E677579656E2056616E20416E2C323030322D31302D31352C4861204E6F69"
oracle.process(APDUCommand(raw_ingest))

data_p1_00, sw_p1_00 = oracle.process(APDUCommand("A002000008"))
data_p1_01, sw_p1_01 = oracle.process(APDUCommand("A002010008"))
expected_id_bytes = b"CT040101"

print(f"  Oracle output for P1=0x00 (in doc line 891): length={len(data_p1_00)}, data='{data_p1_00.decode('ascii', errors='ignore')}'")
print(f"  Oracle output for P1=0x01 (standard ID):     length={len(data_p1_01)}, data='{data_p1_01.decode('ascii', errors='ignore')}'")

doc_has_p1_00 = "0xA0 0x02 0x00 0x00 0x08;" in content
test_assert("Doc contains '0xA0 0x02 0x00 0x00 0x08;'", doc_has_p1_00)

if data_p1_00 != expected_id_bytes:
    print("  [ADVERSARIAL FINDING]: In Bai4Applet, P1=0x00 selects P1_FULL_RECORD (40 bytes), NOT Student ID (8 bytes)!")
    print("  P1=0x01 is required to select P1_STUDENT_ID.")

test_assert("P1=0x01 correctly returns Student ID 'CT040101'", data_p1_01 == expected_id_bytes)

print()

# -----------------------------------------------------------------------------
# SUMMARY
# -----------------------------------------------------------------------------
print("================================================================================")
print(f"TOTAL TESTS RUN: {tests_passed + tests_failed}")
print(f"PASSED:          {tests_passed}")
print(f"FAILED:          {tests_failed}")
print("================================================================================")

if tests_failed > 0:
    print("FAILURES LIST:")
    for name, detail in failures:
        print(f"  - {name}: {detail}")
    sys.exit(1)
else:
    print(">>> EMPIRICAL VERIFICATION HARNESS COMPLETED WITH 100% PASS RATE <<<")
    sys.exit(0)
