package com.winlator.xserver.requests;

import static com.winlator.xserver.Keyboard.KEYSYMS_PER_KEYCODE;
import static com.winlator.xserver.XClientRequestHandler.RESPONSE_CODE_SUCCESS;

import com.winlator.xconnector.XInputStream;
import com.winlator.xconnector.XOutputStream;
import com.winlator.xconnector.XStreamLock;
import com.winlator.xserver.Keyboard;
import com.winlator.xserver.XClient;
import com.winlator.xserver.XKeycode;
import com.winlator.xserver.errors.BadValue;
import com.winlator.xserver.errors.XRequestError;

import java.io.IOException;

public abstract class KeyboardRequests {
    private static final byte KEYCODES_PER_MODIFIER = 2;
    private static final byte[] MODIFIER_MAPPING = {
        XKeycode.KEY_SHIFT_L.id, XKeycode.KEY_SHIFT_R.id,
        XKeycode.KEY_CAPS_LOCK.id, 0,
        XKeycode.KEY_CTRL_L.id, XKeycode.KEY_CTRL_R.id,
        XKeycode.KEY_ALT_L.id, XKeycode.KEY_ALT_R.id,
        XKeycode.KEY_NUM_LOCK.id, 0,
        0, 0,
        0, 0,
        0, 0
    };

    static int[] getKeyboardMappingKeysyms(Keyboard keyboard, int firstKeycode, int count) throws BadValue {
        if (firstKeycode < Keyboard.MIN_KEYCODE || count < 0 || firstKeycode + count - 1 > Keyboard.MAX_KEYCODE) {
            throw new BadValue(firstKeycode);
        }

        int totalKeysyms = count * KEYSYMS_PER_KEYCODE;
        int start = (firstKeycode - Keyboard.MIN_KEYCODE) * KEYSYMS_PER_KEYCODE;
        int[] result = new int[totalKeysyms];
        System.arraycopy(keyboard.keysyms, start, result, 0, totalKeysyms);
        return result;
    }

    public static void getKeyboardMapping(XClient client, XInputStream inputStream, XOutputStream outputStream) throws IOException, XRequestError {
        int firstKeycode = inputStream.readUnsignedByte();
        int count = inputStream.readUnsignedByte();
        inputStream.skip(2);

        int[] mappedKeysyms = getKeyboardMappingKeysyms(client.xServer.keyboard, firstKeycode, count);
        try (XStreamLock lock = outputStream.lock()) {
            outputStream.writeByte(RESPONSE_CODE_SUCCESS);
            outputStream.writeByte(KEYSYMS_PER_KEYCODE);
            outputStream.writeShort(client.getSequenceNumber());
            outputStream.writeInt(mappedKeysyms.length);
            outputStream.writePad(24);

            for (int keysym : mappedKeysyms) {
                outputStream.writeInt(keysym);
            }
        }
    }

    public static void getModifierMapping(XClient client, XInputStream inputStream, XOutputStream outputStream) throws IOException, XRequestError {
        try (XStreamLock lock = outputStream.lock()) {
            outputStream.writeByte(RESPONSE_CODE_SUCCESS);
            outputStream.writeByte(KEYCODES_PER_MODIFIER);
            outputStream.writeShort(client.getSequenceNumber());
            outputStream.writeInt(MODIFIER_MAPPING.length / 4);
            outputStream.writePad(24);
            outputStream.write(MODIFIER_MAPPING);
        }
    }
}