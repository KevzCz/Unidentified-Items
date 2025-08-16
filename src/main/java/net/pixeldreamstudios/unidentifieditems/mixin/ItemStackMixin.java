package net.pixeldreamstudios.unidentifieditems.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.pixeldreamstudios.unidentifieditems.registry.ModItems;
import net.pixeldreamstudios.unidentifieditems.util.UnidentifiedItemHandler;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = ItemStack.class, priority = 1)
public class ItemStackMixin {
	@Inject(method = "getName", at = @At("RETURN"), cancellable = true)
	private void unidentifiedName(CallbackInfoReturnable<Text> cir) {
		ItemStack stack = (ItemStack)(Object)this;
		if (stack.isOf(ModItems.MYSTERY_ITEM)) return;
		if (!UnidentifiedItemHandler.isSimpleMasked(stack)) return;

		UnidentifiedItemHandler.ensureTierCaptured(stack);

		Text original = cir.getReturnValue();
		Style style = original.getStyle();
		MutableText baseName = stack.getItem().getName().copy();
		MutableText display = Text.literal("Unidentified ").append(baseName);
		if (style.getColor() != null) display = display.styled(s -> s.withColor(style.getColor()));
		cir.setReturnValue(display);
	}

	@Inject(method = "getTooltip", at = @At("RETURN"), cancellable = true)
	private void unidentifiedTooltip(Item.TooltipContext context, @Nullable PlayerEntity player, TooltipType type, CallbackInfoReturnable<List<Text>> cir) {
		ItemStack stack = (ItemStack)(Object)this;
		if (stack.isOf(ModItems.MYSTERY_ITEM)) return;
		if (!UnidentifiedItemHandler.isSimpleMasked(stack)) return;

		UnidentifiedItemHandler.ensureTierCaptured(stack);

		List<Text> collapsed = new ArrayList<>(2);
		collapsed.add(stack.getName());
		collapsed.add(Text.literal("Unknown").formatted(Formatting.GRAY, Formatting.ITALIC));
		cir.setReturnValue(collapsed);
	}
}
