package masterPack;

import javacard.framework.*;

/**
 * Applet chu, cung cap doi tuong chia se (SIO).
 * AID: 11 22 33 44 55 05 00 00
 */
public class masterApp extends Applet implements masterInterface {

    private byte[] testArray;

    private masterApp() {
        testArray = new byte[] {0x01, 0x02, 0x03, 0x04, 0x05};
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new masterApp().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }
        // masterApp chi phuc vu qua SIO, lenh 00 khong lam gi
        if (apdu.getBuffer()[ISO7816.OFFSET_INS] != (byte) 0x00) {
            ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    // JCRE goi khi co applet khac xin SIO
    public Shareable getShareableInterfaceObject(AID clientAID, byte parameter) {
        // chi chia se khi parameter = 0
        if (parameter != (byte) 0x00) {
            return null;
        }
        return this;
    }

    public short getArray(byte[] buf) {
        short len = (short) testArray.length;
        Util.arrayCopy(testArray, (short) 0, buf, (short) 0, len);
        return len;
    }

    public byte tinhDiem(byte diemToan, byte diemVan) {
        return (byte) ((short) (6 * diemToan + 4 * diemVan) / 10);
    }
}
