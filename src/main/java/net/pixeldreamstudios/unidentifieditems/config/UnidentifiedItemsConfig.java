package net.pixeldreamstudios.unidentifieditems.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;

import java.io.Reader;
import java.io.Writer;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;

public class UnidentifiedItemsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("unidentified_items.json");

    public boolean enabled = true;
    public boolean simple_mode = true;
    public double chance = 0.25;
    public List<String> item_ids = new ArrayList<>();
    public List<String> item_tags = new ArrayList<>();

    public static UnidentifiedItemsConfig INSTANCE = new UnidentifiedItemsConfig();

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            INSTANCE.save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            Type type = new TypeToken<UnidentifiedItemsConfig>() {}.getType();
            INSTANCE = GSON.fromJson(reader, type);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void save() {
        try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Identifier parseTagId(String raw) {
        if (raw == null) return null;
        String s = raw.startsWith("#") ? raw.substring(1) : raw;
        return Identifier.tryParse(s);
    }

    public boolean isAllowedItem(Identifier id, Set<Identifier> tags) {
        if (!enabled) return false;
        if (id != null && item_ids.contains(id.toString())) return true;
        for (String tagStr : item_tags) {
            Identifier tagId = parseTagId(tagStr);
            if (tagId != null && tags.contains(tagId)) return true;
        }
        return false;
    }
}
