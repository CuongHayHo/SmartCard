package baithuchanh1.bai4;

import javacard.framework.*;

/**
 * Bai 4: nhap chuoi "maSV,hoTen,ngaySinh,queQuan", in tung truong hoac ca chuoi.
 * AID: 11 22 33 44 55 04 01
 */
public class Bai4Applet extends Applet {

    public static final byte CLA_BAI4 = (byte) 0xA0;

    public static final byte INS_INPUT_RECORD = (byte) 0x01;
    // P1 = 0: ca chuoi, 1: ma SV, 2: ho ten, 3: ngay sinh, 4: que quan
    public static final byte INS_GET_RECORD   = (byte) 0x02;
    // cac lenh in nhanh, khong can P1
    public static final byte INS_GET_NAME     = (byte) 0x03;
    public static final byte INS_GET_DOB      = (byte) 0x04;
    public static final byte INS_GET_HOME     = (byte) 0x05;
    public static final byte INS_GET_ALL      = (byte) 0x06;

    public static final short MAX_RECORD_SIZE = (short) 128;
    private static final byte SO_TRUONG = (byte) 4;

    // chuoi da nhap, doDai = 0 la chua nhap
    private byte[] hoSo;
    private short doDai;
    // vi tri bat dau tung truong, phan tu cuoi la doDai + 1
    private short[] viTri;
    // vi tri tam khi dang tach chuoi moi
    private short[] viTriTam;

    protected Bai4Applet() {
        hoSo = new byte[MAX_RECORD_SIZE];
        viTri = new short[(short) (SO_TRUONG + 1)];
        viTriTam = JCSystem.makeTransientShortArray((short) (SO_TRUONG + 1), JCSystem.CLEAR_ON_DESELECT);
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Bai4Applet().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        if (buf[ISO7816.OFFSET_CLA] != CLA_BAI4) {
            ISOException.throwIt(ISO7816.SW_CLA_NOT_SUPPORTED);
        }

        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_INPUT_RECORD:
                nhap(apdu, buf);
                break;
            case INS_GET_RECORD:
                if (buf[ISO7816.OFFSET_P2] != 0) {
                    ISOException.throwIt(ISO7816.SW_INCORRECT_P1P2);
                }
                in(apdu, buf, buf[ISO7816.OFFSET_P1]);
                break;
            case INS_GET_NAME:
                in(apdu, buf, (byte) 2);
                break;
            case INS_GET_DOB:
                in(apdu, buf, (byte) 3);
                break;
            case INS_GET_HOME:
                in(apdu, buf, (byte) 4);
                break;
            case INS_GET_ALL:
                in(apdu, buf, (byte) 0);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    private void nhap(APDU apdu, byte[] buf) {
        short lc = (short) (buf[ISO7816.OFFSET_LC] & 0xFF);
        if (lc == 0 || lc > MAX_RECORD_SIZE) {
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

        tachTruong(buf, lc);

        // ghi chuoi va vi tri cung luc, mat dien giua chung thi ho so cu con nguyen
        JCSystem.beginTransaction();
        Util.arrayCopy(buf, ISO7816.OFFSET_CDATA, hoSo, (short) 0, lc);
        for (short i = 0; i <= SO_TRUONG; i++) {
            viTri[i] = viTriTam[i];
        }
        doDai = lc;
        JCSystem.commitTransaction();
    }

    // tim cac dau phay, phai co du 4 truong va khong truong nao rong
    private void tachTruong(byte[] buf, short lc) {
        short truong = 0;
        viTriTam[0] = 0;
        for (short i = 0; i <= lc; i++) {
            if (i < lc && buf[(short) (ISO7816.OFFSET_CDATA + i)] != ',') {
                continue;
            }
            if (truong == SO_TRUONG || i == viTriTam[truong]) {
                ISOException.throwIt(ISO7816.SW_WRONG_DATA);
            }
            truong++;
            viTriTam[truong] = (short) (i + 1);
        }
        if (truong != SO_TRUONG) {
            ISOException.throwIt(ISO7816.SW_WRONG_DATA);
        }
    }

    private void in(APDU apdu, byte[] buf, byte truong) {
        if (doDai == 0) {
            ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
        }
        if (truong < 0 || truong > SO_TRUONG) {
            ISOException.throwIt(ISO7816.SW_INCORRECT_P1P2);
        }

        short dau = 0;
        short len = doDai;
        if (truong != 0) {
            dau = viTri[(short) (truong - 1)];
            // tru 1 vi giua hai truong co dau phay
            len = (short) (viTri[truong] - dau - 1);
        }
        Util.arrayCopyNonAtomic(hoSo, dau, buf, (short) 0, len);
        apdu.setOutgoingAndSend((short) 0, len);
    }
}
