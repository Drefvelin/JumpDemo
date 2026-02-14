package com.example.jumpdemo.core.animation;

import java.util.List;

public class AnimationClip {

    private final int ticksPerFrame;
    private final int delay;
    private final List<AnimationFrame> frames;

    public AnimationClip(int ticksPerFrame, int delay, List<AnimationFrame> frames) {
        this.ticksPerFrame = ticksPerFrame;
        this.delay = delay;
        this.frames = frames;
    }

    public int getTicksPerFrame() {
        return ticksPerFrame;
    }

    public int getDelay() {
        return delay;
    }

    public List<AnimationFrame> getFrames() {
        return frames;
    }
}