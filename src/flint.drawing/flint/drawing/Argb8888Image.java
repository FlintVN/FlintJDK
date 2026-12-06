package flint.drawing;

public class Argb8888Image extends Image {
    Argb8888Image(int width, int height) {
        if (((width | height) >>> 16) != 0)
            throw new IllegalArgumentException("Image dimensions are out of range");
        int pixels = width * height;
        if ((pixels >>> 28) != 0)
            throw new IllegalArgumentException("Image data is too large");

        this.width = width;
        this.height = height;
        this.data = new byte[pixels << 2];
    }

    Argb8888Image(int width, int height, byte[] data) {
        if (data == null)
            throw new NullPointerException("data cannot be null");
        if (((width | height) >>> 16) != 0)
            throw new IllegalArgumentException("Image dimensions are out of range");
        int pixels = width * height;
        if ((pixels >>> 28) != 0)
            throw new IllegalArgumentException("Image data is too large");
        if (data.length < (pixels << 2))
            throw new IllegalArgumentException("The image buffer is too small");

        this.width = width;
        this.height = height;
        this.data = data;
    }

    @Override
    public native void getRgb(int[] rgb, int offset, int scanlength, int x, int y, int w, int h);
}
