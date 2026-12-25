package com.example.horror.item;

import net.minecraft.world.item.Item;

/** Must be in a hand when something strikes. See event/Protection. */
public class WardItem extends Item {
    public final int stunSeconds;

    public WardItem(int stunSeconds) {
        super(new Item.Properties().stacksTo(1));
        this.stunSeconds = stunSeconds;
    }
}
