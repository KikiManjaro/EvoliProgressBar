import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Pure settings and animation logic for the indeterminate Eevee progress bar.
 *
 * <p>This class has no Swing or IntelliJ Platform dependency so it can be compiled and
 * tested with a plain JDK. The persisted state is read and written by
 * {@code EvoliSettingsState}; this class only normalises values and makes the choices.
 *
 * <p>Design decisions:
 * <ul>
 *   <li>The seven evolution slots follow the existing sprites in {@code Icons}:
 *       forward icons 2, 4, 6, 8, 10, 12, 14 and reverse icons 3, 5, 7, 9, 11, 13, 15.
 *       Dominant sprite colours identify the order below, so a fixed name always paints
 *       the matching forward and reverse frames of the same evolution.</li>
 *   <li>An unknown persisted name (for example after a manual XML edit or a removed
 *       sprite) falls back to random instead of throwing, so the bar never breaks.</li>
 *   <li>Speed is an integer number of pixels added to the offset on every paint tick,
 *       clamped to {@code [MIN_SPEED, MAX_SPEED]}. The default 1 reproduces the
 *       historical animation exactly.</li>
 *   <li>Random selection takes an injected {@link Random} and the previously displayed
 *       index, which makes it deterministic in tests and avoids showing the same
 *       evolution on two consecutive bounces.</li>
 * </ul>
 */
public final class EvoliSettings {

    /** Stored and displayed value meaning "pick a random evolution each bounce". */
    public static final String RANDOM_LABEL = "Random";
    public static final String RANDOM = "";

    public static final int MIN_SPEED = 1;
    public static final int MAX_SPEED = 4;
    public static final int DEFAULT_SPEED = 1;

    public static final List<String> EVOLUTIONS = Collections.unmodifiableList(Arrays.asList(
            "Vaporeon",
            "Jolteon",
            "Flareon",
            "Espeon",
            "Umbreon",
            "Leafeon",
            "Glaceon"));

    private final String evolution;
    private final int speed;

    public EvoliSettings(String evolution, int speed) {
        this.evolution = normalizeEvolution(evolution);
        this.speed = clampSpeed(speed);
    }

    /**
     * Maps a user or XML value to a canonical evolution name, or {@link #RANDOM} when the
     * value is blank, "Random" or not a known evolution. Matching is case-insensitive and
     * ignores surrounding spaces.
     */
    public static String normalizeEvolution(String name) {
        if (name == null) {
            return RANDOM;
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return RANDOM;
        }
        for (String candidate : EVOLUTIONS) {
            if (candidate.equalsIgnoreCase(trimmed)) {
                return candidate;
            }
        }
        return RANDOM;
    }

    /** Clamps a speed value into {@code [MIN_SPEED, MAX_SPEED]}. */
    public static int clampSpeed(int speed) {
        if (speed < MIN_SPEED) {
            return MIN_SPEED;
        }
        if (speed > MAX_SPEED) {
            return MAX_SPEED;
        }
        return speed;
    }

    public String getEvolution() {
        return evolution;
    }

    public boolean isRandom() {
        return RANDOM.equals(evolution);
    }

    public int getSpeed() {
        return speed;
    }

    /**
     * Index of the fixed evolution in {@link #EVOLUTIONS}, or -1 in random mode.
     */
    public int getFixedIndex() {
        return isRandom() ? -1 : EVOLUTIONS.indexOf(evolution);
    }

    /**
     * Picks the evolution slot to display, in {@code [0, EVOLUTIONS.size())}.
     *
     * <p>When an evolution is fixed the result is always its index. In random mode the
     * result is drawn from {@code random}; if {@code previousIndex} is a valid slot the
     * draw excludes it so two consecutive bounces never show the same evolution. A null
     * random falls back to a fresh {@link Random}.
     */
    public int pickIndex(Random random, int previousIndex) {
        if (!isRandom()) {
            return getFixedIndex();
        }
        int count = EVOLUTIONS.size();
        Random source = random != null ? random : new Random();
        if (previousIndex < 0 || previousIndex >= count) {
            return source.nextInt(count);
        }
        int candidate = source.nextInt(count - 1);
        return candidate >= previousIndex ? candidate + 1 : candidate;
    }

    /**
     * Advances the walking offset by {@code speed} pixels, wrapping in
     * {@code [0, period)}. A non-positive period safely yields 0.
     */
    public int nextOffset(int offset, int period) {
        if (period <= 0) {
            return 0;
        }
        int next = (offset + speed) % period;
        return next < 0 ? next + period : next;
    }

    /**
     * Moves the bouncing icon by {@code velocity * speed} pixels and clamps the result
     * into {@code [min, max]} (or returns {@code min} when the range is empty). The long
     * intermediate keeps extreme positions and speeds free of integer overflow.
     */
    public int stepPosition(int position, int velocity, int min, int max) {
        if (min >= max) {
            return min;
        }
        long next = (long) position + (long) velocity * speed;
        if (next <= min) {
            return min;
        }
        if (next >= max) {
            return max;
        }
        return (int) next;
    }
}
