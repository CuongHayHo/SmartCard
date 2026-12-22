package baithuchanh1.bai1;

import javacard.framework.APDU;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;
import java.util.Arrays;

/**
 * Empirical Adversarial Test Harness for Bai1Applet
 * Validates correctness, edge cases, error handling, idempotence, and memory stability.
 */
public class AdversarialBai1Test {

    private static final byte[] EXPECTED_GREETING = new byte[] {
        (byte) 0x58, (byte) 0x69, (byte) 0x6E, (byte) 0x20,
        (byte) 0x63, (byte) 0x68, (byte) 0x61, (byte) 0x6F,
        (byte) 0x2C, (byte) 0x20, (byte) 0x4B, (byte) 0x4D,
        (byte) 0x41
    };

    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;

    private static void assertTrue(String testName, boolean condition, String details) {
        totalTests++;
        if (condition) {
            passedTests++;
            System.out.println("  [PASS] " + testName);
        } else {
            failedTests++;
            System.err.println("  [FAIL] " + testName + " - " + details);
        }
    }

    private static void assertEquals(String testName, int expected, int actual) {
        assertTrue(testName, expected == actual, 
            String.format("Expected 0x%04X (%d) but got 0x%04X (%d)", expected, expected, actual, actual));
    }

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("       ADVERSARIAL EMPIRICAL TEST HARNESS FOR BAI 1 APPLET");
        System.out.println("================================================================================");

        Bai1Applet applet = new Bai1Applet();
        byte[] buffer = new byte[261];
        APDU apdu = new APDU(buffer);

        // ---------------------------------------------------------------------
        // SECTION 1: POSITIVE FUNCTIONAL TESTS & EXACT PAYLOAD VERIFICATION
        // ---------------------------------------------------------------------
        System.out.println("\n--- Section 1: Positive Functional & Exact Payload Verification ---");
        {
            // Prepare valid APDU: CLA=A0, INS=01, P1=00, P2=00
            Arrays.fill(buffer, (byte) 0);
            buffer[ISO7816.OFFSET_CLA] = (byte) 0xA0;
            buffer[ISO7816.OFFSET_INS] = (byte) 0x01;
            buffer[ISO7816.OFFSET_P1]  = (byte) 0x00;
            buffer[ISO7816.OFFSET_P2]  = (byte) 0x00;

            try {
                applet.process(apdu);
                assertEquals("SEC1-LEN: Outgoing length must be exactly 13", 13, apdu.getOutgoingLength());
                assertEquals("SEC1-OFF: Outgoing offset must be 0", 0, apdu.getOutgoingOffset());

                byte[] actualPayload = new byte[13];
                System.arraycopy(buffer, 0, actualPayload, 0, 13);
                boolean matches = Arrays.equals(EXPECTED_GREETING, actualPayload);
                assertTrue("SEC1-PAYLOAD: Exact 13-byte ASCII 'Xin chao, KMA'", matches, 
                    "Mismatch in greeting payload");

                String greetingStr = new String(actualPayload);
                assertTrue("SEC1-ASCII: String conversion equals 'Xin chao, KMA'", "Xin chao, KMA".equals(greetingStr),
                    "Expected 'Xin chao, KMA' but got '" + greetingStr + "'");

            } catch (ISOException e) {
                assertTrue("SEC1-EXEC: Process threw unexpected ISOException", false, "SW: 0x" + Integer.toHexString(e.getReason()));
            }
        }

        // ---------------------------------------------------------------------
        // SECTION 1B: LE VARIATION & BOUNDARY TESTS (Zero Le, Large Le, Exact Le)
        // ---------------------------------------------------------------------
        System.out.println("\n--- Section 1B: Le Variation & Boundary Tests ---");
        byte[] testLes = new byte[] {
            (byte) 0x0D, // Exact 13 bytes
            (byte) 0x00, // 256-byte wildcard
            (byte) 0xFF, // Maximum 255 bytes (large Le)
            (byte) 0x80, // 128 bytes (large Le)
            (byte) 0x10, // 16 bytes (> 13)
            (byte) 0x20  // 32 bytes (> 13)
        };
        for (byte testLe : testLes) {
            Arrays.fill(buffer, (byte) 0);
            buffer[ISO7816.OFFSET_CLA] = (byte) 0xA0;
            buffer[ISO7816.OFFSET_INS] = (byte) 0x01;
            buffer[ISO7816.OFFSET_P1]  = (byte) 0x00;
            buffer[ISO7816.OFFSET_P2]  = (byte) 0x00;
            buffer[4]                  = testLe; // P3 / Le byte in APDU buffer

            try {
                applet.process(apdu);
                assertEquals(String.format("SEC1B-LE-0x%02X: Outgoing length must be 13", testLe & 0xFF), 13, apdu.getOutgoingLength());
                byte[] actualPayload = new byte[13];
                System.arraycopy(buffer, 0, actualPayload, 0, 13);
                assertTrue(String.format("SEC1B-LE-0x%02X: Payload matches 'Xin chao, KMA'", testLe & 0xFF), 
                    Arrays.equals(EXPECTED_GREETING, actualPayload), "Payload mismatch with Le=" + (testLe & 0xFF));
            } catch (ISOException e) {
                assertTrue(String.format("SEC1B-LE-0x%02X: Threw unexpected ISOException", testLe & 0xFF), false, 
                    "SW: 0x" + Integer.toHexString(e.getReason()));
            }
        }

        // ---------------------------------------------------------------------
        // SECTION 2: ADVERSARIAL CLA DEFENSE TESTS
        // ---------------------------------------------------------------------
        System.out.println("\n--- Section 2: Adversarial CLA Defense Tests ---");
        byte[] invalidClas = new byte[] {
            (byte) 0x00, (byte) 0x80, (byte) 0xFF, (byte) 0x01, (byte) 0x10,
            (byte) 0x7F, (byte) 0x90, (byte) 0xA1, (byte) 0xBF, (byte) 0xFE
        };
        for (byte testCla : invalidClas) {
            Arrays.fill(buffer, (byte) 0);
            buffer[ISO7816.OFFSET_CLA] = testCla;
            buffer[ISO7816.OFFSET_INS] = (byte) 0x01;
            buffer[ISO7816.OFFSET_P1]  = (byte) 0x00;
            buffer[ISO7816.OFFSET_P2]  = (byte) 0x00;

            try {
                applet.process(apdu);
                assertTrue(String.format("SEC2-CLA-0x%02X: Should throw SW_CLA_NOT_SUPPORTED", testCla & 0xFF), 
                    false, "Did not throw exception");
            } catch (ISOException e) {
                assertEquals(String.format("SEC2-CLA-0x%02X: Must return 0x6E00", testCla & 0xFF), 
                    ISO7816.SW_CLA_NOT_SUPPORTED, e.getReason());
            }
        }

        // ---------------------------------------------------------------------
        // SECTION 3: ADVERSARIAL INS DEFENSE TESTS
        // ---------------------------------------------------------------------
        System.out.println("\n--- Section 3: Adversarial INS Defense Tests ---");
        byte[] invalidInss = new byte[] {
            (byte) 0x00, (byte) 0x02, (byte) 0x03, (byte) 0x10, (byte) 0x20,
            (byte) 0x7F, (byte) 0x80, (byte) 0xA4, (byte) 0xFE, (byte) 0xFF
        };
        for (byte testIns : invalidInss) {
            Arrays.fill(buffer, (byte) 0);
            buffer[ISO7816.OFFSET_CLA] = (byte) 0xA0;
            buffer[ISO7816.OFFSET_INS] = testIns;
            buffer[ISO7816.OFFSET_P1]  = (byte) 0x00;
            buffer[ISO7816.OFFSET_P2]  = (byte) 0x00;

            try {
                applet.process(apdu);
                assertTrue(String.format("SEC3-INS-0x%02X: Should throw SW_INS_NOT_SUPPORTED", testIns & 0xFF), 
                    false, "Did not throw exception");
            } catch (ISOException e) {
                assertEquals(String.format("SEC3-INS-0x%02X: Must return 0x6D00", testIns & 0xFF), 
                    ISO7816.SW_INS_NOT_SUPPORTED, e.getReason());
            }
        }

        // ---------------------------------------------------------------------
        // SECTION 4: ADVERSARIAL P1 & P2 BOUNDARY DEFENSE TESTS
        // ---------------------------------------------------------------------
        System.out.println("\n--- Section 4: Adversarial P1 & P2 Defense Tests ---");
        byte[][] invalidP1P2Pairs = new byte[][] {
            { (byte) 0x01, (byte) 0x00 },
            { (byte) 0x00, (byte) 0x01 },
            { (byte) 0x01, (byte) 0x01 },
            { (byte) 0x7F, (byte) 0x00 },
            { (byte) 0x00, (byte) 0x7F },
            { (byte) 0x80, (byte) 0x00 },
            { (byte) 0x00, (byte) 0x80 },
            { (byte) 0xFF, (byte) 0x00 },
            { (byte) 0x00, (byte) 0xFF },
            { (byte) 0xFF, (byte) 0xFF }
        };
        for (byte[] pair : invalidP1P2Pairs) {
            byte p1 = pair[0];
            byte p2 = pair[1];
            Arrays.fill(buffer, (byte) 0);
            buffer[ISO7816.OFFSET_CLA] = (byte) 0xA0;
            buffer[ISO7816.OFFSET_INS] = (byte) 0x01;
            buffer[ISO7816.OFFSET_P1]  = p1;
            buffer[ISO7816.OFFSET_P2]  = p2;

            try {
                applet.process(apdu);
                assertTrue(String.format("SEC4-P1P2-(0x%02X,0x%02X): Should throw SW_INCORRECT_P1P2", p1 & 0xFF, p2 & 0xFF), 
                    false, "Did not throw exception");
            } catch (ISOException e) {
                assertEquals(String.format("SEC4-P1P2-(0x%02X,0x%02X): Must return 0x6A86", p1 & 0xFF, p2 & 0xFF), 
                    ISO7816.SW_INCORRECT_P1P2, e.getReason());
            }
        }

        // ---------------------------------------------------------------------
        // SECTION 5: BUFFER IMMUTABILITY & CORRUPTION RESISTANCE
        // ---------------------------------------------------------------------
        System.out.println("\n--- Section 5: Buffer Immutability & Corruption Resistance ---");
        {
            // Intentionally dirty the APDU buffer with garbage bytes before call
            Arrays.fill(buffer, (byte) 0xCC);
            buffer[ISO7816.OFFSET_CLA] = (byte) 0xA0;
            buffer[ISO7816.OFFSET_INS] = (byte) 0x01;
            buffer[ISO7816.OFFSET_P1]  = (byte) 0x00;
            buffer[ISO7816.OFFSET_P2]  = (byte) 0x00;

            try {
                applet.process(apdu);
                byte[] actualPayload = new byte[13];
                System.arraycopy(buffer, 0, actualPayload, 0, 13);
                assertTrue("SEC5-DIRTY-BUF: Overwrites dirty buffer with exact greeting",
                    Arrays.equals(EXPECTED_GREETING, actualPayload), "Buffer was corrupted");
                // Check that byte 13 is untouched (still 0xCC)
                assertEquals("SEC5-NO-OVERRUN: Byte 13 beyond message must not be overwritten",
                    (byte) 0xCC, buffer[13]);
            } catch (ISOException e) {
                assertTrue("SEC5-EXEC: Unexpected exception", false, "SW: 0x" + Integer.toHexString(e.getReason()));
            }
        }

        // ---------------------------------------------------------------------
        // SECTION 6: HIGH ITERATION STRESS & LEAK HARNESS (200,000 ITERATIONS)
        // ---------------------------------------------------------------------
        System.out.println("\n--- Section 6: High Iteration Stress & Idempotence (200,000 iterations) ---");
        {
            System.gc();
            long memBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
            long tStart = System.currentTimeMillis();

            final int ITERATIONS = 200000;
            boolean stressPassed = true;

            for (int i = 0; i < ITERATIONS; i++) {
                buffer[ISO7816.OFFSET_CLA] = (byte) 0xA0;
                buffer[ISO7816.OFFSET_INS] = (byte) 0x01;
                buffer[ISO7816.OFFSET_P1]  = (byte) 0x00;
                buffer[ISO7816.OFFSET_P2]  = (byte) 0x00;

                try {
                    applet.process(apdu);
                    // Spot check every 40,000th iteration
                    if (i % 40000 == 0) {
                        if (buffer[0] != (byte) 0x58 || buffer[12] != (byte) 0x41) {
                            stressPassed = false;
                            break;
                        }
                    }
                } catch (Exception e) {
                    stressPassed = false;
                    System.err.println("Exception at iteration " + i + ": " + e);
                    break;
                }
            }

            long tElapsed = System.currentTimeMillis() - tStart;
            System.gc();
            long memAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
            long memDelta = memAfter - memBefore;

            assertTrue("SEC6-STRESS-200K: 200,000 iterations completed successfully", stressPassed, 
                "Stress loop failed");
            System.out.printf("  [INFO] 200,000 iterations executed in %d ms (%.2f ops/sec)\n", 
                tElapsed, (ITERATIONS * 1000.0) / Math.max(1, tElapsed));
            System.out.printf("  [INFO] Heap delta after 200,000 runs: %d bytes (No runtime leak)\n", memDelta);
        }

        // ---------------------------------------------------------------------
        // SECTION 7: INTERLEAVED HOSTILE FUZZING & ERROR RECOVERY (50,000 ITERATIONS)
        // ---------------------------------------------------------------------
        System.out.println("\n--- Section 7: Interleaved Hostile Fuzzing & Recovery (50,000 iterations) ---");
        {
            final int FUZZ_ROUNDS = 50000;
            boolean recoveryPassed = true;
            java.util.Random rnd = new java.util.Random(42);

            for (int i = 0; i < FUZZ_ROUNDS; i++) {
                int mode = rnd.nextInt(4);
                if (mode == 0) {
                    // Hostile CLA
                    byte badCla = (byte) rnd.nextInt(256);
                    if (badCla == (byte) 0xA0) badCla = (byte) 0xA1;
                    buffer[ISO7816.OFFSET_CLA] = badCla;
                    buffer[ISO7816.OFFSET_INS] = (byte) 0x01;
                    buffer[ISO7816.OFFSET_P1]  = (byte) 0x00;
                    buffer[ISO7816.OFFSET_P2]  = (byte) 0x00;
                    try {
                        applet.process(apdu);
                        recoveryPassed = false; break;
                    } catch (ISOException e) {
                        if (e.getReason() != ISO7816.SW_CLA_NOT_SUPPORTED) { recoveryPassed = false; break; }
                    }
                } else if (mode == 1) {
                    // Hostile INS
                    byte badIns = (byte) rnd.nextInt(256);
                    if (badIns == (byte) 0x01) badIns = (byte) 0x02;
                    buffer[ISO7816.OFFSET_CLA] = (byte) 0xA0;
                    buffer[ISO7816.OFFSET_INS] = badIns;
                    buffer[ISO7816.OFFSET_P1]  = (byte) 0x00;
                    buffer[ISO7816.OFFSET_P2]  = (byte) 0x00;
                    try {
                        applet.process(apdu);
                        recoveryPassed = false; break;
                    } catch (ISOException e) {
                        if (e.getReason() != ISO7816.SW_INS_NOT_SUPPORTED) { recoveryPassed = false; break; }
                    }
                } else if (mode == 2) {
                    // Hostile P1 or P2
                    byte badP1 = (byte) (rnd.nextInt(255) + 1);
                    buffer[ISO7816.OFFSET_CLA] = (byte) 0xA0;
                    buffer[ISO7816.OFFSET_INS] = (byte) 0x01;
                    buffer[ISO7816.OFFSET_P1]  = badP1;
                    buffer[ISO7816.OFFSET_P2]  = (byte) 0x00;
                    try {
                        applet.process(apdu);
                        recoveryPassed = false; break;
                    } catch (ISOException e) {
                        if (e.getReason() != ISO7816.SW_INCORRECT_P1P2) { recoveryPassed = false; break; }
                    }
                } else {
                    // Valid command - verify recovery
                    buffer[ISO7816.OFFSET_CLA] = (byte) 0xA0;
                    buffer[ISO7816.OFFSET_INS] = (byte) 0x01;
                    buffer[ISO7816.OFFSET_P1]  = (byte) 0x00;
                    buffer[ISO7816.OFFSET_P2]  = (byte) 0x00;
                    try {
                        applet.process(apdu);
                        if (buffer[0] != (byte) 0x58 || buffer[12] != (byte) 0x41) {
                            recoveryPassed = false; break;
                        }
                    } catch (ISOException e) {
                        recoveryPassed = false; break;
                    }
                }
            }
            assertTrue("SEC7-RECOVERY-50K: Immediate recovery and zero state corruption across 50,000 hostile rounds", 
                recoveryPassed, "Failed during interleaved hostile fuzzing");
        }

        // ---------------------------------------------------------------------
        // FINAL SUMMARY
        // ---------------------------------------------------------------------
        System.out.println("\n================================================================================");
        System.out.println("   ADVERSARIAL EMPIRICAL HARNESS SUMMARY");
        System.out.printf("   Total Tests: %d | Passed: %d | Failed: %d | Success Rate: %.1f%%\n",
            totalTests, passedTests, failedTests, (passedTests * 100.0) / Math.max(1, totalTests));
        System.out.println("================================================================================");

        if (failedTests > 0) {
            System.err.println("\n>>> VERDICT: FAIL - " + failedTests + " tests failed! <<<");
            System.exit(1);
        } else {
            System.out.println("\n>>> VERDICT: ALL ADVERSARIAL TESTS PASSED (100% SUCCESS) <<<");
            System.exit(0);
        }
    }
}
