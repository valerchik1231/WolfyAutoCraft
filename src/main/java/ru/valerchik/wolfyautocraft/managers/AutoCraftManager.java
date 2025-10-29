package ru.valerchik.wolfyautocraft.managers;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.block.Dispenser;
import org.bukkit.block.data.Directional;
import org.bukkit.inventory.*;
import ru.valerchik.wolfyautocraft.WolfyAutoCraft;

import java.util.*;

public class AutoCraftManager {
    public static void processAutoCraft(Block block) {
        Dispenser dispenser = (Dispenser) block.getState();
        Block backContainer = getRelative(block, true);
        Block frontContainer = getRelative(block, false);

        if (backContainer == null || frontContainer == null) return;

        Inventory matrix = dispenser.getInventory();
        Inventory source = ((Container) backContainer.getState()).getInventory();
        Inventory target = ((Container) frontContainer.getState()).getInventory();

        boolean hasItems = false;
        for (int i = 0; i < 9; i++) {
            ItemStack item = matrix.getItem(i);
            if (item != null && item.getType() != Material.AIR) {
                hasItems = true;
                break;
            }
        }
        if (!hasItems) return;

        ItemStack[] craftingGrid = new ItemStack[9];
        for (int i = 0; i < 9; i++) {
            craftingGrid[i] = matrix.getItem(i);
        }

        ItemStack result = findMatchingRecipe(craftingGrid);
        if (result == null) return;

        if (!hasRequiredItemsForCraft(matrix, source)) return;

        ItemStack finalResult = result.clone();
        finalResult.setAmount(1);

        HashMap<Integer, ItemStack> leftover = target.addItem(finalResult);
        if (!leftover.isEmpty()) return;

        consumeItemsForCraft(matrix, source);
    }

    private static Block getRelative(Block dispenser, boolean back) {
        if (!(dispenser.getBlockData() instanceof Directional dir)) return null;
        BlockFace face = back ? dir.getFacing().getOppositeFace() : dir.getFacing();
        Block rel = dispenser.getRelative(face);
        return (rel.getState() instanceof Container && WolfyAutoCraft.inst.getCfg().getContainerTypes().contains(rel.getType())) ? rel : null;
    }

    private static boolean hasRequiredItemsForCraft(Inventory matrix, Inventory source) {
        Map<Material, Integer> neededForCraft = new HashMap<>();
        for (int i = 0; i < 9; i++) {
            ItemStack item = matrix.getItem(i);
            if (item == null || item.getType() == Material.AIR) continue;
            neededForCraft.put(item.getType(),
                    neededForCraft.getOrDefault(item.getType(), 0) + 1);
        }

        if (neededForCraft.isEmpty()) return false;

        Map<Material, Integer> available = new HashMap<>();
        for (ItemStack item : source.getContents()) {
            if (item == null || item.getType() == Material.AIR) continue;
            available.put(item.getType(), available.getOrDefault(item.getType(), 0) + item.getAmount());
        }

        for (Map.Entry<Material, Integer> entry : neededForCraft.entrySet()) {
            Material material = entry.getKey();
            int needed = entry.getValue();
            if (available.getOrDefault(material, 0) < needed) {
                return false;
            }
        }

        return true;
    }

    private static void consumeItemsForCraft(Inventory matrix, Inventory source) {
        for (int i = 0; i < 9; i++) {
            ItemStack required = matrix.getItem(i);
            if (required == null || required.getType() == Material.AIR) continue;

            Material material = required.getType();
            int remaining = 1;

            for (int j = 0; j < source.getSize() && remaining > 0; j++) {
                ItemStack slot = source.getItem(j);
                if (slot == null || slot.getType() != material) continue;

                int take = Math.min(slot.getAmount(), remaining);
                slot.setAmount(slot.getAmount() - take);
                remaining -= take;

                if (slot.getAmount() <= 0) {
                    source.setItem(j, null);
                } else {
                    source.setItem(j, slot);
                }
            }
        }
    }

    private static ItemStack findMatchingRecipe(ItemStack[] craftingGrid) {
        Iterator<Recipe> recipeIterator = Bukkit.recipeIterator();

        while (recipeIterator.hasNext()) {
            Recipe recipe = recipeIterator.next();

            if (recipe instanceof ShapedRecipe rec) {
                if (matchesShapedRecipe(rec, craftingGrid)) {
                    return rec.getResult();
                }
            } else if (recipe instanceof ShapelessRecipe rec) {
                if (matchesShapelessRecipe(rec, craftingGrid)) {
                    return rec.getResult();
                }
            }
        }
        return null;
    }

    private static boolean matchesShapedRecipe(ShapedRecipe recipe, ItemStack[] grid) {
        try {
            String[] shape = recipe.getShape();

            int recipeWidth = shape[0].length();
            int recipeHeight = shape.length;

            for (int xOffset = 0; xOffset <= 3 - recipeWidth; xOffset++) {
                for (int yOffset = 0; yOffset <= 3 - recipeHeight; yOffset++) {
                    if (checkShapedRecipeAt(recipe, grid, xOffset, yOffset, false)) {
                        return true;
                    }
                    if (checkShapedRecipeAt(recipe, grid, xOffset, yOffset, true)) {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    private static boolean checkShapedRecipeAt(ShapedRecipe recipe, ItemStack[] grid, int xOffset, int yOffset, boolean mirror) {
        String[] shape = recipe.getShape();
        Map<Character, RecipeChoice> choiceMap = recipe.getChoiceMap();

        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                int recipeX = x - xOffset;
                int recipeY = y - yOffset;

                ItemStack gridItem = grid[y * 3 + x];

                if (recipeY >= 0 && recipeY < shape.length && recipeX >= 0 && recipeX < shape[recipeY].length()) {
                    char key = shape[recipeY].charAt(mirror ? (shape[recipeY].length() - 1 - recipeX) : recipeX);
                    RecipeChoice choice = choiceMap.get(key);

                    if (choice != null) {
                        if (gridItem == null || !choice.test(gridItem)) {
                            return false;
                        }
                    } else {
                        if (gridItem != null) {
                            return false;
                        }
                    }
                } else {
                    if (gridItem != null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean matchesShapelessRecipe(ShapelessRecipe recipe, ItemStack[] grid) {
        try {
            List<RecipeChoice> ingredients = new ArrayList<>(recipe.getChoiceList());
            List<ItemStack> inputItems = new ArrayList<>();

            for (ItemStack item : grid) {
                if (item != null) {
                    inputItems.add(item);
                }
            }

            if (ingredients.size() != inputItems.size()) {
                return false;
            }

            for (RecipeChoice ingredient : ingredients) {
                boolean found = false;
                for (Iterator<ItemStack> iterator = inputItems.iterator(); iterator.hasNext();) {
                    ItemStack inputItem = iterator.next();
                    if (ingredient.test(inputItem)) {
                        iterator.remove();
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    return false;
                }
            }

            return inputItems.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }
}
