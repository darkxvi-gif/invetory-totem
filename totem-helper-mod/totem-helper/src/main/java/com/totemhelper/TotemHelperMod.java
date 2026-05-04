package com.totemhelper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class TotemHelperMod implements ClientModInitializer {

    private boolean sessionHandled = false;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof InventoryScreen)) return;

            sessionHandled = false; // Reset every time inventory opens

            ScreenEvents.afterTick(screen).register(s -> {
                if (!sessionHandled) {
                    sessionHandled = true;
                    handleInventoryOpen(client);
                }
            });
        });
    }

    private void handleInventoryOpen(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;

        PlayerInventory inv = client.player.getInventory();

        boolean hasTotemInOffhand = inv.offHand.get(0).getItem() == Items.TOTEM_OF_UNDYING;

        // Find first totem in hotbar (inv slots 0-8)
        int hotbarTotemSlot = -1;
        for (int i = 0; i < 9; i++) {
            if (inv.getStack(i).getItem() == Items.TOTEM_OF_UNDYING) {
                hotbarTotemSlot = i;
                break;
            }
        }

        if (hasTotemInOffhand) {
            // Already safe — if hotbar also has a totem, select that slot (no item replacement)
            if (hotbarTotemSlot != -1) {
                final int slot = hotbarTotemSlot;
                client.execute(() -> {
                    if (client.player != null)
                        client.player.getInventory().selectedSlot = slot;
                });
            }
            return;
        }

        // No totem in offhand — find one and move it there
        if (hotbarTotemSlot != -1) {
            // Prefer hotbar: screen slot for hotbar is 36 + hotbarSlot
            moveToOffhand(client, 36 + hotbarTotemSlot);
        } else {
            // Search main inventory (inv slots 9-35 = screen slots 9-35)
            for (int i = 9; i < 36; i++) {
                if (inv.getStack(i).getItem() == Items.TOTEM_OF_UNDYING) {
                    moveToOffhand(client, i);
                    break;
                }
            }
        }
    }

    /**
     * Moves the item at screenSlot into the offhand (screen slot 45).
     * If offhand is occupied, items swap automatically.
     */
    private void moveToOffhand(MinecraftClient client, int screenSlot) {
        client.execute(() -> {
            if (client.player == null || client.interactionManager == null) return;
            var handler = client.player.playerScreenHandler;
            int syncId = handler.syncId;

            // Pick up totem from its slot
            client.interactionManager.clickSlot(syncId, screenSlot, 0, SlotActionType.PICKUP, client.player);
            // Place into offhand slot
            client.interactionManager.clickSlot(syncId, 45, 0, SlotActionType.PICKUP, client.player);
            // If something ended up on cursor (offhand was not empty), return it to original slot
            if (!client.player.currentScreenHandler.getCursorStack().isEmpty()) {
                client.interactionManager.clickSlot(syncId, screenSlot, 0, SlotActionType.PICKUP, client.player);
            }
        });
    }
}
