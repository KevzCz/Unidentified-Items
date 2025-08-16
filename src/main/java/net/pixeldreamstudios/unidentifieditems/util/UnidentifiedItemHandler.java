package net.pixeldreamstudios.unidentifieditems.util;

import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import net.pixeldreamstudios.unidentifieditems.config.UnidentifiedItemsConfig;
import net.pixeldreamstudios.unidentifieditems.registry.ModItems;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.Optional;

public class UnidentifiedItemHandler {
    private static final String NBT_KEY_ORIGINAL_NAME = "OriginalName";
    private static final String NBT_KEY_ORIGINAL_TIER = "OriginalTier";
    private static final String NBT_KEY_ORIGINAL_TIER_COMPONENT = "OriginalTierComponent";

    private static final String ROOT = "unidentified_items";
    private static final String SAVED_STACK = "SavedStack";

    public static boolean canIdentify(ItemStack stack) {
        return isSimpleMasked(stack) || isMysteryItem(stack);
    }

    public static boolean isMysteryItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (!stack.isOf(ModItems.MYSTERY_ITEM)) return false;
        NbtComponent data = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (data == null || data.getNbt() == null) return false;
        NbtCompound root = data.getNbt().getCompound(ROOT);
        return root.contains(SAVED_STACK);
    }

    public static ItemStack wrapToMystery(ItemStack original, RegistryWrapper.WrapperLookup registries) {
        ItemStack placeholder = new ItemStack(ModItems.MYSTERY_ITEM);
        NbtCompound root = new NbtCompound();
        NbtCompound encoded = (NbtCompound) original.encode(registries);
        root.put(SAVED_STACK, encoded);
        NbtCompound wrapper = new NbtCompound();
        wrapper.put(ROOT, root);
        placeholder.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(wrapper));
        return placeholder;
    }

    public static Optional<ItemStack> unwrapMystery(ItemStack placeholder, RegistryWrapper.WrapperLookup registries) {
        if (!isMysteryItem(placeholder)) return Optional.empty();
        NbtComponent data = placeholder.get(DataComponentTypes.CUSTOM_DATA);
        if (data == null || data.getNbt() == null) return Optional.empty();
        NbtCompound saved = data.getNbt().getCompound(ROOT).getCompound(SAVED_STACK);
        return ItemStack.fromNbt(registries, saved);
    }

    public static ItemStack identifyReturnNew(ItemStack stack, RegistryWrapper.WrapperLookup registries) {
        if (isMysteryItem(stack)) {
            Optional<ItemStack> restored = unwrapMystery(stack, registries);
            return restored.orElse(stack);
        }
        if (isSimpleMasked(stack)) {
            identifySimple(stack);
            return stack;
        }
        return stack;
    }

    public static boolean isUnidentified(ItemStack stack) {
        return isSimpleMasked(stack);
    }

    public static boolean isSimpleMasked(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (!stack.contains(DataComponentTypes.CUSTOM_DATA)) return false;
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        return component != null && component.getNbt() != null
                && (component.getNbt().contains(NBT_KEY_ORIGINAL_NAME) || component.getNbt().contains(NBT_KEY_ORIGINAL_TIER));
    }

    public static void makeUnidentifiedSimple(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        if (isSimpleMasked(stack)) return;

        NbtComponent existing = stack.get(DataComponentTypes.CUSTOM_DATA);
        NbtCompound tag = existing != null && existing.getNbt() != null ? existing.getNbt().copy() : new NbtCompound();
        tag.putString(NBT_KEY_ORIGINAL_NAME, stack.getName().getString());

        TierSlot slot = readCurrentTierSlot(stack);
        if (slot != null && slot.tier != null && !"unidentified".equals(slot.tier.getPath())) {
            tag.putString(NBT_KEY_ORIGINAL_TIER, slot.tier.toString());
            tag.putString(NBT_KEY_ORIGINAL_TIER_COMPONENT, slot.compId.toString());
            setTierOnSlot(stack, slot, Identifier.of("tiered", "unidentified"));
        }

        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(tag));
    }

    public static void ensureTierCaptured(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        if (stack.isOf(ModItems.MYSTERY_ITEM)) return;

        NbtComponent existing = stack.get(DataComponentTypes.CUSTOM_DATA);
        NbtCompound tag = existing != null && existing.getNbt() != null ? existing.getNbt().copy() : new NbtCompound();
        boolean hadOriginal = tag.contains(NBT_KEY_ORIGINAL_TIER);

        TierSlot slot = readCurrentTierSlot(stack);

        if (!hadOriginal && slot != null && slot.tier != null && !"unidentified".equals(slot.tier.getPath())) {
            tag.putString(NBT_KEY_ORIGINAL_TIER, slot.tier.toString());
            tag.putString(NBT_KEY_ORIGINAL_TIER_COMPONENT, slot.compId.toString());
        }

        if (slot != null && slot.tier != null && !"unidentified".equals(slot.tier.getPath())) {
            setTierOnSlot(stack, slot, Identifier.of("tiered", "unidentified"));
        }

        if (!tag.isEmpty()) {
            stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(tag));
        }
    }

    public static void identifySimple(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        if (!isSimpleMasked(stack)) return;

        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (component == null || component.getNbt() == null) return;

        NbtCompound tag = component.getNbt().copy();
        Identifier restore = tag.contains(NBT_KEY_ORIGINAL_TIER)
                ? Identifier.tryParse(tag.getString(NBT_KEY_ORIGINAL_TIER)) : null;
        String compStr = tag.contains(NBT_KEY_ORIGINAL_TIER_COMPONENT)
                ? tag.getString(NBT_KEY_ORIGINAL_TIER_COMPONENT) : null;

        tag.remove(NBT_KEY_ORIGINAL_TIER);
        tag.remove(NBT_KEY_ORIGINAL_TIER_COMPONENT);
        tag.remove(NBT_KEY_ORIGINAL_NAME);
        if (tag.isEmpty()) {
            stack.remove(DataComponentTypes.CUSTOM_DATA);
        } else {
            stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(tag));
        }

        if (restore != null) {
            ComponentType<?> preferredType = null;
            if (compStr != null && !compStr.isEmpty()) {
                Identifier compId = Identifier.tryParse(compStr);
                preferredType = getComponentTypeById(compId);
            }
            boolean ok = false;
            if (preferredType != null) {
                Object current = stack.get((ComponentType) preferredType);
                if (current != null) {
                    TierSlot slot = new TierSlot(preferredType, Registries.DATA_COMPONENT_TYPE.getId(preferredType), current, null);
                    ok = setTierOnSlot(stack, slot, restore);
                }
            }
            if (!ok) setTierFallback(stack, restore);
        }
    }

    private static boolean isTieredNamespace(Identifier id) {
        if (id == null) return false;
        String ns = id.getNamespace();
        return ns.equals("tiered") || ns.equals("tiered_more");
    }

    private record TierSlot(ComponentType<?> type, Identifier compId, Object value, Identifier tier) {}

    private static TierSlot readCurrentTierSlot(ItemStack stack) {
        for (ComponentType<?> type : Registries.DATA_COMPONENT_TYPE) {
            Identifier id = Registries.DATA_COMPONENT_TYPE.getId(type);
            if (!isTieredNamespace(id)) continue;
            if (!id.getPath().contains("tier")) continue;

            Object value = stack.get((ComponentType) type);
            if (value == null) continue;

            if (value instanceof Identifier ident) return new TierSlot(type, id, value, ident);

            Identifier viaAccessors = tryCommonAccessors(value);
            if (viaAccessors != null) return new TierSlot(type, id, value, viaAccessors);

            try {
                Class<?> cls = value.getClass();
                if (cls.isRecord()) {
                    for (RecordComponent rc : cls.getRecordComponents()) {
                        Object r = rc.getAccessor().invoke(value);
                        if (r instanceof Identifier ident) return new TierSlot(type, id, value, ident);
                        Identifier nested = tryCommonAccessors(r);
                        if (nested != null) return new TierSlot(type, id, value, nested);
                        if (rc.getName().toLowerCase().contains("tier")) {
                            Identifier parsed = parseTieredLike(String.valueOf(r));
                            if (parsed != null) return new TierSlot(type, id, value, parsed);
                        }
                    }
                }
            } catch (Throwable ignored) {}

            try {
                var f = value.getClass().getDeclaredField("tier");
                f.setAccessible(true);
                Object r = f.get(value);
                if (r instanceof Identifier ident) return new TierSlot(type, id, value, ident);
                Identifier nested = tryCommonAccessors(r);
                if (nested != null) return new TierSlot(type, id, value, nested);
            } catch (Throwable ignored) {}

            Identifier parsed = parseTieredLike(String.valueOf(value));
            if (parsed != null) return new TierSlot(type, id, value, parsed);
        }
        return null;
    }

    private static Identifier tryCommonAccessors(Object obj) {
        if (obj == null) return null;
        String[] names = new String[] { "tier", "id", "identifier", "key", "location" };
        for (String n : names) {
            try {
                Method m = obj.getClass().getMethod(n);
                Object r = m.invoke(obj);
                if (r instanceof Identifier ident) return ident;
                if (r instanceof CharSequence s) {
                    Identifier p = Identifier.tryParse(s.toString());
                    if (p != null && isTieredNamespace(p)) return p;
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static Identifier parseTieredLike(String s) {
        if (s == null) return null;
        String t = s.trim();

        Identifier id = Identifier.tryParse(t);
        if (id != null && isTieredNamespace(id)) return id;

        int idx = t.indexOf("tier=");
        if (idx >= 0) {
            int start = idx + "tier=".length();
            int end = t.indexOf(',', start);
            String sub = (end > start ? t.substring(start, end) : t.substring(start)).trim();
            Identifier p = Identifier.tryParse(sub);
            if (p != null && isTieredNamespace(p)) return p;
        }

        int p1 = t.indexOf('(');
        int p2 = t.lastIndexOf(')');
        if (p1 > 0 && p2 > p1) {
            String ns = t.substring(0, p1).trim();
            String path = t.substring(p1 + 1, p2).trim();
            if ("tiered".equals(ns) || "tiered_more".equals(ns)) {
                return Identifier.tryParse(ns + ":" + path);
            }
        }

        return null;
    }

    private static boolean setTierOnSlot(ItemStack stack, TierSlot slot, Identifier newTier) {
        ComponentType<?> type = slot.type;
        Object currentValue = slot.value;

        if (currentValue instanceof Identifier) {
            stack.set((ComponentType) type, newTier);
            return true;
        }

        Class<?> cls = currentValue.getClass();

        try {
            for (Method m : cls.getMethods()) {
                if (!m.getReturnType().equals(cls)) continue;
                if (m.getParameterCount() != 1) continue;
                Class<?> p = m.getParameterTypes()[0];
                Object coerced = coerceTierParam(p, newTier);
                if (coerced == COERCE_FAIL) continue;
                Object nv = m.invoke(currentValue, coerced);
                if (nv != null && cls.isInstance(nv)) {
                    stack.set((ComponentType) type, nv);
                    return true;
                }
            }
        } catch (Throwable ignored) {}

        try {
            if (cls.isRecord()) {
                RecordComponent[] comps = cls.getRecordComponents();
                int tierIndex = -1;

                for (int i = 0; i < comps.length; i++) {
                    String name = comps[i].getName().toLowerCase();
                    if (name.equals("tier") || name.contains("tier") || comps[i].getType() == Identifier.class) {
                        tierIndex = i;
                        break;
                    }
                }

                if (tierIndex != -1) {
                    Class<?>[] paramTypes = new Class<?>[comps.length];
                    Object[] args = new Object[comps.length];

                    for (int i = 0; i < comps.length; i++) {
                        paramTypes[i] = comps[i].getType();
                        if (i == tierIndex) {
                            Object coerced = coerceTierParam(paramTypes[i], newTier);
                            if (coerced == COERCE_FAIL) return false;
                            args[i] = coerced;
                        } else {
                            args[i] = comps[i].getAccessor().invoke(currentValue);
                        }
                    }

                    Constructor<?> ctor = findMatchingCtor(cls, paramTypes);
                    if (ctor != null) {
                        ctor.setAccessible(true);
                        Object nv = ctor.newInstance(args);
                        stack.set((ComponentType) type, nv);
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {}

        try {
            var f = cls.getDeclaredField("tier");
            f.setAccessible(true);
            Object coerced = coerceTierParam(f.getType(), newTier);
            if (coerced == COERCE_FAIL) return false;
            f.set(currentValue, coerced);
            stack.set((ComponentType) type, currentValue);
            return true;
        } catch (Throwable ignored) {}

        return false;
    }

    private static boolean setTierFallback(ItemStack stack, Identifier newTier) {
        for (ComponentType<?> type : Registries.DATA_COMPONENT_TYPE) {
            Identifier id = Registries.DATA_COMPONENT_TYPE.getId(type);
            if (id == null) continue;
            if (!isTieredNamespace(id)) continue;
            if (!id.getPath().contains("tier")) continue;
            Object v = stack.get((ComponentType) type);
            if (v == null) continue;
            TierSlot slot = new TierSlot(type, id, v, null);
            if (setTierOnSlot(stack, slot, newTier)) return true;
        }
        return false;
    }

    private static final Object COERCE_FAIL = new Object();

    private static Object coerceTierParam(Class<?> targetType, Identifier id) {
        try {
            if (targetType.isInstance(id)) return id;

            if (targetType == String.class || CharSequence.class.isAssignableFrom(targetType)) {
                return id.toString();
            }

            try {
                Constructor<?> c = targetType.getDeclaredConstructor(String.class);
                c.setAccessible(true);
                return c.newInstance(id.toString());
            } catch (Throwable ignored) {}

            String[] names = { "of", "from", "fromString", "parse", "valueOf" };
            for (String n : names) {
                try {
                    Method m = targetType.getMethod(n, String.class);
                    if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())) continue;
                    Object v = m.invoke(null, id.toString());
                    if (targetType.isInstance(v)) return v;
                } catch (Throwable ignored) {}
            }

            try {
                Constructor<?> c = targetType.getDeclaredConstructor(Identifier.class);
                c.setAccessible(true);
                return c.newInstance(id);
            } catch (Throwable ignored) {}

            for (String n : names) {
                try {
                    Method m = targetType.getMethod(n, Identifier.class);
                    if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())) continue;
                    Object v = m.invoke(null, id);
                    if (targetType.isInstance(v)) return v;
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return COERCE_FAIL;
    }

    private static Constructor<?> findMatchingCtor(Class<?> cls, Class<?>[] exactTypes) {
        try {
            return cls.getDeclaredConstructor(exactTypes);
        } catch (Throwable ignored) {}
        for (Constructor<?> c : cls.getDeclaredConstructors()) {
            if (c.getParameterCount() == exactTypes.length) return c;
        }
        return null;
    }

    private static ComponentType<?> getComponentTypeById(Identifier id) {
        if (id == null) return null;
        for (ComponentType<?> t : Registries.DATA_COMPONENT_TYPE) {
            Identifier tid = Registries.DATA_COMPONENT_TYPE.getId(t);
            if (id.equals(tid)) return t;
        }
        return null;
    }
}
