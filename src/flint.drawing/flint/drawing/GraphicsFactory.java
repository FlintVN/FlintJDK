package flint.drawing;

public interface GraphicsFactory {
    Graphics createGraphic(int width, int height, Object... args);

    Image createImage(int width, int height);

    Image createImage(byte[] imageData, int off, int len);

    Image createImage(int[] rgb, int w, int h, boolean processAlpha);

    Image createImage(Image src, int x, int y, int w, int h, int transform);
}
