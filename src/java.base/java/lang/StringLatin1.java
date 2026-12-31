package java.lang;

final class StringLatin1 {
    public static String replace(byte[] value, char oldChar, char newChar) {
        if (oldChar > 255)
            return null;
        int i = 0;
        int len = value.length;
        byte oldCh = (byte)oldChar;
        if (newChar < 256) {
            byte[] ret = null;
            for (; i < len; i++) {
                if (value[i] == oldCh) {
                    ret = new byte[len];
                    System.arraycopy(value, 0, ret, 0, i);
                    ret[i] = (byte)newChar;
                    break;
                }
            }
            for (; i < len; i++) {
                byte c = value[i];
                ret[i] = (c == oldCh) ? (byte)newChar : c;
            }
            return (ret == null) ? null : new String(ret, (byte)0);
        }
        else {
            byte[] ret = null;
            for (; i < len; i++) {
                if (value[i] == oldCh) {
                    ret = new byte[len << 1];
                    for (int j = 0; j < i; j++)
                        ret[j << 1] = value[j];
                    int index = i << 1;
                    ret[index] = (byte)newChar;
                    ret[index + 1] = (byte)(newChar >>> 8);
                    break;
                }
            }
            for (; i < len; i++) {
                byte c = value[i];
                int index = i << 1;
                if (c == oldCh) {
                    ret[index] = (byte)newChar;
                    ret[index + 1] = (byte)(newChar >>> 8);
                }
                else
                    ret[index] = c;
            }
            return (ret == null) ? null : new String(ret, (byte)1);
        }
    }

    public static String[] split(byte[] value) {
        int len = value.length;
        String[] ret = new String[len];
        for (int i = 0; i < len; i++)
            ret[i] = new String(value, i, 1, (byte)0);
        return ret;
    }

    public static String[] split(byte[] value, char ch) {
        if (ch > 255)
            return null;
        int len = value.length;
        int arrayCount = 1;
        byte c = (byte)ch;
        for (int i = 0; i < len; i++) {
            if (c == value[i])
                arrayCount++;
        }
        if (arrayCount == 1)
            return null;
        String[] ret = new String[arrayCount];
        int index = 0;
        int start = 0;
        for (int i = 0; i < len; i++) {
            if (c == value[i]) {
                ret[index] = new String(value, start, i - start, (byte)0);
                start = i + 1;
                index++;
            }
        }
        if (start < len)
            ret[index] = new String(value, start, len - start, (byte)0);
        return ret;
    }

    public static String toLowerCase(byte[] value) {
        int i;
        int length = value.length;
        byte[] ret = null;
        for (i = 0; i < length; i++) {
            int c = value[i] & 0xFF;
            if ((('A' <= c) && (c <= 'Z')) || (('À' <= c) && (c <= 'Ö')) || (c == 'Ø')) {
                ret = new byte[length];
                System.arraycopy(value, 0, ret, 0, i);
                ret[i] = (byte)(c + 32);
                i++;
                break;
            }
        }
        for (; i < length; i++) {
            int c = value[i] & 0xFF;
            if ((('A' <= c) && (c <= 'Z')) || (('À' <= c) && (c <= 'Ö')) || (c == 'Ø'))
                ret[i] = (byte)(c + 32);
            else
                ret[i] = (byte)c;
        }
        return (ret == null) ? null : new String(ret, (byte)0);
    }

    public static String toUpperCase(byte[] value) {
        int i;
        int length = value.length;
        byte[] ret = null;
        for (i = 0; i < length; i++) {
            int c = value[i] & 0xFF;
            if ((('a' <= c) && (c <= 'z')) || (('à' <= c) && (c <= 'ö')) || (c == 'ø')) {
                ret = new byte[length];
                System.arraycopy(value, 0, ret, 0, i);
                ret[i] = (byte)(c - 32);
                i++;
                break;
            }
        }
        for (; i < length; i++) {
            int c = value[i] & 0xFF;
            if ((('a' <= c) && (c <= 'z')) || (('à' <= c) && (c <= 'ö')) || (c == 'ø'))
                ret[i] = (byte)(c - 32);
            else
                ret[i] = (byte)c;
        }
        return (ret == null) ? null : new String(ret, (byte)0);
    }

    public static String trim(byte[] value) {
        int len = value.length;
        int st = 0;
        while ((st < len) && ((value[st] & 0xFF) <= ' '))
            st++;
        while ((st < len) && ((value[len - 1] & 0xFF) <= ' '))
            len--;
        return ((st > 0) || (len < value.length)) ? new String(value, st, len - st, (byte)0) : null;
    }
}
