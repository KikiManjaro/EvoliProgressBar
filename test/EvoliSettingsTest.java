import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Dependency-free tests for the pure evolition selection and speed logic. Run with:
 *
 * <pre>
 *   javac -source 17 -target 17 -d out-test src/EvoliSettings.java test/EvoliSettingsTest.java
 *   java -cp out-test EvoliSettingsTest
 * </pre>
 *
 * Exits with status 1 on the first failed assertion so CI can gate on it.
 */
public final class EvoliSettingsTest {

    private static int passed = 0;

    private EvoliSettingsTest() {
    }

    public static void main(String[] args) {
        normalizeEvolution();
        clampSpeed();
        settingsConstruction();
        fixedIndexOfEveryEvolution();
        fixedSelectionIsDeterministic();
        randomSelectionIsDeterministic();
        randomSelectionSkipsPrevious();
        randomSelectionCoversAll();
        offsetAdvance();
        speedStepBounds();
        bounceSimulationStaysInBounds();
        System.out.println("EvoliSettingsTest: " + passed + " assertions passed");
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            System.err.println("FAILED " + label);
            System.exit(1);
        }
        passed++;
    }

    private static void checkEquals(long expected, long actual, String label) {
        if (expected != actual) {
            System.err.println("FAILED " + label + ": expected " + expected + " but was " + actual);
            System.exit(1);
        }
        passed++;
    }

    private static void checkEquals(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            System.err.println("FAILED " + label + ": expected '" + expected + "' but was '" + actual + "'");
            System.exit(1);
        }
        passed++;
    }

    private static void normalizeEvolution() {
        checkEquals("", EvoliSettings.normalizeEvolution(null), "null falls back to random");
        checkEquals("", EvoliSettings.normalizeEvolution(""), "empty falls back to random");
        checkEquals("", EvoliSettings.normalizeEvolution("   "), "blank falls back to random");
        checkEquals("", EvoliSettings.normalizeEvolution("Mewtwo"), "unknown falls back to random");
        checkEquals("", EvoliSettings.normalizeEvolution(EvoliSettings.RANDOM_LABEL), "Random label falls back to random");
        checkEquals("Vaporeon", EvoliSettings.normalizeEvolution("Vaporeon"), "exact name");
        checkEquals("Jolteon", EvoliSettings.normalizeEvolution("jolteon"), "lowercase name");
        checkEquals("Flareon", EvoliSettings.normalizeEvolution("  FLAREON  "), "padded uppercase name");
        checkEquals("Glaceon", EvoliSettings.normalizeEvolution("Glaceon"), "Glaceon name");
        checkEquals(7, EvoliSettings.EVOLUTIONS.size(), "seven evolution slots");
        checkEquals("Vaporeon", EvoliSettings.EVOLUTIONS.get(0), "slot 0");
        checkEquals("Glaceon", EvoliSettings.EVOLUTIONS.get(6), "slot 6");
    }

    private static void clampSpeed() {
        checkEquals(1, EvoliSettings.MIN_SPEED, "min speed");
        checkEquals(4, EvoliSettings.MAX_SPEED, "max speed");
        checkEquals(1, EvoliSettings.DEFAULT_SPEED, "default speed");
        checkEquals(1, EvoliSettings.clampSpeed(Integer.MIN_VALUE), "clamp below range");
        checkEquals(1, EvoliSettings.clampSpeed(-5), "clamp negative");
        checkEquals(1, EvoliSettings.clampSpeed(0), "clamp zero");
        checkEquals(1, EvoliSettings.clampSpeed(1), "speed 1");
        checkEquals(2, EvoliSettings.clampSpeed(2), "speed 2");
        checkEquals(3, EvoliSettings.clampSpeed(3), "speed 3");
        checkEquals(4, EvoliSettings.clampSpeed(4), "speed 4");
        checkEquals(4, EvoliSettings.clampSpeed(5), "clamp above range");
        checkEquals(4, EvoliSettings.clampSpeed(Integer.MAX_VALUE), "clamp huge");
    }

    private static void settingsConstruction() {
        EvoliSettings normalized = new EvoliSettings("umbreon", 99);
        checkEquals("Umbreon", normalized.getEvolution(), "constructor normalises name");
        checkEquals(4, normalized.getSpeed(), "constructor clamps speed");
        check(!normalized.isRandom(), "known name is not random");

        EvoliSettings fallback = new EvoliSettings("Mew", 0);
        checkEquals("", fallback.getEvolution(), "unknown name becomes random");
        check(fallback.isRandom(), "unknown name is random");
        checkEquals(1, fallback.getSpeed(), "speed clamped to minimum");
        checkEquals(-1, fallback.getFixedIndex(), "random has no fixed index");

        EvoliSettings blank = new EvoliSettings(null, 2);
        check(blank.isRandom(), "null name is random");
        checkEquals(2, blank.getSpeed(), "valid speed kept");
    }

    private static void fixedIndexOfEveryEvolution() {
        for (int i = 0; i < EvoliSettings.EVOLUTIONS.size(); i++) {
            EvoliSettings settings = new EvoliSettings(EvoliSettings.EVOLUTIONS.get(i), 1);
            checkEquals(i, settings.getFixedIndex(), "fixed index of " + EvoliSettings.EVOLUTIONS.get(i));
        }
    }

    private static void fixedSelectionIsDeterministic() {
        EvoliSettings settings = new EvoliSettings("Espeon", 3);
        checkEquals(3, settings.pickIndex(new Random(1), -1), "fixed pick first");
        checkEquals(3, settings.pickIndex(new Random(2), 0), "fixed pick ignores previous");
        checkEquals(3, settings.pickIndex(null, 6), "fixed pick accepts null random");
        checkEquals(3, settings.pickIndex(new Random(99), 3), "fixed pick keeps same evolution");
    }

    private static void randomSelectionIsDeterministic() {
        EvoliSettings settings = new EvoliSettings(EvoliSettings.RANDOM, 1);
        Random left = new Random(42);
        Random right = new Random(42);
        int previousLeft = -1;
        int previousRight = -1;
        for (int i = 0; i < 100; i++) {
            int a = settings.pickIndex(left, previousLeft);
            int b = settings.pickIndex(right, previousRight);
            checkEquals(a, b, "same seed gives same pick at step " + i);
            check(a >= 0 && a < EvoliSettings.EVOLUTIONS.size(), "pick in range at step " + i);
            previousLeft = a;
            previousRight = b;
        }

        Random reference = new Random(77);
        int expectedFirst = reference.nextInt(EvoliSettings.EVOLUTIONS.size());
        checkEquals(expectedFirst, settings.pickIndex(new Random(77), -1), "first draw matches Random.nextInt");
    }

    private static void randomSelectionSkipsPrevious() {
        EvoliSettings settings = new EvoliSettings(EvoliSettings.RANDOM, 1);
        for (int previous = 0; previous < EvoliSettings.EVOLUTIONS.size(); previous++) {
            for (int seed = 0; seed < 25; seed++) {
                int picked = settings.pickIndex(new Random(seed), previous);
                check(picked != previous, "previous " + previous + " skipped for seed " + seed);
                check(picked >= 0 && picked < EvoliSettings.EVOLUTIONS.size(), "pick stays in range");
            }
        }

        Random reference = new Random(123);
        int candidate = reference.nextInt(EvoliSettings.EVOLUTIONS.size() - 1);
        int expected = candidate >= 3 ? candidate + 1 : candidate;
        checkEquals(expected, settings.pickIndex(new Random(123), 3), "skip draw matches reference formula");

        check(settings.pickIndex(new Random(5), -1) >= 0, "negative previous is ignored");
        check(settings.pickIndex(new Random(5), 7) >= 0, "out of range previous is ignored");
        check(settings.pickIndex(null, 0) >= 0, "null random still returns a slot");
    }

    private static void randomSelectionCoversAll() {
        EvoliSettings settings = new EvoliSettings(EvoliSettings.RANDOM, 1);
        Random random = new Random(2026);
        Set<Integer> seen = new HashSet<>();
        int previous = -1;
        List<Integer> sequence = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            int picked = settings.pickIndex(random, previous);
            sequence.add(picked);
            seen.add(picked);
            previous = picked;
        }
        checkEquals(EvoliSettings.EVOLUTIONS.size(), seen.size(), "all evolutions can be drawn");
        for (int i = 1; i < sequence.size(); i++) {
            check(!sequence.get(i).equals(sequence.get(i - 1)), "no consecutive repeats at step " + i);
        }
    }

    private static void offsetAdvance() {
        EvoliSettings slow = new EvoliSettings(EvoliSettings.RANDOM, 1);
        checkEquals(1, slow.nextOffset(0, 16), "advance by 1");
        checkEquals(0, slow.nextOffset(15, 16), "wrap period at speed 1");
        checkEquals(12, slow.nextOffset(-5, 16), "negative offset wraps");

        EvoliSettings fast = new EvoliSettings(EvoliSettings.RANDOM, 4);
        checkEquals(4, fast.nextOffset(0, 16), "advance by 4");
        checkEquals(3, fast.nextOffset(15, 16), "wrap period at speed 4");
        checkEquals(0, fast.nextOffset(0, 0), "zero period yields zero");
        checkEquals(0, fast.nextOffset(5, -3), "negative period yields zero");
    }

    private static void speedStepBounds() {
        EvoliSettings normal = new EvoliSettings(EvoliSettings.RANDOM, 1);
        checkEquals(11, normal.stepPosition(10, 1, 2, 20), "speed 1 right");
        checkEquals(9, normal.stepPosition(10, -1, 2, 20), "speed 1 left");
        checkEquals(3, normal.stepPosition(2, 1, 2, 20), "starting at min moves right");
        checkEquals(19, normal.stepPosition(20, -1, 2, 20), "starting at max moves left");

        EvoliSettings fast = new EvoliSettings(EvoliSettings.RANDOM, 4);
        checkEquals(14, fast.stepPosition(10, 1, 2, 20), "speed 4 right");
        checkEquals(6, fast.stepPosition(10, -1, 2, 20), "speed 4 left");
        checkEquals(20, fast.stepPosition(18, 1, 2, 20), "clamped at max");
        checkEquals(2, fast.stepPosition(4, -1, 2, 20), "clamped at min");
        checkEquals(20, fast.stepPosition(50, 1, 2, 20), "already beyond max is clamped");
        checkEquals(2, fast.stepPosition(-50, -1, 2, 20), "already below min is clamped");
        checkEquals(5, fast.stepPosition(10, 1, 5, 5), "empty range returns min");
        checkEquals(7, fast.stepPosition(10, 1, 7, 5), "inverted range returns min");

        EvoliSettings overflow = new EvoliSettings(EvoliSettings.RANDOM, 4);
        checkEquals(Integer.MAX_VALUE, overflow.stepPosition(Integer.MAX_VALUE - 1, 1, 0, Integer.MAX_VALUE), "overflow clamps to max");
        checkEquals(Integer.MIN_VALUE, overflow.stepPosition(Integer.MIN_VALUE + 1, -1, Integer.MIN_VALUE, 0), "underflow clamps to min");
    }

    private static void bounceSimulationStaysInBounds() {
        int min = 2;
        int max = 20;
        for (int speed = EvoliSettings.MIN_SPEED; speed <= EvoliSettings.MAX_SPEED; speed++) {
            EvoliSettings settings = new EvoliSettings("Vaporeon", speed);
            int position = min;
            int velocity = 1;
            int distance = 0;
            int previous = position;
            for (int tick = 0; tick < 100; tick++) {
                position = settings.stepPosition(position, velocity, min, max);
                if (position <= min) {
                    velocity = 1;
                } else if (position >= max) {
                    velocity = -1;
                }
                check(position >= min && position <= max, "speed " + speed + " stays in bounds at tick " + tick);
                distance += Math.abs(position - previous);
                previous = position;
            }
            check(distance > 0, "speed " + speed + " moves the icon");
            checkEquals(0, settings.pickIndex(new Random(tickSeed(speed)), -1), "fixed evolution during simulation");
        }
    }

    private static long tickSeed(int speed) {
        return 1000L + speed;
    }
}
