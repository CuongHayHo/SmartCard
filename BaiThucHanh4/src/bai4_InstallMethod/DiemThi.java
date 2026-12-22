package bai4_InstallMethod;

import javacard.framework.*;

/**
 * Bai tap 4.5: luu diem thi cua sinh vien.
 * AID trong file CAP: 11 22 33 44 55 04 03
 * Khi cai dat: AID = 44 49 45 4D 5F 54 48 49 (DIEM_THI), tham so = 53 56 30 31 09
 */
public class DiemThi extends Applet {

    // du lieu: mot hoac nhieu cap [ID mon, diem]
    final static byte INS_NHAP = (byte) 0x00;
    final static byte INS_IN   = (byte) 0x01;
    // du lieu: ID mon, diem moi
    final static byte INS_SUA  = (byte) 0x02;
    // du lieu: ID mon
    final static byte INS_XOA  = (byte) 0x03;
    // in ID sinh vien va so mon thi, de kiem tra tham so cai dat
    final static byte INS_THONG_TIN = (byte) 0x04;

    final static byte SV_ID_LENGTH = (byte) 0x04;
    final static byte DIEM_MAX = (byte) 10;

    private byte[] sinhVien;
    private byte soLuongMonThi;

    // ID mon 1, diem 1, ID mon 2, diem 2, ...
    private byte[] diemThi;
    // so byte da dung trong diemThi
    private short len;

    private DiemThi(byte[] bArray, short bOffset, byte bLength) {
        // bArray: [do dai][AID] [do dai][thong tin dieu khien] [do dai][ID sinh vien, so mon thi]
        byte iLen = bArray[bOffset];
        short aidOffset = (short) (bOffset + 1);
        bOffset = (short) (bOffset + iLen + 1);
        short cLen = (short) (bArray[bOffset] & 0xFF);
        bOffset = (short) (bOffset + cLen + 1);
        byte aLen = bArray[bOffset];
        bOffset = (short) (bOffset + 1);

        // gia tri mac dinh cua de bai
        sinhVien = new byte[] {'S', 'V', '0', '1'};
        soLuongMonThi = (byte) 0x09;

        if (aLen != 0) {
            if (aLen != (byte) (SV_ID_LENGTH + 1)) {
                ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
            }
            Util.arrayCopy(bArray, bOffset, sinhVien, (short) 0, SV_ID_LENGTH);
            soLuongMonThi = bArray[(short) (bOffset + SV_ID_LENGTH)];
        }
        if (soLuongMonThi <= 0) {
            ISOException.throwIt(ISO7816.SW_WRONG_DATA);
        }
        diemThi = new byte[(short) (2 * soLuongMonThi)];

        if (iLen == 0) {
            register();
        } else {
            register(bArray, aidOffset, iLen);
        }
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new DiemThi(bArray, bOffset, bLength);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_NHAP:
                nhapDiem(buf, nhanDuLieu(apdu, buf));
                inDiem(apdu);
                break;
            case INS_IN:
                inDiem(apdu);
                break;
            case INS_SUA:
                suaDiem(buf, nhanDuLieu(apdu, buf));
                inDiem(apdu);
                break;
            case INS_XOA:
                xoaDiem(buf, nhanDuLieu(apdu, buf));
                inDiem(apdu);
                break;
            case INS_THONG_TIN:
                Util.arrayCopyNonAtomic(sinhVien, (short) 0, buf, (short) 0, SV_ID_LENGTH);
                buf[SV_ID_LENGTH] = soLuongMonThi;
                apdu.setOutgoingAndSend((short) 0, (short) (SV_ID_LENGTH + 1));
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    private short nhanDuLieu(APDU apdu, byte[] buf) {
        short lc = (short) (buf[ISO7816.OFFSET_LC] & 0xFF);
        if (lc == 0 || lc > (short) (buf.length - ISO7816.OFFSET_CDATA)) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }
        short n = apdu.setIncomingAndReceive();
        short daNhan = n;
        while (n > 0 && daNhan < lc) {
            n = apdu.receiveBytes((short) (ISO7816.OFFSET_CDATA + daNhan));
            daNhan += n;
        }
        if (daNhan != lc) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }
        return lc;
    }

    private void nhapDiem(byte[] buf, short lc) {
        if ((short) (lc % 2) != 0) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }
        // kiem tra het cac cap roi moi ghi, mot cap sai thi bo ca lenh
        for (short i = 0; i < lc; i += 2) {
            short viTri = (short) (ISO7816.OFFSET_CDATA + i);
            byte id = buf[viTri];
            if (!diemHopLe(buf[(short) (viTri + 1)])
                    || timMon(diemThi, (short) 0, len, id) >= 0
                    || timMon(buf, ISO7816.OFFSET_CDATA, i, id) >= 0) {
                ISOException.throwIt(ISO7816.SW_WRONG_DATA);
            }
        }
        if ((short) (len + lc) > diemThi.length) {
            ISOException.throwIt(ISO7816.SW_FILE_FULL);
        }
        // chep xong moi tang bien len de khong hong du lieu cu neu mat dien
        Util.arrayCopyNonAtomic(buf, ISO7816.OFFSET_CDATA, diemThi, len, lc);
        len += lc;
    }

    private void suaDiem(byte[] buf, short lc) {
        if (lc != 2) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }
        byte diem = buf[(short) (ISO7816.OFFSET_CDATA + 1)];
        if (!diemHopLe(diem)) {
            ISOException.throwIt(ISO7816.SW_WRONG_DATA);
        }
        short viTri = timMonBatBuoc(buf[ISO7816.OFFSET_CDATA]);
        diemThi[(short) (viTri + 1)] = diem;
    }

    private void xoaDiem(byte[] buf, short lc) {
        if (lc != 1) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }
        short viTri = timMonBatBuoc(buf[ISO7816.OFFSET_CDATA]);
        short sau = (short) (viTri + 2);

        JCSystem.beginTransaction();
        // don cac mon phia sau len, xoa cap thua o cuoi
        Util.arrayCopy(diemThi, sau, diemThi, viTri, (short) (len - sau));
        len -= 2;
        Util.setShort(diemThi, len, (short) 0);
        JCSystem.commitTransaction();
    }

    private void inDiem(APDU apdu) {
        apdu.setOutgoing();
        apdu.setOutgoingLength(len);
        apdu.sendBytesLong(diemThi, (short) 0, len);
    }

    // tim ID mon trong mang tu vi tri 'dau', trong 'doDai' byte
    // tra ve chi so byte cua ID, -1 neu khong co
    private short timMon(byte[] mang, short dau, short doDai, byte id) {
        short cuoi = (short) (dau + doDai);
        for (short i = dau; i < cuoi; i += 2) {
            if (mang[i] == id) {
                return i;
            }
        }
        return (short) -1;
    }

    private short timMonBatBuoc(byte id) {
        short viTri = timMon(diemThi, (short) 0, len, id);
        if (viTri < 0) {
            ISOException.throwIt(ISO7816.SW_RECORD_NOT_FOUND);
        }
        return viTri;
    }

    private boolean diemHopLe(byte diem) {
        return diem >= 0 && diem <= DIEM_MAX;
    }
}
