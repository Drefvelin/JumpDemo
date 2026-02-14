package com.example.jumpdemo.core.sprite;

import android.graphics.Bitmap;

import com.example.jumpdemo.core.animation.AnimationClip;
import com.example.jumpdemo.core.animation.AnimationFrame;
import com.example.jumpdemo.core.animation.AnimationState;

import java.util.HashMap;
import java.util.Map;

public class SpritePart implements SpriteAnimator {

    private int time = 0;
    private int index = 0;

    private int xOffset;
    private int yOffset;
    private int delay = -1;
    private SpritePart parent;

    private AnimationState currentAnimation = AnimationState.IDLE;

    private final Map<AnimationState, AnimationClip> animations = new HashMap<>();

    public SpritePart(int xOffset,
                      int yOffset,
                      Map<AnimationState, AnimationClip> animations) {

        this.xOffset = xOffset;
        this.yOffset = yOffset;
        this.animations.putAll(animations);
    }

    public void setParent(SpritePart parent) {
        this.parent = parent;
    }

    @Override
    public void update(AnimationState state) {

        if (state != currentAnimation && animations.containsKey(state)) {
            currentAnimation = state;
            delay = -1;
            index = 0;
            time = 0;
        }

        AnimationClip clip = animations.get(currentAnimation);
        if (clip == null) return;
        if(delay == -1) delay = clip.getDelay();

        time++;
        AnimationFrame frame = clip.getFrames().get(index);
        int ticks = frame.getTicks() != 0 ? frame.getTicks() : clip.getTicksPerFrame();
        if (time >= ticks+delay) {
            time = 0;
            delay = 0;
            index++;
            if (index >= clip.getFrames().size()) {
                index = 0;
            }
        }
    }

    public Bitmap getCurrentFrame() {
        AnimationClip clip = animations.get(currentAnimation);
        if (clip == null || clip.getFrames().isEmpty()) {
            throw new IllegalStateException("No frames for state: " + currentAnimation);
        }

        if (index >= clip.getFrames().size()) {
            index = 0;
        }

        return clip.getFrames().get(index).getBitmap();
    }

    public int getWorldX() {

        int localX = xOffset;

        return parent == null
                ? localX
                : parent.getWorldX() + parent.getFrameX()+localX;
    }

    public int getWorldY() {

        int localY = yOffset;

        return parent == null
                ? localY
                : parent.getWorldY() + parent.getFrameY()+localY;
    }

    public int getFrameX() {

        int frameX = 0;

        AnimationFrame frame = getCurrentFrameObject();
        if (frame != null) {
            frameX += frame.getOffsetX();
        }

        return frameX;
    }

    public int getFrameY() {

        int frameY = 0;

        AnimationFrame frame = getCurrentFrameObject();
        if (frame != null) {
            frameY += frame.getOffsetY();
        }

        return frameY;
    }

    private AnimationFrame getCurrentFrameObject() {

        AnimationClip clip = animations.get(currentAnimation);
        if (clip == null || clip.getFrames().isEmpty()) {
            return null;
        }

        if (index >= clip.getFrames().size()) {
            index = 0;
        }

        return clip.getFrames().get(index);
    }

    public Bitmap getFrame() {
        AnimationClip clip = animations.get(currentAnimation);
        if (clip == null || clip.getFrames().isEmpty()) {
            return null;
        }

        if (index >= clip.getFrames().size()) {
            index = 0;
        }

        return clip.getFrames().get(index).getBitmap();
    }

    public int getLocalX() {
        return xOffset;
    }

    public int getLocalY() {
        return yOffset;
    }
}