package dev.i14a.etude;

public interface Canvas {
    int width();

    int height();

    void fill(int x, int y, int w, int h, int argb);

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
