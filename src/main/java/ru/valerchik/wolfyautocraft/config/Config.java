package ru.valerchik.wolfyautocraft.config;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import ru.valerchik.wolfyautocraft.WolfyAutoCraft;
import ru.valerchik.wolfyautocraft.utils.HexUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Config {
    private final NamespacedKey autoCraftKey;
    private final String autoCraftName;
    private final String renameIn;
    private final boolean glowEnabled;
    private List<String> autoCraftLore = null;
    private final Set<Material> CONTAINER_TYPES;

    public Config(WolfyAutoCraft plugin) {
        FileConfiguration config = plugin.getConfig();

        autoCraftKey = new NamespacedKey(plugin, "autocraft");
        renameIn = config.getString("autocraft.renameIn", "автокрафт");
        autoCraftName = HexUtils.translate(config.getString("autocraft.name", "&#b595e8Автокрафт"));
        glowEnabled = config.getBoolean("autocraft.glow", true);

        CONTAINER_TYPES = Set.of(
                Material.CHEST, Material.TRAPPED_CHEST, Material.BARREL,
                Material.SHULKER_BOX, Material.WHITE_SHULKER_BOX, Material.ORANGE_SHULKER_BOX,
                Material.MAGENTA_SHULKER_BOX, Material.LIGHT_BLUE_SHULKER_BOX, Material.YELLOW_SHULKER_BOX,
                Material.LIME_SHULKER_BOX, Material.PINK_SHULKER_BOX, Material.GRAY_SHULKER_BOX,
                Material.LIGHT_GRAY_SHULKER_BOX, Material.CYAN_SHULKER_BOX, Material.PURPLE_SHULKER_BOX,
                Material.BLUE_SHULKER_BOX, Material.BROWN_SHULKER_BOX, Material.GREEN_SHULKER_BOX,
                Material.RED_SHULKER_BOX, Material.BLACK_SHULKER_BOX,
                Material.DISPENSER, Material.DROPPER, Material.HOPPER
        );

        List<String> lored = config.getStringList("autocraft.lore");
        List<String> colorLore = new ArrayList<>();

        if (!lored.isEmpty()) {
            for (String s : lored) {
                colorLore.add(HexUtils.translate(s));
            }

            autoCraftLore = colorLore;
        }
    }

    public NamespacedKey getAutoCraftKey() {
        return autoCraftKey;
    }

    public String getRenameIn() {
        return renameIn;
    }

    public String getAutoCraftName() {
        return autoCraftName;
    }

    public boolean getGlowEnabled() {
        return glowEnabled;
    }

    public List<String> getAutoCraftLore() {
        return autoCraftLore;
    }

    public Set<Material> getContainerTypes() {
        return CONTAINER_TYPES;
    }
}
