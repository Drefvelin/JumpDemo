package com.example.jumpdemo.core.sprite;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.IOException;
import java.io.InputStream;

public class AssetLoader {

    private final AssetManager assets;

    public AssetLoader(AssetManager assets) {
        this.assets = assets;
    }

    public Bitmap load(String path) {
        try (InputStream is = assets.open(path)) {
            return BitmapFactory.decodeStream(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load: " + path, e);
        }
    }
}
