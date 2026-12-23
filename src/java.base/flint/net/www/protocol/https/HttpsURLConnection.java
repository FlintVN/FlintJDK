package flint.net.www.protocol.https;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ProtocolException;
import java.net.Proxy;
import java.net.URL;
import flint.net.TlsSocket;
import flint.net.www.protocol.http.HttpURLConnection;

public class HttpsURLConnection extends HttpURLConnection {
    private TlsSocket tlsSocket;
    private boolean captureSessionInfo;
    private SessionInfo sessionInfo;
    private String[] sessionFields;

    public static final class SessionInfo {
        public final String protocolVersion;
        public final String cipherSuite;
        public final String subject;
        public final String issuer;
        public final String certificateVersion;
        public final String signatureAlgorithm;
        public final String serialNumber;
        public final long notBefore;
        public final long notAfter;

        private SessionInfo(String[] fields) {
            protocolVersion = fields[0];
            cipherSuite = fields[1];
            subject = fields[2];
            issuer = fields[3];
            certificateVersion = fields[4];
            signatureAlgorithm = fields[5];
            serialNumber = fields[6];
            notBefore = Long.parseLong(fields[7]);
            notAfter = Long.parseLong(fields[8]);
        }
    }

    protected HttpsURLConnection(URL u, Handler handler) {
        this(u, null, handler);
    }

    public HttpsURLConnection(URL u, String host, int port) {
        this(u, new Proxy(Proxy.Type.HTTP, InetSocketAddress.createUnresolved(host, port)), new Handler());
    }

    protected HttpsURLConnection(URL u, Proxy p) {
        this(u, p, new Handler());
    }

    protected HttpsURLConnection(URL u, Proxy p, Handler handler) {
        super(u, p, handler);
    }

    @Override
    protected boolean useFullRequestURI() {
        return false;
    }

    @Override
    protected boolean canFollowRedirect(URL target) {
        if (!super.canFollowRedirect(target) || effectivePort(target) != effectivePort(url))
            return false;
        try {
            return asciiHost(url).equalsIgnoreCase(asciiHost(target));
        }
        catch (ProtocolException e) {
            return false;
        }
    }

    private static int effectivePort(URL url) {
        int port = url.getPort();
        return port == -1 ? url.getDefaultPort() : port;
    }

    @Override
    protected void openSocket() throws IOException {
        String targetHost = asciiHost(url);
        if (targetHost.charAt(0) == '[' && targetHost.charAt(targetHost.length() - 1) == ']')
            targetHost = targetHost.substring(1, targetHost.length() - 1);
        int targetPort = effectivePort(url);
        if (targetPort <= 0 || targetPort > 65535)
            throw new ProtocolException("Invalid port in URL: " + url);

        if (usingProxy())
            throw new ProtocolException("Authenticated HTTPS does not support HTTP CONNECT proxies");
        sessionInfo = null;
        sessionFields = null;
        tlsSocket = TlsSocket.forUrlConnection(targetHost, targetPort, getConnectTimeout(), getReadTimeout());
        String[] fields = tlsSocket.getSessionInfo();
        if (captureSessionInfo)
            sessionInfo = new SessionInfo(fields);
        socketIn = new BufferedInputStream(tlsSocket.getInputStream());
        socketOut = new BufferedOutputStream(tlsSocket.getOutputStream());
        sessionFields = fields;
    }

    public synchronized void enableSessionInfo() {
        captureSessionInfo = true;
    }

    public synchronized SessionInfo getSessionInfo() throws IOException {
        if (sessionInfo == null) {
            connect();
            if (sessionInfo == null) {
                if (sessionFields == null)
                    throw new IOException("TLS session information is unavailable");
                sessionInfo = new SessionInfo(sessionFields);
            }
        }
        return sessionInfo;
    }

    public synchronized String getCipherSuite() {
        if (sessionFields == null)
            throw new IllegalStateException("HTTPS connection has not been established");
        return sessionFields[TlsSocket.SESSION_CIPHER_SUITE];
    }

    @Override
    public synchronized void disconnect() {
        super.disconnect();
        sessionInfo = null;
        sessionFields = null;
    }

    @Override
    protected void closeSocket() {
        if (tlsSocket != null) {
            tlsSocket.close();
            tlsSocket = null;
        }
        super.closeSocket();
        socketIn = null;
        socketOut = null;
    }
}
