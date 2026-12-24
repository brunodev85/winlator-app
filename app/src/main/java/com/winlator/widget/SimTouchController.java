package com.winlator.widget;

// Single-finger direct-touch state machine for Simulate Touch Screen mode:
// - Quick tap (< HOLD_GRACE_MS, < DRAG_START_DISTANCE): move, left press, release after MIN_CLICK_HOLD_MS.
// - Drag (>= DRAG_START_DISTANCE) or hold (>= HOLD_GRACE_MS): hold left button until finger up.
// - Multi-finger or cancel: drop the grace timer and release any left press owned by this controller.
class SimTouchController {
    static final long HOLD_GRACE_MS = 60L;
    static final long MIN_CLICK_HOLD_MS = 30L;
    static final float DRAG_START_DISTANCE = TouchpadView.MAX_TAP_TRAVEL_DISTANCE;

    interface Sink {
        void movePointer(int x, int y);
        void pressLeft();
        void releaseLeft();
        void scheduleHoldArm(Runnable task, long delayMs);
        void cancelHoldArm();
        void scheduleTapRelease(Runnable task, long delayMs);
        void cancelTapRelease();
        long nowMs();
    }

    private enum State {
        IDLE,
        ARMED,
        PRESSED
    }

    private final Sink sink;
    private State state = State.IDLE;
    private boolean pendingTapRelease = false;
    private int startX;
    private int startY;
    private int currX;
    private int currY;
    private long pressTimeMs;

    private final Runnable holdArmTask = this::onHoldGraceElapsed;
    private final Runnable tapReleaseTask = this::onScheduledRelease;

    SimTouchController(Sink sink) {
        this.sink = sink;
    }

    void onFingerDown(int x, int y, boolean allowLeftClick) {
        if (pendingTapRelease) {
            sink.cancelTapRelease();
            pendingTapRelease = false;
            sink.releaseLeft();
        }
        if (state == State.PRESSED) {
            sink.releaseLeft();
        }
        sink.cancelHoldArm();

        startX = currX = x;
        startY = currY = y;
        sink.movePointer(x, y);

        if (!allowLeftClick) {
            state = State.IDLE;
            return;
        }

        state = State.ARMED;
        sink.scheduleHoldArm(holdArmTask, HOLD_GRACE_MS);
    }

    void onFingerMove(int x, int y) {
        currX = x;
        currY = y;
        if (state == State.ARMED) {
            if (Math.hypot(x - startX, y - startY) >= DRAG_START_DISTANCE) {
                sink.cancelHoldArm();
                sink.movePointer(startX, startY);
                sink.pressLeft();
                pressTimeMs = sink.nowMs();
                state = State.PRESSED;
                sink.movePointer(x, y);
            }
            else sink.movePointer(x, y);
        }
        else if (state == State.PRESSED) {
            sink.movePointer(x, y);
        }
    }

    void onFingerUp(int x, int y) {
        currX = x;
        currY = y;
        if (state == State.ARMED) {
            sink.cancelHoldArm();
            state = State.IDLE;
            sink.movePointer(x, y);
            sink.pressLeft();
            pendingTapRelease = true;
            sink.scheduleTapRelease(tapReleaseTask, MIN_CLICK_HOLD_MS);
        }
        else if (state == State.PRESSED) {
            state = State.IDLE;
            long heldMs = sink.nowMs() - pressTimeMs;
            if (heldMs >= MIN_CLICK_HOLD_MS) {
                sink.releaseLeft();
            }
            else {
                pendingTapRelease = true;
                sink.scheduleTapRelease(tapReleaseTask, MIN_CLICK_HOLD_MS - heldMs);
            }
        }
    }

    void onMultiFingerStart() {
        sink.cancelHoldArm();
        if (state == State.PRESSED) {
            state = State.IDLE;
            sink.releaseLeft();
        }
        else state = State.IDLE;
    }

    void cancel() {
        sink.cancelHoldArm();
        if (pendingTapRelease) {
            sink.cancelTapRelease();
            pendingTapRelease = false;
            sink.releaseLeft();
        }
        if (state == State.PRESSED) {
            state = State.IDLE;
            sink.releaseLeft();
        }
        else state = State.IDLE;
    }

    private void onHoldGraceElapsed() {
        if (state != State.ARMED) return;
        sink.movePointer(currX, currY);
        sink.pressLeft();
        pressTimeMs = sink.nowMs();
        state = State.PRESSED;
    }

    private void onScheduledRelease() {
        if (!pendingTapRelease) return;
        pendingTapRelease = false;
        sink.releaseLeft();
    }
}
