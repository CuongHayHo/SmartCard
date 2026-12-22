package bai6_Crypto;

import javacard.framework.*;
import javacard.security.*;

/**
 * Vi du 6.4: tao 10 byte ngau nhien.
 * AID: 11 22 33 44 55 06 05
 */
public class Applet5_Random extends Applet {

    final static short RAN_LEN = (short) 10;

    private byte[] seed;
    private RandomData ranData;

    private Applet5_Random() {
        ranData = RandomData.getInstance(RandomData.ALG_PSEUDO_RANDOM);
        // dat seed mot lan luc cai dat, moi lan sinh cho ket qua khac nhau
        seed = new byte[] {0x01, 0x02, 0x03};
        ranData.setSeed(seed, (short) 0, (short) seed.length);
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet5_Random().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                ranData.generateData(buf, (short) 0, RAN_LEN);
                apdu.setOutgoingAndSend((short) 0, RAN_LEN);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}
