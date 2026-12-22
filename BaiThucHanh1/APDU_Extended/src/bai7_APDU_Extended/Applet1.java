package bai7_APDU_Extended;

import javacard.framework.*;
import javacardx.apdu.ExtendedLength;

/**
 * Vi du 1.2: nhan va gui lai du lieu dai toi 1024 byte.
 * AID: 11 22 33 44 55 07 01
 */
public class Applet1 extends Applet implements ExtendedLength {

    private final static short MAX_SIZE = (short) 1024;
    private final static byte INS_NHAP = (byte) 0x01;
    private final static byte INS_XUAT = (byte) 0x02;

    private byte[] temp;
    // so byte dang luu trong temp
    private short dataLen;

    private Applet1() {
        temp = new byte[MAX_SIZE];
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
            case INS_NHAP:
                nhap(apdu, buf);
                break;
            case INS_XUAT:
                apdu.setOutgoing();
                apdu.setOutgoingLength(dataLen);
                apdu.sendBytesLong(temp, (short) 0, dataLen);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    private void nhap(APDU apdu, byte[] buf) {
        short recvLen = apdu.setIncomingAndReceive();
        short len = apdu.getIncomingLength();
        if (len > MAX_SIZE) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }

        // vi tri bat dau cua du lieu: 5 voi APDU ngan, 7 voi APDU dai
        short dataOffset = apdu.getOffsetCdata();
        short pointer = 0;
        // nhan tung phan du lieu va chep tiep vao temp
        while (recvLen > 0) {
            Util.arrayCopy(buf, dataOffset, temp, pointer, recvLen);
            pointer += recvLen;
            recvLen = apdu.receiveBytes(dataOffset);
        }
        dataLen = len;
    }
}
