package net.x7bbbbbbb.heart_and_stamina.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class CrystalSpawnConfig {
    public static final String FILE_NAME = "heart_and_stamina_worldgen.json";
    private static final int DEFAULT_COLUMNS = 24;
    private static final Set<String> KNOWN_KEYS = Set.of("name", "blocks", "dimension", "biomes",
            "excluded_biomes", "min_y", "max_y", "rarity", "columns");

    private static final String DEFAULT_JSON = """
            {
              "entries": [
                {
                  "name": "overworld",
                  "blocks": ["heart_and_stamina:health_crystal_block", "heart_and_stamina:stamina_crystal_block"],
                  "dimension": "minecraft:overworld",
                  "max_y": 40,
                  "rarity": 10
                },
                {
                  "name": "nether",
                  "blocks": ["heart_and_stamina:health_crystal_block", "heart_and_stamina:stamina_crystal_block"],
                  "dimension": "minecraft:the_nether",
                  "min_y": 0,
                  "max_y": 128,
                  "rarity": 20
                },
                {
                  "name": "end",
                  "blocks": ["heart_and_stamina:health_crystal_block", "heart_and_stamina:stamina_crystal_block"],
                  "biomes": [
                    "minecraft:end_barrens",
                    "minecraft:end_highlands",
                    "minecraft:end_midlands",
                    "minecraft:small_end_islands",
                    "enderscape:celestial_grove",
                    "enderscape:corrupt_barrens",
                    "enderscape:magnia_fields",
                    "enderscape:veiled_woodlands",
                    "enderscape:void_depths",
                    "enderscape:void_skies",
                    "enderscape:void_sky_islands"
                  ],
                  "min_y": 0,
                  "max_y": 256,
                  "rarity": 24
                },
                {
                  "name": "aerial_hell",
                  "blocks": ["heart_and_stamina:health_crystal_block", "heart_and_stamina:stamina_crystal_block"],
                  "dimension": "aerialhell:aerial_hell",
                  "min_y": 0,
                  "max_y": 256,
                  "rarity": 24
                },
                {
                  "name": "otherside",
                  "blocks": ["heart_and_stamina:health_crystal_block", "heart_and_stamina:stamina_crystal_block"],
                  "dimension": "deeperdarker:otherside",
                  "min_y": 0,
                  "max_y": 128,
                  "rarity": 8
                },
                {
                  "name": "terralith_skylands",
                  "blocks": ["heart_and_stamina:health_crystal_block", "heart_and_stamina:stamina_crystal_block"],
                  "biomes": [
                    "terralith:skylands_autumn",
                    "terralith:skylands_spring",
                    "terralith:skylands_summer",
                    "terralith:skylands_winter"
                  ],
                  "min_y": 200,
                  "max_y": 275,
                  "rarity": 7
                },
                {
                  "name": "eternal_starlight",
                  "blocks": ["heart_and_stamina:health_crystal_block", "heart_and_stamina:stamina_crystal_block"],
                  "dimension": "eternal_starlight:starlight",
                  "max_y": 40,
                  "rarity": 15
                }
              ]
            }
            """;

    public record BiomeRef(boolean tag, Identifier id) {
    }

    // A null dimension matches every dimension; null minY/maxY mean the world's bottom/top.
    public record Entry(List<Identifier> blocks, @Nullable Identifier dimension, List<BiomeRef> biomes,
                        List<BiomeRef> excludedBiomes, @Nullable Integer minY, @Nullable Integer maxY,
                        int rarity, int columns) {
    }

    private static List<Entry> entries = List.of();

    private CrystalSpawnConfig() {
    }

    public static List<Entry> entries() {
        return entries;
    }

    public static void load(Path configDir, Logger logger) {
        Path file = configDir.resolve(FILE_NAME);
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(configDir);
                Files.writeString(file, DEFAULT_JSON, StandardCharsets.UTF_8);
            }
            entries = parse(Files.readString(file, StandardCharsets.UTF_8), logger);
        } catch (IOException | RuntimeException e) {
            logger.error("Could not read {}, using the default crystal generation (file left untouched)", FILE_NAME, e);
            entries = parse(DEFAULT_JSON, logger);
        }
    }

    static List<Entry> parse(String json, Logger logger) {
        List<Entry> result = new ArrayList<>();
        int index = 0;
        for (JsonElement element : JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("entries")) {
            String label = "#" + index++;
            try {
                JsonObject object = element.getAsJsonObject();
                if (object.has("name")) label = object.get("name").getAsString();
                for (String key : object.keySet()) {
                    if (!KNOWN_KEYS.contains(key)) logger.warn("{}: unknown key '{}' in entry {}", FILE_NAME, key, label);
                }
                result.add(parseEntry(object));
            } catch (RuntimeException e) {
                logger.warn("{}: skipping entry {}: {}", FILE_NAME, label, e.getMessage());
            }
        }
        return List.copyOf(result);
    }

    private static Entry parseEntry(JsonObject object) {
        List<Identifier> blocks = strings(object, "blocks").stream().map(CrystalSpawnConfig::id).toList();
        Identifier dimension = object.has("dimension") ? id(object.get("dimension").getAsString()) : null;
        List<BiomeRef> biomes = strings(object, "biomes").stream().map(CrystalSpawnConfig::biome).toList();
        List<BiomeRef> excluded = strings(object, "excluded_biomes").stream().map(CrystalSpawnConfig::biome).toList();
        Integer minY = height(object, "min_y", "bottom");
        Integer maxY = height(object, "max_y", "top");

        if (blocks.isEmpty()) throw new IllegalArgumentException("'blocks' is missing or empty");
        if (dimension == null && biomes.isEmpty()) throw new IllegalArgumentException("needs 'dimension' and/or 'biomes'");
        if (!object.has("rarity")) throw new IllegalArgumentException("'rarity' is missing");
        int rarity = object.get("rarity").getAsInt();
        int columns = object.has("columns") ? object.get("columns").getAsInt() : DEFAULT_COLUMNS;
        if (rarity < 1) throw new IllegalArgumentException("'rarity' must be at least 1");
        if (columns < 1 || columns > 256) throw new IllegalArgumentException("'columns' must be 1-256");
        if (minY != null && maxY != null && minY > maxY) throw new IllegalArgumentException("'min_y' is above 'max_y'");

        return new Entry(blocks, dimension, biomes, excluded, minY, maxY, rarity, columns);
    }

    private static List<String> strings(JsonObject object, String key) {
        List<String> values = new ArrayList<>();
        if (object.has(key)) {
            object.getAsJsonArray(key).forEach(element -> values.add(element.getAsString()));
        }
        return values;
    }

    @Nullable
    private static Integer height(JsonObject object, String key, String keyword) {
        if (!object.has(key) || object.get(key).getAsString().equals(keyword)) return null;
        return object.get(key).getAsInt();
    }

    private static Identifier id(String value) {
        Identifier id = Identifier.tryParse(value);
        if (id == null) throw new IllegalArgumentException("invalid id '" + value + "'");
        return id;
    }

    private static BiomeRef biome(String value) {
        boolean tag = value.startsWith("#");
        return new BiomeRef(tag, id(tag ? value.substring(1) : value));
    }
}
