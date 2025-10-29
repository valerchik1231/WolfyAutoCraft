package ru.valerchik.wolfyautocraft.listeners;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import ru.valerchik.wolfyautocraft.WolfyAutoCraft;
import ru.valerchik.wolfyautocraft.managers.AutoCraftManager;
import ru.valerchik.wolfyautocraft.utils.AutoCraftUtils;

public class BlockListener implements Listener {
    private final WolfyAutoCraft plugin;

    public BlockListener(WolfyAutoCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.isCancelled()) return;

        ItemStack item = event.getItemInHand();
        if (item.getType() != Material.DISPENSER) return;

        if (item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(plugin.getCfg().getAutoCraftKey(), PersistentDataType.BYTE)) {
            Block block = event.getBlockPlaced();
            if (block.getState() instanceof TileState tile) {
                AutoCraftUtils.setAutoCraftBlock(tile, plugin.getCfg().getAutoCraftKey());
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;

        Block block = event.getBlock();
        if (block.getType() != Material.DISPENSER) return;
        if (!(block.getState() instanceof TileState tile)) return;

        if (!AutoCraftUtils.isAutoCraft(block)) return;

        event.setDropItems(false);

        if (tile instanceof InventoryHolder holder) {
            Inventory inv = holder.getInventory();
            for (ItemStack item : inv.getContents()) {
                if (item != null && item.getType() != Material.AIR) {
                    block.getWorld().dropItemNaturally(block.getLocation(), item);
                }
            }
        }

        ItemStack drop = new ItemStack(Material.DISPENSER);
        AutoCraftUtils.setACItem(drop, plugin);

        block.getWorld().dropItemNaturally(block.getLocation(), drop);
    }

    @EventHandler
    public void onDispense(BlockDispenseEvent event) {
        Block block = event.getBlock();
        if (!AutoCraftUtils.isAutoCraft(block)) return;

        event.setCancelled(true);

        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                AutoCraftManager.processAutoCraft(block);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}
