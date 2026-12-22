package slavePack;

import javacard.framework.*;
import masterPack.masterInterface;

/**
 * Applet khach, dung cac phuong thuc do masterApp chia se.
 * AID: 11 22 33 44 55 05 01 01
 */
public class slaveApp extends Applet {

    // lay mang cua masterApp qua bo dem APDU
    final static byte INS_GET_ARRAY = (byte) 0x00;
    // thu truyen mang rieng cua slaveApp, se bi tuong lua chan
    final static byte INS_MANG_RIENG = (byte) 0x01;
    // kich ban 1: goi tinhDiem voi tham so kieu co ban
    final static byte INS_TINH_DIEM = (byte) 0x02;

    // AID cua masterApp
    private byte[] serverAID;
    private byte[] array;

    private slaveApp() {
        serverAID = new byte[] {0x11, 0x22, 0x33, 0x44, 0x55, 0x05, 0x00, 0x00};
        array = new byte[5];
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new slaveApp().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        short len;
        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_GET_ARRAY:
                // bo dem APDU la mang toan cuc nen masterApp ghi vao duoc
                len = laySIO().getArray(buf);
                apdu.setOutgoingAndSend((short) 0, len);
                break;
            case INS_MANG_RIENG:
                // array thuoc slaveApp nen masterApp khong ghi vao duoc, the tra 6F00
                len = laySIO().getArray(array);
                Util.arrayCopy(array, (short) 0, buf, (short) 0, len);
                apdu.setOutgoingAndSend((short) 0, len);
                break;
            case INS_TINH_DIEM:
                byte diemToan = (byte) 0x08;
                byte diemVan = (byte) 0x09;
                buf[0] = laySIO().tinhDiem(diemToan, diemVan);
                apdu.setOutgoingAndSend((short) 0, (short) 1);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    private masterInterface laySIO() {
        AID masterAID = JCSystem.lookupAID(serverAID, (short) 0, (byte) serverAID.length);
        // masterApp chua cai tren the
        if (masterAID == null) {
            ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
        }
        masterInterface sio = (masterInterface)
                JCSystem.getAppletShareableInterfaceObject(masterAID, (byte) 0x00);
        // masterApp tu choi chia se
        if (sio == null) {
            ISOException.throwIt(ISO7816.SW_SECURITY_STATUS_NOT_SATISFIED);
        }
        return sio;
    }
}
