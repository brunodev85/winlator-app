package com.winlator.widget;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

// Goal: verify Simulate Touch Screen single-finger tap, hold, drag, multi-finger handoff,
// rapid re-tap, allowLeftClick=false, and cancel transitions.
// Method: drive SimTouchController against a recording Sink with a controllable clock and timers.
public class SimTouchControllerTest {
    private static class FakeSink implements SimTouchController.Sink {
        final List<String> log = new ArrayList<>();
        Runnable holdTask;
        long holdDelayMs = -1;
        Runnable releaseTask;
        long releaseDelayMs = -1;
        long nowMs = 1000L;

        @Override
        public void movePointer(int x, int y) {
            log.add("move:" + x + "," + y);
        }

        @Override
        public void pressLeft() {
            log.add("press");
        }

        @Override
        public void releaseLeft() {
            log.add("release");
        }

        @Override
        public void scheduleHoldArm(Runnable task, long delayMs) {
            holdTask = task;
            holdDelayMs = delayMs;
        }

        @Override
        public void cancelHoldArm() {
            holdTask = null;
        }

        @Override
        public void scheduleTapRelease(Runnable task, long delayMs) {
            releaseTask = task;
            releaseDelayMs = delayMs;
        }

        @Override
        public void cancelTapRelease() {
            releaseTask = null;
        }

        @Override
        public long nowMs() {
            return nowMs;
        }

        void fireHold() {
            assertNotNull(holdTask);
            Runnable task = holdTask;
            holdTask = null;
            task.run();
        }

        void fireRelease() {
            assertNotNull(releaseTask);
            Runnable task = releaseTask;
            releaseTask = null;
            task.run();
        }
    }

    @Test public void quickTapClicksAtExactPositionAndReleasesAfterMinHold() {
        FakeSink sink = new FakeSink();
        SimTouchController controller = new SimTouchController(sink);

        controller.onFingerDown(200, 150, true);
        assertEquals(60L, sink.holdDelayMs);
        assertEquals(Arrays.asList("move:200,150"), sink.log);

        sink.nowMs += 20;
        controller.onFingerUp(202, 151);
        assertNull(sink.holdTask);
        assertEquals(30L, sink.releaseDelayMs);
        assertEquals(Arrays.asList("move:200,150", "move:202,151", "press"), sink.log);

        sink.fireRelease();
        assertEquals(Arrays.asList("move:200,150", "move:202,151", "press", "release"), sink.log);
    }

    @Test public void singleFingerDragPressesAtStartAndHoldsUntilLift() {
        FakeSink sink = new FakeSink();
        SimTouchController controller = new SimTouchController(sink);

        controller.onFingerDown(100, 100, true);
        // Movement below drag threshold stays armed and moves pointer without pressing.
        controller.onFingerMove(105, 100);
        assertNotNull(sink.holdTask);
        assertFalse(sink.log.contains("press"));

        // Crossing DRAG_START_DISTANCE anchors press at start point then drags to current point.
        controller.onFingerMove(110, 100);
        assertNull(sink.holdTask);
        assertEquals(Arrays.asList("move:100,100", "move:105,100", "move:100,100", "press", "move:110,100"), sink.log);

        sink.nowMs += 50;
        controller.onFingerMove(140, 120);
        controller.onFingerUp(140, 120);
        assertNull(sink.releaseTask);
        assertEquals("release", sink.log.get(sink.log.size() - 1));
    }

    @Test public void shortDragRespectsRemainingMinClickHoldOnLift() {
        FakeSink sink = new FakeSink();
        SimTouchController controller = new SimTouchController(sink);

        controller.onFingerDown(100, 100, true);
        controller.onFingerMove(120, 100);
        sink.nowMs += 10;
        controller.onFingerUp(120, 100);

        assertFalse(sink.log.contains("release"));
        assertEquals(SimTouchController.MIN_CLICK_HOLD_MS - 10, sink.releaseDelayMs);
        sink.fireRelease();
        assertEquals("release", sink.log.get(sink.log.size() - 1));
    }

    @Test public void holdPastGracePressesAndReleasesOnLift() {
        FakeSink sink = new FakeSink();
        SimTouchController controller = new SimTouchController(sink);

        controller.onFingerDown(300, 200, true);
        controller.onFingerMove(302, 201);
        sink.nowMs += SimTouchController.HOLD_GRACE_MS;
        sink.fireHold();
        assertEquals(Arrays.asList("move:300,200", "move:302,201", "move:302,201", "press"), sink.log);

        sink.nowMs += 100;
        controller.onFingerUp(302, 201);
        assertEquals("release", sink.log.get(sink.log.size() - 1));
    }

    @Test public void secondFingerCancelsArmedTapWithoutStrayLeftClick() {
        FakeSink sink = new FakeSink();
        SimTouchController controller = new SimTouchController(sink);

        controller.onFingerDown(400, 300, true);
        controller.onMultiFingerStart();
        assertNull(sink.holdTask);
        controller.onFingerMove(450, 300);
        controller.onFingerUp(450, 300);

        assertEquals(Arrays.asList("move:400,300"), sink.log);
    }

    @Test public void secondFingerDuringHeldDragReleasesLeftCleanly() {
        FakeSink sink = new FakeSink();
        SimTouchController controller = new SimTouchController(sink);

        controller.onFingerDown(100, 100, true);
        sink.fireHold();
        controller.onMultiFingerStart();

        assertEquals(Arrays.asList("move:100,100", "move:100,100", "press", "release"), sink.log);
    }

    @Test public void rapidSecondTapFlushesPendingReleaseBeforeNextPress() {
        FakeSink sink = new FakeSink();
        SimTouchController controller = new SimTouchController(sink);

        controller.onFingerDown(50, 50, true);
        controller.onFingerUp(50, 50);
        assertNotNull(sink.releaseTask);

        controller.onFingerDown(60, 60, true);
        assertNull(sink.releaseTask);
        assertEquals(Arrays.asList("move:50,50", "move:50,50", "press", "release", "move:60,60"), sink.log);
    }

    @Test public void disabledLeftClickMovesOnlyAndCancelClearsActivePress() {
        FakeSink sink = new FakeSink();
        SimTouchController controller = new SimTouchController(sink);

        controller.onFingerDown(10, 20, false);
        assertNull(sink.holdTask);
        controller.onFingerUp(10, 20);
        assertEquals(Arrays.asList("move:10,20"), sink.log);

        controller.onFingerDown(30, 40, true);
        sink.fireHold();
        controller.cancel();
        assertEquals("release", sink.log.get(sink.log.size() - 1));

        // Cancel during pending tap release also flushes release.
        sink.log.clear();
        controller.onFingerDown(70, 80, true);
        controller.onFingerUp(70, 80);
        controller.cancel();
        assertNull(sink.releaseTask);
        assertEquals("release", sink.log.get(sink.log.size() - 1));
    }
}
