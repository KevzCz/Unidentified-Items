package net.pixeldreamstudios.unidentifieditems.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.function.ConditionalLootFunction;
import net.minecraft.loot.function.LootFunctionType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.pixeldreamstudios.unidentifieditems.config.UnidentifiedItemsConfig;
import net.pixeldreamstudios.unidentifieditems.util.UnidentifiedItemHandler;

import java.util.List;

public class ApplyUnidentifiedFunction extends ConditionalLootFunction {
    public static final MapCodec<ApplyUnidentifiedFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            addConditionsField(instance).apply(instance, ApplyUnidentifiedFunction::new)
    );

    public ApplyUnidentifiedFunction(List<LootCondition> conditions) {
        super(conditions);
    }

    @Override
    protected ItemStack process(ItemStack stack, LootContext context) {
        UnidentifiedItemsConfig cfg = UnidentifiedItemsConfig.INSTANCE;
        if (!cfg.enabled) return stack;
        if (context.getRandom().nextDouble() >= cfg.chance) return stack;

        Identifier id = Registries.ITEM.getId(stack.getItem());
        boolean allowed = id != null && cfg.item_ids.contains(id.toString());

        if (!allowed) {
            for (String tagStr : cfg.item_tags) {
                Identifier tagId = UnidentifiedItemsConfig.parseTagId(tagStr);
                if (tagId == null) continue;
                TagKey<Item> tagKey = TagKey.of(Registries.ITEM.getKey(), tagId);
                if (stack.isIn(tagKey)) { allowed = true; break; }
            }
        }

        if (!allowed) return stack;

        if (cfg.simple_mode) {
            UnidentifiedItemHandler.makeUnidentifiedSimple(stack);
            return stack;
        } else {
            if (stack.getCount() != 1) return stack;
            RegistryWrapper.WrapperLookup registries = context.getWorld().getRegistryManager();
            return UnidentifiedItemHandler.wrapToMystery(stack, registries);
        }
    }

    @Override
    public LootFunctionType getType() {
        return UnidentifiedLootRegistry.UNIDENTIFIED_FUNCTION;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder extends ConditionalLootFunction.Builder<Builder> {
        @Override
        protected Builder getThisBuilder() { return this; }

        @Override
        public ApplyUnidentifiedFunction build() {
            return new ApplyUnidentifiedFunction(getConditions());
        }
    }
}
