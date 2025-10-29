package ru.valerchik.wolfyautocraft.utils;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import ru.valerchik.wolfyautocraft.WolfyAutoCraft;

import java.util.List;

public class AutoCraftUtils {
    public static void setACItem(ItemStack result, WolfyAutoCraft plugin) {
        ItemMeta meta = result.getItemMeta();
        meta.setDisplayName(plugin.getCfg().getAutoCraftName());

        if (plugin.getCfg().getGlowEnabled()) {
            meta.addEnchant(Enchantment.LURE, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }

        meta.getPersistentDataContainer().set(plugin.getCfg().getAutoCraftKey(), PersistentDataType.BYTE, (byte) 1);
        List<String> lore = plugin.getCfg().getAutoCraftLore();

        if (lore != null && !lore.isEmpty()) {
            meta.setLore(lore);
        }

        result.setItemMeta(meta);
    }

    public static boolean isAutoCraft(Block block) {
        if (block.getType() != Material.DISPENSER) return false;
        if (!(block.getState() instanceof TileState tile)) return false;
        return tile.getPersistentDataContainer().has(WolfyAutoCraft.inst.getCfg().getAutoCraftKey(), PersistentDataType.BYTE);
    }

    public static void setAutoCraftBlock(TileState tile, NamespacedKey key) {
        tile.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        tile.update();
    }
}
