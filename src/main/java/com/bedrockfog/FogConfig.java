package com.bedrockfog;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Config file: .minecraft/config/bedrockfog.json */
public class FogConfig {
    // fog start/end as a fraction of render distance
    public float start = 0.6f;
    public float end = 1.0f;
    // Bedrock uses spherical fog, Java uses cylindrical fog
    public boolean sphere = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static FogConfig instance;

    public static FogConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static FogConfig load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("bedrockfog.json");
        FogConfig cfg = new FogConfig();
        try {
            if (Files.exists(path)) {
                try (Reader r = Files.newBufferedReader(path)) {
                    FogConfig read = GSON.fromJson(r, FogConfig.class);
                    if (read != null) cfg = read;
                }
            }
            try (Writer w = Files.newBufferedWriter(path)) {
                GSON.toJson(cfg, w);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        cfg.start = Math.max(0f, Math.min(cfg.start, 0.99f));
        cfg.end = Math.max(cfg.start + 0.01f, Math.min(cfg.end, 2f));
        return cfg;
    }
}
