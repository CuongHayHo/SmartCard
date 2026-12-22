#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
E2E Test Runner and APDU Verification Oracle for BaiThucHanh1 Java Card Projects.

Supported Modes:
  --verify    : Independent verification oracle (default). Evaluates APDU commands,
                simulates smart card state machine per ISO 7816-4 and project contracts,
                and verifies exact match with expected Data and SW.
  --simulator : Connects to Java Card simulator (cref / jcwde) over TCP socket.

Usage:
  python test_runner.py [--verify] [script_path.scr]
  python test_runner.py --simulator 127.0.0.1:9025 [script_path.scr]
"""

import sys
import os
import re
import socket
import time
import argparse
from typing import Dict, List, Tuple, Optional, Any


# ============================================================================
# ISO 7816-4 & Java Card Status Words Constants
# ============================================================================
SW_NO_ERROR                 = 0x9000
SW_BYTES_REMAINING_00       = 0x6100
SW_WRONG_LENGTH             = 0x6700
SW_SECURITY_STATUS_NOT_SAT  = 0x6982
SW_FILE_INVALID             = 0x6983
SW_DATA_INVALID             = 0x6984
SW_CONDITIONS_NOT_SATISFIED = 0x6985
SW_COMMAND_NOT_ALLOWED      = 0x6986
SW_APPLET_SELECT_FAILED     = 0x6999
SW_WRONG_DATA               = 0x6A80
SW_FUNC_NOT_SUPPORTED       = 0x6A81
SW_FILE_NOT_FOUND           = 0x6A82
SW_RECORD_NOT_FOUND         = 0x6A83
SW_INCORRECT_P1P2           = 0x6A86
SW_INS_NOT_SUPPORTED        = 0x6D00
SW_CLA_NOT_SUPPORTED        = 0x6E00
SW_UNKNOWN                  = 0x6F00


# Known Applet AIDs
AID_CALCULATOR = "11223344550000"
AID_BAI1       = "11223344550101"
AID_BAI1_ALT   = "11223344550100"
AID_BAI2       = "11223344550201"
AID_BAI2_ALT   = "11223344550200"
AID_BAI3       = "11223344550301"
AID_BAI3_ALT   = "11223344550300"
AID_BAI4       = "11223344550401"
AID_BAI4_ALT   = "11223344550400"


# ============================================================================
# APDU Command Representation
# ============================================================================
class APDUCommand:
    def __init__(self, raw_hex: str):
        cleaned = re.sub(r'[\s:]', '', raw_hex).upper()
        if len(cleaned) % 2 != 0:
            raise ValueError(f"Odd length hex string: {raw_hex}")
        self.raw_hex = cleaned
        self.bytes = bytes.fromhex(cleaned)
        if len(self.bytes) < 4:
            raise ValueError(f"APDU too short (< 4 bytes): {raw_hex}")
        self.cla = self.bytes[0]
        self.ins = self.bytes[1]
        self.p1  = self.bytes[2]
        self.p2  = self.bytes[3]
        
        # Determine APDU case
        self.case = 1
        self.lc = 0
        self.data = b''
        self.le = None
        
        if len(self.bytes) == 4:
            self.case = 1  # Header only
        elif len(self.bytes) == 5:
            self.case = 2  # Header + Le
            self.le = self.bytes[4]
            if self.le == 0:
                self.le = 256
        else:
            p3 = self.bytes[4]
            if len(self.bytes) == 5 + p3:
                self.case = 3  # Header + Lc + Data
                self.lc = p3
                self.data = self.bytes[5:5 + p3]
            elif len(self.bytes) == 5 + p3 + 1:
                self.case = 4  # Header + Lc + Data + Le
                self.lc = p3
                self.data = self.bytes[5:5 + p3]
                self.le = self.bytes[5 + p3]
                if self.le == 0:
                    self.le = 256
            else:
                # Default parse as Case 2 with trailing garbage or Case 3
                self.lc = p3
                self.data = self.bytes[5:]


# ============================================================================
# Independent Smart Card Verification Oracle
# ============================================================================
class SmartCardOracle:
    """
    Independent behavioral oracle for the 5 Java Card Applets.
    Maintains simulated card state and evaluates APDU requests against
    authoritative specifications and mathematical properties.
    """
    def __init__(self):
        self.selected_aid: Optional[str] = None
        self.reset_all()

    def reset_all(self):
        self.selected_aid = None
        # Bai 4 state
        self.bai4_has_data = False
        self.bai4_raw_data = b''
        self.bai4_fields = ["", "", "", ""]  # ID, Name, DOB, Hometown

    def select_applet(self, aid_hex: str) -> Tuple[bytes, int]:
        aid = re.sub(r'[\s:]', '', aid_hex).upper()
        if aid == AID_CALCULATOR:
            self.selected_aid = AID_CALCULATOR
            return b'', SW_NO_ERROR
        elif aid in (AID_BAI1, AID_BAI1_ALT):
            self.selected_aid = AID_BAI1
            return b'', SW_NO_ERROR
        elif aid in (AID_BAI2, AID_BAI2_ALT):
            self.selected_aid = AID_BAI2
            return b'', SW_NO_ERROR
        elif aid in (AID_BAI3, AID_BAI3_ALT):
            self.selected_aid = AID_BAI3
            return b'', SW_NO_ERROR
        elif aid in (AID_BAI4, AID_BAI4_ALT):
            self.selected_aid = AID_BAI4
            return b'', SW_NO_ERROR
        else:
            return b'', SW_FILE_NOT_FOUND

    def process(self, apdu: APDUCommand) -> Tuple[bytes, int]:
        # Handle SELECT APDU: CLA=0x00, INS=0xA4, P1=0x04, P2=0x00
        if apdu.cla == 0x00 and apdu.ins == 0xA4:
            aid_hex = apdu.data.hex().upper()
            return self.select_applet(aid_hex)
        
        if not self.selected_aid:
            return b'', SW_CONDITIONS_NOT_SATISFIED

        if self.selected_aid == AID_CALCULATOR:
            return self._process_calculator(apdu)
        elif self.selected_aid == AID_BAI1:
            return self._process_bai1(apdu)
        elif self.selected_aid == AID_BAI2:
            return self._process_bai2(apdu)
        elif self.selected_aid == AID_BAI3:
            return self._process_bai3(apdu)
        elif self.selected_aid == AID_BAI4:
            return self._process_bai4(apdu)
        else:
            return b'', SW_UNKNOWN

    def _process_calculator(self, apdu: APDUCommand) -> Tuple[bytes, int]:
        if apdu.cla != 0xA0:
            return b'', SW_CLA_NOT_SUPPORTED
        if apdu.ins not in (0x00, 0x01, 0x02, 0x03):
            return b'', SW_INS_NOT_SUPPORTED
        
        # Check Le if provided: Le < 2 -> SW 6700
        if apdu.le is not None and apdu.le < 2:
            return b'', SW_WRONG_LENGTH
            
        # Operands tmp1, tmp2 are treated as signed 8-bit bytes converted to short
        # Java: short tmp1 = buf[ISO7816.OFFSET_P1]; (sign extended)
        tmp1 = apdu.p1 if apdu.p1 < 128 else apdu.p1 - 256
        tmp2 = apdu.p2 if apdu.p2 < 128 else apdu.p2 - 256
        
        res = 0
        if apdu.ins == 0x00:  # ADD
            res = (tmp1 + tmp2) & 0xFFFF
        elif apdu.ins == 0x01:  # SUB
            res = (tmp1 - tmp2) & 0xFFFF
        elif apdu.ins == 0x02:  # MUL
            res = (tmp1 * tmp2) & 0xFFFF
        elif apdu.ins == 0x03:  # DIV
            if tmp2 == 0:
                return b'', SW_DATA_INVALID
            # Integer division truncating toward zero
            div_val = int(tmp1 / tmp2)
            res = div_val & 0xFFFF
            
        res_bytes = bytes([(res >> 8) & 0xFF, res & 0xFF])
        return res_bytes, SW_NO_ERROR

    def _process_bai1(self, apdu: APDUCommand) -> Tuple[bytes, int]:
        if apdu.cla != 0xA0:
            return b'', SW_CLA_NOT_SUPPORTED
        if apdu.ins != 0x01:
            return b'', SW_INS_NOT_SUPPORTED
        if apdu.p1 != 0x00 or apdu.p2 != 0x00:
            return b'', SW_INCORRECT_P1P2
        
        greeting = b"Xin chao, KMA"  # 13 bytes
            
        return greeting, SW_NO_ERROR

    def _process_bai2(self, apdu: APDUCommand) -> Tuple[bytes, int]:
        if apdu.cla != 0xA0:
            return b'', SW_CLA_NOT_SUPPORTED
            
        name = b"Nguyen Van A"
        dob = b"01/01/2000"
        both = b"Nguyen Van A 01/01/2000"
        
        if apdu.ins == 0x01:
            if apdu.p1 != 0x00 or apdu.p2 != 0x00:
                return b'', SW_INCORRECT_P1P2
            return name, SW_NO_ERROR
        elif apdu.ins == 0x02:
            if apdu.p1 != 0x00 or apdu.p2 != 0x00:
                return b'', SW_INCORRECT_P1P2
            return dob, SW_NO_ERROR
        elif apdu.ins == 0x03:
            if apdu.p1 != 0x00 or apdu.p2 != 0x00:
                return b'', SW_INCORRECT_P1P2
            return both, SW_NO_ERROR
        elif apdu.ins == 0x10:
            # Parameterized selector via P1
            if apdu.p2 != 0x00:
                return b'', SW_INCORRECT_P1P2
            if apdu.p1 == 0x01:
                return name, SW_NO_ERROR
            elif apdu.p1 == 0x02:
                return dob, SW_NO_ERROR
            elif apdu.p1 == 0x03:
                return both, SW_NO_ERROR
            else:
                return b'', SW_INCORRECT_P1P2
        else:
            return b'', SW_INS_NOT_SUPPORTED

    def _process_bai3(self, apdu: APDUCommand) -> Tuple[bytes, int]:
        if apdu.cla != 0xA0:
            return b'', SW_CLA_NOT_SUPPORTED
            
        if apdu.ins == 0x01:  # Square area S = a^2
            a = apdu.p1 & 0xFF
            if apdu.p2 != 0x00:
                return b'', SW_INCORRECT_P1P2
            if a <= 0:
                return b'', SW_WRONG_DATA
            area = (a * a) & 0xFFFF
            return bytes([(area >> 8) & 0xFF, area & 0xFF]), SW_NO_ERROR
            
        elif apdu.ins == 0x02:  # Rectangle area S = a * b
            a = apdu.p1 & 0xFF
            b = apdu.p2 & 0xFF
            if a <= 0 or b <= 0:
                return b'', SW_WRONG_DATA
            prod = a * b
            area = prod & 0xFFFF
            return bytes([(area >> 8) & 0xFF, area & 0xFF]), SW_NO_ERROR
            
        else:
            return b'', SW_INS_NOT_SUPPORTED

    def _process_bai4(self, apdu: APDUCommand) -> Tuple[bytes, int]:
        if apdu.cla != 0xA0:
            return b'', SW_CLA_NOT_SUPPORTED
            
        if apdu.ins == 0x01:  # Ingest student record
            if apdu.lc == 0 or apdu.lc > 128:
                return b'', SW_WRONG_LENGTH
            try:
                text = apdu.data.decode('ascii')
            except Exception:
                return b'', SW_WRONG_DATA
                
            parts = text.split(',')
            if len(parts) != 4 or any(len(p.strip()) == 0 for p in parts):
                return b'', SW_WRONG_DATA
                
            self.bai4_fields = parts
            self.bai4_raw_data = apdu.data
            self.bai4_has_data = True
            return b'', SW_NO_ERROR
            
        elif apdu.ins in (0x02, 0x03, 0x04, 0x05, 0x06):
            if not self.bai4_has_data:
                return b'', SW_CONDITIONS_NOT_SATISFIED
                
            if apdu.ins == 0x02:
                if apdu.p2 != 0x00:
                    return b'', SW_INCORRECT_P1P2
                if apdu.p1 == 0x00:
                    return self.bai4_raw_data, SW_NO_ERROR
                elif apdu.p1 == 0x01:
                    return self.bai4_fields[0].encode('ascii'), SW_NO_ERROR
                elif apdu.p1 == 0x02:
                    return self.bai4_fields[1].encode('ascii'), SW_NO_ERROR
                elif apdu.p1 == 0x03:
                    return self.bai4_fields[2].encode('ascii'), SW_NO_ERROR
                elif apdu.p1 == 0x04:
                    return self.bai4_fields[3].encode('ascii'), SW_NO_ERROR
                else:
                    return b'', SW_INCORRECT_P1P2
            elif apdu.ins == 0x03:
                return self.bai4_fields[1].encode('ascii'), SW_NO_ERROR
            elif apdu.ins == 0x04:
                return self.bai4_fields[2].encode('ascii'), SW_NO_ERROR
            elif apdu.ins == 0x05:
                return self.bai4_fields[3].encode('ascii'), SW_NO_ERROR
            elif apdu.ins == 0x06:
                return self.bai4_raw_data, SW_NO_ERROR
        else:
            return b'', SW_INS_NOT_SUPPORTED


# ============================================================================
# APDU Script Parser
# ============================================================================
class TestCase:
    def __init__(self, test_id: str, desc: str, cmd_type: str, cmd_arg: str,
                 expected_data: Optional[str], expected_sw: int, tier: str, line_no: int,
                 is_setup: bool = False):
        self.test_id = test_id
        self.desc = desc
        self.cmd_type = cmd_type  # 'select' or 'send'
        self.cmd_arg = cmd_arg    # AID hex or APDU hex
        self.expected_data = expected_data.upper() if expected_data else ""
        self.expected_sw = expected_sw
        self.tier = tier
        self.line_no = line_no
        self.is_setup = is_setup


def parse_scr_file(scr_path: str) -> List[TestCase]:
    if not os.path.exists(scr_path):
        raise FileNotFoundError(f"Script file not found: {scr_path}")
        
    with open(scr_path, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    tests: List[TestCase] = []
    current_tier = "Tier 1"
    last_comment_id = ""
    last_comment_desc = ""
    next_is_setup = False

    i = 0
    while i < len(lines):
        line = lines[i].strip()
        i += 1
        if not line:
            continue

        # Check for Tier header
        tier_match = re.search(r'Tier\s*([1-4])', line, re.IGNORECASE)
        if tier_match:
            current_tier = f"Tier {tier_match.group(1)}"

        # Check for explicit setup comment
        if re.match(r'//\s*SETUP(?::|\s|$)', line, re.IGNORECASE):
            next_is_setup = True
            continue

        # Check for Test Case ID comment
        # Format: // TC-T1-CALC-ADD-01: Positive addition 2 + 3 = 5
        tc_match = re.match(r'//\s*(TC-[A-Za-z0-9_-]+)(?::\s*(.*))?', line)
        if tc_match:
            last_comment_id = tc_match.group(1)
            last_comment_desc = tc_match.group(2) if tc_match.group(2) else ""
            next_is_setup = False
            continue

        # Check commands: /select or /send
        if line.startswith('/select') or line.startswith('/send'):
            parts = line.split(maxsplit=1)
            cmd_type = parts[0][1:].lower()  # 'select' or 'send'
            cmd_arg = re.sub(r'[\s:]', '', parts[1]).upper() if len(parts) > 1 else ""

            is_setup = next_is_setup
            next_is_setup = False

            # If /select has no explicit TC ID, treat it as a silent setup directive
            if cmd_type == "select" and not last_comment_id:
                is_setup = True
                t_id = f"SETUP-{cmd_arg[:8]}"
                t_desc = f"Select AID {cmd_arg}"
            elif is_setup:
                t_id = f"SETUP-{cmd_arg[:8]}"
                t_desc = f"Setup {cmd_type} {cmd_arg[:10]}"
            elif last_comment_id:
                t_id = last_comment_id
                t_desc = last_comment_desc
                last_comment_id = ""
                last_comment_desc = ""
            else:
                t_id = f"CMD-{len(tests)+1:03d}"
                t_desc = f"{cmd_type} {cmd_arg[:10]}"

            # Determine Tier from ID if present
            t_tier = current_tier
            if "T1" in t_id or "TIER1" in t_id:
                t_tier = "Tier 1"
            elif "T2" in t_id or "TIER2" in t_id:
                t_tier = "Tier 2"
            elif "T3" in t_id or "TIER3" in t_id or "PAIR" in t_id:
                t_tier = "Tier 3"
            elif "T4" in t_id or "TIER4" in t_id or "SCEN" in t_id:
                t_tier = "Tier 4"

            # Look ahead for expected response and SW
            expected_data = ""
            expected_sw = 0x9000  # Default SW

            while i < len(lines):
                peek_line = lines[i].strip()
                # Break if next command or next test case/setup comment
                if (peek_line.startswith('/') and not peek_line.startswith('//')) or \
                   re.match(r'//\s*(TC-|SETUP:)', peek_line):
                    break
                
                # Check for explicit "// Expected Data: 0005"
                m_data = re.search(r'Expected\s+Data:\s*([0-9A-Fa-f\s]+)', peek_line, re.IGNORECASE)
                if m_data:
                    expected_data = re.sub(r'[\s:]', '', m_data.group(1)).upper()

                # Check for explicit "// Expected SW: 9000"
                m_sw = re.search(r'Expected\s+SW:\s*([0-9A-Fa-f]{4})', peek_line, re.IGNORECASE)
                if m_sw:
                    expected_sw = int(m_sw.group(1), 16)

                # Check for combined "// Expected: 00 05 90 00" or "// Expected Response: 00059000"
                if not m_data and not m_sw:
                    m_comb = re.search(r'Expected(?:\s+Response)?:\s*([0-9A-Fa-f\s]+)', peek_line, re.IGNORECASE)
                    if m_comb and not re.search(r'Expected\s+SW:', peek_line, re.IGNORECASE):
                        hex_tokens = re.sub(r'[\s:]', '', m_comb.group(1)).upper()
                        if len(hex_tokens) >= 4:
                            expected_sw = int(hex_tokens[-4:], 16)
                            expected_data = hex_tokens[:-4]

                i += 1

            tc = TestCase(
                test_id=t_id,
                desc=t_desc,
                cmd_type=cmd_type,
                cmd_arg=cmd_arg,
                expected_data=expected_data,
                expected_sw=expected_sw,
                tier=t_tier,
                line_no=i,
                is_setup=is_setup
            )
            tests.append(tc)

    return tests


# ============================================================================
# Simulator Socket Client
# ============================================================================
class SimulatorClient:
    """Connects to a cref / jcwde Java Card simulator over TCP socket."""
    def __init__(self, host: str, port: int):
        self.host = host
        self.port = port
        self.sock: Optional[socket.socket] = None

    def connect(self):
        self.sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        self.sock.settimeout(5.0)
        self.sock.connect((self.host, self.port))

    def close(self):
        if self.sock:
            try:
                self.sock.close()
            except Exception:
                pass
            self.sock = None

    def send_apdu(self, apdu_bytes: bytes) -> Tuple[bytes, int]:
        if not self.sock:
            raise RuntimeError("Simulator socket not connected")
        # Format for apdutool socket protocol:
        # Standard format sends length prefix or raw bytes depending on simulator
        self.sock.sendall(apdu_bytes)
        resp = self.sock.recv(1024)
        if len(resp) < 2:
            raise ValueError(f"Simulator response too short: {resp.hex()}")
        sw = (resp[-2] << 8) | resp[-1]
        data = resp[:-2]
        return data, sw


# ============================================================================
# Test Runner & Reporting Engine
# ============================================================================
class TestRunner:
    def __init__(self, mode: str = "verify", sim_target: str = "127.0.0.1:9025"):
        self.mode = mode
        self.sim_target = sim_target
        self.oracle = SmartCardOracle()
        self.sim_client: Optional[SimulatorClient] = None

    def run_tests(self, test_cases: List[TestCase], verbose: bool = True) -> bool:
        eval_cases = [tc for tc in test_cases if not tc.is_setup]
        print("=" * 80)
        print("   JAVA CARD APDU TEST RUNNER & VERIFICATION SUITE")
        print(f"   Mode: {self.mode.upper()} | Total Test Cases: {len(eval_cases)}")
        print("=" * 80)
        
        if self.mode == "simulator":
            host, port_str = self.sim_target.split(':')
            self.sim_client = SimulatorClient(host, int(port_str))
            print(f"Connecting to simulator at {host}:{port_str}...")
            self.sim_client.connect()
            print("Connected successfully.")

        tier_stats: Dict[str, Dict[str, int]] = {
            "Tier 1": {"total": 0, "passed": 0, "failed": 0},
            "Tier 2": {"total": 0, "passed": 0, "failed": 0},
            "Tier 3": {"total": 0, "passed": 0, "failed": 0},
            "Tier 4": {"total": 0, "passed": 0, "failed": 0},
            "Other":  {"total": 0, "passed": 0, "failed": 0},
        }

        all_passed = True
        start_time = time.time()
        test_index = 0

        for tc in test_cases:
            if tc.is_setup:
                # Execute setup directive silently
                try:
                    if tc.cmd_type == "select":
                        if self.mode == "verify":
                            self.oracle.select_applet(tc.cmd_arg)
                        else:
                            select_apdu = bytes.fromhex("00A40400" + f"{len(tc.cmd_arg)//2:02X}" + tc.cmd_arg + "00")
                            self.sim_client.send_apdu(select_apdu)
                    elif tc.cmd_type == "send":
                        apdu_obj = APDUCommand(tc.cmd_arg)
                        if self.mode == "verify":
                            self.oracle.process(apdu_obj)
                        else:
                            self.sim_client.send_apdu(apdu_obj.bytes)
                except Exception as e:
                    print(f"      [SETUP WARNING] Failed to execute setup {tc.cmd_arg}: {e}")
                continue

            test_index += 1
            tier_key = tc.tier if tc.tier in tier_stats else "Other"
            tier_stats[tier_key]["total"] += 1

            t_start = time.perf_counter()
            actual_data = b''
            actual_sw = 0

            try:
                if tc.cmd_type == "select":
                    if self.mode == "verify":
                        actual_data, actual_sw = self.oracle.select_applet(tc.cmd_arg)
                    else:
                        select_apdu = bytes.fromhex("00A40400" + f"{len(tc.cmd_arg)//2:02X}" + tc.cmd_arg + "00")
                        actual_data, actual_sw = self.sim_client.send_apdu(select_apdu)
                elif tc.cmd_type == "send":
                    apdu_obj = APDUCommand(tc.cmd_arg)
                    if self.mode == "verify":
                        actual_data, actual_sw = self.oracle.process(apdu_obj)
                    else:
                        actual_data, actual_sw = self.sim_client.send_apdu(apdu_obj.bytes)
                else:
                    raise ValueError(f"Unknown command type: {tc.cmd_type}")

            except Exception as e:
                actual_sw = 0
                actual_data = b''
                error_msg = str(e)
            else:
                error_msg = None

            elapsed_ms = (time.perf_counter() - t_start) * 1000.0
            actual_data_hex = actual_data.hex().upper()

            # Compare SW and Data
            sw_ok = (actual_sw == tc.expected_sw)
            data_ok = True
            if tc.expected_data:
                data_ok = (actual_data_hex == tc.expected_data)

            test_ok = sw_ok and data_ok and (error_msg is None)

            if test_ok:
                tier_stats[tier_key]["passed"] += 1
                status_str = "\033[92m[PASS]\033[0m" if sys.stdout.isatty() else "[PASS]"
            else:
                tier_stats[tier_key]["failed"] += 1
                all_passed = False
                status_str = "\033[91m[FAIL]\033[0m" if sys.stdout.isatty() else "[FAIL]"

            if verbose:
                exp_str = f"Exp: {tc.expected_data} {tc.expected_sw:04X}".strip()
                got_str = f"Got: {actual_data_hex} {actual_sw:04X}".strip()
                print(f" {test_index:3d}. {status_str} {tc.test_id:22s} | {tc.desc[:32]:32s} | {tc.cmd_arg[:18]:18s} | {got_str:20s} ({elapsed_ms:4.1f}ms)")
                if not test_ok:
                    print(f"      ERROR DETAILS: Expected [{exp_str}] but received [{got_str}]")
                    if error_msg:
                        print(f"      EXCEPTION: {error_msg}")

        total_time = time.time() - start_time

        if self.sim_client:
            self.sim_client.close()

        # Print Coverage & Summary Table
        print("\n" + "=" * 80)
        print("   TEST SUITE EXECUTION SUMMARY")
        print("=" * 80)
        print(f" {'Tier Name':25s} | {'Total Tests':12s} | {'Passed':10s} | {'Failed':10s} | {'Pass Rate':10s}")
        print("-" * 80)

        total_all = 0
        passed_all = 0
        failed_all = 0

        for t_name in ["Tier 1", "Tier 2", "Tier 3", "Tier 4"]:
            st = tier_stats[t_name]
            total_all += st["total"]
            passed_all += st["passed"]
            failed_all += st["failed"]
            rate = (st["passed"] / st["total"] * 100.0) if st["total"] > 0 else 0.0
            print(f" {t_name:25s} | {st['total']:12d} | {st['passed']:10d} | {st['failed']:10d} | {rate:9.1f}%")

        if tier_stats["Other"]["total"] > 0:
            st = tier_stats["Other"]
            total_all += st["total"]
            passed_all += st["passed"]
            failed_all += st["failed"]
            rate = (st["passed"] / st["total"] * 100.0) if st["total"] > 0 else 0.0
            print(f" {'Other':25s} | {st['total']:12d} | {st['passed']:10d} | {st['failed']:10d} | {rate:9.1f}%")

        print("-" * 80)
        overall_rate = (passed_all / total_all * 100.0) if total_all > 0 else 0.0
        print(f" {'TOTAL':25s} | {total_all:12d} | {passed_all:10d} | {failed_all:10d} | {overall_rate:9.1f}%")
        print("=" * 80)
        print(f" Finished in {total_time:.2f} seconds.")

        if all_passed and total_all >= 184:
            print(f"\n >>> OVERALL STATUS: ALL {total_all} TESTS PASSED (100% SUCCESS) <<<\n")
        elif all_passed:
            print(f"\n >>> OVERALL STATUS: PASSED ({total_all} tests) <<<\n")
        else:
            print(f"\n >>> OVERALL STATUS: FAILED ({failed_all} failures) <<<\n")

        return all_passed


# ============================================================================
# CLI Entrypoint
# ============================================================================
def main():
    parser = argparse.ArgumentParser(description="Java Card E2E APDU Test Runner & Oracle")
    parser.add_argument("script", nargs="?", default="", help="Path to .scr APDU test script")
    parser.add_argument("--verify", action="store_true", default=True,
                        help="Run in standalone verification oracle mode (default)")
    parser.add_argument("--simulator", metavar="HOST:PORT", default="",
                        help="Connect to Java Card simulator (cref / jcwde) on HOST:PORT")
    parser.add_argument("-q", "--quiet", action="store_true", help="Quiet output (summary only)")

    args = parser.parse_args()

    script_path = args.script
    if not script_path:
        # Default to all_tests.scr in script directory
        default_scr = os.path.join(os.path.dirname(os.path.abspath(__file__)), "all_tests.scr")
        if os.path.exists(default_scr):
            script_path = default_scr
        else:
            script_path = "all_tests.scr"

    mode = "simulator" if args.simulator else "verify"
    runner = TestRunner(mode=mode, sim_target=args.simulator)

    try:
        test_cases = parse_scr_file(script_path)
    except Exception as e:
        print(f"[FATAL] Failed to parse script file '{script_path}': {e}", file=sys.stderr)
        sys.exit(2)

    success = runner.run_tests(test_cases, verbose=not args.quiet)
    sys.exit(0 if success else 1)


if __name__ == "__main__":
    main()
