package net.pixeldreamstudios.unidentifieditems.mixin;

import net.minecraft.item.ItemStack;
import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.pixeldreamstudios.unidentifieditems.util.UnidentifiedItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackSetMixin {
    @Inject(method = "set", at = @At("TAIL"))
    private void unidentified$afterSet(ComponentType<?> type, Object value, CallbackInfoReturnable<?> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        Identifier id = Registries.DATA_COMPONENT_TYPE.getId(type);
        if (!UnidentifiedItemHandler.isUnidentified(stack)) return;
        if (id == null) return;
        String ns = id.getNamespace();
        if (!("tiered".equals(ns) || "tiered_more".equals(ns))) return;
        if (!id.getPath().contains("tier")) return;
        UnidentifiedItemHandler.ensureTierCaptured(stack);
    }
}
