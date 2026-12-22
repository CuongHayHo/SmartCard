package baithuchanh1.bai3;

import javacard.framework.APDU;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;
import javacard.framework.Util;

/**
 * Trình chạy & Gỡ lỗi (Debug Runner) trực tiếp trên NetBeans IDE cho Bài 3.
 * Chuột phải vào file này -> Chọn "Debug File" (Ctrl + Shift + F5) để debug!
 */
public class DebugRunner {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   CHAY & GO LOI (DEBUG) BAI 3 - DIEN TICH HINH HOC");
        System.out.println("==================================================");

        Bai3Applet applet = new Bai3Applet();

        // 1. Diện tích hình vuông: cạnh a = 8 -> 8 * 8 = 64
        test(applet, Bai3Applet.INS_SQUARE_AREA, (byte)8, (byte)0, "Diện tích hình vuông cạnh a=8");

        // 2. Diện tích hình chữ nhật: dài=10, rộng=5 -> 10 * 5 = 50
        test(applet, Bai3Applet.INS_RECTANGLE_AREA, (byte)10, (byte)5, "Diện tích HCN dài=10, rộng=5");

        // 3. Kiểm thử phòng thủ: cạnh = 0 -> Phải ném ngoại lệ
        test(applet, Bai3Applet.INS_SQUARE_AREA, (byte)0, (byte)0, "Hình vuông cạnh = 0 (Lỗi)");

        System.out.println("==================================================");
    }

    private static void test(Bai3Applet applet, byte ins, byte p1, byte p2, String title) {
        byte[] buf = new byte[261];
        buf[ISO7816.OFFSET_CLA] = Bai3Applet.CLA_BAI3;
        buf[ISO7816.OFFSET_INS] = ins;
        buf[ISO7816.OFFSET_P1]  = p1;
        buf[ISO7816.OFFSET_P2]  = p2;
        buf[ISO7816.OFFSET_LC]  = 0;

        APDU apdu = new APDU(buf);
        System.out.print("[TEST] " + title + " -> ");
        try {
            applet.process(apdu);
            short res = Util.getShort(buf, (short)0);
            System.out.println("Thành công! Diện tích = " + res + " | SW: 9000");
        } catch (ISOException e) {
            System.out.println("Bắt ngoại lệ SW: 0x" + Integer.toHexString(e.getReason() & 0xFFFF).toUpperCase());
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }
}
