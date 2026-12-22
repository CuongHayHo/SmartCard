package verify_challenger;

import baithuchanh1.bai3.Bai3Applet;
import baithuchanh1.bai4.Bai4Applet;
import javacard.framework.APDU;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;
import javacard.framework.Util;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class ChallengerSuite {

    private static long totalTests = 0;
    private static long testsPassed = 0;
    private static long testsFailed = 0;

    static class TestableBai3Applet extends Bai3Applet {
        public TestableBai3Applet() {
            super();
        }
    }

    static class TestableBai4Applet extends Bai4Applet {
        public TestableBai4Applet() {
            super();
        }
    }

    static class ApduResult {
        short sw;
        byte[] responseData;
        int outgoingLength;

        ApduResult(short sw, byte[] responseData, int outgoingLength) {
            this.sw = sw;
            this.responseData = responseData;
            this.outgoingLength = outgoingLength;
        }
    }

    private static ApduResult executeApdu(javacard.framework.Applet applet, byte cla, byte ins, byte p1, byte p2, byte[] cdata, byte le) {
        byte[] buffer = new byte[261];
        buffer[ISO7816.OFFSET_CLA] = cla;
        buffer[ISO7816.OFFSET_INS] = ins;
        buffer[ISO7816.OFFSET_P1] = p1;
        buffer[ISO7816.OFFSET_P2] = p2;

        if (cdata != null && cdata.length > 0) {
            buffer[ISO7816.OFFSET_LC] = (byte) cdata.length;
            System.arraycopy(cdata, 0, buffer, ISO7816.OFFSET_CDATA, cdata.length);
        } else {
            buffer[ISO7816.OFFSET_LC] = 0;
        }

        APDU apdu = new APDU(buffer);
        short sw = (short) 0x9000;
        try {
            applet.process(apdu);
        } catch (ISOException e) {
            sw = e.getReason();
        } catch (Exception e) {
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

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("  EMPIRICAL CHALLENGER TEST SUITE - MILESTONE 3 (BAI 3 & BAI 4)");
        System.out.println("================================================================================");

        long startTime = System.currentTimeMillis();

        testBai3FullExploration();
        testBai3DefensiveAndP2();
        testBai4UninitializedCard();
        testBai4ValidRecordsAndDiverseLengths();
        testBai4MissingFieldsAndCommaDelimiter();
        testBai4EmptyFieldValues();
        testBai4LengthViolations();
        testBai4DefensiveCommands();
        testBai4AtomicTransactionIntegrity();
        testApduScripts();

        long duration = System.currentTimeMillis() - startTime;

        System.out.println("\n================================================================================");
        System.out.println("  EMPIRICAL CHALLENGE SUITE EXECUTION SUMMARY");
        System.out.println("================================================================================");
        System.out.println("Total tests executed: " + totalTests);
        System.out.println("Tests passed:         " + testsPassed);
        System.out.println("Tests failed:         " + testsFailed);
        System.out.println("Execution duration:   " + duration + " ms");

        if (testsFailed > 0) {
            System.err.println(">>> VERDICT: REQUEST_CHANGES (FAILURES DETECTED) <<<");
            System.exit(1);
        } else {
            System.out.println(">>> VERDICT: APPROVE (ALL EMPIRICAL TESTS PASSED 100%) <<<");
        }
    }

    // ========================================================================
    // BAI 3 TESTS
    // ========================================================================

    private static void testBai3FullExploration() {
        System.out.println("\n[CHALLENGE 1] Bai3 Square Area Exhaustive Exploration (a in [0, 255])...");
        TestableBai3Applet applet = new TestableBai3Applet();

        int sqrPassed = 0;
        int sqrFailed = 0;

        for (int a = 0; a <= 255; a++) {
            totalTests++;
            byte p1 = (byte) a;
            ApduResult res = executeApdu(applet, (byte) 0xA0, (byte) 0x01, p1, (byte) 0x00, null, (byte) 2);

            if (a == 0) {
                // a = 0 must fail with 6A 80
                if (res.sw == ISO7816.SW_WRONG_DATA) {
                    testsPassed++;
                    sqrPassed++;
                } else {
                    testsFailed++;
                    sqrFailed++;
                    System.err.println("FAIL Square a=0: Expected 6A80, got " + Integer.toHexString(res.sw & 0xFFFF));
                }
            } else if (a >= 1 && a <= 255) {
                // a in 1..255: area = a * a, 2 byte khong dau
                int expectedArea = a * a;
                if (res.sw == (short) 0x9000 && res.outgoingLength == 2) {
                    short actualArea = Util.getShort(res.responseData, (short) 0);
                    if (actualArea == (short) expectedArea) {
                        testsPassed++;
                        sqrPassed++;
                    } else {
                        testsFailed++;
                        sqrFailed++;
                        System.err.println("FAIL Square a=" + a + ": Expected area " + expectedArea + ", got " + actualArea);
                    }
                } else {
                    testsFailed++;
                    sqrFailed++;
                    System.err.println("FAIL Square a=" + a + ": Expected 9000, got " + Integer.toHexString(res.sw & 0xFFFF));
                }
            } else {
                // a in 182..255: overflow protection must reject with 6A 80
                if (res.sw == ISO7816.SW_WRONG_DATA) {
                    testsPassed++;
                    sqrPassed++;
                } else {
                    testsFailed++;
                    sqrFailed++;
                    System.err.println("FAIL Square overflow a=" + a + ": Expected 6A80, got " + Integer.toHexString(res.sw & 0xFFFF));
                }
            }
        }

        System.out.println("  Square tests (256 cases): Passed=" + sqrPassed + ", Failed=" + sqrFailed);

        System.out.println("\n[CHALLENGE 2] Bai3 Rectangle Area Exhaustive Exploration (a,b in [0, 255] x [0, 255])...");
        int recPassed = 0;
        int recFailed = 0;

        for (int a = 0; a <= 255; a++) {
            for (int b = 0; b <= 255; b++) {
                totalTests++;
                byte p1 = (byte) a;
                byte p2 = (byte) b;
                ApduResult res = executeApdu(applet, (byte) 0xA0, (byte) 0x02, p1, p2, null, (byte) 2);

                if (a == 0 || b == 0) {
                    // Dimensions must be strictly positive -> 6A 80
                    if (res.sw == ISO7816.SW_WRONG_DATA) {
                        testsPassed++;
                        recPassed++;
                    } else {
                        testsFailed++;
                        recFailed++;
                        if (recFailed <= 5) {
                            System.err.println("FAIL Rectangle a=" + a + ", b=" + b + ": Expected 6A80, got " + Integer.toHexString(res.sw & 0xFFFF));
                        }
                    }
                } else {
                    int product = a * b;
                    if (product <= 65535) {
                        if (res.sw == (short) 0x9000 && res.outgoingLength == 2) {
                            short actualArea = Util.getShort(res.responseData, (short) 0);
                            if (actualArea == (short) product) {
                                testsPassed++;
                                recPassed++;
                            } else {
                                testsFailed++;
                                recFailed++;
                                if (recFailed <= 5) {
                                    System.err.println("FAIL Rectangle a=" + a + ", b=" + b + ": Expected " + product + ", got " + actualArea);
                                }
                            }
                        } else {
                            testsFailed++;
                            recFailed++;
                            if (recFailed <= 5) {
                                System.err.println("FAIL Rectangle a=" + a + ", b=" + b + ": Expected 9000, got " + Integer.toHexString(res.sw & 0xFFFF));
                            }
                        }
                    } else {
                        // Overflow protection -> 6A 80
                        if (res.sw == ISO7816.SW_WRONG_DATA) {
                            testsPassed++;
                            recPassed++;
                        } else {
                            testsFailed++;
                            recFailed++;
                            if (recFailed <= 5) {
                                System.err.println("FAIL Rectangle overflow a=" + a + ", b=" + b + ": Expected 6A80, got " + Integer.toHexString(res.sw & 0xFFFF));
                            }
                        }
                    }
                }
            }
        }

        System.out.println("  Rectangle tests (65,536 cases): Passed=" + recPassed + ", Failed=" + recFailed);
    }

    private static void testBai3DefensiveAndP2() {
        System.out.println("\n[CHALLENGE 3] Bai3 Defensive Checks (Wrong CLA, INS, Square P2 non-zero)...");
        TestableBai3Applet applet = new TestableBai3Applet();

        // 1. Wrong CLA
        byte[] badClas = { (byte) 0x00, (byte) 0x01, (byte) 0x80, (byte) 0x90, (byte) 0xB0, (byte) 0xFF };
        for (byte badCla : badClas) {
            totalTests++;
            ApduResult res = executeApdu(applet, badCla, (byte) 0x01, (byte) 5, (byte) 0, null, (byte) 2);
            if (res.sw == ISO7816.SW_CLA_NOT_SUPPORTED) {
                testsPassed++;
            } else {
                testsFailed++;
                System.err.println("FAIL CLA " + Integer.toHexString(badCla & 0xFF) + ": Expected 6E00, got " + Integer.toHexString(res.sw & 0xFFFF));
            }
        }

        // 2. Wrong INS
        byte[] badIns = { (byte) 0x00, (byte) 0x03, (byte) 0x04, (byte) 0x10, (byte) 0x80, (byte) 0xFE, (byte) 0xFF };
        for (byte ins : badIns) {
            totalTests++;
            ApduResult res = executeApdu(applet, (byte) 0xA0, ins, (byte) 5, (byte) 0, null, (byte) 2);
            if (res.sw == ISO7816.SW_INS_NOT_SUPPORTED) {
                testsPassed++;
            } else {
                testsFailed++;
                System.err.println("FAIL INS " + Integer.toHexString(ins & 0xFF) + ": Expected 6D00, got " + Integer.toHexString(res.sw & 0xFFFF));
            }
        }

        // 3. Square wrong P2 non-zero (all 255 values from 1 to 255)
        int p2Passed = 0;
        int p2Failed = 0;
        for (int p2 = 1; p2 <= 255; p2++) {
            totalTests++;
            ApduResult res = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 5, (byte) p2, null, (byte) 2);
            if (res.sw == ISO7816.SW_INCORRECT_P1P2) {
                testsPassed++;
                p2Passed++;
            } else {
                testsFailed++;
                p2Failed++;
                System.err.println("FAIL Square P2=" + p2 + ": Expected 6A86, got " + Integer.toHexString(res.sw & 0xFFFF));
            }
        }
        System.out.println("  Square non-zero P2 (255 cases): Passed=" + p2Passed + ", Failed=" + p2Failed);
    }

    // ========================================================================
    // BAI 4 TESTS
    // ========================================================================

    private static void testBai4UninitializedCard() {
        System.out.println("\n[CHALLENGE 4] Bai4 Querying Uninitialized Card (must throw 69 85)...");
        TestableBai4Applet applet = new TestableBai4Applet();

        // INS 0x02 with P1 = 0..4
        for (byte p1 = 0; p1 <= 4; p1++) {
            totalTests++;
            ApduResult res = executeApdu(applet, (byte) 0xA0, (byte) 0x02, p1, (byte) 0x00, null, (byte) 0);
            if (res.sw == ISO7816.SW_CONDITIONS_NOT_SATISFIED) {
                testsPassed++;
            } else {
                testsFailed++;
                System.err.println("FAIL Uninitialized INS 0x02 P1=" + p1 + ": Expected 6985, got " + Integer.toHexString(res.sw & 0xFFFF));
            }
        }

        // Dedicated INS 0x03, 0x04, 0x05, 0x06
        byte[] dedicatedIns = { (byte) 0x03, (byte) 0x04, (byte) 0x05, (byte) 0x06 };
        for (byte ins : dedicatedIns) {
            totalTests++;
            ApduResult res = executeApdu(applet, (byte) 0xA0, ins, (byte) 0, (byte) 0, null, (byte) 0);
            if (res.sw == ISO7816.SW_CONDITIONS_NOT_SATISFIED) {
                testsPassed++;
            } else {
                testsFailed++;
                System.err.println("FAIL Uninitialized Dedicated INS " + Integer.toHexString(ins & 0xFF) + ": Expected 6985, got " + Integer.toHexString(res.sw & 0xFFFF));
            }
        }
    }

    static class RecordTestCase {
        String name;
        String rawRecord;
        String expectedId;
        String expectedName;
        String expectedDob;
        String expectedHome;

        RecordTestCase(String name, String rawRecord, String expectedId, String expectedName, String expectedDob, String expectedHome) {
            this.name = name;
            this.rawRecord = rawRecord;
            this.expectedId = expectedId;
            this.expectedName = expectedName;
            this.expectedDob = expectedDob;
            this.expectedHome = expectedHome;
        }
    }

    private static void testBai4ValidRecordsAndDiverseLengths() {
        System.out.println("\n[CHALLENGE 5] Bai4 Ingestion of Valid Records with Diverse Lengths & Extractions...");

        // 1. Exact 128 bytes record construction:
        // ID: 10 chars, Name: 40 chars, DOB: 10 chars, Home: 65 chars, 3 commas
        // 10 + 1 + 40 + 1 + 10 + 1 + 65 = 128 bytes
        StringBuilder maxName = new StringBuilder();
        for (int i = 0; i < 40; i++) maxName.append("N");
        StringBuilder maxHome = new StringBuilder();
        for (int i = 0; i < 65; i++) maxHome.append("H");
        String maxRecord128 = "B18DCAT001," + maxName.toString() + ",20/11/2000," + maxHome.toString();

        RecordTestCase[] testCases = new RecordTestCase[] {
            new RecordTestCase("Standard BTH1 Record",
                "B18DCAT001,Nguyen Van A,20/11/2000,Ha Noi",
                "B18DCAT001", "Nguyen Van A", "20/11/2000", "Ha Noi"),

            new RecordTestCase("Minimal 1-char fields (7 bytes)",
                "1,2,3,4",
                "1", "2", "3", "4"),

            new RecordTestCase("Special characters & punctuation",
                "SV-999/ABC,John Doe-Smith Jr.,01-Jan-2005,New York - NY (USA)",
                "SV-999/ABC", "John Doe-Smith Jr.", "01-Jan-2005", "New York - NY (USA)"),

            new RecordTestCase("UTF-8 Accented Vietnamese",
                "AT160101,Nguyễn Văn An,15/08/2001,Đà Nẵng",
                "AT160101", "Nguyễn Văn An", "15/08/2001", "Đà Nẵng"),

            new RecordTestCase("Maximum Boundary Exact 128 Bytes",
                maxRecord128,
                "B18DCAT001", maxName.toString(), "20/11/2000", maxHome.toString())
        };

        for (RecordTestCase tc : testCases) {
            TestableBai4Applet applet = new TestableBai4Applet();
            byte[] rawBytes = tc.rawRecord.getBytes(StandardCharsets.UTF_8);

            // Ingest
            totalTests++;
            ApduResult inRes = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, rawBytes, (byte) 0);
            if (inRes.sw == (short) 0x9000) {
                testsPassed++;
            } else {
                testsFailed++;
                System.err.println("FAIL Ingest " + tc.name + " (" + rawBytes.length + " bytes): Expected 9000, got " + Integer.toHexString(inRes.sw & 0xFFFF));
                continue;
            }

            // Verify Full Record via INS 0x02 P1=0x00
            verifyField(applet, (byte) 0x02, (byte) 0x00, tc.rawRecord.getBytes(StandardCharsets.UTF_8), tc.name + " Full (0x02)");

            // Verify Full Record via Dedicated INS 0x06
            verifyField(applet, (byte) 0x06, (byte) 0x00, tc.rawRecord.getBytes(StandardCharsets.UTF_8), tc.name + " Full (0x06)");

            // Verify ID via INS 0x02 P1=0x01
            verifyField(applet, (byte) 0x02, (byte) 0x01, tc.expectedId.getBytes(StandardCharsets.UTF_8), tc.name + " ID");

            // Verify Name via INS 0x02 P1=0x02
            verifyField(applet, (byte) 0x02, (byte) 0x02, tc.expectedName.getBytes(StandardCharsets.UTF_8), tc.name + " Name (0x02)");

            // Verify Name via Dedicated INS 0x03
            verifyField(applet, (byte) 0x03, (byte) 0x00, tc.expectedName.getBytes(StandardCharsets.UTF_8), tc.name + " Name (0x03)");

            // Verify DOB via INS 0x02 P1=0x03
            verifyField(applet, (byte) 0x02, (byte) 0x03, tc.expectedDob.getBytes(StandardCharsets.UTF_8), tc.name + " DOB (0x02)");

            // Verify DOB via Dedicated INS 0x04
            verifyField(applet, (byte) 0x04, (byte) 0x00, tc.expectedDob.getBytes(StandardCharsets.UTF_8), tc.name + " DOB (0x04)");

            // Verify Hometown via INS 0x02 P1=0x04
            verifyField(applet, (byte) 0x02, (byte) 0x04, tc.expectedHome.getBytes(StandardCharsets.UTF_8), tc.name + " Home (0x02)");

            // Verify Hometown via Dedicated INS 0x05
            verifyField(applet, (byte) 0x05, (byte) 0x00, tc.expectedHome.getBytes(StandardCharsets.UTF_8), tc.name + " Home (0x05)");
        }
    }

    private static void verifyField(TestableBai4Applet applet, byte ins, byte p1, byte[] expectedBytes, String label) {
        totalTests++;
        ApduResult res = executeApdu(applet, (byte) 0xA0, ins, p1, (byte) 0, null, (byte) 0);
        if (res.sw != (short) 0x9000) {
            testsFailed++;
            System.err.println("FAIL " + label + ": Expected SW 9000, got " + Integer.toHexString(res.sw & 0xFFFF));
            return;
        }

        if (!Arrays.equals(res.responseData, expectedBytes)) {
            testsFailed++;
            System.err.println("FAIL " + label + ": Payload mismatch!");
            System.err.println("  Expected (" + expectedBytes.length + " B): " + new String(expectedBytes, StandardCharsets.UTF_8));
            System.err.println("  Actual   (" + res.responseData.length + " B): " + new String(res.responseData, StandardCharsets.UTF_8));
        } else {
            testsPassed++;
        }
    }

    private static void testBai4MissingFieldsAndCommaDelimiter() {
        System.out.println("\n[CHALLENGE 6] Bai4 Delimiter Violations (Missing fields, extra commas, 0x6A80)...");
        TestableBai4Applet applet = new TestableBai4Applet();

        String[] badDelimiters = {
            "NoCommasAtAllInThisString",
            "FieldOne,FieldTwo",
            "FieldOne,FieldTwo,FieldThree",
            "FieldOne,FieldTwo,FieldThree,FieldFour,ExtraFifthField",
            "FieldOne,FieldTwo,FieldThree,FieldFour,Fifth,SixthField",
            "1,2,3,4,5,6,7,8,9,10,11"
        };

        for (String bad : badDelimiters) {
            totalTests++;
            byte[] bytes = bad.getBytes(StandardCharsets.UTF_8);
            ApduResult res = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, bytes, (byte) 0);
            if (res.sw == ISO7816.SW_WRONG_DATA) {
                testsPassed++;
            } else {
                testsFailed++;
                System.err.println("FAIL Bad delimiter '" + bad + "': Expected 6A80, got " + Integer.toHexString(res.sw & 0xFFFF));
            }
        }
    }

    private static void testBai4EmptyFieldValues() {
        System.out.println("\n[CHALLENGE 7] Bai4 Empty Field Values (must reject with 6A 80)...");
        TestableBai4Applet applet = new TestableBai4Applet();

        String[] emptyFieldCases = {
            ",Nguyen Van A,20/11/2000,Ha Noi",         // Empty ID
            "B18DCAT001,,20/11/2000,Ha Noi",         // Empty Name
            "B18DCAT001,Nguyen Van A,,Ha Noi",         // Empty DOB
            "B18DCAT001,Nguyen Van A,20/11/2000,",     // Empty Home
            ",,,",                                     // All empty
            ",Nguyen Van A,,Ha Noi",                   // Empty ID and DOB
            "B18DCAT001,,,Ha Noi",                     // Empty Name and DOB
            "B18DCAT001,Nguyen Van A,,",               // Empty DOB and Home
            ",,20/11/2000,Ha Noi",                     // Empty ID and Name
            ",Nguyen Van A,,"                          // Empty ID, DOB and Home
        };

        for (String bad : emptyFieldCases) {
            totalTests++;
            byte[] bytes = bad.getBytes(StandardCharsets.UTF_8);
            ApduResult res = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, bytes, (byte) 0);
            if (res.sw == ISO7816.SW_WRONG_DATA) {
                testsPassed++;
            } else {
                testsFailed++;
                System.err.println("FAIL Empty field in '" + bad + "': Expected 6A80, got " + Integer.toHexString(res.sw & 0xFFFF));
            }
        }
    }

    private static void testBai4LengthViolations() {
        System.out.println("\n[CHALLENGE 8] Bai4 Length Boundary Violations (0 bytes and >128 bytes)...");
        TestableBai4Applet applet = new TestableBai4Applet();

        // 1. Zero length (Lc = 0)
        totalTests++;
        ApduResult res0 = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, new byte[0], (byte) 0);
        if (res0.sw == ISO7816.SW_WRONG_LENGTH) {
            testsPassed++;
        } else {
            testsFailed++;
            System.err.println("FAIL Zero-length Lc=0: Expected 6700, got " + Integer.toHexString(res0.sw & 0xFFFF));
        }

        // 2. Exactly 129 bytes (overflow)
        StringBuilder sb129 = new StringBuilder();
        sb129.append("ID1,");
        sb129.append("Name1,");
        sb129.append("DOB1,");
        while (sb129.length() < 129) {
            sb129.append("X");
        }
        String str129 = sb129.toString();
        totalTests++;
        ApduResult res129 = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, str129.getBytes(StandardCharsets.UTF_8), (byte) 0);
        if (res129.sw == ISO7816.SW_WRONG_LENGTH) {
            testsPassed++;
        } else {
            testsFailed++;
            System.err.println("FAIL 129-bytes payload: Expected 6700, got " + Integer.toHexString(res129.sw & 0xFFFF));
        }

        // 3. 150 bytes (overflow)
        StringBuilder sb150 = new StringBuilder();
        sb150.append("ID1,Name1,DOB1,");
        while (sb150.length() < 150) {
            sb150.append("Y");
        }
        totalTests++;
        ApduResult res150 = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, sb150.toString().getBytes(StandardCharsets.UTF_8), (byte) 0);
        if (res150.sw == ISO7816.SW_WRONG_LENGTH) {
            testsPassed++;
        } else {
            testsFailed++;
            System.err.println("FAIL 150-bytes payload: Expected 6700, got " + Integer.toHexString(res150.sw & 0xFFFF));
        }
    }

    private static void testBai4DefensiveCommands() {
        System.out.println("\n[CHALLENGE 9] Bai4 Defensive Command Checks (CLA, INS, P1)...");
        TestableBai4Applet applet = new TestableBai4Applet();

        // Initial valid record
        executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, "ID,NAME,DOB,HOME".getBytes(StandardCharsets.UTF_8), (byte) 0);

        // 1. Wrong CLA
        byte[] badClas = { (byte) 0x00, (byte) 0x80, (byte) 0xFF };
        for (byte badCla : badClas) {
            totalTests++;
            ApduResult res = executeApdu(applet, badCla, (byte) 0x02, (byte) 0, (byte) 0, null, (byte) 0);
            if (res.sw == ISO7816.SW_CLA_NOT_SUPPORTED) {
                testsPassed++;
            } else {
                testsFailed++;
                System.err.println("FAIL Bai4 CLA " + Integer.toHexString(badCla & 0xFF) + ": Expected 6E00, got " + Integer.toHexString(res.sw & 0xFFFF));
            }
        }

        // 2. Wrong INS
        byte[] badIns = { (byte) 0x00, (byte) 0x07, (byte) 0x08, (byte) 0x99, (byte) 0xFF };
        for (byte ins : badIns) {
            totalTests++;
            ApduResult res = executeApdu(applet, (byte) 0xA0, ins, (byte) 0, (byte) 0, null, (byte) 0);
            if (res.sw == ISO7816.SW_INS_NOT_SUPPORTED) {
                testsPassed++;
            } else {
                testsFailed++;
                System.err.println("FAIL Bai4 INS " + Integer.toHexString(ins & 0xFF) + ": Expected 6D00, got " + Integer.toHexString(res.sw & 0xFFFF));
            }
        }

        // 3. Wrong P1 on INS 0x02 (P1 > 4)
        byte[] badP1s = { (byte) 0x05, (byte) 0x06, (byte) 0x7F, (byte) 0x80, (byte) 0xFF };
        for (byte p1 : badP1s) {
            totalTests++;
            ApduResult res = executeApdu(applet, (byte) 0xA0, (byte) 0x02, p1, (byte) 0, null, (byte) 0);
            if (res.sw == ISO7816.SW_INCORRECT_P1P2) {
                testsPassed++;
            } else {
                testsFailed++;
                System.err.println("FAIL Bai4 INS 0x02 P1=" + Integer.toHexString(p1 & 0xFF) + ": Expected 6A86, got " + Integer.toHexString(res.sw & 0xFFFF));
            }
        }
    }

    private static void testBai4AtomicTransactionIntegrity() {
        System.out.println("\n[CHALLENGE 10] Bai4 Atomic Transaction Integrity (Failed updates MUST NOT corrupt record)...");
        TestableBai4Applet applet = new TestableBai4Applet();

        String originalRecord = "ORIG_001,Original Name,01/01/1990,Original Town";
        byte[] origBytes = originalRecord.getBytes(StandardCharsets.UTF_8);

        // 1. Initial valid ingestion
        totalTests++;
        ApduResult initRes = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, origBytes, (byte) 0);
        if (initRes.sw == (short) 0x9000) {
            testsPassed++;
        } else {
            testsFailed++;
            System.err.println("FAIL Init Record: Expected 9000, got " + Integer.toHexString(initRes.sw & 0xFFFF));
        }

        // 2. Execute a barrage of adversarial invalid updates
        String[] attacks = {
            "CORRUPT_01,OnlyOneComma",
            "CORRUPT_02,One,Two",
            "CORRUPT_03,One,Two,Three,Four,Five",
            ",EmptyId,02/02/1992,Town",
            "ID,,02/02/1992,Town",
            "ID,Name,,Town",
            "ID,Name,02/02/1992,",
            ",,,",
            ",Name,,"
        };

        for (String attack : attacks) {
            totalTests++;
            byte[] bytes = attack.getBytes(StandardCharsets.UTF_8);
            ApduResult res = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, bytes, (byte) 0);
            if (res.sw == ISO7816.SW_WRONG_DATA) {
                testsPassed++;
            } else {
                testsFailed++;
                System.err.println("FAIL Attack '" + attack + "': Expected 6A80, got " + Integer.toHexString(res.sw & 0xFFFF));
            }
        }

        // Try 129 bytes overflow attack
        StringBuilder sb129 = new StringBuilder();
        sb129.append("ATK,OVERFLOW,DOB,");
        while (sb129.length() < 129) sb129.append("Z");
        totalTests++;
        ApduResult resOv = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, sb129.toString().getBytes(StandardCharsets.UTF_8), (byte) 0);
        if (resOv.sw == ISO7816.SW_WRONG_LENGTH) {
            testsPassed++;
        } else {
            testsFailed++;
            System.err.println("FAIL Overflow attack: Expected 6700, got " + Integer.toHexString(resOv.sw & 0xFFFF));
        }

        // 3. CRUCIAL CHECK: Verify that ALL original fields are 100% UNTOUCHED!
        verifyField(applet, (byte) 0x02, (byte) 0x00, origBytes, "Post-attack Integrity: Full Record (0x02)");
        verifyField(applet, (byte) 0x06, (byte) 0x00, origBytes, "Post-attack Integrity: Full Record (0x06)");
        verifyField(applet, (byte) 0x02, (byte) 0x01, "ORIG_001".getBytes(StandardCharsets.UTF_8), "Post-attack Integrity: ID");
        verifyField(applet, (byte) 0x02, (byte) 0x02, "Original Name".getBytes(StandardCharsets.UTF_8), "Post-attack Integrity: Name (0x02)");
        verifyField(applet, (byte) 0x03, (byte) 0x00, "Original Name".getBytes(StandardCharsets.UTF_8), "Post-attack Integrity: Name (0x03)");
        verifyField(applet, (byte) 0x02, (byte) 0x03, "01/01/1990".getBytes(StandardCharsets.UTF_8), "Post-attack Integrity: DOB (0x02)");
        verifyField(applet, (byte) 0x04, (byte) 0x00, "01/01/1990".getBytes(StandardCharsets.UTF_8), "Post-attack Integrity: DOB (0x04)");
        verifyField(applet, (byte) 0x02, (byte) 0x04, "Original Town".getBytes(StandardCharsets.UTF_8), "Post-attack Integrity: Home (0x02)");
        verifyField(applet, (byte) 0x05, (byte) 0x00, "Original Town".getBytes(StandardCharsets.UTF_8), "Post-attack Integrity: Home (0x05)");

        // 4. Update to valid Record 2 and re-verify
        String secondRecord = "NEW_002,New Name,02/02/2002,New Town";
        byte[] secBytes = secondRecord.getBytes(StandardCharsets.UTF_8);
        totalTests++;
        ApduResult secRes = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, secBytes, (byte) 0);
        if (secRes.sw == (short) 0x9000) {
            testsPassed++;
        } else {
            testsFailed++;
            System.err.println("FAIL Valid Second Update: Expected 9000, got " + Integer.toHexString(secRes.sw & 0xFFFF));
        }

        // Verify Record 2 is active
        verifyField(applet, (byte) 0x02, (byte) 0x00, secBytes, "Second Record Full (0x02)");
        verifyField(applet, (byte) 0x02, (byte) 0x01, "NEW_002".getBytes(StandardCharsets.UTF_8), "Second Record ID");
        verifyField(applet, (byte) 0x02, (byte) 0x02, "New Name".getBytes(StandardCharsets.UTF_8), "Second Record Name");

        // Attempt another failed update
        totalTests++;
        ApduResult badRes2 = executeApdu(applet, (byte) 0xA0, (byte) 0x01, (byte) 0, (byte) 0, "BAD,,2000,TOWN".getBytes(StandardCharsets.UTF_8), (byte) 0);
        if (badRes2.sw == ISO7816.SW_WRONG_DATA) {
            testsPassed++;
        } else {
            testsFailed++;
        }

        // Verify Record 2 is STILL active and uncorrupted!
        verifyField(applet, (byte) 0x02, (byte) 0x00, secBytes, "Post-second-attack Integrity: Full Record");
        verifyField(applet, (byte) 0x02, (byte) 0x01, "NEW_002".getBytes(StandardCharsets.UTF_8), "Post-second-attack Integrity: ID");
        verifyField(applet, (byte) 0x02, (byte) 0x02, "New Name".getBytes(StandardCharsets.UTF_8), "Post-second-attack Integrity: Name");
    }

    private static void testApduScripts() {
        System.out.println("\n[CHALLENGE 11] Executing Oracle apdutool Script Files (test_bai3.scr & test_bai4.scr)...");

        // 1. Run test_bai3.scr
        executeScriptFile("BaiThucHanh1/Bai3/scripts/test_bai3.scr", new TestableBai3Applet(), "11223344550301");

        // 2. Run test_bai4.scr
        executeScriptFile("BaiThucHanh1/Bai4/scripts/test_bai4.scr", new TestableBai4Applet(), "11223344550401");
    }

    private static void executeScriptFile(String scriptPath, javacard.framework.Applet applet, String expectedAid) {
        System.out.println("  Running script: " + scriptPath);
        java.io.File file = new java.io.File(scriptPath);
        if (!file.exists()) {
            file = new java.io.File("c:/Users/cuonghayho/Documents/HocTap/SmartCard/" + scriptPath);
        }
        if (!file.exists()) {
            System.err.println("FAIL: Script file not found: " + scriptPath);
            testsFailed++;
            return;
        }

        try {
            java.util.List<String> lines = java.nio.file.Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            String pendingSendHex = null;
            String pendingExpectedData = null;
            String pendingExpectedSW = null;

            int lineNum = 0;
            int scriptCommandsExecuted = 0;

            for (String rawLine : lines) {
                lineNum++;
                String line = rawLine.trim();

                if (line.startsWith("/send")) {
                    // If there was a pending command from earlier, process it
                    if (pendingSendHex != null) {
                        runSingleScriptCommand(applet, pendingSendHex, pendingExpectedSW, pendingExpectedData, scriptPath);
                        scriptCommandsExecuted++;
                        pendingSendHex = null;
                        pendingExpectedData = null;
                        pendingExpectedSW = null;
                    }
                    pendingSendHex = line.substring(5).trim();
                } else if (line.startsWith("// Expected Data:")) {
                    pendingExpectedData = line.substring("// Expected Data:".length()).trim();
                } else if (line.startsWith("// Expected SW:")) {
                    pendingExpectedSW = line.substring("// Expected SW:".length()).trim();
                } else if (line.startsWith("/select")) {
                    String aid = line.substring(7).trim();
                    if (!aid.equalsIgnoreCase(expectedAid)) {
                        System.err.println("FAIL: Script selects unexpected AID: " + aid + " vs expected " + expectedAid);
                        testsFailed++;
                    } else {
                        totalTests++;
                        testsPassed++;
                    }
                }
            }

            // Flush final pending command
            if (pendingSendHex != null) {
                runSingleScriptCommand(applet, pendingSendHex, pendingExpectedSW, pendingExpectedData, scriptPath);
                scriptCommandsExecuted++;
            }

            System.out.println("    " + scriptPath + ": Successfully verified " + scriptCommandsExecuted + " APDU commands.");
        } catch (Exception e) {
            System.err.println("FAIL: Exception executing script " + scriptPath + ": " + e.getMessage());
            testsFailed++;
        }
    }

    private static void runSingleScriptCommand(javacard.framework.Applet applet, String sendHex, String expSW, String expData, String scriptPath) {
        totalTests++;
        byte[] apduBytes = hexToBytes(sendHex);
        if (apduBytes.length < 4) {
            System.err.println("FAIL in " + scriptPath + ": APDU too short: " + sendHex);
            testsFailed++;
            return;
        }

        byte cla = apduBytes[0];
        byte ins = apduBytes[1];
        byte p1 = apduBytes[2];
        byte p2 = apduBytes[3];
        byte[] cdata = null;
        byte le = 0;

        if (apduBytes.length == 5) {
            // Case 2 APDU: CLA INS P1 P2 Le
            le = apduBytes[4];
        } else if (apduBytes.length > 5) {
            // Case 3 or 4 APDU: CLA INS P1 P2 Lc [CDATA...] [Le]
            int lc = apduBytes[4] & 0xFF;
            cdata = new byte[lc];
            System.arraycopy(apduBytes, 5, cdata, 0, lc);
            if (apduBytes.length > 5 + lc) {
                le = apduBytes[5 + lc];
            }
        }

        ApduResult res = executeApdu(applet, cla, ins, p1, p2, cdata, le);

        // Check SW
        short expectedSW = (short) 0x9000;
        if (expSW != null) {
            expectedSW = (short) Integer.parseInt(expSW.replace(" ", ""), 16);
        }

        if (res.sw != expectedSW) {
            System.err.println("FAIL script " + scriptPath + " command /send " + sendHex + ": Expected SW " + Integer.toHexString(expectedSW & 0xFFFF) + ", got " + Integer.toHexString(res.sw & 0xFFFF));
            testsFailed++;
            return;
        }

        // Check Data if specified
        if (expData != null) {
            byte[] expectedDataBytes = hexToBytes(expData);
            if (!Arrays.equals(res.responseData, expectedDataBytes)) {
                System.err.println("FAIL script " + scriptPath + " command /send " + sendHex + ": Response data mismatch!");
                System.err.println("  Expected: " + bytesToHex(expectedDataBytes));
                System.err.println("  Actual:   " + bytesToHex(res.responseData));
                testsFailed++;
                return;
            }
        }

        testsPassed++;
    }

    private static byte[] hexToBytes(String hex) {
        String clean = hex.replaceAll("\\s+", "");
        int len = clean.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(clean.charAt(i), 16) << 4)
                                 + Character.digit(clean.charAt(i+1), 16));
        }
        return data;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }
}
