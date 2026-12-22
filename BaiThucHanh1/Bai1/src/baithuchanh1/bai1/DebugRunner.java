package baithuchanh1.bai1;

import javacard.framework.APDU;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;

/**
 * Trình chạy & Gỡ lỗi (Debug Runner) trực tiếp trên NetBeans IDE cho Bài 1.
 * Chuột phải vào file này -> Chọn "Debug File" (Ctrl + Shift + F5) để debug!
 */
public class DebugRunner {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   CHAY & GO LOI (DEBUG) BAI 1 - XIN CHAO KMA");
        System.out.println("==================================================");

        Bai1Applet applet = new Bai1Applet();

        byte[] buf = new byte[261];
        buf[ISO7816.OFFSET_CLA] = Bai1Applet.CLA_BAI1;
        buf[ISO7816.OFFSET_INS] = Bai1Applet.INS_XIN_CHAO;
        buf[ISO7816.OFFSET_P1]  = 0;
        buf[ISO7816.OFFSET_P2]  = 0;
        buf[ISO7816.OFFSET_LC]  = 0;

        APDU apdu = new APDU(buf);
        System.out.print("[TEST] Gửi lệnh APDU in câu chào -> ");
        try {
            applet.process(apdu);
            String message = new String(buf, 0, Bai1Applet.HELLO_MESSAGE_LENGTH, "UTF-8");
            System.out.println("Thành công! Chuỗi nhận được: \"" + message + "\" | SW: 9000");
        } catch (ISOException e) {
            System.out.println("Bắt ngoại lệ ISOException | SW: 0x" + Integer.toHexString(e.getReason() & 0xFFFF).toUpperCase());
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }

        System.out.println("==================================================");
    }
}
