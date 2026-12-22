package javacard.framework;

public abstract class Applet {
    public static boolean MOCK_SELECTING_APPLET = false;

    protected Applet() {}

    public static void install(byte[] bArray, short bOffset, byte bLength) {}

    public abstract void process(APDU apdu) throws ISOException;

    public boolean select() {
        return true;
    }

    public void deselect() {}

    protected final void register() {}

    protected final void register(byte[] bArray, short bOffset, byte bLength) {}

    protected final boolean selectingApplet() {
        return MOCK_SELECTING_APPLET;
    }

    public Shareable getShareableInterfaceObject(AID clientAID, byte parameter) {
        return null;
    }
}
