package bai2_Object;

import javacard.framework.*;

/**
 * Bai tap 1: xac thuc ma PIN, dem so lan nhap sai lien tiep.
 * AID: 11 22 33 44 55 02 02
 */
public class XacThucPIN extends Applet {

    // du lieu gui len la ma PIN
    final static byte INS_XAC_THUC = (byte) 0x00;
    // tra ve 1 byte so lan nhap sai
    final static byte INS_SO_LAN_SAI = (byte) 0x01;

    final static short SW_SAI_PIN = (short) 0x6300;

    private byte[] pin;

    // Nam trong EEPROM nen rut the hay reset van con. Neu de trong RAM
    // thi reset the la bien ve 0, mat so lan nhap sai.
    private byte wrongTryCounter;

    private XacThucPIN() {
        pin = new byte[] {'1', '2', '3', '4'};
        wrongTryCounter = 0;
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new XacThucPIN().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_XAC_THUC:
                xacThuc(apdu, buf);
                break;
            case INS_SO_LAN_SAI:
                buf[0] = wrongTryCounter;
                apdu.setOutgoingAndSend((short) 0, (short) 1);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    private void xacThuc(APDU apdu, byte[] buf) {
        short len = (short) pin.length;
        // sai do dai thi khong can nhan du lieu nua
        boolean dung = (buf[ISO7816.OFFSET_LC] & 0xFF) == len
                && apdu.setIncomingAndReceive() == len
                && Util.arrayCompare(buf, ISO7816.OFFSET_CDATA, pin, (short) 0, len) == 0;

        if (dung) {
            wrongTryCounter = 0;
            return;
        }
        // chan o 127 de bien byte khong bi tran thanh so am
        if (wrongTryCounter < 127) {
            wrongTryCounter++;
        }
        ISOException.throwIt(SW_SAI_PIN);
    }
}
