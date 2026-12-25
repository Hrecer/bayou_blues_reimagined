package com.teamaurora.hanami.core.registry;

import com.teamaurora.hanami.common.blockentity.YamazakuraBeehiveBlockEntity;
import com.teamaurora.hanami.common.blockentity.YamazakuraChestBlockEntity;
import com.teamaurora.hanami.common.blockentity.YamazakuraTrappedChestBlockEntity;
import com.teamaurora.hanami.core.Hanami;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 方块实体注册表。普通箱/陷阱箱各一个类型（validBlocks 精确绑定各自方块）；
 * 蜂巢一个类型，与方块一致仅在装 Buzzier Bees 时注册。
 *
 * <p>{@link #register()} 必须在 {@link HanamiBlocks} 的方块条目就绪后调用（方块字段引用）。
 */
public class HanamiBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Hanami.MOD_ID);

    public static RegistryObject<BlockEntityType<YamazakuraChestBlockEntity>> YAMAZAKURA_CHEST;
    public static RegistryObject<BlockEntityType<YamazakuraTrappedChestBlockEntity>> YAMAZAKURA_TRAPPED_CHEST;
    public static RegistryObject<BlockEntityType<YamazakuraBeehiveBlockEntity>> YAMAZAKURA_BEEHIVE;

    public static void register() {
        YAMAZAKURA_CHEST = BLOCK_ENTITIES.register("yamazakura_chest", () -> BlockEntityType.Builder.of(
                YamazakuraChestBlockEntity::new, HanamiBlocks.YAMAZAKURA_CHEST.get()).build(null));
        YAMAZAKURA_TRAPPED_CHEST = BLOCK_ENTITIES.register("yamazakura_trapped_chest", () -> BlockEntityType.Builder.of(
                YamazakuraTrappedChestBlockEntity::new, HanamiBlocks.YAMAZAKURA_TRAPPED_CHEST.get()).build(null));
        HanamiBlocks.registerBeehive();
        if (HanamiBlocks.YAMAZAKURA_BEEHIVE != null) {
            YAMAZAKURA_BEEHIVE = BLOCK_ENTITIES.register("yamazakura_beehive", () -> BlockEntityType.Builder.of(
                    YamazakuraBeehiveBlockEntity::new, HanamiBlocks.YAMAZAKURA_BEEHIVE.get()).build(null));
        }
    }
}
