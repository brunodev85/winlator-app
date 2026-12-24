package com.winlator.widget;

import android.view.KeyEvent;

import com.winlator.inputcontrols.Binding;
import com.winlator.inputcontrols.ExternalController;
import com.winlator.inputcontrols.ExternalControllerBinding;

import org.junit.Test;

import static org.junit.Assert.*;

// Goal: verify InputControlsView.hasMotionBindings intercepts GenericMotionEvents only when
// the controller profile binds at least one stick axis, hat direction, or trigger to an action.
// Method: build ExternalController instances with button-only, NONE, stick, trigger, and hat
// bindings and check InputControlsView.hasMotionBindings.
public class InputControlsMotionBindingsTest {
    private static ExternalController controllerWith(int keyCode, Binding binding) {
        ExternalController controller = new ExternalController();
        ExternalControllerBinding entry = new ExternalControllerBinding();
        entry.setKeyCode(keyCode);
        entry.setBinding(binding);
        controller.addControllerBinding(entry);
        return controller;
    }

    @Test public void nullEmptyAndButtonOnlyControllersReturnFalse() {
        assertFalse(InputControlsView.hasMotionBindings(null));
        assertFalse(InputControlsView.hasMotionBindings(new ExternalController()));
        assertFalse(InputControlsView.hasMotionBindings(
                controllerWith(KeyEvent.KEYCODE_BUTTON_A, Binding.KEY_SPACE)));
        assertFalse(InputControlsView.hasMotionBindings(
                controllerWith(ExternalControllerBinding.AXIS_Z_POSITIVE, Binding.NONE)));
    }

    @Test public void stickTriggerAndHatBindingsReturnTrue() {
        assertTrue(InputControlsView.hasMotionBindings(
                controllerWith(ExternalControllerBinding.AXIS_Z_POSITIVE, Binding.MOUSE_MOVE_RIGHT)));
        assertTrue(InputControlsView.hasMotionBindings(
                controllerWith(ExternalControllerBinding.AXIS_RZ_NEGATIVE, Binding.MOUSE_MOVE_DOWN)));
        assertTrue(InputControlsView.hasMotionBindings(
                controllerWith(KeyEvent.KEYCODE_BUTTON_L2, Binding.MOUSE_RIGHT_BUTTON)));
        assertTrue(InputControlsView.hasMotionBindings(
                controllerWith(KeyEvent.KEYCODE_BUTTON_R2, Binding.MOUSE_LEFT_BUTTON)));
        assertTrue(InputControlsView.hasMotionBindings(
                controllerWith(KeyEvent.KEYCODE_DPAD_UP, Binding.KEY_W)));
        assertTrue(InputControlsView.hasMotionBindings(
                controllerWith(KeyEvent.KEYCODE_DPAD_DOWN, Binding.KEY_S)));
        assertTrue(InputControlsView.hasMotionBindings(
                controllerWith(KeyEvent.KEYCODE_DPAD_LEFT, Binding.KEY_A)));
        assertTrue(InputControlsView.hasMotionBindings(
                controllerWith(KeyEvent.KEYCODE_DPAD_RIGHT, Binding.KEY_D)));
    }
}
