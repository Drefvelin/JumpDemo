package com.example.jumpdemo.core;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.media.MediaPlayer;
import android.util.AttributeSet;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import com.example.jumpdemo.R;
import com.example.jumpdemo.core.animation.AnimationState;
import com.example.jumpdemo.core.controller.PlayerController;
import com.example.jumpdemo.core.level.Level;
import com.example.jumpdemo.core.level.LevelLoader;
import com.example.jumpdemo.core.sprite.AssetLoader;
import com.example.jumpdemo.core.sprite.CombinedSprite;
import com.example.jumpdemo.core.sprite.SpritePart;

import java.io.InputStream;

public class GameView extends SurfaceView implements Runnable {

    private Thread gameThread;
    private boolean running = false;
    private MediaPlayer bgMusic;
    private Level level;
    private PlayerController controller;

    // --- Fixed timestep ---
    private static final int TPS = 60;
    private static final long TARGET_TIME = 1000 / TPS;

    // --- Pixel rendering paint ---
    private static final Paint PIXEL_PAINT = new Paint();
    static {
        PIXEL_PAINT.setFilterBitmap(false);  // no smoothing
        PIXEL_PAINT.setAntiAlias(false);
    }

    private CombinedSprite player;

    // World position in pixel-art units (16x16 space)
    private float playerX = 10;
    private float playerY = 10;

    // Physics
    private float velocityY = 0f;
    private float gravity;
    private int floorY;

    private boolean facingRight = false; // starts facing left

    // Global pixel scale (integer for crisp rendering)
    private int scale = 6;

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        try {
            InputStream input =
                    context.getAssets().open("sprites/player/player.yaml");

            AssetLoader loader =
                    new AssetLoader(context.getAssets());

            player = new CombinedSprite(input, loader);

            InputStream levelInput =
                    context.getAssets().open("levels/forest/forest.yaml");

            level = LevelLoader.load(levelInput, loader);

            gravity = level.getGravity();
            floorY = level.getFloorY();

            controller = new PlayerController(0.5f);

            bgMusic = new MediaPlayer();

            try {
                AssetFileDescriptor afd =
                        context.getResources().openRawResourceFd(R.raw.music);

                bgMusic.setDataSource(
                        afd.getFileDescriptor(),
                        afd.getStartOffset(),
                        afd.getLength()
                );

                afd.close();

                bgMusic.setLooping(true);
                bgMusic.setVolume(0.6f, 0.6f);

                bgMusic.setOnPreparedListener(mp -> mp.start());
                bgMusic.prepareAsync();

            } catch (Exception e) {
                e.printStackTrace();
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        // Example: scale sprite relative to screen height
        // 16px sprite should be roughly 1/8 of screen height
        int desiredSpriteHeight = h / 8;
        scale = Math.max(1, desiredSpriteHeight / 16);
    }

    public void start() {
        running = true;
        gameThread = new Thread(this);
        gameThread.start();

        if (bgMusic != null && !bgMusic.isPlaying()) {
            bgMusic.start();
        }
    }

    public void stop() {
        running = false;

        try {
            gameThread.join();
        } catch (InterruptedException ignored) {}

        if (bgMusic != null && bgMusic.isPlaying()) {
            bgMusic.pause();
        }
    }

    public void release() {
        if (bgMusic != null) {
            bgMusic.stop();
            bgMusic.release();
            bgMusic = null;
        }
    }

    @Override
    public void run() {

        SurfaceHolder holder = getHolder();

        while (running) {

            long startTime = System.currentTimeMillis();

            // -----------------
            // UPDATE (60 TPS)
            // -----------------
            updatePhysics();
            AnimationState state;

            float horizontalVelocity = controller.getHorizontalVelocity();

            if (horizontalVelocity != 0) {
                state = AnimationState.WALK;

                // Update facing direction
                facingRight = horizontalVelocity > 0;
            } else {
                state = AnimationState.IDLE;
            }

            player.update(state);

            // -----------------
            // RENDER
            // -----------------
            Canvas canvas = holder.lockCanvas();
            if (canvas != null) {

                canvas.drawRGB(30, 30, 30);

                // 1️⃣ Background (scaled to fill height)
                drawBackgroundFillScreen(canvas);

                // 2️⃣ World (pixel scaled)
                canvas.save();
                canvas.scale(scale, scale);

                if (facingRight) {

                    float pivotX = playerX + 8; // 8 = half of 16px sprite width
                    canvas.translate(pivotX, 0);
                    canvas.scale(-1, 1);
                    canvas.translate(-pivotX, 0);
                }

                for (SpritePart part : player.getParts()) {

                    if (part.getFrame() == null) continue;

                    float worldX = playerX + part.getWorldX();
                    float worldY = playerY + part.getWorldY();

                    canvas.drawBitmap(
                            part.getFrame(),
                            worldX,
                            worldY,
                            PIXEL_PAINT
                    );
                }

                canvas.restore();

                holder.unlockCanvasAndPost(canvas);
            }

            // -----------------
            // Frame timing
            // -----------------
            long elapsed = System.currentTimeMillis() - startTime;
            long sleepTime = TARGET_TIME - elapsed;

            if (sleepTime > 0) {
                try {
                    Thread.sleep(sleepTime);
                } catch (InterruptedException ignored) {}
            }
        }
    }

    private void drawBackgroundFillScreen(Canvas canvas) {

        Bitmap bg = level.getBackground();

        int screenW = canvas.getWidth();
        int screenH = canvas.getHeight();

        float scaleX = (float) screenW / bg.getWidth();
        float scaleY = (float) screenH / bg.getHeight();

        // Use the larger scale so we completely fill the screen
        float scale = Math.max(scaleX, scaleY);

        int drawW = (int) (bg.getWidth() * scale);
        int drawH = (int) (bg.getHeight() * scale);

        int left = (screenW - drawW) / 2;
        int top  = (screenH - drawH) / 2;

        Rect dest = new Rect(left, top, left + drawW, top + drawH);

        canvas.drawBitmap(bg, null, dest, null);
    }

    private void updatePhysics() {

        // Horizontal movement
        playerX += controller.getHorizontalVelocity();

        // Gravity
        velocityY += gravity;
        playerY += velocityY;

        // Floor collision
        if (playerY >= floorY) {
            playerY = floorY;
            velocityY = 0;
        }
    }

    public PlayerController getController() {
        return controller;
    }
}