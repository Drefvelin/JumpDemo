package com.example.jumpdemo.core.controller;

public class PlayerController {

    private boolean movingLeft = false;
    private boolean movingRight = false;

    private final float moveSpeed;

    public PlayerController(float moveSpeed) {
        this.moveSpeed = moveSpeed;
    }

    // Called by UI layer
    public void setMovingLeft(boolean value) {
        this.movingLeft = value;
        if(value && this.movingRight) this.movingRight = false;
    }

    public void setMovingRight(boolean value) {
        this.movingRight = value;
        if(value && this.movingLeft) this.movingLeft = false;
    }

    // Called by GameView each update tick
    public float getHorizontalVelocity() {

        if (movingLeft) {
            return -moveSpeed;
        }

        if (movingRight) {
            return moveSpeed;
        }

        return 0f;
    }
}
