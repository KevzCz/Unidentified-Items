package net.pixeldreamstudios.unidentifieditems.util;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.component.ComponentType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.pixeldreamstudios.unidentifieditems.config.UnidentifiedItemsConfig;

public final class UnidentifiedCommands {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = CommandManager.literal("unidentified");

            root.then(CommandManager.literal("apply").executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                ItemStack stack = player.getMainHandStack();
                if (stack.isEmpty()) {
                    ctx.getSource().sendFeedback(() -> Text.literal("No item in main hand."), false);
                    return 1;
                }
                if (UnidentifiedItemsConfig.INSTANCE.simple_mode) {
                    UnidentifiedItemHandler.makeUnidentifiedSimple(stack);
                    ctx.getSource().sendFeedback(() -> Text.literal("Applied unidentified (simple) to main-hand item."), false);
                } else {
                    ItemStack wrapped = UnidentifiedItemHandler.wrapToMystery(stack, player.getRegistryManager());
                    player.equipStack(EquipmentSlot.MAINHAND, wrapped);
                    ctx.getSource().sendFeedback(() -> Text.literal("Replaced with Mystery Item."), false);
                }
                return 1;
            }));

            root.then(CommandManager.literal("identify").executes(ctx -> {
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                ItemStack stack = player.getMainHandStack();
                if (stack.isEmpty()) {
                    ctx.getSource().sendFeedback(() -> Text.literal("No item in main hand."), false);
                    return 1;
                }
                ItemStack out = UnidentifiedItemHandler.identifyReturnNew(stack, player.getRegistryManager());
                player.equipStack(EquipmentSlot.MAINHAND, out);
                ctx.getSource().sendFeedback(() -> Text.literal("Identified."), false);
                return 1;
            }));

            root.then(CommandManager.literal("scan").executes(ctx -> {
                var player = ctx.getSource().getPlayerOrThrow();
                var stack = player.getMainHandStack();
                int found = 0;
                for (ComponentType<?> type : Registries.DATA_COMPONENT_TYPE) {
                    var id = Registries.DATA_COMPONENT_TYPE.getId(type);
                    if (id == null) continue;
                    if (!("tiered".equals(id.getNamespace()) || "tiered_more".equals(id.getNamespace()))) continue;
                    if (!id.getPath().contains("tier")) continue;
                    if (stack.contains((ComponentType) type)) {
                        var val = stack.get((ComponentType) type);
                        ctx.getSource().sendFeedback(() -> Text.literal(id.toString() + " = " + String.valueOf(val)), false);
                        found++;
                    }
                }
                if (found == 0) {
                    ctx.getSource().sendFeedback(() -> Text.literal("No tiered components found on the item."), false);
                }
                return 1;
            }));

            root.then(CommandManager.literal("forcecap").executes(ctx -> {
                var player = ctx.getSource().getPlayerOrThrow();
                var stack = player.getMainHandStack();
                UnidentifiedItemHandler.ensureTierCaptured(stack);
                ctx.getSource().sendFeedback(() -> Text.literal("ensureTierCaptured() called."), false);
                return 1;
            }));

            dispatcher.register(root);
        });
    }
}
