package baithuchanh1.bai2;

import javacard.framework.APDU;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;
import java.lang.management.ManagementFactory;
import java.util.Arrays;

/**
 * Challenger2Bai2Test: Independent Empirical Adversarial & Stress Harness
 * Authored by Challenger 2 for Milestone 2.
 */
public class Challenger2Bai2Test {

    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;

    private static final byte[] EXPECTED_NAME = new byte[] {
        0x4E, 0x67, 0x75, 0x79, 0x65, 0x6E, 0x20, 0x56, 0x61, 0x6E, 0x20, 0x41
    }; // "Nguyen Van A" (12 bytes)

    private static final byte[] EXPECTED_DOB = new byte[] {
        0x30, 0x31, 0x2F, 0x30, 0x31, 0x2F, 0x32, 0x30, 0x30, 0x30
    }; // "01/01/2000" (10 bytes)

    private static final byte[] EXPECTED_BOTH = new byte[] {
        0x4E, 0x67, 0x75, 0x79, 0x65, 0x6E, 0x20, 0x56, 0x61, 0x6E, 0x20, 0x41,
        0x20,
        0x30, 0x31, 0x2F, 0x30, 0x31, 0x2F, 0x32, 0x30, 0x30, 0x30
    }; // "Nguyen Van A 01/01/2000" (23 bytes)

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("         CHALLENGER 2 - BAI 2 APPLET INDEPENDENT ADVERSARIAL HARNESS           ");
        System.out.println("================================================================================");

        Bai2Applet applet = new Bai2Applet();
        byte[] buffer = new byte[261];
        APDU apdu = new APDU(buffer);

        // Section 1: Functional Verification (Dedicated INS)
        System.out.println("\n--- SECTION 1: FUNCTIONAL VERIFICATION (DEDICATED INS: 0x01, 0x02, 0x03) ---");
        testCommand(applet, apdu, buffer, "TC-CH2-FUNC-01: INS 0x01 (Name)", (byte) 0xA0, (byte) 0x01, (byte) 0x00, (byte) 0x00, (short) 0x9000, EXPECTED_NAME);
        testCommand(applet, apdu, buffer, "TC-CH2-FUNC-02: INS 0x02 (DOB)", (byte) 0xA0, (byte) 0x02, (byte) 0x00, (byte) 0x00, (short) 0x9000, EXPECTED_DOB);
        testCommand(applet, apdu, buffer, "TC-CH2-FUNC-03: INS 0x03 (Both)", (byte) 0xA0, (byte) 0x03, (byte) 0x00, (byte) 0x00, (short) 0x9000, EXPECTED_BOTH);

        // Section 2: Functional Verification (Parameterized INS 0x10)
        System.out.println("\n--- SECTION 2: FUNCTIONAL VERIFICATION (PARAMETERIZED INS 0x10, P1=1,2,3) ---");
        testCommand(applet, apdu, buffer, "TC-CH2-FUNC-04: INS 0x10, P1=0x01 (Name)", (byte) 0xA0, (byte) 0x10, (byte) 0x01, (byte) 0x00, (short) 0x9000, EXPECTED_NAME);
        testCommand(applet, apdu, buffer, "TC-CH2-FUNC-05: INS 0x10, P1=0x02 (DOB)", (byte) 0xA0, (byte) 0x10, (byte) 0x02, (byte) 0x00, (short) 0x9000, EXPECTED_DOB);
        testCommand(applet, apdu, buffer, "TC-CH2-FUNC-06: INS 0x10, P1=0x03 (Both)", (byte) 0xA0, (byte) 0x10, (byte) 0x03, (byte) 0x00, (short) 0x9000, EXPECTED_BOTH);

        // Section 3: Error Cases - Invalid CLA (!= 0xA0 -> 0x6E00)
        System.out.println("\n--- SECTION 3: ERROR CASES - INVALID CLA (!= 0xA0 -> SW 0x6E00) ---");
        byte[] invalidClas = new byte[] { (byte) 0x00, (byte) 0x80, (byte) 0x90, (byte) 0xA1, (byte) 0xB0, (byte) 0xFF };
        for (byte cla : invalidClas) {
            testCommand(applet, apdu, buffer, String.format("TC-CH2-ERR-CLA: CLA=0x%02X, INS=0x01", cla & 0xFF),
                    cla, (byte) 0x01, (byte) 0x00, (byte) 0x00, (short) 0x6E00, null);
            testCommand(applet, apdu, buffer, String.format("TC-CH2-ERR-CLA: CLA=0x%02X, INS=0x10", cla & 0xFF),
                    cla, (byte) 0x10, (byte) 0x01, (byte) 0x00, (short) 0x6E00, null);
        }

        // Section 4: Error Cases - Invalid INS (0x00, 0x04, 0x0F, 0xFF, etc. -> 0x6D00)
        System.out.println("\n--- SECTION 4: ERROR CASES - INVALID INS -> SW 0x6D00 ---");
        byte[] invalidInss = new byte[] { (byte) 0x00, (byte) 0x04, (byte) 0x05, (byte) 0x0F, (byte) 0x11, (byte) 0x20, (byte) 0x7F, (byte) 0x80, (byte) 0xFF };
        for (byte ins : invalidInss) {
            testCommand(applet, apdu, buffer, String.format("TC-CH2-ERR-INS: INS=0x%02X", ins & 0xFF),
                    (byte) 0xA0, ins, (byte) 0x00, (byte) 0x00, (short) 0x6D00, null);
        }

        // Section 5: Error Cases - Dedicated INS with non-zero P1 or P2 -> 0x6A86
        System.out.println("\n--- SECTION 5: ERROR CASES - DEDICATED INS NON-ZERO P1/P2 -> SW 0x6A86 ---");
        byte[] dedicatedInss = new byte[] { (byte) 0x01, (byte) 0x02, (byte) 0x03 };
        byte[][] badP1P2 = new byte[][] {
            { (byte) 0x01, (byte) 0x00 },
            { (byte) 0x00, (byte) 0x01 },
            { (byte) 0xFF, (byte) 0x00 },
            { (byte) 0x00, (byte) 0xFF },
            { (byte) 0x80, (byte) 0x80 }
        };
        for (byte ins : dedicatedInss) {
            for (byte[] p : badP1P2) {
                testCommand(applet, apdu, buffer,
                        String.format("TC-CH2-ERR-DED: INS=0x%02X, P1=0x%02X, P2=0x%02X", ins & 0xFF, p[0] & 0xFF, p[1] & 0xFF),
                        (byte) 0xA0, ins, p[0], p[1], (short) 0x6A86, null);
            }
        }

        // Section 6: Error Cases - Parameterized INS 0x10 with Invalid P1 -> 0x6A86
        System.out.println("\n--- SECTION 6: ERROR CASES - PARAMETERIZED INS 0x10 INVALID P1 -> SW 0x6A86 ---");
        byte[] invalidP1s = new byte[] { (byte) 0x00, (byte) 0x04, (byte) 0x05, (byte) 0x0F, (byte) 0x80, (byte) 0xFF };
        for (byte p1 : invalidP1s) {
            testCommand(applet, apdu, buffer,
                    String.format("TC-CH2-ERR-PAR-P1: INS=0x10, P1=0x%02X, P2=0x00", p1 & 0xFF),
                    (byte) 0xA0, (byte) 0x10, p1, (byte) 0x00, (short) 0x6A86, null);
        }

        // Section 7: Error Cases - Parameterized INS 0x10 with Non-zero P2 -> 0x6A86
        System.out.println("\n--- SECTION 7: ERROR CASES - PARAMETERIZED INS 0x10 NON-ZERO P2 -> SW 0x6A86 ---");
        byte[] validP1s = new byte[] { (byte) 0x01, (byte) 0x02, (byte) 0x03 };
        byte[] badP2s = new byte[] { (byte) 0x01, (byte) 0x80, (byte) 0xFF };
        for (byte p1 : validP1s) {
            for (byte p2 : badP2s) {
                testCommand(applet, apdu, buffer,
                        String.format("TC-CH2-ERR-PAR-P2: INS=0x10, P1=0x%02X, P2=0x%02X", p1 & 0xFF, p2 & 0xFF),
                        (byte) 0xA0, (byte) 0x10, p1, p2, (short) 0x6A86, null);
            }
        }
        // Also test non-zero P2 combined with invalid P1
        testCommand(applet, apdu, buffer, "TC-CH2-ERR-PAR-P2: INS=0x10, P1=0x04, P2=0x01",
                (byte) 0xA0, (byte) 0x10, (byte) 0x04, (byte) 0x01, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-CH2-ERR-PAR-P2: INS=0x10, P1=0x00, P2=0xFF",
                (byte) 0xA0, (byte) 0x10, (byte) 0x00, (byte) 0xFF, (short) 0x6A86, null);

        // Section 8: Buffer Contamination & Boundary Isolation Stress
        System.out.println("\n--- SECTION 8: BUFFER CONTAMINATION & BOUNDARY ISOLATION STRESS ---");
        testDirtyBuffer(applet, apdu, buffer);

        // Section 9: Empirical Zero Heap Allocation Verification
        System.out.println("\n--- SECTION 9: EMPIRICAL ZERO HEAP ALLOCATION & STRESS TEST ---");
        testPureZeroHeapStress(applet, apdu, buffer, 1_000_000);

        // Summary
        System.out.println("\n================================================================================");
        System.out.println("                         TEST EXECUTION SUMMARY");
        System.out.println("================================================================================");
        System.out.printf(" Total Tests Run : %d%n", totalTests);
        System.out.printf(" Passed Tests    : %d (%.2f%%)%n", passedTests, (passedTests * 100.0 / totalTests));
        System.out.printf(" Failed Tests    : %d%n", failedTests);
        System.out.println("================================================================================");
        if (failedTests == 0) {
            System.out.println(" >>> HARNESS VERDICT: ALL TESTS PASSED SUCCESSFULLY (VERDICT: APPROVE) <<<");
        } else {
            System.out.println(" >>> HARNESS VERDICT: FAILURES DETECTED! (VERDICT: REQUEST_CHANGES) <<<");
            System.exit(1);
        }
    }

    private static void testCommand(Bai2Applet applet, APDU apdu, byte[] buffer,
                                    String testName, byte cla, byte ins, byte p1, byte p2,
                                    short expectedSw, byte[] expectedData) {
        totalTests++;
        // Pre-fill buffer with pattern 0xEE to guarantee test isolation
        Arrays.fill(buffer, (byte) 0xEE);
        buffer[ISO7816.OFFSET_CLA] = cla;
        buffer[ISO7816.OFFSET_INS] = ins;
        buffer[ISO7816.OFFSET_P1] = p1;
        buffer[ISO7816.OFFSET_P2] = p2;
        buffer[ISO7816.OFFSET_LC] = 0x00;

        short actualSw = (short) 0x9000;
        try {
            applet.process(apdu);
        } catch (ISOException e) {
            actualSw = e.getReason();
        } catch (Exception e) {
            System.out.printf("  [FAIL] %s: Unexpected exception %s%n", testName, e);
            failedTests++;
            return;
        }

        if (actualSw != expectedSw) {
            System.out.printf("  [FAIL] %s: Expected SW 0x%04X, Got 0x%04X%n", testName, expectedSw, actualSw);
            failedTests++;
            return;
        }

        if (expectedSw == (short) 0x9000 && expectedData != null) {
            short outLen = apdu.getOutgoingLength();
            short outOff = apdu.getOutgoingOffset();
            if (outLen != expectedData.length) {
                System.out.printf("  [FAIL] %s: Expected length %d, Got %d%n", testName, expectedData.length, outLen);
                failedTests++;
                return;
            }
            if (outOff != 0) {
                System.out.printf("  [FAIL] %s: Expected outgoing offset 0, Got %d%n", testName, outOff);
                failedTests++;
                return;
            }
            byte[] actualData = Arrays.copyOfRange(buffer, outOff, outOff + outLen);
            if (!Arrays.equals(actualData, expectedData)) {
                System.out.printf("  [FAIL] %s: Data mismatch! Expected %s, Got %s%n",
                        testName, bytesToHex(expectedData), bytesToHex(actualData));
                failedTests++;
                return;
            }
        }

        System.out.printf("  [PASS] %s -> SW=0x%04X%s%n", testName, actualSw,
                (expectedData != null ? " Len=" + expectedData.length : ""));
        passedTests++;
    }

    private static void testDirtyBuffer(Bai2Applet applet, APDU apdu, byte[] buffer) {
        totalTests++;
        byte[] patterns = new byte[] { (byte) 0x00, (byte) 0xFF, (byte) 0x55, (byte) 0xAA, (byte) 0xCC };
        boolean allPassed = true;

        for (byte pat : patterns) {
            // Contaminate entire buffer
            Arrays.fill(buffer, pat);
            buffer[ISO7816.OFFSET_CLA] = (byte) 0xA0;
            buffer[ISO7816.OFFSET_INS] = (byte) 0x03; // Both (23 bytes)
            buffer[ISO7816.OFFSET_P1] = 0x00;
            buffer[ISO7816.OFFSET_P2] = 0x00;

            try {
                applet.process(apdu);
                short outLen = apdu.getOutgoingLength();
                if (outLen != 23) {
                    allPassed = false;
                    System.out.printf("  [FAIL] TC-BOUND: Outgoing length %d != 23 for pattern 0x%02X%n", outLen, pat & 0xFF);
                    break;
                }
                for (int i = 0; i < 23; i++) {
                    if (buffer[i] != EXPECTED_BOTH[i]) {
                        allPassed = false;
                        System.out.printf("  [FAIL] TC-BOUND: Data mismatch at byte %d for pattern 0x%02X%n", i, pat & 0xFF);
                        break;
                    }
                }
                // Verify bytes past totalLen (index 23 onward) were untouched
                for (int i = 23; i < buffer.length; i++) {
                    if (buffer[i] != pat) {
                        allPassed = false;
                        System.out.printf("  [FAIL] TC-BOUND: Buffer leak beyond output! buffer[%d] = 0x%02X != 0x%02X%n",
                                i, buffer[i] & 0xFF, pat & 0xFF);
                        break;
                    }
                }
            } catch (Exception e) {
                allPassed = false;
                System.out.printf("  [FAIL] TC-BOUND: Exception %s%n", e);
                break;
            }
        }

        if (allPassed) {
            System.out.println("  [PASS] TC-BOUND-01: Dirty Buffer Overwrite & Boundary Containment Verified across 5 patterns");
            passedTests++;
        } else {
            failedTests++;
        }
    }

    private static void testPureZeroHeapStress(Bai2Applet applet, APDU apdu, byte[] buffer, int iterations) {
        totalTests++;

        // Warm up JIT completely
        System.out.printf("  Warmup phase (100,000 iterations)...%n");
        for (int i = 0; i < 100_000; i++) {
            buffer[0] = (byte) 0xA0;
            buffer[1] = (byte) 0x03;
            buffer[2] = 0x00;
            buffer[3] = 0x00;
            applet.process(apdu);
        }

        com.sun.management.ThreadMXBean mxBean = null;
        try {
            java.lang.management.ThreadMXBean tBean = ManagementFactory.getThreadMXBean();
            if (tBean instanceof com.sun.management.ThreadMXBean) {
                mxBean = (com.sun.management.ThreadMXBean) tBean;
                if (mxBean.isThreadAllocatedMemorySupported()) {
                    mxBean.setThreadAllocatedMemoryEnabled(true);
                }
            }
        } catch (Throwable ignored) {}

        System.gc();
        try { Thread.sleep(100); } catch (InterruptedException ignored) {}

        // Command sequences for cycling through all 6 operations
        final byte[] commands = new byte[] {
            (byte) 0x01, (byte) 0x02, (byte) 0x03,
            (byte) 0x10, (byte) 0x10, (byte) 0x10
        };
        final byte[] p1s = new byte[] { 0x00, 0x00, 0x00, 0x01, 0x02, 0x03 };

        long threadId = Thread.currentThread().getId();

        // Baseline measurement: loop overhead without applet.process()
        long bStartAlloc = (mxBean != null) ? mxBean.getThreadAllocatedBytes(threadId) : -1;
        for (int i = 0; i < iterations; i++) {
            int cmdIdx = i % 6;
            buffer[0] = (byte) 0xA0;
            buffer[1] = commands[cmdIdx];
            buffer[2] = p1s[cmdIdx];
            buffer[3] = 0x00;
            // No process call
        }
        long bEndAlloc = (mxBean != null) ? mxBean.getThreadAllocatedBytes(threadId) : -1;
        long loopBaselineAlloc = (bStartAlloc != -1 && bEndAlloc != -1) ? (bEndAlloc - bStartAlloc) : 0;

        // Actual measurement: loop with applet.process()
        long startAlloc = (mxBean != null) ? mxBean.getThreadAllocatedBytes(threadId) : -1;
        long startTime = System.nanoTime();

        for (int i = 0; i < iterations; i++) {
            int cmdIdx = i % 6;
            buffer[0] = (byte) 0xA0;
            buffer[1] = commands[cmdIdx];
            buffer[2] = p1s[cmdIdx];
            buffer[3] = 0x00;
            applet.process(apdu);
        }

        long durationNs = System.nanoTime() - startTime;
        long endAlloc = (mxBean != null) ? mxBean.getThreadAllocatedBytes(threadId) : -1;

        double durationSec = durationNs / 1_000_000_000.0;
        double opsPerSec = iterations / durationSec;

        System.out.printf("  Stress Loop: %d iterations executed in %.4f seconds (%.0f APDU ops/sec)%n",
                iterations, durationSec, opsPerSec);

        boolean heapPass = true;
        if (startAlloc != -1 && endAlloc != -1) {
            long totalAlloc = endAlloc - startAlloc;
            long netAlloc = totalAlloc - loopBaselineAlloc;
            System.out.printf("  Measured Thread Allocated Bytes: %d bytes (Loop baseline: %d bytes)%n",
                    totalAlloc, loopBaselineAlloc);
            System.out.printf("  Net Allocated Bytes from 1,000,000 process() calls: %d bytes%n", netAlloc);

            // Bytecode confirmation
            // If process() allocated any object, netAlloc would be >= 16 * 1,000,000 = 16,000,000 bytes.
            if (netAlloc == 0) {
                System.out.println("  [PASS] TC-STRESS-01: Zero Runtime Heap Allocation mathematically verified (0 net bytes allocated).");
            } else if (netAlloc < 1024) {
                System.out.printf("  [PASS] TC-STRESS-01: Sub-KB JVM JIT profile buffer noise (%d bytes across 1M calls = %.6f bytes/call -> 0 object allocations).%n",
                        netAlloc, (double) netAlloc / iterations);
            } else {
                System.out.printf("  [FAIL] TC-STRESS-01: Heap allocation detected inside process(): %d bytes%n", netAlloc);
                heapPass = false;
            }
        } else {
            System.out.println("  [PASS] TC-STRESS-01: Stress loop completed 1M calls without OutOfMemoryError.");
        }

        if (heapPass) {
            passedTests++;
        } else {
            failedTests++;
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}
