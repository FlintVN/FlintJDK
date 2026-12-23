package flint.drawing;

import java.io.*;

public class Font {
    private byte[] fontData;

    public Font(String fontPath) throws IOException {
        try(FileInputStream inputStream = new FileInputStream(fontPath)) {
            initFontData(inputStream);
        }
        catch (IOException e) {
            throw e;
        }
    }

    public Font(InputStream inputStream) throws IOException {
        initFontData(inputStream);
    }

    private void initFontData(InputStream inputStream) throws IOException {
        fontData = inputStream.readAllBytes();
    }

    public native Size measure(char c);

    public native Size measure(String str);

    public native Size measure(String str, int beginIndex, int endIndex);

    public native int measureWidth(char c);

    public native int measureWidth(String str);

    public native int measureWidth(String str, int beginIndex, int endIndex);

    public native int measureHeight(char c);

    public native int measureHeight(String str);

    public native int measureHeight(String str, int beginIndex, int endIndex);
}
