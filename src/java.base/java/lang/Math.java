package java.lang;

import java.util.Random;

public final class Math {
    public static final double E = 2.718281828459045;
    public static final double PI = 3.141592653589793;
    public static final double TAU = 2.0 * PI;

    static final int FLOAT_SIGNIFICAND_WIDTH = Float.PRECISION;
    static final int FLOAT_MIN_SUB_EXPONENT = Float.MIN_EXPONENT - (FLOAT_SIGNIFICAND_WIDTH - 1);
    static final int FLOAT_EXP_BIAS = (1 << (Float.SIZE - FLOAT_SIGNIFICAND_WIDTH - 1)) - 1;
    static final int FLOAT_SIGN_BIT_MASK = 1 << (Float.SIZE - 1);
    static final int FLOAT_EXP_BIT_MASK = ((1 << (Float.SIZE - FLOAT_SIGNIFICAND_WIDTH)) - 1) << (FLOAT_SIGNIFICAND_WIDTH - 1);
    static final int FLOAT_SIGNIF_BIT_MASK = (1 << (FLOAT_SIGNIFICAND_WIDTH - 1)) - 1;
    static final int FLOAT_MAG_BIT_MASK = FLOAT_EXP_BIT_MASK | FLOAT_SIGNIF_BIT_MASK;

    static final int DOUBLE_SIGNIFICAND_WIDTH = Double.PRECISION;
    static final int DOUBLE_MIN_SUB_EXPONENT = Double.MIN_EXPONENT - (DOUBLE_SIGNIFICAND_WIDTH - 1);
    static final int DOUBLE_EXP_BIAS = (1 << (Double.SIZE - DOUBLE_SIGNIFICAND_WIDTH - 1)) - 1;
    static final long DOUBLE_SIGN_BIT_MASK = 1L << (Double.SIZE - 1);
    static final long DOUBLE_EXP_BIT_MASK = ((1L << (Double.SIZE - DOUBLE_SIGNIFICAND_WIDTH)) - 1) << (DOUBLE_SIGNIFICAND_WIDTH - 1);
    static final long DOUBLE_SIGNIF_BIT_MASK = (1L << (DOUBLE_SIGNIFICAND_WIDTH - 1)) - 1;
    static final long DOUBLE_MAG_BIT_MASK = DOUBLE_EXP_BIT_MASK | DOUBLE_SIGNIF_BIT_MASK;

    private Math() {

    }

    public static native double sin(double a);

    public static native double cos(double a);

    public static native double tan(double a);

    public static native double asin(double a);

    public static native double acos(double a);

    public static native double atan(double a);

    public static native double toRadians(double angdeg);

    public static native double toDegrees(double angrad);

    public static native double exp(double a);

    public static native double log(double a);

    public static native double log10(double a);

    public static native double sqrt(double a);

    public static native double cbrt(double a);

    public static native double IEEEremainder(double f1, double f2);

    public static native double ceil(double a);

    public static native double floor(double a);

    public static native double rint(double a);

    public static native double atan2(double y, double x);

    public static native double pow(double a, double b);

    public static native int round(float a);

    public static native long round(double a);

    private static final Random rng = new Random();

    public static double random() {
        return rng.nextDouble();
    }

    public static native int addExact(int x, int y);

    public static native long addExact(long x, long y);

    public static native int subtractExact(int x, int y);

    public static native long subtractExact(long x, long y);

    public static native int multiplyExact(int x, int y);

    public static native long multiplyExact(long x, int y);

    public static native long multiplyExact(long x, long y);

    public static native int divideExact(int x, int y);

    public static native long divideExact(long x, long y);

    public static native int floorDivExact(int x, int y);

    public static native long floorDivExact(long x, long y);

    public static native int ceilDivExact(int x, int y);

    public static native long ceilDivExact(long x, long y);

    public static native int incrementExact(int a);

    public static native long incrementExact(long a);

    public static native int decrementExact(int a);

    public static native long decrementExact(long a);

    public static native int negateExact(int a);

    public static native long negateExact(long a);

    public static native int toIntExact(long value);

    public static native long multiplyFull(int x, int y);

    public static native long multiplyHigh(long x, long y);

    public static native long unsignedMultiplyHigh(long x, long y);

    public static native int floorDiv(int x, int y);

    public static native long floorDiv(long x, int y);

    public static native long floorDiv(long x, long y);

    public static native int floorMod(int x, int y);

    public static native int floorMod(long x, int y);

    public static native long floorMod(long x, long y);

    public static native int ceilDiv(int x, int y);

    public static native long ceilDiv(long x, int y);

    public static native long ceilDiv(long x, long y);

    public static native int ceilMod(int x, int y);

    public static native int ceilMod(long x, int y);

    public static native long ceilMod(long x, long y);

    public static native int abs(int a);

    public static native long abs(long a);

    public static native float abs(float a);

    public static native double abs(double a);

    public static native int max(int a, int b);

    public static native long max(long a, long b);

    public static native float max(float a, float b);

    public static native double max(double a, double b);

    public static native int min(int a, int b);

    public static native long min(long a, long b);

    public static native float min(float a, float b);

    public static native double min(double a, double b);

    public static native int clamp(long value, int min, int max);

    public static long clamp(long value, long min, long max) {
        if (min > max)
            throw new IllegalArgumentException(min + " > " + max);
        return Math.min(max, Math.max(value, min));
    }

    public static double clamp(double value, double min, double max) {
        if (!(min < max)) {
            if (Double.isNaN(min))
                throw new IllegalArgumentException("min is NaN");
            if (Double.isNaN(max))
                throw new IllegalArgumentException("max is NaN");
            if (Double.compare(min, max) > 0)
                throw new IllegalArgumentException(min + " > " + max);
        }
        return Math.min(max, Math.max(value, min));
    }

    public static native float clamp(float value, float min, float max);

    public static native double signum(double d);

    public static native float signum(float f);

    public static native double sinh(double x);

    public static native double cosh(double x);

    public static native double tanh(double x);

    public static native double hypot(double x, double y);

    public static native double expm1(double x);

    public static native double log1p(double x);

    public static native float copySign(float magnitude, float sign);

    public static native double copySign(double magnitude, double sign);

    public static native int getExponent(float f);

    public static native int getExponent(double d);

    public static native double nextAfter(double start, double direction);

    public static native float nextAfter(float start, double direction);

    public static native double nextUp(double d);

    public static native float nextUp(float f);

    public static native double nextDown(double d);

    public static native float nextDown(float f);

    public static native double scalb(double d, int scaleFactor);

    public static native float scalb(float f, int scaleFactor);
}
