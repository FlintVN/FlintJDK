package flint.net;

import java.io.Closeable;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.SocketException;
import java.net.SocketTimeoutException;

public final class TlsSocket implements Closeable {
    private static final int MAX_CA_SIZE = 256 * 1024;
    private static final int MAX_PACKET = 16384;

    public static final int SESSION_PROTOCOL       = 0;
    public static final int SESSION_CIPHER_SUITE   = 1;
    public static final int SESSION_SUBJECT        = 2;
    public static final int SESSION_ISSUER         = 3;
    public static final int SESSION_CERT_VERSION   = 4;
    public static final int SESSION_SIG_ALGORITHM  = 5;
    public static final int SESSION_SERIAL_NUMBER  = 6;
    public static final int SESSION_NOT_BEFORE     = 7;
    public static final int SESSION_NOT_AFTER      = 8;
    public static final int SESSION_INFO_LENGTH    = 9;

    private static byte[] caBundle;

    private volatile long handle;
    private final int readTimeout;
    private final InputStream input;
    private final OutputStream output;

    public TlsSocket(String host, int port, int connectTimeout, int readTimeout) throws IOException {
        this(host, port, connectTimeout, readTimeout, false);
    }

    public static TlsSocket forUrlConnection(String host, int port, int connectTimeout, int readTimeout)
            throws IOException {
        return new TlsSocket(host, port, connectTimeout, readTimeout, true);
    }

    private TlsSocket(String host, int port, int connectTimeout, int readTimeout, boolean urlConnection)
            throws IOException {
        if (host == null)
            throw new NullPointerException("host");
        if (host.isEmpty())
            throw new IllegalArgumentException("host cannot be empty");
        if (port <= 0 || port > 65535)
            throw new IllegalArgumentException("port out of range: " + port);
        if (connectTimeout < 0 || readTimeout < 0)
            throw new IllegalArgumentException("timeout can not be negative");

        this.readTimeout = readTimeout;
        long h;
        try {
            h = open(host, port, loadCaBundle(), urlConnection && connectTimeout == 0 ? -1 : connectTimeout);
        }
        catch (LinkageError e) {
            throw new IOException("Authenticated TLS is unavailable in this firmware");
        }
        if (h == 0)
            throw new IOException("Authenticated TLS connection was not created");
        this.handle = h;
        this.input = new TlsInputStream();
        this.output = new TlsOutputStream();
    }

    private static byte[] loadCaBundle() throws IOException {
        if (caBundle != null)
            return caBundle;
        return loadCaBundle0();
    }

    private static synchronized byte[] loadCaBundle0() throws IOException {
        if (caBundle != null)
            return caBundle;
        try (FileInputStream in = new FileInputStream("/sys/certs/ca.bundle")) {
            long size = in.length();
            if (size <= 0 || size > MAX_CA_SIZE)
                throw new IOException("Invalid CA bundle size");
            int len = (int)size;
            byte[] data = new byte[len];
            if (in.readNBytes(data, 0, len) != len || in.read() != -1)
                throw new IOException("CA bundle size changed while reading");
            caBundle = data;
            return data;
        }
    }

    public InputStream getInputStream() throws IOException {
        active();
        return input;
    }

    public OutputStream getOutputStream() throws IOException {
        active();
        return output;
    }

    public int getReadTimeout() {
        return readTimeout;
    }

    public boolean isClosed() {
        return handle == 0;
    }

    public String[] getSessionInfo() throws IOException {
        return sessionInfo(active());
    }

    public synchronized void close() {
        long h = handle;
        handle = 0;
        if (h != 0)
            close(h);
    }

    private long active() throws IOException {
        long h = handle;
        if (h == 0)
            throw new SocketException("TLS connection is closed");
        return h;
    }

    private static void checkBounds(byte[] b, int off, int len) {
        if (b == null)
            throw new NullPointerException();
        if (off < 0 || len < 0 || len > b.length - off)
            throw new IndexOutOfBoundsException();
    }

    private int readSome(byte[] b, int off, int len) throws IOException {
        checkBounds(b, off, len);
        active();
        if (len == 0)
            return 0;
        if (len > MAX_PACKET)
            len = MAX_PACKET;

        long start = (readTimeout > 0) ? System.nanoTime() : 0;
        for (;;) {
            int n = read(active(), b, off, len);
            if (n > 0)
                return n;
            if (n < 0)
                return -1;
            if (Thread.currentThread().isInterrupted())
                throw new InterruptedIOException("TLS read interrupted");
            if (readTimeout > 0 && (System.nanoTime() - start) / 1000000L >= readTimeout)
                throw new SocketTimeoutException("TLS read timed out");
            Thread.yield();
        }
    }

    private void writeAll(byte[] b, int off, int len) throws IOException {
        checkBounds(b, off, len);
        active();
        while (len > 0) {
            int n = (len > MAX_PACKET) ? MAX_PACKET : len;
            write(active(), b, off, n);
            off += n;
            len -= n;
        }
    }

    private final class TlsInputStream extends InputStream {
        @Override
        public int read() throws IOException {
            byte[] one = new byte[1];
            int n = readSome(one, 0, 1);
            return (n < 0) ? -1 : (one[0] & 255);
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            return readSome(b, off, len);
        }

        @Override
        public void close() {
            TlsSocket.this.close();
        }
    }

    private final class TlsOutputStream extends OutputStream {
        @Override
        public void write(int b) throws IOException {
            byte[] one = new byte[] { (byte)b };
            writeAll(one, 0, 1);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            writeAll(b, off, len);
        }

        @Override
        public void close() {
            TlsSocket.this.close();
        }
    }

    private static native long open(String host, int port, byte[] caBundle, int timeout) throws IOException;
    private static native int read(long handle, byte[] bytes, int offset, int length) throws IOException;
    private static native void write(long handle, byte[] bytes, int offset, int length) throws IOException;
    private static native String[] sessionInfo(long handle) throws IOException;
    private static native void close(long handle);
}
