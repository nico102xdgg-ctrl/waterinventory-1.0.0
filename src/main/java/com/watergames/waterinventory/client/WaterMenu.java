package com.watergames.waterinventory.client;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class WaterMenu extends AbstractContainerMenu {
    private static final int HIDDEN = -10000;
    private final InventoryMenu source;

    public WaterMenu(Player player) {
        super(null, player.inventoryMenu.containerId);
        this.source = player.inventoryMenu;
        for (int i = 0; i < source.slots.size(); i++) {
            int x = HIDDEN;
            int y = HIDDEN;
            if (i == InventoryMenu.SHIELD_SLOT) {
                x = 74;
                y = 7;
            } else if (i >= InventoryMenu.ARMOR_SLOT_START && i < InventoryMenu.ARMOR_SLOT_END) {
                x = 98 + (i - InventoryMenu.ARMOR_SLOT_START) * 18;
                y = 7;
            } else if (i >= InventoryMenu.USE_ROW_SLOT_START && i < InventoryMenu.USE_ROW_SLOT_END) {
                x = 8 + (i - InventoryMenu.USE_ROW_SLOT_START) * 18;
                y = 31;
            }
            addSlot(new Mirror(source.getSlot(i), x, y));
        }
    }

    @Override
    public ItemStack getCarried() {
        return source.getCarried();
    }

    @Override
    public void setCarried(ItemStack stack) {
        source.setCarried(stack);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    private static class Mirror extends Slot {
        private final Slot target;

        Mirror(Slot target, int x, int y) {
            super(target.container, target.getContainerSlot(), x, y);
            this.target = target;
        }

        @Override
        public ItemStack getItem() {
            return target.getItem();
        }

        @Override
        public boolean hasItem() {
            return target.hasItem();
        }

        @Override
        public void set(ItemStack stack) {
            target.set(stack);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return target.mayPlace(stack);
        }

        @Override
        public boolean mayPickup(Player player) {
            return target.mayPickup(player);
        }

        @Override
        public int getMaxStackSize() {
            return target.getMaxStackSize();
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return target.getMaxStackSize(stack);
        }

        @Override
        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
            return target.getNoItemIcon();
        }

        @Override
        public boolean isActive() {
            return x != HIDDEN;
        }
    }
}
