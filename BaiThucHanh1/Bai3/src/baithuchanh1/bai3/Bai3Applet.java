package baithuchanh1.bai3;

import javacard.framework.*;

/**
 * Bai 3: tinh dien tich hinh vuong va hinh chu nhat.
 * AID: 11 22 33 44 55 03 01
 */
public class Bai3Applet extends Applet {

    public static final byte CLA_BAI3 = (byte) 0xA0;

    // P1 = canh, P2 = 0
    public static final byte INS_SQUARE_AREA    = (byte) 0x01;
    // P1 = chieu dai, P2 = chieu rong
    public static final byte INS_RECTANGLE_AREA = (byte) 0x02;

    protected Bai3Applet() {
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Bai3Applet().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        if (buf[ISO7816.OFFSET_CLA] != CLA_BAI3) {
            ISOException.throwIt(ISO7816.SW_CLA_NOT_SUPPORTED);
        }

        // doc P1, P2 thanh so khong dau 0..255
        short dai = (short) (buf[ISO7816.OFFSET_P1] & 0xFF);
        short rong = (short) (buf[ISO7816.OFFSET_P2] & 0xFF);

        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_SQUARE_AREA:
                if (rong != 0) {
                    ISOException.throwIt(ISO7816.SW_INCORRECT_P1P2);
                }
                rong = dai;
                break;
            case INS_RECTANGLE_AREA:
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }

        if (dai == 0 || rong == 0) {
            ISOException.throwIt(ISO7816.SW_WRONG_DATA);
        }

        // dien tich lon nhat 255 * 255 = 65025, van vua 2 byte khong dau
        Util.setShort(buf, (short) 0, (short) (dai * rong));
        apdu.setOutgoingAndSend((short) 0, (short) 2);
    }
}
