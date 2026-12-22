package bai3_Transaction;

import javacard.framework.*;

/**
 * Vi du 3.2: chep buffer1 sang buffer2, huy giao dich khi i = 5.
 * AID: 11 22 33 44 55 03 01
 */
public class Applet1 extends Applet {

    // ma lenh INS
    final static byte INS_TRANSACTION = (byte) 0x00;
    final static byte INS_SEND        = (byte) 0x01;

    final static short LEN = (short) 10;

    private byte[] buffer1, buffer2;

    private Applet1() {
        buffer1 = new byte[LEN];
        buffer2 = new byte[LEN];
        for (short i = 0; i < LEN; i++) {
            buffer1[i] = (byte) i;
        }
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
            case INS_TRANSACTION:
                JCSystem.beginTransaction();
                for (short i = 0; i < LEN; i++) {
                    buffer2[i] = buffer1[i];
                    if (i == 5) {
                        // buffer2[0..5] tro ve gia tri truoc giao dich
                        JCSystem.abortTransaction();
                        // giao dich moi cho cac phan tu con lai
                        JCSystem.beginTransaction();
                    }
                }
                JCSystem.commitTransaction();
                break;
            case INS_SEND:
                apdu.setOutgoing();
                apdu.setOutgoingLength(LEN);
                apdu.sendBytesLong(buffer2, (short) 0, LEN);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}
