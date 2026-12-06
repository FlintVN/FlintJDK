package flint.drawing;

public abstract class Graphics {
    static GraphicsFactory factory;
    static int bytesPerPixel = 2;

    protected int x;
    protected int y;

    protected final int width;
    protected final int height;

    protected int clipX;
    protected int clipY;
    protected int clipWidth;
    protected int clipHeight;

    protected byte[] data;

    @SuppressWarnings("this-escape")
    protected Graphics(int width, int height, byte[] data) {
        this.x = 0;
        this.y = 0;
        this.width = width;
        this.height = height;
        this.data = data;
        setClip(0, 0, width, height);
    }

    public static synchronized void setGraphicsFactory(GraphicsFactory factory) {
        if (Graphics.factory != null)
            throw new IllegalStateException("Graphics factory has been previously configured and cannot be reconfigured");
        Graphics.factory = factory;
    }

    /**
     * Selects the drawing backend from the primary display's pixel size.
     * Called once by the platform display layer before any surface or image
     * is created. Idempotent for the same size.
     */
    public static synchronized void configure(int bytesPerPixel) {
        if (bytesPerPixel != 2 && bytesPerPixel != 4)
            throw new IllegalArgumentException("Unsupported display pixel size: " + bytesPerPixel);
        if (factory != null) {
            if (Graphics.bytesPerPixel != bytesPerPixel)
                throw new IllegalStateException("Graphics has already been configured for " + Graphics.bytesPerPixel + " bytes per pixel");
            return;
        }
        Graphics.bytesPerPixel = bytesPerPixel;
    }

    public static synchronized int getBytesPerPixel() {
        return bytesPerPixel;
    }

    public static Graphics create(int width, int height, byte[] buff) {
        ensureFactoryNotNull();
        return factory.createGraphic(width, height, buff);
    }

    public static Graphics create(Image img) {
        if (!img.isMutable())
            throw new IllegalStateException("immutable image");
        ensureFactoryNotNull();
        return factory.createGraphic(img.width, img.height, img.data);
    }

    static GraphicsFactory getGraphicsFactory() {
        ensureFactoryNotNull();
        return factory;
    }

    private static synchronized void ensureFactoryNotNull() {
        if (factory == null)
            factory = bytesPerPixel == 4 ? Argb8888Graphics.getGraphicsFactory() : Rgb565Graphics.getGraphicsFactory();
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getClipX() {
        return clipX;
    }

    public int getClipY() {
        return clipY;
    }

    public int getClipWidth() {
        return clipWidth;
    }

    public int getClipHeight() {
        return clipHeight;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public native boolean isVisible(int x, int y, int w, int h);

    public void setTransform(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void translate(int x, int y) {
        this.x += x;
        this.y += y;
    }

    public void resetClip() {
        setClip0(0, 0, width, height, ClipMode.REPLACE.value);
    }

    public void setClip(Rectangle clip) {
        setClip0(clip.x, clip.y, clip.width, clip.height, ClipMode.REPLACE.value);
    }

    public void setClip(Rectangle clip, ClipMode mode) {
        setClip0(clip.x, clip.y, clip.width, clip.height, mode.value);
    }

    public void setClip(int x, int y, int w, int h) {
        setClip0(x, y, w, h, ClipMode.REPLACE.value);
    }

    public void setClip(int x, int y, int w, int h, ClipMode mode) {
        setClip0(x, y, w, h, mode.value);
    }

    private native void setClip0(int x, int y, int w, int h, int mode);

    public abstract void clear();

    public abstract void clear(int color);

    public abstract void clear(int x, int y, int w, int h);

    public abstract void clear(int color, int x, int y, int w, int h);

    public void drawLine(int color, Rectangle rect) {
        drawLine(color, rect.x, rect.y, rect.width, rect.height);
    }

    public abstract void drawLine(int color, int x1, int y1, int x2, int y2);

    public void drawRect(int color, Rectangle rect) {
        drawRect(color, rect.x, rect.y, rect.width, rect.height);
    }

    public abstract void drawRect(int color, int x, int y, int w, int h);

    public void fillRect(int color, Rectangle rect) {
        fillRect(color, rect.x, rect.y, rect.width, rect.height);
    }

    public abstract void fillRect(int color, int x, int y, int w, int h);

    public void drawRoundRect(int color, Rectangle rect, int r) {
        drawRoundRect(color, rect.x, rect.y, rect.width, rect.height, r, r, r, r);
    }

    public void drawRoundRect(int color, Rectangle rect, int r1, int r2, int r3, int r4) {
        drawRoundRect(color, rect.x, rect.y, rect.width, rect.height, r1, r2, r3, r4);
    }

    public void drawRoundRect(int color, int x, int y, int w, int h, int r) {
        drawRoundRect(color, x, y, w, h, r, r, r, r);
    }

    public abstract void drawRoundRect(int color, int x, int y, int w, int h, int r1, int r2, int r3, int r4);

    public void fillRoundRect(int color, Rectangle rect, int r) {
        fillRoundRect(color, rect.x, rect.y, rect.width, rect.height, r, r, r, r);
    }

    public void fillRoundRect(int color, Rectangle rect, int r1, int r2, int r3, int r4) {
        fillRoundRect(color, rect.x, rect.y, rect.width, rect.height, r1, r2, r3, r4);
    }

    public void fillRoundRect(int color, int x, int y, int w, int h, int r) {
        fillRoundRect(color, x, y, w, h, r, r, r, r);
    }

    public abstract void fillRoundRect(int color, int x, int y, int w, int h, int r1, int r2, int r3, int r4);

    public void drawEllipse(int color, Rectangle rect) {
        drawEllipse(color, rect);
    }

    public abstract void drawEllipse(int color, int x, int y, int w, int h);

    public void fillEllipse(int color, Rectangle rect) {
        fillEllipse(color, rect);
    }

    public abstract void fillEllipse(int color, int x, int y, int w, int h);

    public void drawArc(int color, Rectangle rect, float startAngle, float sweepAngle) {
        drawArc(color, rect.x, rect.y, rect.width, rect.height, startAngle, sweepAngle);
    }

    public abstract void drawArc(int color, int x, int y, int w, int h, float startAngle, float sweepAngle);

    public void fillArc(int color, Rectangle rect, float startAngle, float sweepAngle) {
        fillArc(color, rect.x, rect.y, rect.width, rect.height, startAngle, sweepAngle);
    }

    public abstract void fillArc(int color, int x, int y, int w, int h, float startAngle, float sweepAngle);

    public abstract void drawPolygon(int color, Point[] points);

    public abstract void fillPolygon(int color, Point[] points);

    public void drawString(String str, Font font, int color, Point p) {
        drawString(str, font, color, p.x, p.y);
    }

    public static native Size measureString(String str, Font font);

    public static native int measureStringWidth(String str, Font font);

    public static native int measureStringHeight(String str, Font font);

    public abstract void drawString(String str, Font font, int color, int x, int y);

    public void drawImage(Image img, Point p) {
        drawImage(img, p.x, p.y, img.width, img.height);
    }

    public void drawImage(Image img, int x, int y) {
        drawImage(img, x, y, img.width, img.height);
    }

    public abstract void drawImage(Image img, int x, int y, int w, int h);

    public abstract void drawRgb(int[] rgbData, int offset, int scanlength, int x, int y, int width, int height, boolean processAlpha);

    public abstract void drawRegion(Image src, int sx, int sy, int sw, int sh, int transform, int dx, int dy);
}
