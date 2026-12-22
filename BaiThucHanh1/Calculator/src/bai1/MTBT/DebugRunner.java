package bai1.MTBT;

import javacard.framework.APDU;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;
import javacard.framework.Util;

/**
 * Trình chạy & Gỡ lỗi (Debug Runner) trực tiếp trên NetBeans IDE.
 * Cho phép bạn đặt Breakpoint trong Calculator.java và nhấn "Debug File" để debug từng dòng!
 */
public class DebugRunner {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   CHAY & GO LOI (DEBUG) CALCULATOR APPLET");
        System.out.println("==================================================");

        Calculator applet = new Calculator();

        // 1. Phép cộng: 2 + 3 = 5
        runTest(applet, Calculator.INS_CONG, (byte)2, (byte)3, "Phép cộng: 2 + 3");

        // 2. Phép trừ: 5 - 2 = 3
        runTest(applet, Calculator.INS_TRU, (byte)5, (byte)2, "Phép trừ: 5 - 2");

        // 3. Phép nhân: 2 * 3 = 6
        runTest(applet, Calculator.INS_NHAN, (byte)2, (byte)3, "Phép nhân: 2 * 3");

        // 4. Phép chia: 9 / 3 = 3
        runTest(applet, Calculator.INS_CHIA, (byte)9, (byte)3, "Phép chia: 9 / 3");

        // 5. Kiểm thử phòng thủ chia cho 0: 9 / 0
        runTest(applet, Calculator.INS_CHIA, (byte)9, (byte)0, "Phép chia cho 0: 9 / 0");

        System.out.println("==================================================");
        System.out.println("   HOAN TAT KIEM THU CALCULATOR!");
        System.out.println("==================================================");
    }

    private static void runTest(Calculator applet, byte ins, byte p1, byte p2, String title) {
        byte[] buf = new byte[261];
        buf[ISO7816.OFFSET_CLA] = Calculator.CLA;
        buf[ISO7816.OFFSET_INS] = ins;
        buf[ISO7816.OFFSET_P1]  = p1;
        buf[ISO7816.OFFSET_P2]  = p2;
        buf[ISO7816.OFFSET_LC]  = 0;

        APDU apdu = new APDU(buf);
        System.out.print("[TEST] " + title + " -> ");
        try {
            applet.process(apdu);
            short res = Util.getShort(buf, (short)0);
            System.out.println("Thành công! Kết quả = " + res + " | SW: 9000");
        } catch (ISOException e) {
            short sw = e.getReason();
            System.out.println("Bắt ngoại lệ ISOException | SW: 0x" + Integer.toHexString(sw & 0xFFFF).toUpperCase());
        } catch (Exception e) {
            System.out.println("Lỗi ngoài dự kiến: " + e.getMessage());
        }
    }
}
