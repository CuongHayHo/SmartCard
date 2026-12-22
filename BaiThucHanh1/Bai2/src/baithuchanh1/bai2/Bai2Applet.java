package baithuchanh1.bai2;

import javacard.framework.*;

/**
 * Bai 2: in ho ten, ngay sinh hoac ca hai. Thong tin duoc gan san trong applet.
 * AID: 11 22 33 44 55 02 01
 */
public class Bai2Applet extends Applet {

    public static final byte CLA_BAI2 = (byte) 0xA0;

    public static final byte INS_XUAT_HO_TEN    = (byte) 0x01;
    public static final byte INS_XUAT_NGAY_SINH = (byte) 0x02;
    public static final byte INS_XUAT_CA_HAI    = (byte) 0x03;
    // P1 = 1, 2, 3 ung voi ba chuc nang tren
    public static final byte INS_CHON_THAM_SO   = (byte) 0x10;

    private byte[] hoTen, ngaySinh;

    protected Bai2Applet() {
        hoTen = new byte[] {'N', 'g', 'u', 'y', 'e', 'n', ' ', 'V', 'a', 'n', ' ', 'A'};
        ngaySinh = new byte[] {'0', '1', '/', '0', '1', '/', '2', '0', '0', '0'};
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Bai2Applet().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        if (buf[ISO7816.OFFSET_CLA] != CLA_BAI2) {
            ISOException.throwIt(ISO7816.SW_CLA_NOT_SUPPORTED);
        }

        byte chucNang = buf[ISO7816.OFFSET_INS];
        byte p1 = buf[ISO7816.OFFSET_P1];
        byte p2 = buf[ISO7816.OFFSET_P2];

        if (chucNang == INS_CHON_THAM_SO) {
            chucNang = p1;
            if (p1 < INS_XUAT_HO_TEN || p1 > INS_XUAT_CA_HAI) {
                ISOException.throwIt(ISO7816.SW_INCORRECT_P1P2);
            }
        } else if (chucNang < INS_XUAT_HO_TEN || chucNang > INS_XUAT_CA_HAI) {
            ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        } else if (p1 != 0) {
            ISOException.throwIt(ISO7816.SW_INCORRECT_P1P2);
        }
        if (p2 != 0) {
            ISOException.throwIt(ISO7816.SW_INCORRECT_P1P2);
        }

        // ghep du lieu can in vao dau buf, len la so byte da ghep
        short len = 0;
        switch (chucNang) {
            case INS_XUAT_HO_TEN:
                len = ghep(hoTen, buf, len);
                break;
            case INS_XUAT_NGAY_SINH:
                len = ghep(ngaySinh, buf, len);
                break;
            default:
                len = ghep(hoTen, buf, len);
                buf[len++] = ' ';
                len = ghep(ngaySinh, buf, len);
        }
        apdu.setOutgoingAndSend((short) 0, len);
    }

    // chep src vao buf tu vi tri off, tra ve vi tri ngay sau phan vua chep
    private short ghep(byte[] src, byte[] buf, short off) {
        return Util.arrayCopyNonAtomic(src, (short) 0, buf, off, (short) src.length);
    }
}
