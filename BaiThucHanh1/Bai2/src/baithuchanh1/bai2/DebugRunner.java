package baithuchanh1.bai2;

import javacard.framework.APDU;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;

/**
 * Trình chạy & Gỡ lỗi (Debug Runner) trực tiếp trên NetBeans IDE cho Bài 2.
 * Chuột phải vào file này -> Chọn "Debug File" (Ctrl + Shift + F5) để debug!
 */
public class DebugRunner {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   CHAY & GO LOI (DEBUG) BAI 2 - HO TEN & NGAY SINH");
        System.out.println("==================================================");

        Bai2Applet applet = new Bai2Applet();

        // 1. Lấy Họ tên (INS = 0x01)
        test(applet, Bai2Applet.INS_XUAT_HO_TEN, (byte)0, (byte)0, "Lấy Họ tên (INS 0x01)");

        // 2. Lấy Ngày sinh (INS = 0x02)
        test(applet, Bai2Applet.INS_XUAT_NGAY_SINH, (byte)0, (byte)0, "Lấy Ngày sinh (INS 0x02)");

        // 3. Lấy Cả hai (INS = 0x03)
        test(applet, Bai2Applet.INS_XUAT_CA_HAI, (byte)0, (byte)0, "Lấy Cả Họ tên và Ngày sinh (INS 0x03)");

        System.out.println("==================================================");
    }

    private static void test(Bai2Applet applet, byte ins, byte p1, byte p2, String title) {
        byte[] buf = new byte[261];
        buf[ISO7816.OFFSET_CLA] = Bai2Applet.CLA_BAI2;
        buf[ISO7816.OFFSET_INS] = ins;
        buf[ISO7816.OFFSET_P1]  = p1;
        buf[ISO7816.OFFSET_P2]  = p2;
        buf[ISO7816.OFFSET_LC]  = 0;

        APDU apdu = new APDU(buf);
        System.out.print("[TEST] " + title + " -> ");
        try {
            applet.process(apdu);
            short len = apdu.getOutgoingLength();
            String res = new String(buf, 0, len, "UTF-8");
            System.out.println("Thành công: \"" + res + "\" | SW: 9000");
        } catch (ISOException e) {
            System.out.println("Ngoại lệ SW: 0x" + Integer.toHexString(e.getReason() & 0xFFFF).toUpperCase());
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }
}
