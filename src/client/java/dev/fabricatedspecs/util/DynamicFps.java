package dev.fabricatedspecs.util;

import java.util.Random;

/**
 * Simulates a believable, constantly changing FPS value between a minimum and a maximum.
 * The algorithm is based on the Fake FPS mod: the value drifts towards a random target,
 * gets a little noise and now and then takes a short dip.
 */
public final class DynamicFps {
    private static final Random RANDOM = new Random();

    private static int min = -1;
    private static int max = -1;
    private static int current;
    private static int target;
    private static long lastUpdate;
    private static long nextUpdate = 700L;
    private static long lastTargetChange;
    private static long nextTargetChange;
    private static long lastDip;
    private static long nextDip;
    private static int dipsLeft;

    private DynamicFps() {
    }

    public static int next(int newMin, int newMax) {
        if (newMin != min || newMax != max) {
            min = newMin;
            max = newMax;
            current = randomInRange();
            target = randomInRange();

            long now = System.currentTimeMillis();
            lastUpdate = now;
            lastTargetChange = now;
            lastDip = now;
            nextUpdate = 550 + RANDOM.nextInt(301);
            nextTargetChange = 8000 + RANDOM.nextInt(7001);
            nextDip = 20000 + RANDOM.nextInt(20001);
            dipsLeft = 0;
            return current;
        }

        long now = System.currentTimeMillis();
        if (now - lastUpdate <= nextUpdate) {
            return current;
        }

        nextUpdate = 550 + RANDOM.nextInt(301);

        if (now - lastTargetChange > nextTargetChange) {
            target = randomInRange();
            nextTargetChange = 8000 + RANDOM.nextInt(7001);
            lastTargetChange = now;
        }

        if (now - lastDip > nextDip) {
            dipsLeft = 1 + RANDOM.nextInt(2);
            nextDip = 20000 + RANDOM.nextInt(20001);
            lastDip = now;
        }

        if (dipsLeft > 0) {
            current -= 15 + RANDOM.nextInt(21);
            dipsLeft--;
        } else {
            int step = 8 + RANDOM.nextInt(5);
            if (current < target) {
                current = Math.min(current + step, target);
            } else if (current > target) {
                current = Math.max(current - step, target);
            }
            current += RANDOM.nextInt(7) - 3;
        }

        current = Math.max(min, Math.min(max, current));
        lastUpdate = now;
        return current;
    }

    private static int randomInRange() {
        return min + RANDOM.nextInt(Math.max(1, max - min + 1));
    }
}
