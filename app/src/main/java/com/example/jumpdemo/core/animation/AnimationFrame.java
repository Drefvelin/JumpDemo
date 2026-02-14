package com.example.jumpdemo.core.animation;

import android.graphics.Bitmap;

public class AnimationFrame {

    private final Bitmap bitmap;
    private final int offsetX;
    private final int offsetY;

    private final int tpf;

    public AnimationFrame(Bitmap bitmap, int offsetX, int offsetY, int tpf) {
        this.bitmap = bitmap;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.tpf = tpf;
    }

    public Bitmap getBitmap() {
        return bitmap;
    }

    public int getOffsetX() {
        return offsetX;
    }

    public int getOffsetY() {
        return offsetY;
    }

    public int getTicks() {
        return tpf;
    }
}
