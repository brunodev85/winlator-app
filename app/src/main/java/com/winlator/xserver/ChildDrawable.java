package com.winlator.xserver;

public class ChildDrawable {
    public Drawable drawable;
    public short x;
    public short y;

    public ChildDrawable() {}

    public ChildDrawable(Drawable drawable, int x, int y) {
        this.drawable = drawable;
        this.x = (short)x;
        this.y = (short)y;
    }
}
