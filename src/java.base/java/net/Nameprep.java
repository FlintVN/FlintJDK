package java.net;

import java.util.Arrays;

final class Nameprep {
    private static final int HANGUL_BASE = 0xAC00;
    private static final int LEADING_BASE = 0x1100;
    private static final int VOWEL_BASE = 0x1161;
    private static final int TRAILING_BASE = 0x11A7;
    private static final int LEADING_COUNT = 19;
    private static final int VOWEL_COUNT = 21;
    private static final int TRAILING_COUNT = 28;
    private static final int SYLLABLE_STRIDE = VOWEL_COUNT * TRAILING_COUNT;
    private static final int SYLLABLE_COUNT = LEADING_COUNT * SYLLABLE_STRIDE;

    private Nameprep() {
    }

    static int[] prepare(int[] source, boolean allowUnassigned) {
        CodePoints buffer = new CodePoints(source.length);
        for (int cp : source) {
            if (!allowUnassigned && contains(NameprepData.UNASSIGNED, cp))
                throw new IllegalArgumentException("Unassigned code point");
            int syllable = cp - HANGUL_BASE;
            if (syllable >= 0 && syllable < SYLLABLE_COUNT) {
                buffer.appendOrdered(LEADING_BASE + syllable / SYLLABLE_STRIDE);
                buffer.appendOrdered(VOWEL_BASE + syllable / TRAILING_COUNT % VOWEL_COUNT);
                int trailing = syllable % TRAILING_COUNT;
                if (trailing != 0)
                    buffer.appendOrdered(TRAILING_BASE + trailing);
            }
            else {
                int index = Arrays.binarySearch(NameprepData.MAP_KEYS, cp);
                if (index < 0)
                    buffer.appendOrdered(cp);
                else {
                    int start = index == 0 ? 0 : NameprepData.MAP_ENDS[index - 1];
                    for (int i = start; i < NameprepData.MAP_ENDS[index]; i++)
                        buffer.appendOrdered(NameprepData.MAP_VALUES[i]);
                }
            }
        }
        buffer.compose();

        boolean hasRightToLeft = false;
        boolean hasLeftToRight = false;
        for (int i = 0; i < buffer.size; i++) {
            int cp = buffer.values[i];
            if (contains(NameprepData.PROHIBITED, cp))
                throw new IllegalArgumentException("Prohibited code point");
            hasRightToLeft |= contains(NameprepData.RIGHT_TO_LEFT, cp);
            hasLeftToRight |= contains(NameprepData.LEFT_TO_RIGHT, cp);
        }
        if (hasRightToLeft && (hasLeftToRight
                || !contains(NameprepData.RIGHT_TO_LEFT, buffer.values[0])
                || !contains(NameprepData.RIGHT_TO_LEFT, buffer.values[buffer.size - 1])))
            throw new IllegalArgumentException("Invalid bidirectional label");
        return Arrays.copyOf(buffer.values, buffer.size);
    }

    private static boolean contains(int[] boundaries, int cp) {
        int index = Arrays.binarySearch(boundaries, cp);
        return index >= 0 ? (index & 1) == 0 : ((-index - 1) & 1) != 0;
    }

    private static int combiningClass(int cp) {
        int index = Arrays.binarySearch(NameprepData.COMBINING_KEYS, cp);
        return index >= 0 ? NameprepData.COMBINING_VALUES[index] : 0;
    }

    private static int compose(int first, int second) {
        int leading = first - LEADING_BASE;
        int vowel = second - VOWEL_BASE;
        if (leading >= 0 && leading < LEADING_COUNT && vowel >= 0 && vowel < VOWEL_COUNT)
            return HANGUL_BASE + (leading * VOWEL_COUNT + vowel) * TRAILING_COUNT;
        int syllable = first - HANGUL_BASE;
        int trailing = second - TRAILING_BASE;
        if (syllable >= 0 && syllable < SYLLABLE_COUNT && syllable % TRAILING_COUNT == 0
                && trailing > 0 && trailing < TRAILING_COUNT)
            return first + trailing;
        int index = Arrays.binarySearch(NameprepData.COMPOSE_KEYS, ((long)first << 21) | second);
        return index < 0 ? -1 : NameprepData.COMPOSE_VALUES[index];
    }

    private static final class CodePoints {
        private int[] values;
        private int size;

        CodePoints(int capacity) {
            values = new int[capacity];
        }

        void appendOrdered(int cp) {
            if (size == values.length)
                values = Arrays.copyOf(values, size * 2);
            int order = combiningClass(cp);
            int index = size++;
            if (order != 0) {
                while (index > 0 && combiningClass(values[index - 1]) > order) {
                    values[index] = values[index - 1];
                    index--;
                }
            }
            values[index] = cp;
        }

        void compose() {
            int starter = -1;
            int previousClass = 0;
            int written = 0;
            for (int i = 0; i < size; i++) {
                int cp = values[i];
                int order = combiningClass(cp);
                if (starter >= 0 && (previousClass < order || previousClass == 0)) {
                    int combined = Nameprep.compose(values[starter], cp);
                    if (combined >= 0) {
                        values[starter] = combined;
                        continue;
                    }
                }
                if (order == 0)
                    starter = written;
                previousClass = order;
                values[written++] = cp;
            }
            size = written;
        }
    }
}
