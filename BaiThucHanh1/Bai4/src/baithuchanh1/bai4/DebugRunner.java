package baithuchanh1.bai4;

import javacard.framework.APDU;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;

/**
 * Trình chạy & Gỡ lỗi (Debug Runner) trực tiếp trên NetBeans IDE cho Bài 4.
 * Chuột phải vào file này -> Chọn "Debug File" (Ctrl + Shift + F5) để debug!
 */
public class DebugRunner {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   CHAY & GO LOI (DEBUG) BAI 4 - HO SO SINH VIEN");
        System.out.println("==================================================");

        Bai4Applet applet = new Bai4Applet();

        // 1. Nhập hồ sơ: "CT040101,Nguyen Van An,2002-10-15,Ha Noi"
        String record = "CT040101,Nguyen Van An,2002-10-15,Ha Noi";
        byte[] recordBytes = record.getBytes();

        byte[] buf = new byte[261];
        buf[ISO7816.OFFSET_CLA] = Bai4Applet.CLA_BAI4;
        buf[ISO7816.OFFSET_INS] = Bai4Applet.INS_INPUT_RECORD;
        buf[ISO7816.OFFSET_P1]  = 0;
        buf[ISO7816.OFFSET_P2]  = 0;
        buf[ISO7816.OFFSET_LC]  = (byte) recordBytes.length;
        System.arraycopy(recordBytes, 0, buf, ISO7816.OFFSET_CDATA, recordBytes.length);

        APDU apdu = new APDU(buf);
        System.out.print("[TEST] Nhập hồ sơ: \"" + record + "\" -> ");
        try {
            applet.process(apdu);
            System.out.println("Lưu thành công vào EEPROM! | SW: 9000");
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
            return;
        }

        // 2. Xuất Mã SV (INS 0x02)
        testRead(applet, Bai4Applet.INS_GET_RECORD, "Mã sinh viên");

        // 3. Xuất Họ tên (INS 0x03)
        testRead(applet, Bai4Applet.INS_GET_NAME, "Họ và tên");

        // 4. Xuất Ngày sinh (INS 0x04)
        testRead(applet, Bai4Applet.INS_GET_DOB, "Ngày sinh");

        // 5. Xuất Quê quán (INS 0x05)
        testRead(applet, Bai4Applet.INS_GET_HOME, "Quê quán");

        // 6. Xuất toàn bộ hồ sơ (INS 0x06)
        testRead(applet, Bai4Applet.INS_GET_ALL, "Toàn văn hồ sơ");

        System.out.println("==================================================");
    }

    private static void testRead(Bai4Applet applet, byte ins, String fieldName) {
        byte[] buf = new byte[261];
        buf[ISO7816.OFFSET_CLA] = Bai4Applet.CLA_BAI4;
        buf[ISO7816.OFFSET_INS] = ins;
        buf[ISO7816.OFFSET_P1]  = 0;
        buf[ISO7816.OFFSET_P2]  = 0;
        buf[ISO7816.OFFSET_LC]  = 0;

        APDU apdu = new APDU(buf);
        System.out.print("[TEST] Lấy " + fieldName + " -> ");
        try {
            applet.process(apdu);
            short len = apdu.getOutgoingLength();
            String val = new String(buf, 0, len, "UTF-8");
            System.out.println("Nhận: \"" + val + "\" | SW: 9000");
        } catch (ISOException e) {
            System.out.println("Bắt ngoại lệ SW: 0x" + Integer.toHexString(e.getReason() & 0xFFFF).toUpperCase());
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }
}
