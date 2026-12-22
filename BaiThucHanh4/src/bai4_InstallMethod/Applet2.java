package bai4_InstallMethod;

import javacard.framework.*;

/**
 * Vi du 4.4: doc AID, ID sinh vien va so mon thi tu tham so cai dat.
 * AID trong file CAP: 11 22 33 44 55 04 02
 * Khi cai dat: AID = 44 49 45 4D 5F 54 48 49 (DIEM_THI), tham so = 53 56 30 31 09
 */
public class Applet2 extends Applet {

    final static byte SV_ID_LENGTH = (byte) 0x04;

    private byte[] sinhVien;
    private byte soLuongMonThi;

    private Applet2(byte[] bArray, short bOffset, byte bLength) {
        byte iLen = bArray[bOffset]; // do dai AID
        short aidOffset = (short) (bOffset + 1);

        bOffset = (short) (bOffset + iLen + 1);
        short cLen = (short) (bArray[bOffset] & 0xFF); // do dai thong tin dieu khien
        bOffset = (short) (bOffset + cLen + 1);
        byte aLen = bArray[bOffset]; // do dai du lieu applet
        bOffset = (short) (bOffset + 1);

        // gia tri mac dinh khi khong co tham so cai dat
        sinhVien = new byte[] {'S', 'V', '0', '1'};
        soLuongMonThi = (byte) 0x09;

        if (aLen != 0) {
            if (aLen != (byte) (SV_ID_LENGTH + 1)) {
                ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
            }
            Util.arrayCopy(bArray, bOffset, sinhVien, (short) 0, SV_ID_LENGTH);
            soLuongMonThi = bArray[(short) (bOffset + SV_ID_LENGTH)];
        }

        if (iLen == 0) {
            // dung AID mac dinh trong file CAP
            register();
        } else {
            register(bArray, aidOffset, iLen);
        }
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet2(bArray, bOffset, bLength);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                // in ra ID cua sinh vien va so luong mon thi
                apdu.setOutgoing();
                apdu.setOutgoingLength((short) (SV_ID_LENGTH + 1));
                apdu.sendBytesLong(sinhVien, (short) 0, SV_ID_LENGTH);
                buf[0] = soLuongMonThi;
                apdu.sendBytes((short) 0, (short) 1);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}
