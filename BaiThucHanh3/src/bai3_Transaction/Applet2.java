package bai3_Transaction;

import javacard.framework.*;

/**
 * Vi du 3.3: bien cuc bo va doi tuong tam thoi trong giao dich bi huy.
 * AID: 11 22 33 44 55 03 02
 */
public class Applet2 extends Applet {

    // buffer1 o EEPROM, buffer2 o RAM
    private byte[] buffer1, buffer2;

    private Applet2() {
        buffer1 = new byte[3];
        buffer2 = JCSystem.makeTransientByteArray((short) 3, JCSystem.CLEAR_ON_RESET);
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet2().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                byte a_local = 0;

                JCSystem.beginTransaction();
                for (byte i = 0; i < 3; i++) {
                    buffer1[i] = (byte) (i + 1);
                    buffer2[i] = (byte) (2 * (i + 1));
                }
                a_local = 1;
                JCSystem.abortTransaction();

                // chi buffer1 ve gia tri cu, buffer2 va a_local giu gia tri moi
                apdu.setOutgoing();
                apdu.setOutgoingLength((short) 7);
                apdu.sendBytesLong(buffer1, (short) 0, (short) 3);
                apdu.sendBytesLong(buffer2, (short) 0, (short) 3);
                buf[0] = a_local;
                apdu.sendBytes((short) 0, (short) 1);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}
