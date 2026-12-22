package bai2_Object;

import javacard.framework.*;

/**
 * Vi du 2.3: so sanh doi tuong lien tuc va doi tuong tam thoi.
 * AID: 11 22 33 44 55 02 01
 */
public class Applet1 extends Applet {

    // ma lenh INS
    final static byte INS_SEND   = (byte) 0x00;
    final static byte INS_UPDATE = (byte) 0x01;

    private byte[] buffer, buffer1, buffer2;
    private byte x;

    private Applet1() {
        // doi tuong lien tuc, nam trong EEPROM
        buffer = new byte[2];
        // doi tuong tam thoi, nam trong RAM
        buffer1 = JCSystem.makeTransientByteArray((short) 2, JCSystem.CLEAR_ON_DESELECT);
        buffer2 = JCSystem.makeTransientByteArray((short) 2, JCSystem.CLEAR_ON_RESET);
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
            case INS_SEND:
                // gui lan luot x, buffer, buffer1, buffer2 len may chu
                apdu.setOutgoing();
                apdu.setOutgoingLength((short) 7);
                buf[0] = x;
                apdu.sendBytes((short) 0, (short) 1);
                apdu.sendBytesLong(buffer, (short) 0, (short) 2);
                apdu.sendBytesLong(buffer1, (short) 0, (short) 2);
                apdu.sendBytesLong(buffer2, (short) 0, (short) 2);
                break;
            case INS_UPDATE:
                x = 9;
                buffer[0] = 0x01;
                buffer[1] = 0x02;
                buffer1[0] = 0x03;
                buffer1[1] = 0x04;
                buffer2[0] = 0x05;
                buffer2[1] = 0x06;
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}
