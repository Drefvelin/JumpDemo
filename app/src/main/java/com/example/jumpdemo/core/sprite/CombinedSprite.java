package com.example.jumpdemo.core.sprite;

import android.content.res.AssetManager;
import android.graphics.Bitmap;

import com.example.jumpdemo.core.animation.AnimationClip;
import com.example.jumpdemo.core.animation.AnimationFrame;
import com.example.jumpdemo.core.animation.AnimationState;
import com.example.jumpdemo.core.config.sprite.AnimationConfig;
import com.example.jumpdemo.core.config.sprite.CombinedSpriteConfig;
import com.example.jumpdemo.core.config.sprite.FrameConfig;
import com.example.jumpdemo.core.config.sprite.SpritePartConfig;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.*;

public class CombinedSprite implements SpriteAnimator {

    private final Map<String, SpritePart> parts = new LinkedHashMap<>();

    public CombinedSprite(InputStream input,
                          AssetLoader assetLoader) {

        Yaml yaml = new Yaml();
        CombinedSpriteConfig config =
                yaml.loadAs(input, CombinedSpriteConfig.class);

        if (config == null || config.parts == null) {
            throw new IllegalArgumentException("Invalid sprite YAML configuration");
        }

        // -------------------------
        // PASS 1: Create all parts
        // -------------------------
        for (Map.Entry<String, SpritePartConfig> entry :
                config.parts.entrySet()) {

            String partId = entry.getKey();
            SpritePartConfig partConfig = entry.getValue();

            Map<AnimationState, AnimationClip> animations =
                    loadAnimations(partConfig, assetLoader);

            SpritePart part = new SpritePart(
                    partConfig.offsetX,
                    partConfig.offsetY,
                    animations
            );

            parts.put(partId, part);
        }

        // -------------------------
        // PASS 2: Resolve parents
        // -------------------------
        for (Map.Entry<String, SpritePartConfig> entry :
                config.parts.entrySet()) {

            String partId = entry.getKey();
            SpritePartConfig partConfig = entry.getValue();

            if (partConfig.parent != null) {

                SpritePart child = parts.get(partId);
                SpritePart parent = parts.get(partConfig.parent);

                if (parent == null) {
                    throw new IllegalArgumentException(
                            "Invalid parent '" + partConfig.parent +
                                    "' for part '" + partId + "'");
                }

                child.setParent(parent);
            }
        }
    }

    private Map<AnimationState, AnimationClip> loadAnimations(
            SpritePartConfig config,
            AssetLoader loader) {

        Map<AnimationState, AnimationClip> result = new HashMap<>();

        for (Map.Entry<String, AnimationConfig> entry :
                config.animations.entrySet()) {

            AnimationState state =
                    AnimationState.valueOf(entry.getKey());

            AnimationConfig animConfig = entry.getValue();

            List<AnimationFrame> frames = new ArrayList<>();

            for (FrameConfig frameConfig : animConfig.sprites) {

                String fullPath = config.location + "/" + frameConfig.file;
                Bitmap bmp = loader.load(fullPath);

                frames.add(new AnimationFrame(
                        bmp,
                        frameConfig.offsetX,
                        frameConfig.offsetY,
                        frameConfig.tpf
                ));
            }

            AnimationClip clip =
                    new AnimationClip(animConfig.tpf, animConfig.delay, frames);

            result.put(state, clip);
        }

        return result;
    }

    @Override
    public void update(AnimationState state) {
        for (SpritePart part : parts.values()) {
            part.update(state);
        }
    }

    public Collection<SpritePart> getParts() {
        return parts.values();
    }

    public SpritePart getPart(String id) {
        return parts.get(id);
    }
}