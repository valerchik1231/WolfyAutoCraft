package ru.valerchik.wolfyautocraft.listeners;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import ru.valerchik.wolfyautocraft.WolfyAutoCraft;
import ru.valerchik.wolfyautocraft.utils.AutoCraftUtils;

public class AnvilListener implements Listener {
    private final WolfyAutoCraft plugin;

    public AnvilListener(WolfyAutoCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onAnvilRename(PrepareAnvilEvent event) {
        if (event.getResult() == null) return;
        ItemStack result = event.getResult();
        if (result.getType() != Material.DISPENSER) return;

        String renameText = event.getInventory().getRenameText();
        if (renameText == null) return;

        if (ChatColor.stripColor(renameText).equalsIgnoreCase(plugin.getCfg().getRenameIn())) {
            AutoCraftUtils.setACItem(result, plugin);
            event.setResult(result);
        }
    }
}