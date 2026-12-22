package bai1.MTBT;

import javacard.framework.*;

/**
 * May tinh bo tui: cong, tru, nhan, chia hai so nam o P1 va P2.
 * AID: 11 22 33 44 55 00 00
 */
public class Calculator extends Applet {

    public static final byte CLA = (byte) 0xA0;

    public static final byte INS_CONG = (byte) 0x00;
    public static final byte INS_TRU  = (byte) 0x01;
    public static final byte INS_NHAN = (byte) 0x02;
    public static final byte INS_CHIA = (byte) 0x03;

    protected Calculator() {
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Calculator().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        if (buf[ISO7816.OFFSET_CLA] != CLA) {
            ISOException.throwIt(ISO7816.SW_CLA_NOT_SUPPORTED);
        }

        // P1, P2 la so co dau, tu -128 den 127
        short a = buf[ISO7816.OFFSET_P1];
        short b = buf[ISO7816.OFFSET_P2];
        short kq = 0;

        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_CONG:
                kq = (short) (a + b);
                break;
            case INS_TRU:
                kq = (short) (a - b);
                break;
            case INS_NHAN:
                kq = (short) (a * b);
                break;
            case INS_CHIA:
                if (b == 0) {
                    ISOException.throwIt(ISO7816.SW_DATA_INVALID);
                }
                kq = (short) (a / b);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }

        // ket qua dai 2 byte nen Le phai tu 2 tro len
        short le = apdu.setOutgoing();
        if (le < 2) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }
        apdu.setOutgoingLength((short) 2);
        Util.setShort(buf, (short) 0, kq);
        apdu.sendBytes((short) 0, (short) 2);
    }
}
