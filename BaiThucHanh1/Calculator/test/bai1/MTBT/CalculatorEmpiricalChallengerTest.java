package bai1.MTBT;

import javacard.framework.APDU;
import javacard.framework.Applet;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;
import javacard.framework.Util;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Empirical Adversarial Challenger Test Suite for Milestone 1: Calculator Applet.
 * 
 * Executes exhaustive empirical verification covering:
 * 1. Invalid CLA rejection (all 255 invalid values -> 0x6E00 SW_CLA_NOT_SUPPORTED)
 * 2. Invalid INS rejection (all 252 unsupported INS values -> 0x6D00 SW_INS_NOT_SUPPORTED)
 * 3. Applet selection handling (selectingApplet() bypass and SELECT APDU immunity)
 * 4. Division by zero protection (P2=0 -> 0x6984 SW_DATA_INVALID, no unhandled ArithmeticException)
 * 5. Arithmetic accuracy & Big-Endian 2-byte short serialization (INS 00..03, edge cases, negative numbers)
 * 6. Wrong Le handling (Le < 2 -> 0x6700 SW_WRONG_LENGTH)
 * 7. Verification of scripts/test_calculator.scr vectors and expected outputs
 */
public class CalculatorEmpiricalChallengerTest {

    private static long totalTests = 0;
    private static long passedTests = 0;
    private static long failedTests = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void assertTrue(String testName, boolean condition, String details) {
        totalTests++;
        if (condition) {
            passedTests++;
        } else {
            failedTests++;
            String msg = "  [FAIL] " + testName + " - " + details;
            failures.add(msg);
            System.err.println(msg);
        }
    }

    public static void assertEquals(String testName, int expected, int actual) {
        assertTrue(testName, expected == actual,
            String.format("Expected 0x%04X (%d) but got 0x%04X (%d)", expected, expected, actual, actual));
    }

    public static void assertByteArrayEquals(String testName, byte[] expected, byte[] actual, int length) {
        boolean match = true;
        if (actual == null || actual.length < length || expected == null || expected.length < length) {
            match = false;
        } else {
            for (int i = 0; i < length; i++) {
                if (expected[i] != actual[i]) {
                    match = false;
                    break;
                }
            }
        }
        String expHex = bytesToHex(expected, length);
        String actHex = bytesToHex(actual, length);
        assertTrue(testName, match, String.format("Expected [%s] but got [%s]", expHex, actHex));
    }

    private static String bytesToHex(byte[] b, int len) {
        if (b == null) return "null";
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(len, b.length);
        for (int i = 0; i < limit; i++) {
            sb.append(String.format("%02X", b[i] & 0xFF));
        }
        return sb.toString();
    }

    public static class ApduResult {
        public short sw;
        public byte[] data;
        public int length;

        public ApduResult(short sw, byte[] data, int length) {
            this.sw = sw;
            this.data = data;
            this.length = length;
        }
    }

    public static ApduResult executeApdu(Calculator applet, byte cla, byte ins, byte p1, byte p2, byte le) {
        byte[] buffer = new byte[261];
        buffer[ISO7816.OFFSET_CLA] = cla;
        buffer[ISO7816.OFFSET_INS] = ins;
        buffer[ISO7816.OFFSET_P1]  = p1;
        buffer[ISO7816.OFFSET_P2]  = p2;
        buffer[4] = le; // Le offset for Case 2 Short APDU

        APDU apdu = new APDU(buffer);
        short sw = (short) 0x9000;
        try {
            applet.process(apdu);
        } catch (ISOException e) {
            sw = e.getReason();
        } catch (ArithmeticException ae) {
            // Unhandled Java ArithmeticException
            sw = (short) 0xEEEE;
        } catch (Throwable t) {
            // Any other unhandled runtime exception
            sw = (short) 0x6F00;
        }

        int outLen = apdu.getOutgoingLength();
        int outOff = apdu.getOutgoingOffset();
        byte[] outBytes = new byte[outLen];
        if (outLen > 0) {
            System.arraycopy(buffer, outOff, outBytes, 0, outLen);
        }
        return new ApduResult(sw, outBytes, outLen);
    }

    // =========================================================================
    // SECTION 1: INVALID CLA REJECTION TEST
    // =========================================================================
    public static void testInvalidClaRejection(Calculator applet) {
        System.out.println("\n--- TEST 1: Exhaustive Invalid CLA Rejection (Expected SW 0x6E00) ---");
        int count = 0;
        for (int i = 0; i <= 255; i++) {
            byte cla = (byte) i;
            if (cla == (byte) 0xA0) {
                continue; // Skip valid CLA
            }
            ApduResult res = executeApdu(applet, cla, (byte) 0x00, (byte) 10, (byte) 20, (byte) 2);
            assertEquals(String.format("CLA_REJECT_0x%02X", i), 0x6E00, res.sw & 0xFFFF);
            count++;
        }
        System.out.println("  Validated " + count + " invalid CLA byte values (all strictly rejected with 0x6E00).");
    }

    // =========================================================================
    // SECTION 2: INVALID INS REJECTION TEST
    // =========================================================================
    public static void testInvalidInsRejection(Calculator applet) {
        System.out.println("\n--- TEST 2: Exhaustive Invalid INS Rejection (Expected SW 0x6D00) ---");
        int count = 0;
        for (int i = 0; i <= 255; i++) {
            byte ins = (byte) i;
            // Valid INS are 0x00, 0x01, 0x02, 0x03
            if (ins >= 0x00 && ins <= 0x03) {
                continue;
            }
            ApduResult res = executeApdu(applet, (byte) 0xA0, ins, (byte) 10, (byte) 20, (byte) 2);
            assertEquals(String.format("INS_REJECT_0x%02X", i), 0x6D00, res.sw & 0xFFFF);
            count++;
        }
        System.out.println("  Validated " + count + " invalid INS byte values (all strictly rejected with 0x6D00).");
    }

    // =========================================================================
    // SECTION 3: APPLET SELECTION HANDLING (selectingApplet bypass)
    // =========================================================================
    public static void testAppletSelectionHandling(Calculator applet) {
        System.out.println("\n--- TEST 3: Applet Selection Handling & SELECT APDU Immunity ---");

        // SELECT APDU: 00 A4 04 00 07 11 22 33 44 55 00 00 7F
        byte[] selectBuf = new byte[] {
            (byte) 0x00, (byte) 0xA4, (byte) 0x04, (byte) 0x00, (byte) 0x07,
            (byte) 0x11, (byte) 0x22, (byte) 0x33, (byte) 0x44, (byte) 0x55, (byte) 0x00, (byte) 0x00,
            (byte) 0x7F
        };

        // Case 3.1: selectingApplet() == true -> Clean bypass, no exception, 0 outgoing bytes
        Applet.MOCK_SELECTING_APPLET = true;
        byte[] bufCopy = selectBuf.clone();
        APDU selectApduTrue = new APDU(bufCopy);
        boolean cleanReturn = false;
        try {
            applet.process(selectApduTrue);
            cleanReturn = true;
        } catch (Exception e) {
            cleanReturn = false;
        }
        assertTrue("SELECTING_APPLET_TRUE_CLEAN_RETURN", cleanReturn, "Calculator.process() did not return cleanly when selectingApplet() == true");
        assertEquals("SELECTING_APPLET_TRUE_NO_OUTGOING_DATA", 0, selectApduTrue.getOutgoingLength());

        // Verify buffer was not modified by arithmetic
        assertTrue("SELECTING_APPLET_BUFFER_UNTOUCHED", Arrays.equals(selectBuf, bufCopy), "Buffer was altered during selection");

        // Case 3.2: selectingApplet() == false -> The exact same SELECT APDU must be rejected with 0x6E00 (SW_CLA_NOT_SUPPORTED)
        Applet.MOCK_SELECTING_APPLET = false;
        APDU selectApduFalse = new APDU(selectBuf.clone());
        short thrownSw = 0;
        try {
            applet.process(selectApduFalse);
            thrownSw = (short) 0x9000;
        } catch (ISOException e) {
            thrownSw = e.getReason();
        }
        assertEquals("NOT_SELECTING_REJECTS_SELECT_APDU_WITH_6E00", 0x6E00, thrownSw & 0xFFFF);

        System.out.println("  Validated selectingApplet() bypass cleanly avoids CLA check and arithmetic execution during applet selection.");
    }

    // =========================================================================
    // SECTION 4: DIVISION BY ZERO DEFENSIVE CHECK
    // =========================================================================
    public static void testDivisionByZero(Calculator applet) {
        System.out.println("\n--- TEST 4: Division By Zero Defensive Check (Expected SW 0x6984, No ArithmeticException) ---");

        byte[] numerators = new byte[] {
            (byte) 0x00, // 0 / 0
            (byte) 0x01, // 1 / 0
            (byte) 0x0A, // 10 / 0
            (byte) 0x64, // 100 / 0
            (byte) 0x7F, // 127 / 0 (max positive byte)
            (byte) 0xFF, // -1 / 0
            (byte) 0xF6, // -10 / 0
            (byte) 0xCE, // -50 / 0
            (byte) 0x80  // -128 / 0 (min negative byte)
        };

        for (byte p1 : numerators) {
            ApduResult res = executeApdu(applet, (byte) 0xA0, (byte) 0x03, p1, (byte) 0x00, (byte) 0x02);
            assertEquals(String.format("DIV_BY_ZERO_P1_0x%02X_SW", p1 & 0xFF), 0x6984, res.sw & 0xFFFF);
            assertTrue(String.format("DIV_BY_ZERO_NO_CRASH_P1_0x%02X", p1 & 0xFF),
                res.sw != (short) 0xEEEE && res.sw != (short) 0x6F00,
                "Applet crashed with unhandled runtime exception on division by zero!");
        }
        System.out.println("  Validated 9 division by zero vectors (all properly thrown 0x6984 SW_DATA_INVALID).");
    }

    // =========================================================================
    // SECTION 5: ARITHMETIC ACCURACY & BIG-ENDIAN SERIALIZATION
    // =========================================================================
    public static void testArithmeticAccuracy(Calculator applet) {
        System.out.println("\n--- TEST 5: Comprehensive Arithmetic & Big-Endian 2-Byte Serialization ---");

        class CalcVector {
            byte ins; byte p1; byte p2; short expectedRes; String name;
            CalcVector(byte ins, int p1, int p2, int expectedRes, String name) {
                this.ins = ins;
                this.p1 = (byte) p1;
                this.p2 = (byte) p2;
                this.expectedRes = (short) expectedRes;
                this.name = name;
            }
        }

        List<CalcVector> vectors = Arrays.asList(
            // ADDITION (INS 0x00)
            new CalcVector((byte)0x00, 15, 25, 40, "ADD: 15 + 25 = 40 (0x0028)"),
            new CalcVector((byte)0x00, 0, 0, 0, "ADD: 0 + 0 = 0 (0x0000)"),
            new CalcVector((byte)0x00, 42, 0, 42, "ADD: 42 + 0 = 42 (0x002A)"),
            new CalcVector((byte)0x00, 0, 42, 42, "ADD: 0 + 42 = 42 (0x002A)"),
            new CalcVector((byte)0x00, -10, 30, 20, "ADD: -10 + 30 = 20 (0x0014)"),
            new CalcVector((byte)0x00, -40, 15, -25, "ADD: -40 + 15 = -25 (0xFFE7)"),
            new CalcVector((byte)0x00, 127, 127, 254, "ADD: 127 + 127 = 254 (0x00FE)"),
            new CalcVector((byte)0x00, -128, -128, -256, "ADD: -128 + -128 = -256 (0xFF00)"),
            new CalcVector((byte)0x00, -128, 127, -1, "ADD: -128 + 127 = -1 (0xFFFF)"),
            new CalcVector((byte)0x00, 1, 1, 2, "ADD: 1 + 1 = 2 (0x0002)"),

            // SUBTRACTION (INS 0x01)
            new CalcVector((byte)0x01, 50, 20, 30, "SUB: 50 - 20 = 30 (0x001E)"),
            new CalcVector((byte)0x01, 10, 20, -10, "SUB: 10 - 20 = -10 (0xFFF6)"),
            new CalcVector((byte)0x01, 75, 75, 0, "SUB: 75 - 75 = 0 (0x0000)"),
            new CalcVector((byte)0x01, 64, 0, 64, "SUB: 64 - 0 = 64 (0x0040)"),
            new CalcVector((byte)0x01, 0, 64, -64, "SUB: 0 - 64 = -64 (0xFFC0)"),
            new CalcVector((byte)0x01, 10, -5, 15, "SUB: 10 - (-5) = 15 (0x000F)"),
            new CalcVector((byte)0x01, -128, 1, -129, "SUB: -128 - 1 = -129 (0xFF7F)"),
            new CalcVector((byte)0x01, 127, -128, 255, "SUB: 127 - (-128) = 255 (0x00FF)"),
            new CalcVector((byte)0x01, -128, -128, 0, "SUB: -128 - (-128) = 0 (0x0000)"),

            // MULTIPLICATION (INS 0x02)
            new CalcVector((byte)0x02, 6, 7, 42, "MUL: 6 * 7 = 42 (0x002A)"),
            new CalcVector((byte)0x02, 25, 0, 0, "MUL: 25 * 0 = 0 (0x0000)"),
            new CalcVector((byte)0x02, 0, 99, 0, "MUL: 0 * 99 = 0 (0x0000)"),
            new CalcVector((byte)0x02, 5, -8, -40, "MUL: 5 * (-8) = -40 (0xFFD8)"),
            new CalcVector((byte)0x02, -6, -7, 42, "MUL: (-6) * (-7) = 42 (0x002A)"),
            new CalcVector((byte)0x02, 100, 100, 10000, "MUL: 100 * 100 = 10000 (0x2710)"),
            new CalcVector((byte)0x02, 127, 127, 16129, "MUL: 127 * 127 = 16129 (0x3F01)"),
            new CalcVector((byte)0x02, -128, -128, 16384, "MUL: (-128) * (-128) = 16384 (0x4000)"),
            new CalcVector((byte)0x02, -128, 127, -16256, "MUL: (-128) * 127 = -16256 (0xC080)"),

            // DIVISION (INS 0x03)
            new CalcVector((byte)0x03, 100, 5, 20, "DIV: 100 / 5 = 20 (0x0014)"),
            new CalcVector((byte)0x03, 7, 2, 3, "DIV: 7 / 2 = 3 (0x0003)"),
            new CalcVector((byte)0x03, -7, 2, -3, "DIV: (-7) / 2 = -3 (0xFFFD)"),
            new CalcVector((byte)0x03, 7, -2, -3, "DIV: 7 / (-2) = -3 (0xFFFD)"),
            new CalcVector((byte)0x03, -7, -2, 3, "DIV: (-7) / (-2) = 3 (0x0003)"),
            new CalcVector((byte)0x03, 0, 15, 0, "DIV: 0 / 15 = 0 (0x0000)"),
            new CalcVector((byte)0x03, -50, 5, -10, "DIV: (-50) / 5 = -10 (0xFFF6)"),
            new CalcVector((byte)0x03, 3, 10, 0, "DIV: 3 / 10 = 0 (0x0000)"),
            new CalcVector((byte)0x03, -3, 10, 0, "DIV: (-3) / 10 = 0 (0x0000)"),
            new CalcVector((byte)0x03, -128, -1, 128, "DIV: (-128) / (-1) = 128 (0x0080)"),
            new CalcVector((byte)0x03, 127, 127, 1, "DIV: 127 / 127 = 1 (0x0001)"),
            new CalcVector((byte)0x03, -128, -128, 1, "DIV: (-128) / (-128) = 1 (0x0001)")
        );

        for (CalcVector cv : vectors) {
            ApduResult res = executeApdu(applet, (byte) 0xA0, cv.ins, cv.p1, cv.p2, (byte) 0x02);
            assertEquals(cv.name + " SW", 0x9000, res.sw & 0xFFFF);
            assertEquals(cv.name + " Length", 2, res.length);

            // Verify Big-Endian serialization
            byte expHigh = (byte) ((cv.expectedRes >> 8) & 0xFF);
            byte expLow  = (byte) (cv.expectedRes & 0xFF);
            byte[] expBytes = new byte[] { expHigh, expLow };
            assertByteArrayEquals(cv.name + " Payload", expBytes, res.data, 2);
        }
        System.out.println("  Validated " + vectors.size() + " arithmetic calculation vectors with exact Big-Endian byte serialization.");
    }

    // =========================================================================
    // SECTION 6: WRONG LE VALIDATION (Le < 2 rejection)
    // =========================================================================
    public static void testWrongLeValidation(Calculator applet) {
        System.out.println("\n--- TEST 6: Wrong Le Validation (Le < 2 Rejection -> 0x6700) ---");

        // Le = 1 must strictly throw 0x6700
        for (byte ins = 0; ins <= 3; ins++) {
            ApduResult res = executeApdu(applet, (byte) 0xA0, ins, (byte) 10, (byte) 20, (byte) 1);
            assertEquals(String.format("WRONG_LE_1_INS_0x%02X", ins), 0x6700, res.sw & 0xFFFF);
        }

        // Le = 2 must succeed
        for (byte ins = 0; ins <= 3; ins++) {
            byte p2 = (ins == 3) ? (byte) 5 : (byte) 20;
            ApduResult res = executeApdu(applet, (byte) 0xA0, ins, (byte) 10, p2, (byte) 2);
            assertEquals(String.format("VALID_LE_2_INS_0x%02X", ins), 0x9000, res.sw & 0xFFFF);
        }
        System.out.println("  Validated Le rejection when Le < 2 and acceptance when Le >= 2.");
    }

    // =========================================================================
    // SECTION 7: APDU SCRIPT VERIFICATION (scripts/test_calculator.scr)
    // =========================================================================
    public static void testApduScriptVectors(Calculator applet) {
        System.out.println("\n--- TEST 7: Verification of scripts/test_calculator.scr ---");

        Path scrPath = Paths.get("scripts/test_calculator.scr");
        if (!Files.exists(scrPath)) {
            scrPath = Paths.get("BaiThucHanh1/Calculator/scripts/test_calculator.scr");
        }

        if (!Files.exists(scrPath)) {
            failures.add("Could not find test_calculator.scr at " + scrPath.toAbsolutePath());
            totalTests++;
            failedTests++;
            return;
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(scrPath);
        } catch (IOException e) {
            failures.add("Failed to read script file: " + e.getMessage());
            totalTests++;
            failedTests++;
            return;
        }

        int scriptTests = 0;
        String currentTc = "";
        String expectedData = null;
        Integer expectedSw = null;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.startsWith("// TC-")) {
                currentTc = line.substring(3).trim();
                expectedData = null;
                expectedSw = null;
            } else if (line.startsWith("// Expected Data:")) {
                expectedData = line.substring(17).trim();
            } else if (line.startsWith("// Expected SW:")) {
                expectedSw = Integer.parseInt(line.substring(15).trim(), 16);
            } else if (line.endsWith(";") && !line.startsWith("//")) {
                // APDU command line
                String hex = line.replace(";", "").replaceAll("\\s+", "").toUpperCase();
                if (hex.equalsIgnoreCase("powerup") || hex.equalsIgnoreCase("powerdown")) {
                    continue;
                }

                byte[] cmdBytes = hexStringToByteArray(hex);
                if (cmdBytes.length < 4) continue;

                byte cla = cmdBytes[0];
                byte ins = cmdBytes[1];
                byte p1  = cmdBytes[2];
                byte p2  = cmdBytes[3];
                byte le  = (cmdBytes.length >= 5) ? cmdBytes[4] : (byte) 0;

                // Handle SELECT command
                if (cla == (byte) 0x00 && ins == (byte) 0xA4) {
                    scriptTests++;
                    // SELECT is handled by JCRE, returns 9000
                    assertTrue("SCR_SELECT_AID", expectedSw == null || expectedSw == 0x9000, "Select expected SW mismatch");
                    continue;
                }

                // Look ahead for Expected comments if not yet set
                for (int j = i + 1; j < Math.min(i + 5, lines.size()); j++) {
                    String nextLine = lines.get(j).trim();
                    if (nextLine.startsWith("// Expected Data:")) {
                        expectedData = nextLine.substring(17).trim();
                    } else if (nextLine.startsWith("// Expected SW:")) {
                        expectedSw = Integer.parseInt(nextLine.substring(15).trim(), 16);
                    } else if (nextLine.startsWith("// TC-") || (nextLine.endsWith(";") && !nextLine.startsWith("//"))) {
                        break;
                    }
                }

                ApduResult res = executeApdu(applet, cla, ins, p1, p2, le);
                scriptTests++;

                if (expectedSw != null) {
                    assertEquals(currentTc + " SW", expectedSw, res.sw & 0xFFFF);
                }
                if (expectedData != null) {
                    byte[] expDataBytes = hexStringToByteArray(expectedData);
                    assertByteArrayEquals(currentTc + " Data", expDataBytes, res.data, expDataBytes.length);
                }
            }
        }
        System.out.println("  Validated " + scriptTests + " APDU script commands from test_calculator.scr.");
    }

    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                                 + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }

    // =========================================================================
    // MAIN ENTRY POINT
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   CHALLENGER 2: EMPIRICAL VERIFICATION HARNESS - CALCULATOR APPLET");
        System.out.println("================================================================================");

        long startTime = System.currentTimeMillis();

        Calculator applet = new Calculator();

        testInvalidClaRejection(applet);
        testInvalidInsRejection(applet);
        testAppletSelectionHandling(applet);
        testDivisionByZero(applet);
        testArithmeticAccuracy(applet);
        testWrongLeValidation(applet);
        testApduScriptVectors(applet);

        long duration = System.currentTimeMillis() - startTime;

        System.out.println("\n================================================================================");
        System.out.println("   CHALLENGE EXECUTION SUMMARY");
        System.out.println("================================================================================");
        System.out.println("Total tests executed: " + totalTests);
        System.out.println("Tests passed        : " + passedTests);
        System.out.println("Tests failed        : " + failedTests);
        System.out.println("Execution time      : " + duration + " ms");

        if (failedTests > 0) {
            System.err.println("\nFAILURES ENCOUNTERED (" + failedTests + "):");
            for (String f : failures) {
                System.err.println(f);
            }
            System.exit(1);
        } else {
            System.out.println("\n>>> ALL ADVERSARIAL CHALLENGE TESTS PASSED (100% SUCCESS) <<<");
            System.exit(0);
        }
    }
}
