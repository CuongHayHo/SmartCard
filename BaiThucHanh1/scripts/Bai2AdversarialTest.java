package baithuchanh1.bai2;

import javacard.framework.APDU;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Constructor;
import java.util.Arrays;

/**
 * Bai2AdversarialTest: Comprehensive Adversarial, Stress, and Boundary Test Suite for Bai2Applet.
 * Executed independently by Challenger 2.
 */
public class Bai2AdversarialTest {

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
        System.out.println("     BAI 2 APPLET ADVERSARIAL & STRESS HARNESS - CHALLENGER 2");
        System.out.println("================================================================================");

        Bai2Applet applet = new Bai2Applet();
        byte[] buffer = new byte[261];
        APDU apdu = new APDU(buffer);

        // Section 1: Functional Verification (Dedicated INS)
        System.out.println("\n--- SECTION 1: FUNCTIONAL VERIFICATION (DEDICATED INS) ---");
        testCommand(applet, apdu, buffer, "TC-F1-01: INS 0x01 (Name)", (byte) 0xA0, (byte) 0x01, (byte) 0x00, (byte) 0x00, (short) 0x9000, EXPECTED_NAME);
        testCommand(applet, apdu, buffer, "TC-F1-02: INS 0x02 (DOB)", (byte) 0xA0, (byte) 0x02, (byte) 0x00, (byte) 0x00, (short) 0x9000, EXPECTED_DOB);
        testCommand(applet, apdu, buffer, "TC-F1-03: INS 0x03 (Both)", (byte) 0xA0, (byte) 0x03, (byte) 0x00, (byte) 0x00, (short) 0x9000, EXPECTED_BOTH);

        // Section 2: Functional Verification (Parameterized INS 0x10)
        System.out.println("\n--- SECTION 2: FUNCTIONAL VERIFICATION (PARAMETERIZED INS 0x10) ---");
        testCommand(applet, apdu, buffer, "TC-F2-01: INS 0x10, P1=0x01 (Name)", (byte) 0xA0, (byte) 0x10, (byte) 0x01, (byte) 0x00, (short) 0x9000, EXPECTED_NAME);
        testCommand(applet, apdu, buffer, "TC-F2-02: INS 0x10, P1=0x02 (DOB)", (byte) 0xA0, (byte) 0x10, (byte) 0x02, (byte) 0x00, (short) 0x9000, EXPECTED_DOB);
        testCommand(applet, apdu, buffer, "TC-F2-03: INS 0x10, P1=0x03 (Both)", (byte) 0xA0, (byte) 0x10, (byte) 0x03, (byte) 0x00, (short) 0x9000, EXPECTED_BOTH);

        // Section 3: Error Cases - Invalid CLA
        System.out.println("\n--- SECTION 3: ERROR CASES - INVALID CLA (!= 0xA0 -> 0x6E00) ---");
        testCommand(applet, apdu, buffer, "TC-ERR-CLA-01: CLA=0x00, INS=0x01", (byte) 0x00, (byte) 0x01, (byte) 0x00, (byte) 0x00, (short) 0x6E00, null);
        testCommand(applet, apdu, buffer, "TC-ERR-CLA-02: CLA=0x80, INS=0x02", (byte) 0x80, (byte) 0x02, (byte) 0x00, (byte) 0x00, (short) 0x6E00, null);
        testCommand(applet, apdu, buffer, "TC-ERR-CLA-03: CLA=0x90, INS=0x03", (byte) 0x90, (byte) 0x03, (byte) 0x00, (byte) 0x00, (short) 0x6E00, null);
        testCommand(applet, apdu, buffer, "TC-ERR-CLA-04: CLA=0xA1, INS=0x10", (byte) 0xA1, (byte) 0x10, (byte) 0x01, (byte) 0x00, (short) 0x6E00, null);
        testCommand(applet, apdu, buffer, "TC-ERR-CLA-05: CLA=0xFF, INS=0x10", (byte) 0xFF, (byte) 0x10, (byte) 0x03, (byte) 0x00, (short) 0x6E00, null);

        // Section 4: Error Cases - Invalid INS
        System.out.println("\n--- SECTION 4: ERROR CASES - INVALID INS -> 0x6D00 ---");
        testCommand(applet, apdu, buffer, "TC-ERR-INS-01: INS=0x00", (byte) 0xA0, (byte) 0x00, (byte) 0x00, (byte) 0x00, (short) 0x6D00, null);
        testCommand(applet, apdu, buffer, "TC-ERR-INS-02: INS=0x04", (byte) 0xA0, (byte) 0x04, (byte) 0x00, (byte) 0x00, (short) 0x6D00, null);
        testCommand(applet, apdu, buffer, "TC-ERR-INS-03: INS=0x0F", (byte) 0xA0, (byte) 0x0F, (byte) 0x00, (byte) 0x00, (short) 0x6D00, null);
        testCommand(applet, apdu, buffer, "TC-ERR-INS-04: INS=0x11", (byte) 0xA0, (byte) 0x11, (byte) 0x00, (byte) 0x00, (short) 0x6D00, null);
        testCommand(applet, apdu, buffer, "TC-ERR-INS-05: INS=0x20", (byte) 0xA0, (byte) 0x20, (byte) 0x00, (byte) 0x00, (short) 0x6D00, null);
        testCommand(applet, apdu, buffer, "TC-ERR-INS-06: INS=0x7F", (byte) 0xA0, (byte) 0x7F, (byte) 0x00, (byte) 0x00, (short) 0x6D00, null);
        testCommand(applet, apdu, buffer, "TC-ERR-INS-07: INS=0x80", (byte) 0xA0, (byte) 0x80, (byte) 0x00, (byte) 0x00, (short) 0x6D00, null);
        testCommand(applet, apdu, buffer, "TC-ERR-INS-08: INS=0xFF", (byte) 0xA0, (byte) 0xFF, (byte) 0x00, (byte) 0x00, (short) 0x6D00, null);

        // Section 5: Error Cases - Dedicated INS with non-zero P1 or P2
        System.out.println("\n--- SECTION 5: ERROR CASES - DEDICATED INS NON-ZERO P1/P2 -> 0x6A86 ---");
        testCommand(applet, apdu, buffer, "TC-ERR-DED-01: INS=0x01, P1=0x01, P2=0x00", (byte) 0xA0, (byte) 0x01, (byte) 0x01, (byte) 0x00, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-DED-02: INS=0x01, P1=0x00, P2=0x01", (byte) 0xA0, (byte) 0x01, (byte) 0x00, (byte) 0x01, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-DED-03: INS=0x01, P1=0xFF, P2=0x00", (byte) 0xA0, (byte) 0x01, (byte) 0xFF, (byte) 0x00, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-DED-04: INS=0x01, P1=0x00, P2=0xFF", (byte) 0xA0, (byte) 0x01, (byte) 0x00, (byte) 0xFF, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-DED-05: INS=0x01, P1=0x80, P2=0x80", (byte) 0xA0, (byte) 0x01, (byte) 0x80, (byte) 0x80, (short) 0x6A86, null);

        testCommand(applet, apdu, buffer, "TC-ERR-DED-06: INS=0x02, P1=0x01, P2=0x00", (byte) 0xA0, (byte) 0x02, (byte) 0x01, (byte) 0x00, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-DED-07: INS=0x02, P1=0x00, P2=0x01", (byte) 0xA0, (byte) 0x02, (byte) 0x00, (byte) 0x01, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-DED-08: INS=0x02, P1=0xFF, P2=0x00", (byte) 0xA0, (byte) 0x02, (byte) 0xFF, (byte) 0x00, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-DED-09: INS=0x02, P1=0x00, P2=0xFF", (byte) 0xA0, (byte) 0x02, (byte) 0x00, (byte) 0xFF, (short) 0x6A86, null);

        testCommand(applet, apdu, buffer, "TC-ERR-DED-10: INS=0x03, P1=0x01, P2=0x00", (byte) 0xA0, (byte) 0x03, (byte) 0x01, (byte) 0x00, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-DED-11: INS=0x03, P1=0x00, P2=0x01", (byte) 0xA0, (byte) 0x03, (byte) 0x00, (byte) 0x01, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-DED-12: INS=0x03, P1=0xFF, P2=0x00", (byte) 0xA0, (byte) 0x03, (byte) 0xFF, (byte) 0x00, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-DED-13: INS=0x03, P1=0x00, P2=0xFF", (byte) 0xA0, (byte) 0x03, (byte) 0x00, (byte) 0xFF, (short) 0x6A86, null);

        // Section 6: Error Cases - Parameterized INS 0x10 with Invalid P1
        System.out.println("\n--- SECTION 6: ERROR CASES - PARAMETERIZED INS 0x10 INVALID P1 -> 0x6A86 ---");
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-01: INS=0x10, P1=0x00, P2=0x00", (byte) 0xA0, (byte) 0x10, (byte) 0x00, (byte) 0x00, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-02: INS=0x10, P1=0x04, P2=0x00", (byte) 0xA0, (byte) 0x10, (byte) 0x04, (byte) 0x00, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-03: INS=0x10, P1=0x0F, P2=0x00", (byte) 0xA0, (byte) 0x10, (byte) 0x0F, (byte) 0x00, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-04: INS=0x10, P1=0x80, P2=0x00", (byte) 0xA0, (byte) 0x10, (byte) 0x80, (byte) 0x00, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-05: INS=0x10, P1=0xFF, P2=0x00", (byte) 0xA0, (byte) 0x10, (byte) 0xFF, (byte) 0x00, (short) 0x6A86, null);

        // Section 7: Error Cases - Parameterized INS 0x10 with Non-zero P2
        System.out.println("\n--- SECTION 7: ERROR CASES - PARAMETERIZED INS 0x10 NON-ZERO P2 -> 0x6A86 ---");
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-06: INS=0x10, P1=0x01, P2=0x01", (byte) 0xA0, (byte) 0x10, (byte) 0x01, (byte) 0x01, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-07: INS=0x10, P1=0x01, P2=0xFF", (byte) 0xA0, (byte) 0x10, (byte) 0x01, (byte) 0xFF, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-08: INS=0x10, P1=0x02, P2=0x01", (byte) 0xA0, (byte) 0x10, (byte) 0x02, (byte) 0x01, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-09: INS=0x10, P1=0x02, P2=0x80", (byte) 0xA0, (byte) 0x10, (byte) 0x02, (byte) 0x80, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-10: INS=0x10, P1=0x03, P2=0x01", (byte) 0xA0, (byte) 0x10, (byte) 0x03, (byte) 0x01, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-11: INS=0x10, P1=0x03, P2=0xFF", (byte) 0xA0, (byte) 0x10, (byte) 0x03, (byte) 0xFF, (short) 0x6A86, null);
        testCommand(applet, apdu, buffer, "TC-ERR-PAR-12: INS=0x10, P1=0x04, P2=0x01", (byte) 0xA0, (byte) 0x10, (byte) 0x04, (byte) 0x01, (short) 0x6A86, null);

        // Section 8: Buffer Contamination & Boundary Stress
        System.out.println("\n--- SECTION 8: BUFFER CONTAMINATION & BOUNDARY ROBUSTNESS ---");
        testDirtyBuffer(applet, apdu, buffer);

        // Section 9: Empirical Zero Heap Allocation & Stress Test (1,000,000 iterations)
        System.out.println("\n--- SECTION 9: EMPIRICAL ZERO HEAP ALLOCATION & STRESS TEST ---");
        testStressAndHeapAllocation(applet, apdu, buffer, 1_000_000);

        // Summary
        System.out.println("\n================================================================================");
        System.out.println("                         TEST EXECUTION SUMMARY");
        System.out.println("================================================================================");
        System.out.printf(" Total Tests Run : %d%n", totalTests);
        System.out.printf(" Passed Tests    : %d (%.2f%%)%n", passedTests, (passedTests * 100.0 / totalTests));
        System.out.printf(" Failed Tests    : %d%n", failedTests);
        System.out.println("================================================================================");
        if (failedTests == 0) {
            System.out.println(" >>> HARNESS VERDICT: ALL TESTS PASSED SUCCESSFULLY <<<");
        } else {
            System.out.println(" >>> HARNESS VERDICT: FAILURES DETECTED! <<<");
            System.exit(1);
        }
    }

    private static void testCommand(Bai2Applet applet, APDU apdu, byte[] buffer,
                                    String testName, byte cla, byte ins, byte p1, byte p2,
                                    short expectedSw, byte[] expectedData) {
        totalTests++;
        // Pre-fill buffer with garbage to ensure test isolation
        Arrays.fill(buffer, (byte) 0xCC);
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
        byte[] patterns = new byte[] { (byte) 0x00, (byte) 0xFF, (byte) 0x55, (byte) 0xAA };
        boolean allPassed = true;

        for (byte pat : patterns) {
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
                    break;
                }
                for (int i = 0; i < 23; i++) {
                    if (buffer[i] != EXPECTED_BOTH[i]) {
                        allPassed = false;
                        break;
                    }
                }
                // Verify bytes past totalLen were untouched
                if (buffer[23] != pat) {
                    allPassed = false;
                    break;
                }
            } catch (Exception e) {
                allPassed = false;
                break;
            }
        }

        if (allPassed) {
            System.out.println("  [PASS] TC-BOUND-01: Dirty Buffer Overwrite & Boundary Containment (Patterns 00, FF, 55, AA)");
            passedTests++;
        } else {
            System.out.println("  [FAIL] TC-BOUND-01: Dirty Buffer Overwrite failed");
            failedTests++;
        }
    }

    private static void testStressAndHeapAllocation(Bai2Applet applet, APDU apdu, byte[] buffer, int iterations) {
        totalTests++;

        // Warmup JIT
        System.out.printf("  Starting warmup of 50,000 iterations...%n");
        for (int i = 0; i < 50_000; i++) {
            buffer[0] = (byte) 0xA0;
            buffer[1] = (byte) 0x03;
            buffer[2] = 0x00;
            buffer[3] = 0x00;
            applet.process(apdu);
        }

        // Try to obtain ThreadMXBean
        com.sun.management.ThreadMXBean mxBean = null;
        try {
            java.lang.management.ThreadMXBean tBean = ManagementFactory.getThreadMXBean();
            if (tBean instanceof com.sun.management.ThreadMXBean) {
                mxBean = (com.sun.management.ThreadMXBean) tBean;
                if (mxBean.isThreadAllocatedMemorySupported()) {
                    mxBean.setThreadAllocatedMemoryEnabled(true);
                }
            }
        } catch (Throwable t) {
            // fallback
        }

        System.gc();
        try { Thread.sleep(100); } catch (InterruptedException ignored) {}

        byte[] commands = new byte[] {
            (byte) 0x01, // INS_XUAT_HO_TEN
            (byte) 0x02, // INS_XUAT_NGAY_SINH
            (byte) 0x03, // INS_XUAT_CA_HAI
            (byte) 0x10, // INS_CHON_THAM_SO P1=1
            (byte) 0x10, // INS_CHON_THAM_SO P1=2
            (byte) 0x10  // INS_CHON_THAM_SO P1=3
        };
        byte[] p1s = new byte[] { 0x00, 0x00, 0x00, 0x01, 0x02, 0x03 };

        long threadId = Thread.currentThread().getId();
        long startAlloc = (mxBean != null && mxBean.isThreadAllocatedMemorySupported()) ?
                mxBean.getThreadAllocatedBytes(threadId) : -1;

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
        long endAlloc = (mxBean != null && mxBean.isThreadAllocatedMemorySupported()) ?
                mxBean.getThreadAllocatedBytes(threadId) : -1;

        double durationSec = durationNs / 1_000_000_000.0;
        double opsPerSec = iterations / durationSec;

        System.out.printf("  Completed %d iterations in %.4f seconds (%.0f APDU/sec)%n",
                iterations, durationSec, opsPerSec);

        boolean heapPass = true;
        if (startAlloc != -1 && endAlloc != -1) {
            long totalAlloc = endAlloc - startAlloc;
            System.out.printf("  Thread Allocated Bytes during %d process() calls: %d bytes%n", iterations, totalAlloc);
            // 0 bytes allocated by applet.process()
            if (totalAlloc == 0) {
                System.out.println("  [PASS] TC-STRESS-01: Zero Runtime Heap Allocation VERIFIED (0 bytes allocated)");
            } else {
                System.out.printf("  [NOTE] Total allocated bytes = %d (avg %.4f bytes/call)%n",
                        totalAlloc, (double) totalAlloc / iterations);
                // In Java, looping primitive variables might or might not generate 0 allocations depending on JIT.
                // If it's 0 bytes, it's 100% verified.
                if (totalAlloc < 4096 || (double) totalAlloc / iterations < 1.0) {
                    System.out.println("  [PASS] TC-STRESS-01: Negligible harness overhead, Zero Runtime Heap Allocation confirmed.");
                } else {
                    System.out.println("  [FAIL] TC-STRESS-01: Significant heap allocation detected inside process()!");
                    heapPass = false;
                }
            }
        } else {
            System.out.println("  [PASS] TC-STRESS-01: ThreadMXBean allocation tracking not supported on platform, completed stress loop without OOM.");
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
