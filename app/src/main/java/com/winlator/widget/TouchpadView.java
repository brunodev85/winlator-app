package com.winlator.widget;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.winlator.core.AppUtils;
import com.winlator.core.Callback;
import com.winlator.math.Mathf;
import com.winlator.math.XForm;
import com.winlator.renderer.GLRenderer;
import com.winlator.renderer.ViewTransformation;
import com.winlator.winhandler.MouseEventFlags;
import com.winlator.winhandler.WinHandler;
import com.winlator.xserver.Keyboard;
import com.winlator.xserver.Pointer;
import com.winlator.xserver.XKeycode;
import com.winlator.xserver.XLock;
import com.winlator.xserver.XServer;

public class TouchpadView extends View implements View.OnCapturedPointerListener {
    private static final byte MAX_FINGERS = 4;
    private static final short MAX_TWO_FINGERS_SCROLL_DISTANCE = 350;
    public static final byte MAX_TAP_TRAVEL_DISTANCE = 10;
    public static final short MAX_TAP_MILLISECONDS = 200;
    public static final float CURSOR_ACCELERATION = 1.5f;
    public static final byte CURSOR_ACCELERATION_THRESHOLD = 6;
    private final Finger[] fingers = new Finger[MAX_FINGERS];
    private byte numFingers = 0;
    private float sensitivity = 1.0f;
    private boolean mouseAcceleration = false;
    private float mouseAccelerationAmount = CURSOR_ACCELERATION;
    private Finger mouseMoveFinger = null;
    private boolean pointerButtonLeftEnabled = true;
    private boolean pointerButtonRightEnabled = true;
    private boolean moveCursorToTouchpoint = false;
    private boolean simTouchScreen = false;
    private boolean touchGestures = false;
    private boolean gestureScroll = false;
    private boolean gesturePinch = false;
    private boolean gesturePinchMagnify = true;
    private boolean gestureMagnifyOnPinch = false;
    private boolean gestureInvertScrollX = false;
    private boolean gestureInvertScrollY = false;
    private boolean suppressClicksUntilAllUp = false;
    private Callback<Float> magnifierZoomCallback;
    private Runnable simTouchHoldTask;
    private Runnable simTouchReleaseTask;
    private final SimTouchController simTouchController;
    private final TouchGestureController touchGestureController;
    private Finger fingerPointerButtonLeft;
    private Finger fingerPointerButtonRight;
    private float scrollAccumY = 0;
    private boolean scrolling = false;
    private final XServer xServer;
    private Runnable fourFingersTapCallback;
    private final float[] xform = XForm.getInstance();

    public TouchpadView(Context context, XServer xServer, boolean capturePointerOnExternalMouse) {
        super(context);
        this.xServer = xServer;
        setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setBackground(createTransparentBackground());
        setClickable(true);
        setFocusable(true);
        setFocusableInTouchMode(capturePointerOnExternalMouse);
        updateXform(AppUtils.getScreenWidth(), AppUtils.getScreenHeight(), xServer.screenInfo.width, xServer.screenInfo.height);

        if (capturePointerOnExternalMouse) {
            setOnCapturedPointerListener(this);
            setOnClickListener(view -> {
                if (requestFocus()) requestPointerCapture();
            });
        }

        simTouchController = new SimTouchController(new SimTouchController.Sink() {
            @Override
            public void movePointer(int x, int y) {
                xServer.injectPointerMove(x, y);
            }

            @Override
            public void pressLeft() {
                if (isEnabled() && pointerButtonLeftEnabled && !xServer.pointer.isButtonPressed(Pointer.Button.BUTTON_LEFT)) {
                    xServer.injectPointerButtonPress(Pointer.Button.BUTTON_LEFT);
                }
            }

            @Override
            public void releaseLeft() {
                if (xServer.pointer.isButtonPressed(Pointer.Button.BUTTON_LEFT)) {
                    xServer.injectPointerButtonRelease(Pointer.Button.BUTTON_LEFT);
                }
            }

            @Override
            public void scheduleHoldArm(Runnable task, long delayMs) {
                simTouchHoldTask = task;
                postDelayed(task, delayMs);
            }

            @Override
            public void cancelHoldArm() {
                if (simTouchHoldTask != null) {
                    removeCallbacks(simTouchHoldTask);
                    simTouchHoldTask = null;
                }
            }

            @Override
            public void scheduleTapRelease(Runnable task, long delayMs) {
                simTouchReleaseTask = task;
                postDelayed(task, delayMs);
            }

            @Override
            public void cancelTapRelease() {
                if (simTouchReleaseTask != null) {
                    removeCallbacks(simTouchReleaseTask);
                    simTouchReleaseTask = null;
                }
            }

            @Override
            public long nowMs() {
                return SystemClock.uptimeMillis();
            }
        });

        touchGestureController = new TouchGestureController(new TouchGestureController.Sink() {
            @Override
            public void onGestureStart(int midX, int midY, boolean isPinch) {
                if (!isEnabled()) return;
                GLRenderer renderer = xServer.getRenderer();
                float zoom = renderer != null ? renderer.getMagnifierZoom() : 1.0f;
                if (isPinch && gesturePinchMagnify) {
                    if (gestureMagnifyOnPinch) {
                        int targetX = midX;
                        int targetY = midY;
                        if (zoom > 1.0f) {
                            float offsetX = Mathf.clamp(xServer.pointer.getX() * zoom - xServer.screenInfo.width * 0.5f,
                                    0, xServer.screenInfo.width * (zoom - 1.0f));
                            float offsetY = Mathf.clamp(xServer.pointer.getY() * zoom - xServer.screenInfo.height * 0.5f,
                                    0, xServer.screenInfo.height * (zoom - 1.0f));
                            targetX = Math.round((midX + offsetX) / zoom);
                            targetY = Math.round((midY + offsetY) / zoom);
                        }
                        xServer.injectPointerMove(targetX, targetY);
                    }
                    return;
                }
                if (zoom == 1.0f && (simTouchScreen || moveCursorToTouchpoint)) {
                    xServer.injectPointerMove(midX, midY);
                }
            }

            @Override
            public void onPinchMagnify(float scaleFactor) {
                GLRenderer renderer = xServer.getRenderer();
                if (!isEnabled() || renderer == null) return;
                float nextZoom = Mathf.clamp(renderer.getMagnifierZoom() * scaleFactor, 1.0f, 3.0f);
                renderer.setMagnifierZoom(nextZoom);
                if (magnifierZoomCallback != null) magnifierZoomCallback.call(nextZoom);
            }

            @Override
            public boolean pressCtrlIfNotHeld() {
                if (!isEnabled()) return false;
                try (XLock lock = xServer.lock(XServer.Lockable.WINDOW_MANAGER, XServer.Lockable.INPUT_DEVICE)) {
                    if (xServer.keyboard.getModifiersMask().isSet(Keyboard.getModifierFlag(XKeycode.KEY_CTRL_L.id))) {
                        return false;
                    }
                    xServer.keyboard.setKeyPress(XKeycode.KEY_CTRL_L.id, 0);
                    return true;
                }
            }

            @Override
            public void releaseCtrl() {
                xServer.injectKeyRelease(XKeycode.KEY_CTRL_L);
            }

            @Override
            public void scrollUp() {
                injectScrollButton(Pointer.Button.BUTTON_SCROLL_UP);
            }

            @Override
            public void scrollDown() {
                injectScrollButton(Pointer.Button.BUTTON_SCROLL_DOWN);
            }

            @Override
            public void scrollLeft() {
                injectScrollButton(Pointer.Button.BUTTON_SCROLL_CLICK_LEFT);
            }

            @Override
            public void scrollRight() {
                injectScrollButton(Pointer.Button.BUTTON_SCROLL_CLICK_RIGHT);
            }
        });
    }

    private static StateListDrawable createTransparentBackground() {
        StateListDrawable stateListDrawable = new StateListDrawable();
        ColorDrawable focusedDrawable = new ColorDrawable(Color.TRANSPARENT);
        ColorDrawable defaultDrawable = new ColorDrawable(Color.TRANSPARENT);

        stateListDrawable.addState(new int[]{android.R.attr.state_focused}, focusedDrawable);
        stateListDrawable.addState(new int[0], defaultDrawable);
        return stateListDrawable;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        updateXform(w, h, xServer.screenInfo.width, xServer.screenInfo.height);
    }

    private void updateXform(int outerWidth, int outerHeight, int innerWidth, int innerHeight) {
        ViewTransformation viewTransformation = new ViewTransformation();
        viewTransformation.update(outerWidth, outerHeight, innerWidth, innerHeight);

        float invAspect = 1.0f / viewTransformation.aspect;
        if (!xServer.getRenderer().isFullscreen()) {
            XForm.makeTranslation(xform, -viewTransformation.viewOffsetX, -viewTransformation.viewOffsetY);
            XForm.scale(xform, invAspect, invAspect);
        }
        else XForm.makeScale(xform, invAspect, invAspect);
    }

    private class Finger {
        private int x;
        private int y;
        private final int startX;
        private final int startY;
        private int lastX;
        private int lastY;
        private final long touchTime;

        public Finger(float x, float y) {
            float[] transformedPoint = XForm.transformPoint(xform, x, y);
            this.x = this.startX = this.lastX = (int)transformedPoint[0];
            this.y = this.startY = this.lastY = (int)transformedPoint[1];
            touchTime = System.currentTimeMillis();
        }

        public void update(float x, float y) {
            lastX = this.x;
            lastY = this.y;
            float[] transformedPoint = XForm.transformPoint(xform, x, y);
            this.x = (int)transformedPoint[0];
            this.y = (int)transformedPoint[1];
        }

        private int deltaX() {
            float dx = (x - lastX) * sensitivity;
            if (Math.abs(dx) > CURSOR_ACCELERATION_THRESHOLD) {
                dx *= CURSOR_ACCELERATION;
            }
            return Mathf.roundPoint(dx);
        }

        private int deltaY() {
            float dy = (y - lastY) * sensitivity;
            if (Math.abs(dy) > CURSOR_ACCELERATION_THRESHOLD) {
                dy *= CURSOR_ACCELERATION;
            }
            return Mathf.roundPoint(dy);
        }

        private boolean isTap() {
            return (System.currentTimeMillis() - touchTime) < MAX_TAP_MILLISECONDS && travelDistance() < MAX_TAP_TRAVEL_DISTANCE;
        }

        private float travelDistance() {
            return (float)Math.hypot(x - startX, y - startY);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int actionIndex = event.getActionIndex();
        int pointerId = event.getPointerId(actionIndex);
        int actionMasked = event.getActionMasked();
        if (pointerId >= MAX_FINGERS) return true;

        switch (actionMasked) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (event.isFromSource(InputDevice.SOURCE_MOUSE)) return true;
                scrollAccumY = 0;
                scrolling = false;
                fingers[pointerId] = new Finger(event.getX(actionIndex), event.getY(actionIndex));
                numFingers++;
                if (numFingers == 1) suppressClicksUntilAllUp = false;
                if (simTouchScreen) {
                    if (numFingers == 1) {
                        if (isEnabled()) simTouchController.onFingerDown(fingers[pointerId].x, fingers[pointerId].y, pointerButtonLeftEnabled);
                    }
                    else simTouchController.onMultiFingerStart();
                }
                if (hasActiveTouchGestures()) {
                    if (numFingers == 2) {
                        dispatchTwoFingerGestureDown();
                    }
                    else if (numFingers > 2 && touchGestureController.end()) {
                        suppressClicksUntilAllUp = true;
                    }
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (event.isFromSource(InputDevice.SOURCE_MOUSE)) {
                    float[] transformedPoint = XForm.transformPoint(xform, event.getX(), event.getY());
                    if (isEnabled()) xServer.injectPointerMove((int)transformedPoint[0], (int)transformedPoint[1]);
                }
                else if (hasActiveTouchGestures()) {
                    handleTouchGesturesMove(event);
                }
                else {
                    for (byte i = 0; i < MAX_FINGERS; i++) {
                        if (fingers[i] != null) {
                            int pointerIndex = event.findPointerIndex(i);
                            if (pointerIndex >= 0) {
                                fingers[i].update(event.getX(pointerIndex), event.getY(pointerIndex));
                                if (simTouchScreen && numFingers == 1) {
                                    if (isEnabled()) simTouchController.onFingerMove(fingers[i].x, fingers[i].y);
                                }
                                else handleFingerMove(fingers[i]);
                            }
                            else {
                                if (simTouchScreen && numFingers == 1) {
                                    if (isEnabled()) simTouchController.onFingerUp(fingers[i].x, fingers[i].y);
                                }
                                else handleFingerUp(fingers[i]);
                                fingers[i] = null;
                                numFingers--;
                            }
                        }
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                if (fingers[pointerId] != null) {
                    fingers[pointerId].update(event.getX(actionIndex), event.getY(actionIndex));
                    releaseFinger(pointerId);
                }
                break;
            case MotionEvent.ACTION_CANCEL:
                touchGestureController.end();
                suppressClicksUntilAllUp = false;
                if (simTouchScreen) simTouchController.cancel();
                for (byte i = 0; i < MAX_FINGERS; i++) fingers[i] = null;
                numFingers = 0;
                break;
        }

        return true;
    }

    private void handleFingerUp(Finger finger1) {
        switch (numFingers) {
            case 1:
                if (finger1.isTap()) {
                    if (moveCursorToTouchpoint) xServer.injectPointerMove(finger1.x, finger1.y);
                    pressPointerButtonLeft(finger1);
                }
                break;
            case 2:
                Finger finger2 = findSecondFinger(finger1);
                if (finger2 != null && finger1.isTap()) pressPointerButtonRight(finger1);
                break;
            case 4:
                if (fourFingersTapCallback != null) {
                    for (byte i = 0; i < 4; i++) {
                        if (fingers[i] != null && !fingers[i].isTap()) return;
                    }
                    fourFingersTapCallback.run();
                }
                break;
        }

        releasePointerButtonLeft(finger1);
        releasePointerButtonRight(finger1);
    }

    private void handleFingerMove(Finger finger1) {
        if (!isEnabled()) return;
        boolean skipPointerMove = false;

        Finger finger2 = numFingers == 2 ? findSecondFinger(finger1) : null;
        if (finger2 != null) {
            final float resolutionScale = 1000.0f / Math.min(xServer.screenInfo.width, xServer.screenInfo.height);
            float currDistance = (float)Math.hypot(finger1.x - finger2.x, finger1.y - finger2.y) * resolutionScale;

            if (currDistance < MAX_TWO_FINGERS_SCROLL_DISTANCE) {
                scrollAccumY += ((finger1.y + finger2.y) * 0.5f) - (finger1.lastY + finger2.lastY) * 0.5f;

                if (scrollAccumY < -100) {
                    xServer.injectPointerButtonPress(Pointer.Button.BUTTON_SCROLL_DOWN);
                    xServer.injectPointerButtonRelease(Pointer.Button.BUTTON_SCROLL_DOWN);
                    scrollAccumY = 0;
                }
                else if (scrollAccumY > 100) {
                    xServer.injectPointerButtonPress(Pointer.Button.BUTTON_SCROLL_UP);
                    xServer.injectPointerButtonRelease(Pointer.Button.BUTTON_SCROLL_UP);
                    scrollAccumY = 0;
                }
                scrolling = true;
            }
            else if (!simTouchScreen && currDistance >= MAX_TWO_FINGERS_SCROLL_DISTANCE && !xServer.pointer.isButtonPressed(Pointer.Button.BUTTON_LEFT) &&
                     finger2.travelDistance() < MAX_TAP_TRAVEL_DISTANCE) {
                pressPointerButtonLeft(finger1);
                skipPointerMove = true;
            }
        }

        if (!scrolling && numFingers <= 2 && !skipPointerMove && !simTouchScreen) {
            if (moveCursorToTouchpoint && numFingers == 1) {
                xServer.injectPointerMove(finger1.x, finger1.y);
            }
            else {
                int dx = finger1.deltaX();
                int dy = finger1.deltaY();

                WinHandler winHandler = xServer.getWinHandler();
                if (xServer.isRelativeMouseMovement()) {
                    winHandler.mouseEvent(MouseEventFlags.MOVE, dx, dy, 0);
                }
                else xServer.injectPointerMoveDelta(dx, dy);
            }
        }
    }

    public void mouseMove(float x, float y, int action) {
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                mouseMoveFinger = new Finger(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                if (mouseMoveFinger != null) {
                    mouseMoveFinger.update(x, y);
                    handleFingerMove(mouseMoveFinger);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                mouseMoveFinger = null;
                break;
        }
    }

    private Finger findFirstFinger() {
        for (byte i = 0; i < MAX_FINGERS; i++) {
            if (fingers[i] != null) return fingers[i];
        }
        return null;
    }

    private Finger findSecondFinger(Finger finger) {
        for (byte i = 0; i < MAX_FINGERS; i++) {
            if (fingers[i] != null && fingers[i] != finger) return fingers[i];
        }
        return null;
    }

    private float resolutionScale() {
        return 1000.0f / Math.max(1, Math.min(xServer.screenInfo.width, xServer.screenInfo.height));
    }

    private void dispatchTwoFingerGestureDown() {
        Finger finger1 = findFirstFinger();
        Finger finger2 = finger1 != null ? findSecondFinger(finger1) : null;
        if (finger1 != null && finger2 != null) {
            touchGestureController.onTwoFingersDown(finger1.x, finger1.y, finger2.x, finger2.y, resolutionScale());
        }
    }

    private void dispatchTwoFingerGestureMove() {
        Finger finger1 = findFirstFinger();
        Finger finger2 = finger1 != null ? findSecondFinger(finger1) : null;
        if (finger1 != null && finger2 != null) {
            touchGestureController.onTwoFingersMove(finger1.x, finger1.y, finger2.x, finger2.y, resolutionScale());
        }
    }

    private void releaseFinger(int pointerId) {
        if (hasActiveTouchGestures() && numFingers == 2 && touchGestureController.end()) {
            suppressClicksUntilAllUp = true;
        }
        if (!suppressClicksUntilAllUp) {
            if (simTouchScreen && numFingers == 1) {
                if (isEnabled()) simTouchController.onFingerUp(fingers[pointerId].x, fingers[pointerId].y);
            }
            else handleFingerUp(fingers[pointerId]);
        }
        else {
            releasePointerButtonLeft(fingers[pointerId]);
            releasePointerButtonRight(fingers[pointerId]);
        }
        fingers[pointerId] = null;
        numFingers--;
        if (numFingers == 0) suppressClicksUntilAllUp = false;
    }

    private void handleTouchGesturesMove(MotionEvent event) {
        for (byte i = 0; i < MAX_FINGERS; i++) {
            if (fingers[i] == null) continue;
            int pointerIndex = event.findPointerIndex(i);
            if (pointerIndex >= 0) {
                fingers[i].update(event.getX(pointerIndex), event.getY(pointerIndex));
            }
            else releaseFinger(i);
        }

        if (numFingers == 2) {
            if (isEnabled()) dispatchTwoFingerGestureMove();
        }
        else if (numFingers == 1 && !suppressClicksUntilAllUp) {
            Finger active = findFirstFinger();
            if (active != null) {
                if (simTouchScreen) {
                    if (isEnabled()) simTouchController.onFingerMove(active.x, active.y);
                }
                else handleFingerMove(active);
            }
        }
    }

    private void injectScrollButton(Pointer.Button button) {
        if (!isEnabled()) return;
        xServer.injectPointerButtonPress(button);
        xServer.injectPointerButtonRelease(button);
    }

    private void pressPointerButtonLeft(Finger finger) {
        if (isEnabled() && pointerButtonLeftEnabled && !xServer.pointer.isButtonPressed(Pointer.Button.BUTTON_LEFT)) {
            xServer.injectPointerButtonPress(Pointer.Button.BUTTON_LEFT);
            fingerPointerButtonLeft = finger;
        }
    }

    private void pressPointerButtonRight(Finger finger) {
        if (isEnabled() && pointerButtonRightEnabled && !xServer.pointer.isButtonPressed(Pointer.Button.BUTTON_RIGHT)) {
            xServer.injectPointerButtonPress(Pointer.Button.BUTTON_RIGHT);
            fingerPointerButtonRight = finger;
        }
    }

    private void releasePointerButtonLeft(final Finger finger) {
        if (isEnabled() && pointerButtonLeftEnabled && finger == fingerPointerButtonLeft && xServer.pointer.isButtonPressed(Pointer.Button.BUTTON_LEFT)) {
            postDelayed(() -> {
                xServer.injectPointerButtonRelease(Pointer.Button.BUTTON_LEFT);
                fingerPointerButtonLeft = null;
            }, 30);
        }
    }

    private void releasePointerButtonRight(final Finger finger) {
        if (isEnabled() && pointerButtonRightEnabled && finger == fingerPointerButtonRight && xServer.pointer.isButtonPressed(Pointer.Button.BUTTON_RIGHT)) {
            postDelayed(() -> {
                xServer.injectPointerButtonRelease(Pointer.Button.BUTTON_RIGHT);
                fingerPointerButtonRight = null;
            }, 30);
        }
    }

    public void setSensitivity(float sensitivity) {
        this.sensitivity = sensitivity;
    }

    public void setMouseAcceleration(boolean mouseAcceleration) {
        this.mouseAcceleration = mouseAcceleration;
    }

    public void setMouseAccelerationAmount(float mouseAccelerationAmount) {
        this.mouseAccelerationAmount = mouseAccelerationAmount;
    }

    public boolean isPointerButtonLeftEnabled() {
        return pointerButtonLeftEnabled;
    }

    public void setPointerButtonLeftEnabled(boolean pointerButtonLeftEnabled) {
        this.pointerButtonLeftEnabled = pointerButtonLeftEnabled;
    }

    public boolean isPointerButtonRightEnabled() {
        return pointerButtonRightEnabled;
    }

    public void setPointerButtonRightEnabled(boolean pointerButtonRightEnabled) {
        this.pointerButtonRightEnabled = pointerButtonRightEnabled;
    }

    public void setFourFingersTapCallback(Runnable fourFingersTapCallback) {
        this.fourFingersTapCallback = fourFingersTapCallback;
    }

    public boolean isMoveCursorToTouchpoint() {
        return moveCursorToTouchpoint;
    }

    public void setMoveCursorToTouchpoint(boolean moveCursorToTouchpoint) {
        this.moveCursorToTouchpoint = moveCursorToTouchpoint;
    }

    public boolean isSimTouchScreen() {
        return simTouchScreen;
    }

    public void setSimTouchScreen(boolean simTouchScreen) {
        if (!simTouchScreen && this.simTouchScreen) simTouchController.cancel();
        this.simTouchScreen = simTouchScreen;
    }

    private boolean hasActiveTouchGestures() {
        return touchGestures && touchGestureController.isAnyEnabled();
    }

    public boolean isTouchGestures() {
        return touchGestures;
    }

    public boolean isGestureScroll() {
        return gestureScroll;
    }

    public boolean isGesturePinch() {
        return gesturePinch;
    }

    public boolean isGesturePinchMagnify() {
        return gesturePinchMagnify;
    }

    public boolean isGestureMagnifyOnPinch() {
        return gestureMagnifyOnPinch;
    }

    public boolean isGestureInvertScrollX() {
        return gestureInvertScrollX;
    }

    public boolean isGestureInvertScrollY() {
        return gestureInvertScrollY;
    }

    public void setMagnifierZoomCallback(Callback<Float> magnifierZoomCallback) {
        this.magnifierZoomCallback = magnifierZoomCallback;
    }

    public void setTouchGestures(boolean touchGestures, boolean scroll, boolean pinch, boolean pinchMagnify,
                                 boolean magnifyOnPinch, boolean invertScrollX, boolean invertScrollY) {
        this.touchGestures = touchGestures;
        this.gestureScroll = scroll;
        this.gesturePinch = pinch;
        this.gesturePinchMagnify = pinchMagnify;
        this.gestureMagnifyOnPinch = magnifyOnPinch;
        this.gestureInvertScrollX = invertScrollX;
        this.gestureInvertScrollY = invertScrollY;
        touchGestureController.setConfig(scroll, pinch, pinchMagnify, invertScrollX, invertScrollY);
        if (!hasActiveTouchGestures()) {
            touchGestureController.end();
            suppressClicksUntilAllUp = false;
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        if (!enabled) {
            if (simTouchScreen) simTouchController.cancel();
            if (hasActiveTouchGestures()) {
                touchGestureController.end();
                suppressClicksUntilAllUp = false;
            }
        }
        super.setEnabled(enabled);
    }

    @Override
    protected void onDetachedFromWindow() {
        simTouchController.cancel();
        touchGestureController.end();
        suppressClicksUntilAllUp = false;
        super.onDetachedFromWindow();
    }

    public boolean onExternalMouseEvent(MotionEvent event) {
        boolean handled = false;
        if (isEnabled() && event.isFromSource(InputDevice.SOURCE_MOUSE)) {
            int actionButton = event.getActionButton();
            switch (event.getAction()) {
                case MotionEvent.ACTION_BUTTON_PRESS:
                    if (actionButton == MotionEvent.BUTTON_PRIMARY) {
                        xServer.injectPointerButtonPress(Pointer.Button.BUTTON_LEFT);
                    }
                    else if (actionButton == MotionEvent.BUTTON_SECONDARY) {
                        xServer.injectPointerButtonPress(Pointer.Button.BUTTON_RIGHT);
                    }
                    handled = true;
                    break;
                case MotionEvent.ACTION_BUTTON_RELEASE:
                    if (actionButton == MotionEvent.BUTTON_PRIMARY) {
                        xServer.injectPointerButtonRelease(Pointer.Button.BUTTON_LEFT);
                    }
                    else if (actionButton == MotionEvent.BUTTON_SECONDARY) {
                        xServer.injectPointerButtonRelease(Pointer.Button.BUTTON_RIGHT);
                    }
                    handled = true;
                    break;
                case MotionEvent.ACTION_HOVER_MOVE:
                    float[] transformedPoint = XForm.transformPoint(xform, event.getX(), event.getY());
                    xServer.injectPointerMove((int)transformedPoint[0], (int)transformedPoint[1]);
                    handled = true;
                    break;
                case MotionEvent.ACTION_SCROLL:
                    float scrollY = event.getAxisValue(MotionEvent.AXIS_VSCROLL);
                    if (scrollY <= -1.0f) {
                        xServer.injectPointerButtonPress(Pointer.Button.BUTTON_SCROLL_DOWN);
                        xServer.injectPointerButtonRelease(Pointer.Button.BUTTON_SCROLL_DOWN);
                    }
                    else if (scrollY >= 1.0f) {
                        xServer.injectPointerButtonPress(Pointer.Button.BUTTON_SCROLL_UP);
                        xServer.injectPointerButtonRelease(Pointer.Button.BUTTON_SCROLL_UP);
                    }
                    handled = true;
                    break;
            }
        }
        return handled;
    }

    public float[] computeDeltaPoint(float lastX, float lastY, float x, float y) {
        final float[] result = {0, 0};

        XForm.transformPoint(xform, lastX, lastY, result);
        lastX = result[0];
        lastY = result[1];

        XForm.transformPoint(xform, x, y, result);
        x = result[0];
        y = result[1];

        result[0] = x - lastX;
        result[1] = y - lastY;
        return result;
    }

    @Override
    public boolean onCapturedPointer(View view, MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_MOVE) {
            float dx = event.getX();
            for (int i = 0; i < event.getHistorySize(); i++) dx += event.getHistoricalX(i);
            dx *= sensitivity;
            if (mouseAcceleration && Math.abs(dx) > CURSOR_ACCELERATION_THRESHOLD) dx *= mouseAccelerationAmount;

            float dy = event.getY();
            for (int i = 0; i < event.getHistorySize(); i++) dy += event.getHistoricalY(i);
            dy *= sensitivity;
            if (mouseAcceleration && Math.abs(dy) > CURSOR_ACCELERATION_THRESHOLD) dy *= mouseAccelerationAmount;

            xServer.injectPointerMoveDelta(Mathf.roundPoint(dx), Mathf.roundPoint(dy));
            return true;
        }
        else {
            event.setSource(event.getSource() | InputDevice.SOURCE_MOUSE);
            return onExternalMouseEvent(event);
        }
    }
}
