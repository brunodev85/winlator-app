package com.winlator.widget;

// Two-finger scroll (vertical + horizontal) and pinch-to-zoom (container magnify or Ctrl + wheel) state machine.
// Coordinates arrive in XServer space; thresholds are normalized to 1000 units across the shorter screen edge.
class TouchGestureController {
    static final float GESTURE_LOCK_THRESHOLD = 25.0f; // normalized units (~18px at 720p), above tap jitter
    static final float SCROLL_STEP = 50.0f; // normalized units per wheel notch
    static final float PINCH_STEP = 55.0f; // normalized units of span change per Ctrl+wheel notch
    static final int MAX_TICKS_PER_EVENT = 5;

    interface Sink {
        void onGestureStart(int midX, int midY, boolean isPinch);
        void onPinchMagnify(float scaleFactor);
        boolean pressCtrlIfNotHeld();
        void releaseCtrl();
        void scrollUp();
        void scrollDown();
        void scrollLeft();
        void scrollRight();
    }

    private enum State {
        IDLE,
        UNDECIDED,
        SCROLL,
        PINCH
    }

    private final Sink sink;
    private State state = State.IDLE;
    private boolean scrollEnabled = false;
    private boolean pinchEnabled = false;
    private boolean pinchMagnify = true;
    private boolean invertScrollX = false;
    private boolean invertScrollY = false;
    private boolean ctrlHeldByGesture = false;
    private float startMidX;
    private float startMidY;
    private float prevMidX;
    private float prevMidY;
    private float startSpan;
    private float prevSpan;
    private float scrollAccumX;
    private float scrollAccumY;
    private float pinchAccum;

    TouchGestureController(Sink sink) {
        this.sink = sink;
    }

    void setConfig(boolean scrollEnabled, boolean pinchEnabled, boolean pinchMagnify,
                   boolean invertScrollX, boolean invertScrollY) {
        boolean activeDisabled = (state == State.SCROLL && !scrollEnabled)
                || (state == State.PINCH && (!pinchEnabled || this.pinchMagnify != pinchMagnify))
                || (!scrollEnabled && !pinchEnabled);
        this.scrollEnabled = scrollEnabled;
        this.pinchEnabled = pinchEnabled;
        this.pinchMagnify = pinchMagnify;
        this.invertScrollX = invertScrollX;
        this.invertScrollY = invertScrollY;
        if (activeDisabled) end();
    }

    boolean isAnyEnabled() {
        return scrollEnabled || pinchEnabled;
    }

    void onTwoFingersDown(int x0, int y0, int x1, int y1, float resolutionScale) {
        if (ctrlHeldByGesture) {
            ctrlHeldByGesture = false;
            sink.releaseCtrl();
        }
        startMidX = prevMidX = (x0 + x1) * 0.5f;
        startMidY = prevMidY = (y0 + y1) * 0.5f;
        startSpan = prevSpan = (float)Math.hypot(x1 - x0, y1 - y0);
        scrollAccumX = 0;
        scrollAccumY = 0;
        pinchAccum = 0;
        state = isAnyEnabled() && resolutionScale > 0.0f && Float.isFinite(resolutionScale) ? State.UNDECIDED : State.IDLE;
    }

    void onTwoFingersMove(int x0, int y0, int x1, int y1, float resolutionScale) {
        if (!isAnyEnabled() || !(resolutionScale > 0.0f) || !Float.isFinite(resolutionScale)) return;
        if (state == State.IDLE) {
            onTwoFingersDown(x0, y0, x1, y1, resolutionScale);
            return;
        }

        float midX = (x0 + x1) * 0.5f;
        float midY = (y0 + y1) * 0.5f;
        float span = (float)Math.hypot(x1 - x0, y1 - y0);

        if (state == State.UNDECIDED) {
            float panDist = (float)Math.hypot(midX - startMidX, midY - startMidY) * resolutionScale;
            float spanDelta = Math.abs(span - startSpan) * resolutionScale;
            if (scrollEnabled && pinchEnabled) {
                if (Math.max(panDist, spanDelta) < GESTURE_LOCK_THRESHOLD) return;
                if (spanDelta > panDist) startPinch(midX, midY, span, resolutionScale);
                else startScroll(midX, midY, span, resolutionScale);
            }
            else if (pinchEnabled) {
                if (spanDelta < GESTURE_LOCK_THRESHOLD) return;
                startPinch(midX, midY, span, resolutionScale);
            }
            else if (scrollEnabled) {
                if (panDist < GESTURE_LOCK_THRESHOLD) return;
                startScroll(midX, midY, span, resolutionScale);
            }
            return;
        }

        if (state == State.PINCH) {
            if (pinchMagnify) {
                emitMagnifyScale(prevSpan, span);
            }
            else {
                pinchAccum += (span - prevSpan) * resolutionScale;
                emitPinchTicks();
            }
            prevMidX = midX;
            prevMidY = midY;
            prevSpan = span;
        }
        else if (state == State.SCROLL) {
            float dx = (midX - prevMidX) * resolutionScale;
            float dy = (midY - prevMidY) * resolutionScale;
            prevMidX = midX;
            prevMidY = midY;
            prevSpan = span;
            accumulateScroll(dx, dy);
            emitScrollTicks();
        }
    }

    private void startPinch(float midX, float midY, float span, float resolutionScale) {
        sink.onGestureStart(Math.round(midX), Math.round(midY), true);
        state = State.PINCH;
        if (pinchMagnify) {
            emitMagnifyScale(startSpan, span);
        }
        else {
            ctrlHeldByGesture = sink.pressCtrlIfNotHeld();
            pinchAccum = (span - startSpan) * resolutionScale;
            emitPinchTicks();
        }
        prevMidX = midX;
        prevMidY = midY;
        prevSpan = span;
    }

    private void emitMagnifyScale(float fromSpan, float toSpan) {
        if (fromSpan > 0.0f && toSpan > 0.0f) {
            float factor = toSpan / fromSpan;
            if (Float.isFinite(factor) && factor > 0.0f) {
                sink.onPinchMagnify(factor);
            }
        }
    }

    private void startScroll(float midX, float midY, float span, float resolutionScale) {
        sink.onGestureStart(Math.round(midX), Math.round(midY), false);
        state = State.SCROLL;
        accumulateScroll((midX - startMidX) * resolutionScale, (midY - startMidY) * resolutionScale);
        prevMidX = midX;
        prevMidY = midY;
        prevSpan = span;
        emitScrollTicks();
    }

    boolean end() {
        boolean wasActive = state == State.SCROLL || state == State.PINCH;
        if (ctrlHeldByGesture) {
            ctrlHeldByGesture = false;
            sink.releaseCtrl();
        }
        state = State.IDLE;
        scrollAccumX = 0;
        scrollAccumY = 0;
        pinchAccum = 0;
        return wasActive;
    }

    // Dominant-axis gating prevents horizontal drift during vertical scrolling while still allowing curved panning.
    private void accumulateScroll(float dx, float dy) {
        float adjustedDx = invertScrollX ? -dx : dx;
        float adjustedDy = invertScrollY ? -dy : dy;
        if (Math.abs(adjustedDy) >= Math.abs(adjustedDx)) {
            scrollAccumY += adjustedDy;
        }
        else {
            scrollAccumX += adjustedDx;
        }
    }

    private void emitScrollTicks() {
        int ticks = 0;
        while (scrollAccumY <= -SCROLL_STEP && ticks < MAX_TICKS_PER_EVENT) {
            sink.scrollDown();
            scrollAccumY += SCROLL_STEP;
            ticks++;
        }
        while (scrollAccumY >= SCROLL_STEP && ticks < MAX_TICKS_PER_EVENT) {
            sink.scrollUp();
            scrollAccumY -= SCROLL_STEP;
            ticks++;
        }
        if (ticks >= MAX_TICKS_PER_EVENT) scrollAccumY = 0;

        ticks = 0;
        while (scrollAccumX <= -SCROLL_STEP && ticks < MAX_TICKS_PER_EVENT) {
            sink.scrollRight();
            scrollAccumX += SCROLL_STEP;
            ticks++;
        }
        while (scrollAccumX >= SCROLL_STEP && ticks < MAX_TICKS_PER_EVENT) {
            sink.scrollLeft();
            scrollAccumX -= SCROLL_STEP;
            ticks++;
        }
        if (ticks >= MAX_TICKS_PER_EVENT) scrollAccumX = 0;
    }

    private void emitPinchTicks() {
        int ticks = 0;
        while (pinchAccum >= PINCH_STEP && ticks < MAX_TICKS_PER_EVENT) {
            sink.scrollUp();
            pinchAccum -= PINCH_STEP;
            ticks++;
        }
        while (pinchAccum <= -PINCH_STEP && ticks < MAX_TICKS_PER_EVENT) {
            sink.scrollDown();
            pinchAccum += PINCH_STEP;
            ticks++;
        }
        if (ticks >= MAX_TICKS_PER_EVENT) pinchAccum = 0;
    }
}
