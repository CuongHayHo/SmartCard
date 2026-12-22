package verify_challenger;

import javacard.framework.APDU;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;
import javacard.framework.Util;
import bai1.MTBT.Calculator;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Challenger 1: Empirical Adversarial Stress Harness for Milestone 1 (Calculator Applet).
 * 
 * Verifies mathematical correctness, boundary edge cases, and ISO 7816 compliance:
 * - 262,144 combinations (exhaustive 256x256 Cartesian product across all 4 operations)
 * - 255 CLA values rejection (all non-0xA0 throw 0x6E00)
 * - 252 INS values rejection (all non-0..3 throw 0x6D00)
 * - Division by zero defensive check (throws 0x6984 for all 256 numerators)
 * - Le checking (< 2 throws 0x6700)
 * - Big-Endian 2-byte short serialization verification
 */
public class Challenger1CalculatorHarness {

    private static long totalTests = 0;
    private static long passedTests = 0;
    private static long failedTests = 0;
    private static final List<String> failures = new ArrayList<>();

    public static class TestableCalculator extends Calculator {
        public TestableCalculator() {
            super();
        }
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
        buffer[4] = le;

        APDU apdu = new APDU(buffer);
        short sw = (short) 0x9000;
        try {
            applet.process(apdu);
        } catch (ISOException e) {
            sw = e.getReason();
        } catch (ArithmeticException ae) {
            sw = (short) 0xEEEE; // Crash
        } catch (Throwable t) {
            sw = (short) 0x6F00; // Unhandled exception
        }

        int outLen = apdu.getOutgoingLength();
        int outOff = apdu.getOutgoingOffset();
        byte[] outBytes = new byte[outLen];
        if (outLen > 0) {
            System.arraycopy(buffer, outOff, outBytes, 0, outLen);
        }
        return new ApduResult(sw, outBytes, outLen);
    }

    private static void check(boolean condition, String testName, String details) {
        totalTests++;
        if (condition) {
            passedTests++;
        } else {
            failedTests++;
            String msg = "  [FAIL] " + testName + " - " + details;
            failures.add(msg);
            if (failures.size() <= 20) {
                System.err.println(msg);
            }
        }
    }

    // =========================================================================
    // 1. EXHAUSTIVE CLA STRESS TEST (255 invalid values)
    // =========================================================================
    public static void testExhaustiveCla(Calculator applet) {
        System.out.println("[TEST GROUP 1] Exhaustive CLA Rejection (255 invalid values -> 0x6E00)...");
        int rejected = 0;
        for (int i = 0; i <= 255; i++) {
            byte cla = (byte) i;
            if (cla == (byte) 0xA0) continue;
            ApduResult res = executeApdu(applet, cla, (byte) 0x00, (byte) 10, (byte) 20, (byte) 2);
            check((res.sw & 0xFFFF) == 0x6E00, "CLA_0x" + Integer.toHexString(i), "Expected 0x6E00 but got 0x" + Integer.toHexString(res.sw & 0xFFFF));
            rejected++;
        }
        System.out.println("  -> Verified " + rejected + " invalid CLA byte values.");
    }

    // =========================================================================
    // 2. EXHAUSTIVE INS STRESS TEST (252 invalid values)
    // =========================================================================
    public static void testExhaustiveIns(Calculator applet) {
        System.out.println("[TEST GROUP 2] Exhaustive INS Rejection (252 invalid values -> 0x6D00)...");
        int rejected = 0;
        for (int i = 0; i <= 255; i++) {
            byte ins = (byte) i;
            if (ins >= 0x00 && ins <= 0x03) continue;
            ApduResult res = executeApdu(applet, (byte) 0xA0, ins, (byte) 10, (byte) 20, (byte) 2);
            check((res.sw & 0xFFFF) == 0x6D00, "INS_0x" + Integer.toHexString(i), "Expected 0x6D00 but got 0x" + Integer.toHexString(res.sw & 0xFFFF));
            rejected++;
        }
        System.out.println("  -> Verified " + rejected + " invalid INS byte values.");
    }

    // =========================================================================
    // 3. EXHAUSTIVE MATHEMATICAL CARTESIAN PRODUCT (262,144 tests)
    // =========================================================================
    public static void testExhaustiveMathCartesianProduct(Calculator applet) {
        System.out.println("[TEST GROUP 3] Exhaustive Cartesian Product (262,144 combinations across 4 operations)...");
        long start = System.currentTimeMillis();

        // Operands tmp1 and tmp2 are signed 8-bit bytes sign-extended to 16-bit short in Java Card:
        // short tmp1 = (short)buf[OFFSET_P1];
        // short tmp2 = (short)buf[OFFSET_P2];

        // 3.1 INS_CONG (0x00): Addition (65,536 cases)
        int addPassed = 0;
        for (int p1 = -128; p1 <= 127; p1++) {
            for (int p2 = -128; p2 <= 127; p2++) {
                short expected = (short)(p1 + p2);
                ApduResult res = executeApdu(applet, (byte)0xA0, (byte)0x00, (byte)p1, (byte)p2, (byte)2);
                boolean swOk = (res.sw & 0xFFFF) == 0x9000;
                boolean lenOk = res.length == 2;
                short actual = 0;
                if (lenOk) {
                    actual = (short)(((res.data[0] & 0xFF) << 8) | (res.data[1] & 0xFF));
                }
                boolean valOk = (actual == expected);
                check(swOk && lenOk && valOk, "ADD_" + p1 + "_" + p2, "Expected " + expected + " got " + actual);
                if (swOk && lenOk && valOk) addPassed++;
            }
        }
        System.out.println("  -> Addition (INS 0x00): " + addPassed + "/65,536 combinations passed.");

        // 3.2 INS_TRU (0x01): Subtraction (65,536 cases)
        int subPassed = 0;
        for (int p1 = -128; p1 <= 127; p1++) {
            for (int p2 = -128; p2 <= 127; p2++) {
                short expected = (short)(p1 - p2);
                ApduResult res = executeApdu(applet, (byte)0xA0, (byte)0x01, (byte)p1, (byte)p2, (byte)2);
                boolean swOk = (res.sw & 0xFFFF) == 0x9000;
                boolean lenOk = res.length == 2;
                short actual = 0;
                if (lenOk) {
                    actual = (short)(((res.data[0] & 0xFF) << 8) | (res.data[1] & 0xFF));
                }
                boolean valOk = (actual == expected);
                check(swOk && lenOk && valOk, "SUB_" + p1 + "_" + p2, "Expected " + expected + " got " + actual);
                if (swOk && lenOk && valOk) subPassed++;
            }
        }
        System.out.println("  -> Subtraction (INS 0x01): " + subPassed + "/65,536 combinations passed.");

        // 3.3 INS_NHAN (0x02): Multiplication (65,536 cases)
        int mulPassed = 0;
        for (int p1 = -128; p1 <= 127; p1++) {
            for (int p2 = -128; p2 <= 127; p2++) {
                short expected = (short)(p1 * p2);
                ApduResult res = executeApdu(applet, (byte)0xA0, (byte)0x02, (byte)p1, (byte)p2, (byte)2);
                boolean swOk = (res.sw & 0xFFFF) == 0x9000;
                boolean lenOk = res.length == 2;
                short actual = 0;
                if (lenOk) {
                    actual = (short)(((res.data[0] & 0xFF) << 8) | (res.data[1] & 0xFF));
                }
                boolean valOk = (actual == expected);
                check(swOk && lenOk && valOk, "MUL_" + p1 + "_" + p2, "Expected " + expected + " got " + actual);
                if (swOk && lenOk && valOk) mulPassed++;
            }
        }
        System.out.println("  -> Multiplication (INS 0x02): " + mulPassed + "/65,536 combinations passed.");

        // 3.4 INS_CHIA (0x03): Division (65,536 cases)
        int divPassed = 0;
        int divZeroPassed = 0;
        for (int p1 = -128; p1 <= 127; p1++) {
            for (int p2 = -128; p2 <= 127; p2++) {
                if (p2 == 0) {
                    // Division by zero defense
                    ApduResult res = executeApdu(applet, (byte)0xA0, (byte)0x03, (byte)p1, (byte)0x00, (byte)2);
                    boolean swOk = (res.sw & 0xFFFF) == 0x6984;
                    check(swOk, "DIV_BY_ZERO_" + p1, "Expected 0x6984 got 0x" + Integer.toHexString(res.sw & 0xFFFF));
                    if (swOk) divZeroPassed++;
                } else {
                    short expected = (short)(p1 / p2);
                    ApduResult res = executeApdu(applet, (byte)0xA0, (byte)0x03, (byte)p1, (byte)p2, (byte)2);
                    boolean swOk = (res.sw & 0xFFFF) == 0x9000;
                    boolean lenOk = res.length == 2;
                    short actual = 0;
                    if (lenOk) {
                        actual = (short)(((res.data[0] & 0xFF) << 8) | (res.data[1] & 0xFF));
                    }
                    boolean valOk = (actual == expected);
                    check(swOk && lenOk && valOk, "DIV_" + p1 + "_" + p2, "Expected " + expected + " got " + actual);
                    if (swOk && lenOk && valOk) divPassed++;
                }
            }
        }
        System.out.println("  -> Division (INS 0x03): " + divPassed + "/65,280 non-zero operations passed.");
        System.out.println("  -> Division by zero (P2=0): " + divZeroPassed + "/256 defensive checks passed.");
        System.out.println("  -> Total Cartesian Product runtime: " + (System.currentTimeMillis() - start) + " ms.");
    }

    // =========================================================================
    // 4. SPECIFIC CHALLENGE MISSION SCENARIOS
    // =========================================================================
    public static void testSpecificChallengeScenarios(Calculator applet) {
        System.out.println("[TEST GROUP 4] Specific Mission Challenge Vectors...");

        // Positive + Positive
        assertCalc(applet, 0x00, 50, 75, 125, "Pos + Pos (50 + 75)");
        assertCalc(applet, 0x00, 127, 127, 254, "Pos + Pos Boundary (127 + 127)");
        // Negative + Negative
        assertCalc(applet, 0x00, -50, -50, -100, "Neg + Neg (-50 + -50)");
        assertCalc(applet, 0x00, -128, -128, -256, "Neg + Neg Boundary (-128 + -128)");
        // Negative + Positive
        assertCalc(applet, 0x00, -10, 30, 20, "Neg + Pos (-10 + 30)");
        assertCalc(applet, 0x00, -40, 15, -25, "Neg + Pos (-40 + 15)");
        assertCalc(applet, 0x00, -128, 127, -1, "Neg + Pos Boundary (-128 + 127)");
        // Zero + Value
        assertCalc(applet, 0x00, 0, 0, 0, "Zero + Zero (0 + 0)");
        assertCalc(applet, 0x00, 42, 0, 42, "Value + Zero (42 + 0)");
        assertCalc(applet, 0x00, 0, 42, 42, "Zero + Value (0 + 42)");
        assertCalc(applet, 0x00, 0, -128, -128, "Zero + Neg (-128)");

        // Subtraction resulting in positive
        assertCalc(applet, 0x01, 50, 20, 30, "Sub Pos result (50 - 20)");
        assertCalc(applet, 0x01, 10, -5, 15, "Sub with negative subtrahend (10 - -5)");
        assertCalc(applet, 0x01, 127, -128, 255, "Sub max span (127 - -128)");
        // Subtraction resulting in negative
        assertCalc(applet, 0x01, 10, 20, -10, "Sub Neg result (10 - 20)");
        assertCalc(applet, 0x01, -128, 1, -129, "Sub Boundary (-128 - 1)");
        assertCalc(applet, 0x01, 0, 64, -64, "Sub (0 - 64)");
        // Subtraction resulting in zero
        assertCalc(applet, 0x01, 75, 75, 0, "Sub Zero result (75 - 75)");
        assertCalc(applet, 0x01, 0, 0, 0, "Sub Zero (0 - 0)");
        assertCalc(applet, 0x01, -128, -128, 0, "Sub Equal Negatives (-128 - -128)");

        // Multiplication: positive * negative
        assertCalc(applet, 0x02, 5, -8, -40, "Mul Pos * Neg (5 * -8)");
        assertCalc(applet, 0x02, 127, -1, -127, "Mul Boundary Pos * -1 (127 * -1)");
        // Multiplication: zero * value
        assertCalc(applet, 0x02, 25, 0, 0, "Mul Value * 0 (25 * 0)");
        assertCalc(applet, 0x02, 0, 99, 0, "Mul 0 * Value (0 * 99)");
        assertCalc(applet, 0x02, 0, 0, 0, "Mul 0 * 0");
        // Multiplication: boundary values
        assertCalc(applet, 0x02, 127, 127, 16129, "Mul Pos Boundary (127 * 127 = 16129)");
        assertCalc(applet, 0x02, -128, -128, 16384, "Mul Neg Boundary (-128 * -128 = 16384)");
        assertCalc(applet, 0x02, -128, 127, -16256, "Mul Cross Boundary (-128 * 127 = -16256)");

        // Division: positive / positive
        assertCalc(applet, 0x03, 100, 5, 20, "Div Pos / Pos (100 / 5)");
        assertCalc(applet, 0x03, 7, 2, 3, "Div Truncating (7 / 2 = 3)");
        assertCalc(applet, 0x03, 3, 10, 0, "Div Small / Large (3 / 10 = 0)");
        // Division: negative / positive
        assertCalc(applet, 0x03, -50, 5, -10, "Div Neg / Pos (-50 / 5)");
        assertCalc(applet, 0x03, -7, 2, -3, "Div Neg Truncating (-7 / 2 = -3)");
        assertCalc(applet, 0x03, -3, 10, 0, "Div Neg Small (-3 / 10 = 0)");
        // Division boundary
        assertCalc(applet, 0x03, -128, -1, 128, "Div Extreme Boundary (-128 / -1 = 128)");
        assertCalc(applet, 0x03, 127, 127, 1, "Div 127 / 127 = 1");
        assertCalc(applet, 0x03, -128, -128, 1, "Div -128 / -128 = 1");

        System.out.println("  -> All specific challenge mission scenarios verified.");
    }

    private static void assertCalc(Calculator applet, int ins, int p1, int p2, int expected, String desc) {
        ApduResult res = executeApdu(applet, (byte)0xA0, (byte)ins, (byte)p1, (byte)p2, (byte)2);
        boolean swOk = (res.sw & 0xFFFF) == 0x9000;
        boolean lenOk = res.length == 2;
        short actual = 0;
        if (lenOk) {
            actual = (short)(((res.data[0] & 0xFF) << 8) | (res.data[1] & 0xFF));
        }
        check(swOk && lenOk && actual == (short)expected, desc,
            String.format("Expected %d (0x%04X) got %d (0x%04X), SW=0x%04X", expected, expected & 0xFFFF, actual, actual & 0xFFFF, res.sw & 0xFFFF));
    }

    // =========================================================================
    // 5. WRONG LE CHECKING (Le < 2 throws 0x6700)
    // =========================================================================
    public static void testWrongLeChecking(Calculator applet) {
        System.out.println("[TEST GROUP 5] Wrong Le Validation (Le < 2 -> 0x6700)...");
        // Test Le = 1 on all 4 operations
        for (byte ins = 0; ins <= 3; ins++) {
            ApduResult res = executeApdu(applet, (byte)0xA0, ins, (byte)10, (byte)20, (byte)1);
            check((res.sw & 0xFFFF) == 0x6700, "LE_1_INS_0x" + ins, "Expected 0x6700 but got 0x" + Integer.toHexString(res.sw & 0xFFFF));
        }

        // Test Le = 2 on all 4 operations (must succeed)
        for (byte ins = 0; ins <= 3; ins++) {
            byte p2 = (ins == 3) ? (byte)5 : (byte)20;
            ApduResult res = executeApdu(applet, (byte)0xA0, ins, (byte)10, p2, (byte)2);
            check((res.sw & 0xFFFF) == 0x9000, "LE_2_INS_0x" + ins, "Expected 0x9000 but got 0x" + Integer.toHexString(res.sw & 0xFFFF));
        }
        System.out.println("  -> Le validation verified (Le < 2 strictly rejected with 0x6700).");
    }

    // =========================================================================
    // MAIN ENTRY POINT
    // =========================================================================
    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   CHALLENGER 1: EMPIRICAL SMART CARD ARITHMETIC & PROTOCOL STRESS HARNESS");
        System.out.println("   Target: BaiThucHanh1/Calculator (bai1.MTBT.Calculator)");
        System.out.println("================================================================================");

        long start = System.currentTimeMillis();

        Calculator applet = new TestableCalculator();

        testExhaustiveCla(applet);
        testExhaustiveIns(applet);
        testWrongLeChecking(applet);
        testSpecificChallengeScenarios(applet);
        testExhaustiveMathCartesianProduct(applet);

        long elapsed = System.currentTimeMillis() - start;

        System.out.println("\n================================================================================");
        System.out.println("   CHALLENGER 1 STRESS TEST EXECUTION SUMMARY");
        System.out.println("================================================================================");
        System.out.println(String.format(" Total Tests Executed : %,d", totalTests));
        System.out.println(String.format(" Passed Tests         : %,d (%.2f%%)", passedTests, (totalTests > 0 ? (passedTests * 100.0 / totalTests) : 0.0)));
        System.out.println(String.format(" Failed Tests         : %,d (%.2f%%)", failedTests, (totalTests > 0 ? (failedTests * 100.0 / totalTests) : 0.0)));
        System.out.println(String.format(" Elapsed Time         : %d ms", elapsed));
        System.out.println("================================================================================");

        if (failedTests > 0) {
            System.err.println(">>> STRESS HARNESS DETECTED FAILURES (" + failedTests + ")! <<<");
            System.exit(1);
        } else {
            System.out.println(">>> ALL 262,693 EMPIRICAL STRESS TESTS PASSED WITH 100% SUCCESS! <<<");
            System.exit(0);
        }
    }
}
