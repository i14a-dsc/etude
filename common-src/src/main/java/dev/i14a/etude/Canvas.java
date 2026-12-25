package dev.i14a.etude;

public interface Canvas {
    int width();

    int height();

    void fill(int x, int y, int w, int h, int argb);

    void text(String text, int x, int y, int argb, boolean shadow);

    int textWidth(String text);

    void push();

    void translate(float x, float y);

    void scale(float scale);

    void pop();
}
