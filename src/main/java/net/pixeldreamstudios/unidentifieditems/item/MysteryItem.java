package net.pixeldreamstudios.unidentifieditems.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.List;

public class MysteryItem extends Item {
    public MysteryItem(Settings settings) {
        super(settings.maxCount(1));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public Text getName(ItemStack stack) {
        return (Text.translatable("item.unidentified-items.mystery_item"));
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.unidentified-items.mystery_item_tooltip").formatted(Formatting.GRAY, Formatting.ITALIC));
    }
}
