package bai6_Crypto;

import javacard.framework.*;
import javacard.security.*;

/**
 * Vi du 6.1: tom luoc thong diep bang SHA-1.
 * AID: 11 22 33 44 55 06 01
 */
public class Applet1 extends Applet {

    private MessageDigest sha;
    private byte[] m1, m2, m3;

    private Applet1() {
        sha = MessageDigest.getInstance(MessageDigest.ALG_SHA, false);
        m1 = new byte[] {0x01, 0x02};
        m2 = new byte[] {0x03, 0x04, 0x05};
        m3 = new byte[] {0x06, 0x07};
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet1().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                // bam m1, m2, m3 noi tiep nhau, ket qua 20 byte ghi vao buf
                sha.update(m1, (short) 0, (short) m1.length);
                sha.update(m2, (short) 0, (short) m2.length);
                short ret = sha.doFinal(m3, (short) 0, (short) m3.length, buf, (short) 0);
                apdu.setOutgoingAndSend((short) 0, ret);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}
