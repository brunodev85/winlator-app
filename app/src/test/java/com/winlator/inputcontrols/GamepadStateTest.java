package com.winlator.inputcontrols;

import org.junit.Test;

import static org.junit.Assert.*;

// Goal: verify GamepadState.isPressed reports analog-only triggers (e.g. Xbox Bluetooth
// controllers) past TRIGGER_PRESSED_THRESHOLD without breaking digital trigger or button bits.
// Method: mutate triggerL/triggerR and setPressed on GamepadState across threshold boundaries.
public class GamepadStateTest {
    @Test public void analogTriggersReportPressedPastThreshold() {
        GamepadState state = new GamepadState();
        assertFalse(state.isPressed(ExternalController.IDX_BUTTON_L2));
        assertFalse(state.isPressed(ExternalController.IDX_BUTTON_R2));

        state.triggerL = 0.15f;
        state.triggerR = 0.15f;
        assertFalse(state.isPressed(ExternalController.IDX_BUTTON_L2));
        assertFalse(state.isPressed(ExternalController.IDX_BUTTON_R2));

        state.triggerL = 0.16f;
        assertTrue(state.isPressed(ExternalController.IDX_BUTTON_L2));
        assertFalse(state.isPressed(ExternalController.IDX_BUTTON_R2));

        state.triggerL = 0.0f;
        state.triggerR = 0.5f;
        assertFalse(state.isPressed(ExternalController.IDX_BUTTON_L2));
        assertTrue(state.isPressed(ExternalController.IDX_BUTTON_R2));
    }

    @Test public void digitalTriggersAndOtherButtonsUseButtonBitmask() {
        GamepadState state = new GamepadState();
        state.setPressed(ExternalController.IDX_BUTTON_L2, true);
        assertTrue(state.isPressed(ExternalController.IDX_BUTTON_L2));
        assertEquals(1.0f, state.triggerL, 0.0f);

        state.setPressed(ExternalController.IDX_BUTTON_L2, false);
        assertFalse(state.isPressed(ExternalController.IDX_BUTTON_L2));
        assertEquals(0.0f, state.triggerL, 0.0f);

        state.setPressed(ExternalController.IDX_BUTTON_A, true);
        assertTrue(state.isPressed(ExternalController.IDX_BUTTON_A));
        assertFalse(state.isPressed(ExternalController.IDX_BUTTON_B));
    }
}
