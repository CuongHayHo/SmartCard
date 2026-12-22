package bai6_Crypto;

import javacard.framework.*;
import javacard.security.*;
import javacardx.crypto.Cipher;

/**
 * Vi du 6.3: ma hoa va giai ma AES 128 bit, che do ECB, khong padding.
 * AID: 11 22 33 44 55 06 04
 */
public class Applet4_Cipher extends Applet {

    private static final byte INS_ENCRYPT = (byte) 0x00;
    private static final byte INS_DECRYPT = (byte) 0x01;

    private byte[] in, enc_buffer, keyData;
    private AESKey aesKey;
    private Cipher cipher;
    private short keyLen;

    private Applet4_Cipher() {
        keyLen = (short) (KeyBuilder.LENGTH_AES_128 / 8);
        in = new byte[keyLen];
        keyData = new byte[keyLen];
        // giu ban ma de lenh giai ma dung lai
        enc_buffer = new byte[keyLen];

        // ban ro 01..10, khoa 00..0F
        for (short i = 0; i < keyLen; i++) {
            keyData[i] = (byte) i;
            in[i] = (byte) (i + 1);
        }

        cipher = Cipher.getInstance(Cipher.ALG_AES_BLOCK_128_ECB_NOPAD, false);
        aesKey = (AESKey) KeyBuilder.buildKey(KeyBuilder.TYPE_AES, KeyBuilder.LENGTH_AES_128, false);
        aesKey.setKey(keyData, (short) 0);
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet4_Cipher().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_ENCRYPT:
                cipher.init(aesKey, Cipher.MODE_ENCRYPT);
                cipher.doFinal(in, (short) 0, keyLen, enc_buffer, (short) 0);
                Util.arrayCopyNonAtomic(enc_buffer, (short) 0, buf, (short) 0, keyLen);
                apdu.setOutgoingAndSend((short) 0, keyLen);
                break;
            case INS_DECRYPT:
                cipher.init(aesKey, Cipher.MODE_DECRYPT);
                cipher.doFinal(enc_buffer, (short) 0, keyLen, buf, (short) 0);
                apdu.setOutgoingAndSend((short) 0, keyLen);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}
