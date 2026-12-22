package javacard.framework;

public final class APDU {
    public static final byte STATE_INITIAL = 0;
    public static final byte STATE_PARTIAL_INCOMING = 1;
    public static final byte STATE_FULL_INCOMING = 2;
    public static final byte STATE_OUTGOING = 3;

    private byte[] buffer;
    private short outgoingLen;
    private short outgoingOff;

    public APDU(byte[] b) {
        this.buffer = b;
    }

    public byte[] getBuffer() {
        return buffer;
    }

    public short getOutgoingLength() {
        return outgoingLen;
    }

    public short getOutgoingOffset() {
        return outgoingOff;
    }

    public short setIncomingAndReceive() {
        return (short)(buffer[4] & 0xFF);
    }

    public short receiveBytes(short bOff) {
        return 0;
    }

    public short setOutgoing() {
        if (buffer != null && buffer.length >= 5) {
            short le = (short)(buffer[4] & 0xFF);
            return (le == 0) ? (short)256 : le;
        }
        return 256;
    }

    public void setOutgoingLength(short len) {
        this.outgoingLen = len;
    }

    public void sendBytes(short bOff, short len) {
        this.outgoingOff = bOff;
        this.outgoingLen = len;
    }

    public void sendBytesLong(byte[] outData, short bOff, short len) {
        this.outgoingOff = bOff;
        this.outgoingLen = len;
    }

    public void setOutgoingAndSend(short bOff, short len) {
        this.outgoingOff = bOff;
        this.outgoingLen = len;
    }
}
