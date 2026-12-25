package com.teamaurora.fruitful.core.other;

import com.teamaurora.fruitful.core.Fruitful;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class FruitfulTags {
    public static class Items {
        public static final TagKey<Item> GIVES_SUSTAINING = TagKey.create(Registries.ITEM, Fruitful.location("gives_sustaining"));
        public static final TagKey<Item> GIVES_SUSTAINING_II = TagKey.create(Registries.ITEM, Fruitful.location("gives_sustaining_ii"));
        public static final TagKey<Item> GIVES_SUSTAINING_LONG = TagKey.create(Registries.ITEM, Fruitful.location("gives_sustaining_long"));
    }
}
