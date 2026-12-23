package com.watergames.waterinventory.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.watergames.waterinventory.WaterInventory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

public class WaterScreen extends EffectRenderingInventoryScreen<WaterMenu> {
    private static final ResourceLocation LOGO =
            new ResourceLocation(WaterInventory.ID, "textures/gui/logo.png");

    public WaterScreen(Player player) {
        super(new WaterMenu(player), player.getInventory(), Component.empty());
        this.imageWidth = 176;
        this.imageHeight = 55;
    }

    @Override
    protected void containerTick() {
        if (minecraft.player.isCreative() || !ClientState.enabled) {
            minecraft.setScreen(new InventoryScreen(minecraft.player));
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        ResourceLocation texture = InventoryScreen.INVENTORY_LOCATION;
        int x = leftPos;
        int y = topPos;
        int right = x + imageWidth - 4;
        int bottom = y + imageHeight - 4;

        RenderSystem.enableBlend();

        for (int dx = 4; dx < imageWidth - 4; dx += 64) {
            for (int dy = 4; dy < imageHeight - 4; dy += 16) {
                graphics.blit(texture, x + dx, y + dy, 100, 63,
                        Math.min(64, imageWidth - 4 - dx), Math.min(16, imageHeight - 4 - dy), 256, 256);
            }
        }

        graphics.blit(texture, x, y, 0, 0, 4, 4, 256, 256);
        graphics.blit(texture, x + 4, y, 4, 0, imageWidth - 8, 4, 256, 256);
        graphics.blit(texture, right, y, 172, 0, 4, 4, 256, 256);
        graphics.blit(texture, x, y + 4, 0, 4, 4, imageHeight - 8, 256, 256);
        graphics.blit(texture, right, y + 4, 172, 4, 4, imageHeight - 8, 256, 256);
        graphics.blit(texture, x, bottom, 0, 162, 4, 4, 256, 256);
        graphics.blit(texture, x + 4, bottom, 4, 162, imageWidth - 8, 4, 256, 256);
        graphics.blit(texture, right, bottom, 172, 162, 4, 4, 256, 256);

        for (Slot slot : menu.slots) {
            if (slot.isActive()) {
                graphics.blit(texture, x + slot.x - 1, y + slot.y - 1, 7, 83, 18, 18, 256, 256);
            }
        }

        graphics.blit(LOGO, x + 15, y + 6, 48, 19, 0, 0, 192, 76, 192, 76);
        RenderSystem.disableBlend();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int button, ClickType type) {
        if (type == ClickType.QUICK_MOVE && slot != null && !canQuickEquip(slot)) {
            return;
        }
        super.slotClicked(slot, slotId, button, type);
    }

    private boolean canQuickEquip(Slot slot) {
        if (slot.index < InventoryMenu.USE_ROW_SLOT_START || slot.index >= InventoryMenu.USE_ROW_SLOT_END
                || !slot.hasItem()) {
            return false;
        }
        Player player = minecraft.player;
        EquipmentSlot equipment = Mob.getEquipmentSlotForItem(slot.getItem());
        return equipment != EquipmentSlot.MAINHAND && player.getItemBySlot(equipment).isEmpty();
    }
}
