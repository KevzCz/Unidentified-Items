package net.pixeldreamstudios.unidentifieditems.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.WorldEvents;
import net.pixeldreamstudios.unidentifieditems.registry.ModItems;
import net.pixeldreamstudios.unidentifieditems.util.UnidentifiedItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenHandler.class)
public abstract class ScreenHandlerIdentifyMixin {
    @Inject(method = "onSlotClick", at = @At("HEAD"), cancellable = true)
    private void ui$identifyWithScroll(int slotIndex, int button, SlotActionType actionType,
                                       PlayerEntity player, CallbackInfo ci) {
        if (actionType != SlotActionType.PICKUP) return;

        ScreenHandler handler = (ScreenHandler)(Object) this;
        if (slotIndex < 0 || slotIndex >= handler.slots.size()) return;

        ItemStack cursor = handler.getCursorStack();
        if (cursor.isEmpty() || cursor.getItem() != ModItems.IDENTIFY_SCROLL) return;

        Slot targetSlot = handler.getSlot(slotIndex);
        if (!targetSlot.hasStack()) return;

        ItemStack target = targetSlot.getStack();
        if (!UnidentifiedItemHandler.canIdentify(target)) return;

        if (!player.getWorld().isClient()) {
            ServerPlayerEntity sp = (ServerPlayerEntity) player;
            ItemStack replacement = UnidentifiedItemHandler.identifyReturnNew(target, sp.getRegistryManager());

            if (!player.isInCreativeMode()) {
                cursor.decrement(1);
                handler.setCursorStack(cursor);
            }

            targetSlot.setStack(replacement);
            targetSlot.markDirty();

            player.getWorld().syncWorldEvent(WorldEvents.OMINOUS_ITEM_SPAWNER_SPAWNS_ITEM, player.getBlockPos(), 0);
            if (player.getWorld() instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1.0, player.getZ(),
                        20, 0.4, 0.8, 0.4, 0.0);
            }

            handler.sendContentUpdates();
        }

        ci.cancel();
    }
}
