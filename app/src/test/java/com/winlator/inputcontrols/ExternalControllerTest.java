package com.winlator.inputcontrols;

import android.view.InputDevice;

import org.junit.Test;
import static org.junit.Assert.*;

// Goal: verify alphabetic keyboards with a stray SOURCE_JOYSTICK bit are rejected while
// real gamepads, non-alphabetic joysticks, and existing uinput/virtual filters stay intact.
// Method: exercise ExternalController.isGameController over representative source/keyboard combos.
public class ExternalControllerTest {
    @Test public void alphabeticKeyboardWithJoystickSourceIsNotController() {
        int sources = InputDevice.SOURCE_KEYBOARD | InputDevice.SOURCE_JOYSTICK;
        assertFalse(ExternalController.isGameController(
                "Keychron Q11", false, sources, InputDevice.KEYBOARD_TYPE_ALPHABETIC));
    }

    @Test public void gamepadSourceIsAcceptedEvenWithAlphabeticKeyboardFlag() {
        int sources = InputDevice.SOURCE_GAMEPAD | InputDevice.SOURCE_JOYSTICK;
        assertTrue(ExternalController.isGameController(
                "DualSense Wireless Controller", false, sources, InputDevice.KEYBOARD_TYPE_NONE));
        assertTrue(ExternalController.isGameController(
                "Gamepad With Chatpad", false, sources, InputDevice.KEYBOARD_TYPE_ALPHABETIC));
    }

    @Test public void pureJoystickWithoutAlphabeticKeyboardIsAccepted() {
        assertTrue(ExternalController.isGameController(
                "USB Flight Stick", false, InputDevice.SOURCE_JOYSTICK,
                InputDevice.KEYBOARD_TYPE_NONE));
        assertTrue(ExternalController.isGameController(
                "Generic Joystick", false, InputDevice.SOURCE_JOYSTICK,
                InputDevice.KEYBOARD_TYPE_NON_ALPHABETIC));
    }

    @Test public void virtualAndFingerprintDevicesAreRejected() {
        int gamepad = InputDevice.SOURCE_GAMEPAD | InputDevice.SOURCE_JOYSTICK;
        assertFalse(ExternalController.isGameController(
                "Virtual Gamepad", true, gamepad, InputDevice.KEYBOARD_TYPE_NONE));
        assertFalse(ExternalController.isGameController(
                "uinput-fpc", false, gamepad, InputDevice.KEYBOARD_TYPE_NONE));
        assertFalse(ExternalController.isGameController(
                "Goodix_FP", false, gamepad, InputDevice.KEYBOARD_TYPE_NONE));
        assertFalse(ExternalController.isGameController(
                "uinput-sensor", false, gamepad, InputDevice.KEYBOARD_TYPE_NONE));
    }

    @Test public void nullDevicePlainKeyboardAndMouseAreRejected() {
        assertFalse(ExternalController.isGameController(null));
        assertFalse(ExternalController.isGameController(
                null, false, InputDevice.SOURCE_KEYBOARD, InputDevice.KEYBOARD_TYPE_ALPHABETIC));
        assertFalse(ExternalController.isGameController(
                "USB Mouse", false, InputDevice.SOURCE_MOUSE, InputDevice.KEYBOARD_TYPE_NONE));
    }
}
