package com.example.jumpdemo.core.level;

import android.graphics.Bitmap;

import com.example.jumpdemo.core.config.level.LevelConfig;
import com.example.jumpdemo.core.sprite.AssetLoader;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;

public class LevelLoader {

    public static Level load(InputStream input,
                             AssetLoader loader) {

        Yaml yaml = new Yaml();
        LevelConfig config = yaml.loadAs(input, LevelConfig.class);

        Bitmap bg = loader.load(config.background.image);

        return new Level(
                bg,
                config.world.floorY,
                config.world.gravity
        );
    }
}
