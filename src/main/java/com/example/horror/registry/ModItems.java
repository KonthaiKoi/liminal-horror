package com.example.horror.registry;

import com.example.horror.HorrorMod;
import com.example.horror.entity.EntityKind;
import com.example.horror.item.GearItem;
import com.example.horror.item.WardItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, HorrorMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HorrorMod.MODID);
    public static final List<RegistryObject<Item>> ALL = new ArrayList<>();

    static {
        ward("wooden_ward", 3);
        ward("iron_ward", 10);
        ward("blessed_ward", 20);
        for (GearItem.Kind kind : GearItem.Kind.values()) {
            ALL.add(ITEMS.register(kind.id(), () -> new GearItem(kind)));
        }
        for (EntityKind kind : EntityKind.values()) {
            ALL.add(ITEMS.register(kind.id() + "_spawn_egg", () -> new ForgeSpawnEggItem(
                    () -> ModEntities.type(kind), 0x101010, 0xAA2222, new Item.Properties())));
        }
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.horror"))
            .icon(() -> new ItemStack(ALL.get(0).get()))
            .displayItems((params, output) -> ALL.forEach(i -> output.accept(i.get())))
            .build());

    public static ItemStack stack(String name, int count) {
        for (RegistryObject<Item> item : ALL) {
            if (item.getId().getPath().equals(name)) return new ItemStack(item.get(), count);
        }
        return ItemStack.EMPTY;
    }

    private static void ward(String name, int stunSeconds) {
        ALL.add(ITEMS.register(name, () -> new WardItem(stunSeconds)));
    }

    private ModItems() {}
}
