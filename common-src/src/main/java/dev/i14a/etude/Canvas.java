package dev.i14a.etude;

public interface Canvas {
    int width();

    int height();

    void fill(int x, int y, int w, int h, int argb);

    default void fillF(float x, float y, float w, float h, int argb) {
        int x0 = Math.round(x);
        int y0 = Math.round(y);
        fill(x0, y0, Math.max(1, Math.round(x + w) - x0), Math.max(1, Math.round(y + h) - y0), argb);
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
