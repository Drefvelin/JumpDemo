package com.example.jumpdemo.core.level;

import android.graphics.Bitmap;

public class Level {

    private final Bitmap background;
    private final int floorY;
    private final float gravity;

    public Level(Bitmap background, int floorY, float gravity) {
        this.background = background;
        this.floorY = floorY;
        this.gravity = gravity;
    }

    public Bitmap getBackground() {
        return background;
    }

    public int getFloorY() {
        return floorY;
    }

    public float getGravity() {
        return gravity;
    }
}
