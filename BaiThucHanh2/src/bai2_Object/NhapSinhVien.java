package bai2_Object;

import javacard.framework.*;

/**
 * Bai tap 2: nhap thong tin sinh vien vao bo dem, in ra xong thi xoa bo dem.
 * AID: 11 22 33 44 55 02 03
 */
public class NhapSinhVien extends Applet {

    // du lieu la chuoi "maSV,hotenSV,ngaysinh,quequan"
    final static byte INS_NHAP = (byte) 0x00;
    final static byte INS_IN   = (byte) 0x01;

    final static short MAX_LEN = (short) 128;

    // Du lieu chi can den luc in nen de trong RAM. Dung CLEAR_ON_DESELECT
    // de khi bo chon applet thi thong tin sinh vien cung bi xoa.
    // Byte dau luu do dai, chuoi bat dau tu byte thu hai.
    private byte[] tempBuffer;

    private NhapSinhVien() {
        tempBuffer = JCSystem.makeTransientByteArray((short) (MAX_LEN + 1), JCSystem.CLEAR_ON_DESELECT);
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new NhapSinhVien().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_NHAP:
                nhap(apdu, buf);
                break;
            case INS_IN:
                in(apdu);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    private void nhap(APDU apdu, byte[] buf) {
        short lc = (short) (buf[ISO7816.OFFSET_LC] & 0xFF);
        if (lc == 0 || lc > MAX_LEN) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }
        short n = apdu.setIncomingAndReceive();
        short daNhan = n;
        while (n > 0 && daNhan < lc) {
            n = apdu.receiveBytes((short) (ISO7816.OFFSET_CDATA + daNhan));
            daNhan += n;
        }
        if (daNhan != lc) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }
        if (!du4Truong(buf, ISO7816.OFFSET_CDATA, lc)) {
            ISOException.throwIt(ISO7816.SW_WRONG_DATA);
        }

        xoaBoDem();
        Util.arrayCopyNonAtomic(buf, ISO7816.OFFSET_CDATA, tempBuffer, (short) 1, lc);
        tempBuffer[0] = (byte) lc;
    }

    private void in(APDU apdu) {
        short len = (short) (tempBuffer[0] & 0xFF);
        if (len == 0) {
            // chua nhap, hoac da in roi
            ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
        }
        apdu.setOutgoing();
        apdu.setOutgoingLength(len);
        apdu.sendBytesLong(tempBuffer, (short) 1, len);
        xoaBoDem();
    }

    // xoa noi dung ve 0, mang van giu lai de dung cho lan nhap sau
    private void xoaBoDem() {
        Util.arrayFillNonAtomic(tempBuffer, (short) 0, (short) tempBuffer.length, (byte) 0);
    }

    // chuoi hop le co dung 3 dau phay va khong truong nao rong
    private boolean du4Truong(byte[] buf, short off, short len) {
        short cuoi = (short) (off + len);
        short dauTruong = off;
        byte soTruong = 1;
        for (short i = off; i < cuoi; i++) {
            if (buf[i] == ',') {
                if (i == dauTruong) {
                    return false;
                }
                dauTruong = (short) (i + 1);
                soTruong++;
            }
        }
        return soTruong == 4 && dauTruong < cuoi;
    }
}
