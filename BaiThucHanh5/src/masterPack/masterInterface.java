package masterPack;

import javacard.framework.Shareable;

/**
 * Cac phuong thuc masterApp chia se cho applet o package khac.
 */
public interface masterInterface extends Shareable {

    // chep mang cua masterApp vao array, tra ve so byte
    public short getArray(byte[] array);

    // diem trung binh: Toan he so 6, Van he so 4
    public byte tinhDiem(byte diemToan, byte diemVan);
}
