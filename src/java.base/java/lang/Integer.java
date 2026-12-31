package java.lang;

public final class Integer extends Number implements Comparable<Integer> {
    public static final int SIZE = 32;
    public static final int BYTES = SIZE / Byte.SIZE;
    public static final int MIN_VALUE = 0x80000000;
    public static final int MAX_VALUE = 0x7fffffff;
    @SuppressWarnings("unchecked")
    public static final Class<Integer> TYPE = (Class<Integer>)Class.getPrimitiveClass("int");

    private final int value;

    static char digitToChar(int i) {
        if (0 <= i && i < 10)
            return (char)(i + '0');
        else if (10 <= i && i < Character.MAX_RADIX)
            return (char)(i - 10 + 'a');
        throw new NumberFormatException("Cannot convert number " + i + " to char");
    }

    public static String toString(int i, int radix) {
        if (radix < Character.MIN_RADIX || radix > Character.MAX_RADIX)
            radix = 10;

        if (radix == 10)
            return toString(i);

        byte[] buf = new byte[33];
        boolean negative = (i < 0);
        int charPos = buf.length - 1;

        if (!negative)
            i = -i;

        while (i <= -radix) {
            buf[charPos--] = (byte)digitToChar(-(i % radix));
            i = i / radix;
        }
        buf[charPos] = (byte)digitToChar(-i);

        if (negative)
            buf[--charPos] = '-';

        return new String(buf, charPos, (33 - charPos), (byte)0);
    }

    public static String toUnsignedString(int i, int radix) {
        return Long.toUnsignedString(toUnsignedLong(i), radix);
    }

    public static String toHexString(int i) {
        return toUnsignedString0(i, 4);
    }

    public static String toOctalString(int i) {
        return toUnsignedString0(i, 3);
    }

    public static String toBinaryString(int i) {
        return toUnsignedString0(i, 1);
    }

    private static String toUnsignedString0(int val, int shift) {
        int mag = Integer.SIZE - Integer.numberOfLeadingZeros(val);
        int chars = (mag + (shift - 1)) / shift;
        if (chars < 1)
            chars = 1;
        byte[] buf = new byte[chars];
        formatUnsignedInt(val, shift, buf, chars);
        return new String(buf, (byte)0);
    }

    private static void formatUnsignedInt(int val, int shift, byte[] buf, int len) {
        int charPos = len;
        int radix = 1 << shift;
        int mask = radix - 1;
        do {
            buf[--charPos] = (byte)digitToChar(val & mask);
            val >>>= shift;
        } while (charPos > 0);
    }

    public static String toString(int i) {
        int size = stringSize(i);
        byte[] buf = new byte[size];
        getChars(i, size, buf);
        return new String(buf, (byte)0);
    }

    public static String toUnsignedString(int i) {
        return Long.toString(toUnsignedLong(i));
    }

    static int getChars(int i, int index, byte[] buf) {
        boolean negative = (i < 0);
        if (!negative)
            i = -i;

        do {
            buf[--index] = (byte)(-(i % 10) + '0');
            i /= 10;
        } while (i < 0);

        if (negative)
            buf[--index] = '-';

        return index;
    }

    static native int stringSize(int x);

    public static int parseInt(String s, int radix) throws NumberFormatException {
        if (s == null)
            throw new NumberFormatException("Cannot parse null string");
        return parseInt(s, 0, s.length(), radix);
    }

    public static int parseInt(CharSequence s, int beginIndex, int endIndex, int radix) throws NumberFormatException {
        if (s == null)
            throw new NumberFormatException("Cannot parse null string");
        if (radix < Character.MIN_RADIX)
            throw new NumberFormatException("radix " + radix + " less than 2");
        if (radix > Character.MAX_RADIX)
            throw new NumberFormatException("radix " + radix + " greater than 36");

        boolean negative = false;
        int i = beginIndex;
        int limit = -Integer.MAX_VALUE;

        if (i < endIndex) {
            char firstChar = s.charAt(i);
            if (firstChar < '0') {
                if (firstChar == '-') {
                    negative = true;
                    limit = Integer.MIN_VALUE;
                }
                else if (firstChar != '+')
                    throw NumberFormatException.forCharSequence(s, beginIndex, endIndex, i);
                i++;
                if (i == endIndex)
                    throw NumberFormatException.forCharSequence(s, beginIndex, endIndex, i);
            }
            int multmin = limit / radix;
            int result = 0;
            while (i < endIndex) {
                int digit = Character.digit(s.charAt(i), radix);
                if (digit < 0 || result < multmin)
                    throw NumberFormatException.forCharSequence(s, beginIndex, endIndex, i);
                result *= radix;
                if (result < limit + digit)
                    throw NumberFormatException.forCharSequence(s, beginIndex, endIndex, i);
                i++;
                result -= digit;
            }
            return negative ? result : -result;
        }
        else
            throw NumberFormatException.forInputString("", radix);
    }

    public static int parseInt(String s) throws NumberFormatException {
        return parseInt(s, 10);
    }

    public static int parseUnsignedInt(String s, int radix) throws NumberFormatException {
        if (s == null)
            throw new NumberFormatException("Cannot parse null string");

        int len = s.length();
        if (len > 0) {
            char firstChar = s.charAt(0);
            if (firstChar == '-')
                throw new NumberFormatException("Illegal leading minus sign on unsigned string " + s);
            else if (len <= 5 || (radix == 10 && len <= 9))
                return parseInt(s, radix);
            else {
                long ell = Long.parseLong(s, radix);
                if ((ell & 0xffff_ffff_0000_0000L) == 0)
                    return (int)ell;
                else
                    throw new NumberFormatException("String value " + s + " exceeds range of unsigned int.");
            }
        }
        else
            throw NumberFormatException.forInputString(s, radix);
    }

    public static int parseUnsignedInt(CharSequence s, int beginIndex, int endIndex, int radix) throws NumberFormatException {
        int start = beginIndex, len = endIndex - beginIndex;

        if (len > 0) {
            char firstChar = s.charAt(start);
            if (firstChar == '-')
                throw new NumberFormatException("Illegal leading minus sign on unsigned string " + s);
            else if (len <= 5 || (radix == 10 && len <= 9))
                return parseInt(s, start, start + len, radix);
            else {
                long ell = Long.parseLong(s, start, start + len, radix);
                if ((ell & 0xffff_ffff_0000_0000L) == 0)
                    return (int)ell;
                else
                    throw new NumberFormatException("String value " + s + " exceeds range of unsigned int.");
            }
        }
        else
            throw new NumberFormatException("");
    }

    public static int parseUnsignedInt(String s) throws NumberFormatException {
        return parseUnsignedInt(s, 10);
    }

    public static Integer valueOf(String s, int radix) throws NumberFormatException {
        return Integer.valueOf(parseInt(s, radix));
    }

    public static Integer valueOf(String s) throws NumberFormatException {
        return Integer.valueOf(parseInt(s, 10));
    }

    public static Integer valueOf(int i) {
        return new Integer(i);
    }

    public Integer(int value) {
        this.value = value;
    }

    public Integer(String s) throws NumberFormatException {
        this.value = parseInt(s, 10);
    }

    @Override
    public byte byteValue() {
        return (byte)value;
    }

    @Override
    public short shortValue() {
        return (short)value;
    }

    @Override
    public int intValue() {
        return value;
    }

    @Override
    public long longValue() {
        return (long)value;
    }

    @Override
    public float floatValue() {
        return (float)value;
    }

    @Override
    public double doubleValue() {
        return (double)value;
    }

    @Override
    public String toString() {
        return toString(value);
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(value);
    }

    public static int hashCode(int value) {
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Integer)
            return value == ((Integer)obj).intValue();
        return false;
    }

    public static Integer decode(String nm) throws NumberFormatException {
        int radix = 10;
        int index = 0;
        boolean negative = false;
        int result;

        if (nm.isEmpty())
            throw new NumberFormatException("Zero length string");
        char firstChar = nm.charAt(0);
        if (firstChar == '-') {
            negative = true;
            index++;
        }
        else if (firstChar == '+')
            index++;

        if (nm.startsWith("0x", index) || nm.startsWith("0X", index)) {
            index += 2;
            radix = 16;
        }
        else if (nm.startsWith("#", index)) {
            index ++;
            radix = 16;
        }
        else if (nm.startsWith("0", index) && nm.length() > 1 + index) {
            index ++;
            radix = 8;
        }

        if (nm.startsWith("-", index) || nm.startsWith("+", index))
            throw new NumberFormatException("Sign character in wrong position");

        try {
            result = parseInt(nm, index, nm.length(), radix);
            result = negative ? -result : result;
        }
        catch (NumberFormatException e) {
            String constant = negative ? ("-" + nm.substring(index)) : nm.substring(index);
            result = parseInt(constant, radix);
        }
        return result;
    }

    @Override
    public int compareTo(Integer anotherInteger) {
        return compare(this.value, anotherInteger.value);
    }

    public static native int compare(int x, int y);

    public static native int compareUnsigned(int x, int y);

    public static native long toUnsignedLong(int x);

    public static native int divideUnsigned(int dividend, int divisor);

    public static native int remainderUnsigned(int dividend, int divisor);

    public static native int highestOneBit(int i);

    public static native int lowestOneBit(int i);

    public static native int numberOfLeadingZeros(int i);

    public static native int numberOfTrailingZeros(int i);

    public static native int bitCount(int i);

    public static native int rotateLeft(int i, int distance);

    public static native int rotateRight(int i, int distance);

    public static native int reverse(int i);

    public static native int compress(int i, int mask);

    public static native int expand(int i, int mask);

    public static native int signum(int i);

    public static native int reverseBytes(int i);

    public static native int sum(int a, int b);

    public static native int max(int a, int b);

    public static native int min(int a, int b);
}
