package java.net;

public final class IDN {
    public static final int ALLOW_UNASSIGNED = 0x01;
    public static final int USE_STD3_ASCII_RULES = 0x02;

    private static final String ACE_PREFIX = "xn--";
    private static final int ACE_PREFIX_LENGTH = 4;
    private static final int MAX_LABEL_LENGTH = 63;

    private static final int BASE = 36;
    private static final int TMIN = 1;
    private static final int TMAX = 26;
    private static final int SKEW = 38;
    private static final int DAMP = 700;
    private static final int INITIAL_BIAS = 72;
    private static final int INITIAL_N = 128;

    private IDN() {
    }

    public static String toASCII(String input, int flag) {
        if (input == null)
            throw new NullPointerException();
        if (input.length() == 0)
            return "";
        if (isRootLabel(input))
            return ".";

        StringBuilder out = new StringBuilder(input.length() + 8);
        int p = 0;
        int len = input.length();
        while (p < len) {
            int q = searchDots(input, p);
            out.append(toASCIIInternal(input.substring(p, q), flag));
            if (q != len)
                out.append('.');
            p = q + 1;
        }
        return out.toString();
    }

    public static String toASCII(String input) {
        return toASCII(input, 0);
    }

    public static String toUnicode(String input, int flag) {
        if (input == null)
            throw new NullPointerException();
        if (input.length() == 0)
            return "";
        if (isRootLabel(input))
            return ".";

        StringBuilder out = new StringBuilder(input.length());
        int p = 0;
        int len = input.length();
        while (p < len) {
            int q = searchDots(input, p);
            out.append(toUnicodeInternal(input.substring(p, q), flag));
            if (q != len)
                out.append('.');
            p = q + 1;
        }
        return out.toString();
    }

    public static String toUnicode(String input) {
        return toUnicode(input, 0);
    }

    private static boolean isRootLabel(String s) {
        return s.length() == 1 && isLabelSeparator(s.charAt(0));
    }

    private static boolean isLabelSeparator(char c) {
        return c == '.' || c == '\u3002' || c == '\uFF0E' || c == '\uFF61';
    }

    private static int searchDots(String s, int start) {
        int i;
        int len = s.length();
        for (i = start; i < len; i++) {
            if (isLabelSeparator(s.charAt(i)))
                break;
        }
        return i;
    }

    private static boolean isAllASCII(String input) {
        for (int i = 0; i < input.length(); i++) {
            if (input.charAt(i) > 0x7F)
                return false;
        }
        return true;
    }

    private static boolean isAllASCII(int[] cps) {
        for (int i = 0; i < cps.length; i++) {
            if (cps[i] > 0x7F)
                return false;
        }
        return true;
    }

    private static boolean isLDH(int cp) {
        return (cp >= 'a' && cp <= 'z')
            || (cp >= 'A' && cp <= 'Z')
            || (cp >= '0' && cp <= '9')
            || cp == '-';
    }

    private static void checkStd3ASCII(String label) {
        int n = label.length();
        if (label.charAt(0) == '-' || label.charAt(n - 1) == '-')
            throw new IllegalArgumentException("Has leading or trailing hyphen");
        for (int i = 0; i < n; i++) {
            if (!isLDH(label.charAt(i)))
                throw new IllegalArgumentException("Contains non-LDH ASCII characters");
        }
    }

    private static void checkStd3(int[] cps) {
        int n = cps.length;
        if (cps[0] == '-' || cps[n - 1] == '-')
            throw new IllegalArgumentException("Has leading or trailing hyphen");
        for (int i = 0; i < n; i++) {
            if (cps[i] <= 0x7F && !isLDH(cps[i]))
                throw new IllegalArgumentException("Contains non-LDH ASCII characters");
        }
    }

    private static String toASCIIInternal(String label, int flag) {
        if (label.length() == 0)
            throw new IllegalArgumentException("Empty label is not a legal name");

        boolean useSTD3 = (flag & USE_STD3_ASCII_RULES) != 0;

        if (isAllASCII(label)) {
            if (useSTD3)
                checkStd3ASCII(label);
            if (label.length() > MAX_LABEL_LENGTH)
                throw new IllegalArgumentException("The label in the input is too long");
            return label;
        }

        int[] cps = Nameprep.prepare(toCodePoints(label), (flag & ALLOW_UNASSIGNED) != 0);
        if (cps.length == 0)
            throw new IllegalArgumentException("Empty label is not a legal name");

        if (useSTD3)
            checkStd3(cps);

        String result;
        if (isAllASCII(cps)) {
            result = fromCodePoints(cps, 0, cps.length);
        }
        else {
            if (startsWithAce(cps))
                throw new IllegalArgumentException("The input already starts with ACE prefix");
            result = ACE_PREFIX + encode(cps);
        }

        if (result.length() > MAX_LABEL_LENGTH)
            throw new IllegalArgumentException("The label in the input is too long");
        return result;
    }

    private static String toUnicodeInternal(String label, int flag) {
        if (label.length() == 0)
            return label;

        String dest;
        if (!isAllASCII(label)) {
            try {
                int[] cps = Nameprep.prepare(toCodePoints(label), (flag & ALLOW_UNASSIGNED) != 0);
                dest = fromCodePoints(cps, 0, cps.length);
            }
            catch (IllegalArgumentException e) {
                return label;
            }
        }
        else {
            dest = label;
        }

        if (dest.length() <= ACE_PREFIX_LENGTH
                || !dest.regionMatches(true, 0, ACE_PREFIX, 0, ACE_PREFIX_LENGTH)) {
            return label;
        }

        try {
            int[] decodedCps = decode(dest.substring(ACE_PREFIX_LENGTH));
            String decoded = fromCodePoints(decodedCps, 0, decodedCps.length);
            String verify = toASCIIInternal(decoded, flag);
            if (verify.equalsIgnoreCase(dest))
                return decoded;
        }
        catch (IllegalArgumentException e) {
        }
        return label;
    }

    private static boolean startsWithAce(int[] cps) {
        return cps.length >= ACE_PREFIX_LENGTH
            && (cps[0] == 'x' || cps[0] == 'X')
            && (cps[1] == 'n' || cps[1] == 'N')
            && cps[2] == '-'
            && cps[3] == '-';
    }

    private static int adapt(int delta, int numPoints, boolean first) {
        delta = first ? delta / DAMP : delta / 2;
        delta += delta / numPoints;
        int k = 0;
        while (delta > ((BASE - TMIN) * TMAX) / 2) {
            delta /= BASE - TMIN;
            k += BASE;
        }
        return k + (BASE - TMIN + 1) * delta / (delta + SKEW);
    }

    private static int threshold(int k, int bias) {
        if (k <= bias)
            return TMIN;
        if (k >= bias + TMAX)
            return TMAX;
        return k - bias;
    }

    private static char encodeDigit(int d) {
        return (char)(d < 26 ? 'a' + d : '0' + d - 26);
    }

    private static int decodeDigit(char c) {
        if (c >= 'a' && c <= 'z')
            return c - 'a';
        if (c >= 'A' && c <= 'Z')
            return c - 'A';
        if (c >= '0' && c <= '9')
            return c - '0' + 26;
        return -1;
    }

    static String encode(int[] input) {
        StringBuilder out = new StringBuilder(input.length + 8);
        int n = INITIAL_N;
        int delta = 0;
        int bias = INITIAL_BIAS;

        for (int i = 0; i < input.length; i++) {
            if (input[i] < 0x80)
                out.append((char)input[i]);
        }
        int b = out.length();
        int h = b;
        if (b > 0)
            out.append('-');

        while (h < input.length) {
            int m = Integer.MAX_VALUE;
            for (int i = 0; i < input.length; i++) {
                if (input[i] >= n && input[i] < m)
                    m = input[i];
            }
            if ((long)(m - n) * (h + 1) > Integer.MAX_VALUE - delta)
                throw new IllegalArgumentException("Punycode overflow");
            delta += (m - n) * (h + 1);
            n = m;

            for (int i = 0; i < input.length; i++) {
                int c = input[i];
                if (c < n) {
                    if (delta == Integer.MAX_VALUE)
                        throw new IllegalArgumentException("Punycode overflow");
                    delta++;
                }
                if (c == n) {
                    int q = delta;
                    for (int k = BASE; ; k += BASE) {
                        int t = threshold(k, bias);
                        if (q < t)
                            break;
                        out.append(encodeDigit(t + (q - t) % (BASE - t)));
                        q = (q - t) / (BASE - t);
                    }
                    out.append(encodeDigit(q));
                    bias = adapt(delta, h + 1, h == b);
                    delta = 0;
                    h++;
                }
            }
            if (delta == Integer.MAX_VALUE)
                throw new IllegalArgumentException("Punycode overflow");
            delta++;
            n++;
        }
        return out.toString();
    }

    static int[] decode(String input) {
        int n = INITIAL_N;
        int i = 0;
        int bias = INITIAL_BIAS;
        int len = input.length();
        int[] out = new int[len];
        int outLen = 0;

        int b = input.lastIndexOf('-');
        if (b < 0)
            b = 0;
        for (int j = 0; j < b; j++) {
            char c = input.charAt(j);
            if (c >= 0x80)
                throw new IllegalArgumentException("Bad punycode input");
            out[outLen++] = c;
        }

        for (int p = (b > 0) ? b + 1 : 0; p < len; ) {
            int oldi = i;
            int w = 1;
            for (int k = BASE; ; k += BASE) {
                if (p >= len)
                    throw new IllegalArgumentException("Bad punycode input");
                int d = decodeDigit(input.charAt(p++));
                if (d < 0 || d > (Integer.MAX_VALUE - i) / w)
                    throw new IllegalArgumentException("Bad punycode input");
                i += d * w;
                int t = threshold(k, bias);
                if (d < t)
                    break;
                if (w > Integer.MAX_VALUE / (BASE - t))
                    throw new IllegalArgumentException("Punycode overflow");
                w *= BASE - t;
            }
            bias = adapt(i - oldi, outLen + 1, oldi == 0);
            if (i / (outLen + 1) > Integer.MAX_VALUE - n)
                throw new IllegalArgumentException("Punycode overflow");
            n += i / (outLen + 1);
            i %= outLen + 1;
            if (n > 0x10FFFF || (n >= 0xD800 && n <= 0xDFFF))
                throw new IllegalArgumentException("Bad code point");
            System.arraycopy(out, i, out, i + 1, outLen - i);
            out[i++] = n;
            outLen++;
        }

        int[] result = new int[outLen];
        System.arraycopy(out, 0, result, 0, outLen);
        return result;
    }

    private static int[] toCodePoints(String s) {
        int len = s.length();
        int[] tmp = new int[len];
        int n = 0;
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            if (c >= 0xD800 && c <= 0xDBFF && i + 1 < len) {
                char d = s.charAt(i + 1);
                if (d >= 0xDC00 && d <= 0xDFFF) {
                    tmp[n++] = 0x10000 + ((c - 0xD800) << 10) + (d - 0xDC00);
                    i++;
                    continue;
                }
            }
            if (c >= 0xD800 && c <= 0xDFFF)
                throw new IllegalArgumentException("Unpaired surrogate");
            tmp[n++] = c;
        }
        int[] result = new int[n];
        System.arraycopy(tmp, 0, result, 0, n);
        return result;
    }

    private static String fromCodePoints(int[] cps, int off, int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = off; i < off + len; i++) {
            int cp = cps[i];
            if (cp >= 0x10000) {
                cp -= 0x10000;
                sb.append((char)(0xD800 + (cp >> 10)));
                sb.append((char)(0xDC00 + (cp & 0x3FF)));
            }
            else {
                sb.append((char)cp);
            }
        }
        return sb.toString();
    }

}
