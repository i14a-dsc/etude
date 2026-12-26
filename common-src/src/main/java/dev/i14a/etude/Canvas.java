package dev.i14a.etude;

public interface Canvas {
    int width();

    int height();

    void fill(int x, int y, int w, int h, int argb);

    default void fillF(float x, float y, float w, float h, int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        int rgb = argb & 0xFFFFFF;
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        int x1 = (int) Math.ceil(x + w);
        int y1 = (int) Math.ceil(y + h);
        for (int px = x0; px < x1; px++) {
            float coverX = Math.min(x + w, px + 1) - Math.max(x, px);
            if (coverX <= 0) {
                continue;
            }
            for (int py = y0; py < y1; py++) {
                float coverY = Math.min(y + h, py + 1) - Math.max(y, py);
                if (coverY <= 0) {
                    continue;
                }
                int a = Math.round(alpha * (float) Math.sqrt(coverX * coverY));
                if (a > 0) {
                    fill(px, py, 1, 1, (a << 24) | rgb);
                }
            }
        }
    }

    void text(String text, int x, int y, int argb, boolean shadow);

    int textWidth(String text);

    void effectIcon(String effectPath, int x, int y, int size);

    void logo(int x, int y, int width, int height);

    void icon(int x, int y, int size);

    void toastBg(int x, int y, int width, int height);

    void item(net.minecraft.world.item.ItemStack stack, int x, int y);

    void push();

    void translate(float x, float y);

    void scale(float scale);

    void pop();
}
