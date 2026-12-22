package baithuchanh1.bai1;

import javacard.framework.*;

/**
 * Bai 1: in ra dong chu "Xin chao, KMA".
 * AID: 11 22 33 44 55 01 01
 */
public class Bai1Applet extends Applet {

    public static final byte CLA_BAI1 = (byte) 0xA0;
    public static final byte INS_XIN_CHAO = (byte) 0x01;
    public static final short HELLO_MESSAGE_LENGTH = (short) 13;

    private byte[] loiChao;

    protected Bai1Applet() {
        loiChao = new byte[] {'X', 'i', 'n', ' ', 'c', 'h', 'a', 'o', ',', ' ', 'K', 'M', 'A'};
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Bai1Applet().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        if (buf[ISO7816.OFFSET_CLA] != CLA_BAI1) {
            ISOException.throwIt(ISO7816.SW_CLA_NOT_SUPPORTED);
        }

        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_XIN_CHAO:
                // lenh nay khong dung P1, P2
                if (Util.getShort(buf, ISO7816.OFFSET_P1) != 0) {
                    ISOException.throwIt(ISO7816.SW_INCORRECT_P1P2);
                }
                Util.arrayCopyNonAtomic(loiChao, (short) 0, buf, (short) 0, HELLO_MESSAGE_LENGTH);
                apdu.setOutgoingAndSend((short) 0, HELLO_MESSAGE_LENGTH);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}
