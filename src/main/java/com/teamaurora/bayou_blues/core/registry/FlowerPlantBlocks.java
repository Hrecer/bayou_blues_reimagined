package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.block.BlossomCarpetBlock;
import com.teamaurora.bayou_blues.common.block.ChicoryBlock;
import com.teamaurora.bayou_blues.common.block.LavenderBlock;
import com.teamaurora.bayou_blues.common.block.MarigoldBlock;
import com.teamaurora.bayou_blues.common.block.NemophilaBlock;
import com.teamaurora.bayou_blues.common.block.SmallMarigoldBlock;
import com.teamaurora.bayou_blues.common.block.TallLavenderBlock;
import com.teamaurora.bayou_blues.common.block.TallMarigoldBlock;
import com.teamaurora.bayou_blues.common.block.ThiccFlowerBlock;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * P4：花与植物（20 方块 + 5 物品）。
 *
 * <p>普通花用原版 {@link FlowerBlock}：1.20.1 的 {@code getEffectDuration()} 已内置
 * AbnormalsCore 那套「瞬时效果不乘 20、持续效果乘 20」的逻辑，不需要自建基类。
 *
 * <p>效果映射来自 1.16.5 官方映射逐条核对：
 * 万寿菊 HEAL、菊苣 DIG_SPEED、苋菜 HUNGER、黑种草 MOVEMENT_SPEED、非洲菊 REGENERATION。
 */
public final class FlowerPlantBlocks {

    private FlowerPlantBlocks() {}

    static void register() {
        // ── 薰衣草 ────────────────────────────────────────────────────────
        FlowerBlocks.LAVENDER = createNoItem("lavender",
                () -> new LavenderBlock(BlockBehaviour.Properties.copy(Blocks.ALLIUM).randomTicks().sound(SoundType.CROP)));
        FlowerBlocks.TALL_LAVENDER = createNoItem("tall_lavender",
                () -> new TallLavenderBlock(BlockBehaviour.Properties.copy(Blocks.ALLIUM).sound(SoundType.CROP)));
        create("lavender_blossom_carpet",
                () -> new BlossomCarpetBlock(BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_PINK).noOcclusion().instabreak().randomTicks()
                        .sound(SoundType.AZALEA_LEAVES).pushReaction(PushReaction.DESTROY)), 100);
        create("lavender_basket",
                () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK)
                        .strength(0.5F).sound(SoundType.WOOL)), 100);

        // ── 万寿菊 ────────────────────────────────────────────────────────
        RegistryObject<Block> sunny = create("sunny_marigold",
                () -> new MarigoldBlock(() -> MobEffects.HEAL, 1, BlockBehaviour.Properties.copy(Blocks.DANDELION)));
        RegistryObject<Block> shady = create("shady_marigold",
                () -> new MarigoldBlock(() -> MobEffects.HEAL, 1, BlockBehaviour.Properties.copy(Blocks.DANDELION)));
        FlowerBlocks.TALL_MARIGOLD = create("tall_marigold",
                () -> new TallMarigoldBlock(BlockBehaviour.Properties.copy(Blocks.DANDELION)));
        createNoItem("potted_sunny_marigold",
                () -> new FlowerPotBlock(sunny.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_DANDELION)));
        createNoItem("potted_shady_marigold",
                () -> new FlowerPotBlock(shady.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_DANDELION)));

        // ── 其他花 ────────────────────────────────────────────────────────
        create("amaranthus",
                () -> new ThiccFlowerBlock(() -> MobEffects.HUNGER, 6, BlockBehaviour.Properties.copy(Blocks.POPPY)));
        RegistryObject<Block> chicory = create("chicory",
                () -> new ChicoryBlock(() -> MobEffects.DIG_SPEED, 5, BlockBehaviour.Properties.copy(Blocks.CORNFLOWER)));
        RegistryObject<Block> nemophila = create("nemophila",
                () -> new NemophilaBlock(() -> MobEffects.MOVEMENT_SPEED, 8, BlockBehaviour.Properties.copy(Blocks.CORNFLOWER)));
        RegistryObject<Block> purpleDaisy = create("purple_african_daisy",
                () -> new FlowerBlock(() -> MobEffects.REGENERATION, 8, BlockBehaviour.Properties.copy(Blocks.OXEYE_DAISY)));
        RegistryObject<Block> yellowDaisy = create("yellow_african_daisy",
                () -> new FlowerBlock(() -> MobEffects.REGENERATION, 8, BlockBehaviour.Properties.copy(Blocks.OXEYE_DAISY)));

        createNoItem("potted_chicory",
                () -> new FlowerPotBlock(chicory.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_CORNFLOWER)));
        createNoItem("potted_amaranthus",
                () -> new FlowerPotBlock(FlowerBlocks.BLOCKS.getEntries().stream()
                        .filter(r -> r.getId().getPath().equals("amaranthus")).findFirst().orElseThrow().get(),
                        BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY)));
        createNoItem("potted_nemophila",
                () -> new FlowerPotBlock(nemophila.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_CORNFLOWER)));
        createNoItem("potted_purple_african_daisy",
                () -> new FlowerPotBlock(purpleDaisy.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_OXEYE_DAISY)));
        createNoItem("potted_yellow_african_daisy",
                () -> new FlowerPotBlock(yellowDaisy.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_OXEYE_DAISY)));

        // ── P11：菊苣群落（chicory 骨粉产物）────────────────────────────────
        create("chicory_colony",
                () -> new BushBlock(BlockBehaviour.Properties.copy(Blocks.ALLIUM).sound(SoundType.CROP)));

        // ── P11：七色雏菊（7 方块 + 7 盆栽）──────────────────────────────────
        // 属性 = copy(OXEYE_DAISY)，炖菜效果 = 生命恢复 8 秒（与 1.18 一致）。
        // 注意：原有 2 个非洲菊方块保留不动，这里是纯增量（见决策文档 §0 #9）。
        String[] daisyColors = {"pink", "purple", "magenta", "yellow", "orange", "red", "blue"};
        for (String color : daisyColors) {
            RegistryObject<Block> daisy = create(color + "_daisy",
                    () -> new FlowerBlock(() -> MobEffects.REGENERATION, 8, BlockBehaviour.Properties.copy(Blocks.OXEYE_DAISY)));
            createNoItem("potted_" + color + "_daisy",
                    () -> new FlowerPotBlock(daisy.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_OXEYE_DAISY)));
        }

        // ── P11：新花 8 种（+7 盆栽，heliconia 无盆栽）───────────────────────
        RegistryObject<Block> begonia = create("begonia",
                () -> new ThiccFlowerBlock(() -> MobEffects.DAMAGE_RESISTANCE, 6, BlockBehaviour.Properties.copy(Blocks.OXEYE_DAISY)));
        RegistryObject<Block> carnation = create("carnation",
                () -> new ThiccFlowerBlock(() -> MobEffects.DAMAGE_RESISTANCE, 6, BlockBehaviour.Properties.copy(Blocks.POPPY)));
        RegistryObject<Block> chrysanthemum = create("chrysanthemum",
                () -> new ThiccFlowerBlock(() -> MobEffects.REGENERATION, 8, BlockBehaviour.Properties.copy(Blocks.DANDELION)));
        RegistryObject<Block> dianthus = create("dianthus",
                () -> new ThiccFlowerBlock(() -> MobEffects.MOVEMENT_SPEED, 8, BlockBehaviour.Properties.copy(Blocks.POPPY).mapColor(MapColor.COLOR_PINK)));
        RegistryObject<Block> fiddleneck = create("fiddleneck",
                () -> new FlowerBlock(() -> MobEffects.MOVEMENT_SPEED, 8, BlockBehaviour.Properties.copy(Blocks.DANDELION)));
        RegistryObject<Block> heather = create("heather",
                () -> new ThiccFlowerBlock(() -> MobEffects.LUCK, 16, BlockBehaviour.Properties.copy(Blocks.ALLIUM)));
        RegistryObject<Block> myosotis = create("myosotis",
                () -> new FlowerBlock(() -> MobEffects.MOVEMENT_SPEED, 8, BlockBehaviour.Properties.copy(Blocks.CORNFLOWER)));
        create("heliconia",
                () -> new TallFlowerBlock(BlockBehaviour.Properties.copy(Blocks.PEONY)));

        createNoItem("potted_begonia",
                () -> new FlowerPotBlock(begonia.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_OXEYE_DAISY)));
        createNoItem("potted_carnation",
                () -> new FlowerPotBlock(carnation.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY)));
        createNoItem("potted_chrysanthemum",
                () -> new FlowerPotBlock(chrysanthemum.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_DANDELION)));
        createNoItem("potted_dianthus",
                () -> new FlowerPotBlock(dianthus.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY)));
        createNoItem("potted_heather",
                () -> new FlowerPotBlock(heather.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_ALLIUM)));
        createNoItem("potted_myosotis",
                () -> new FlowerPotBlock(myosotis.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_CORNFLOWER)));
        createNoItem("potted_fiddleneck",
                () -> new FlowerPotBlock(fiddleneck.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_DANDELION)));

        // ── P11：小金盏花（骨粉 → 阳生/阴生金盏花）──────────────────────────
        RegistryObject<Block> smallMarigold = create("small_marigold",
                () -> new SmallMarigoldBlock(() -> MobEffects.HEAL, 1, BlockBehaviour.Properties.copy(Blocks.DANDELION)));
        createNoItem("potted_small_marigold",
                () -> new FlowerPotBlock(smallMarigold.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_DANDELION)));

        // ── P11：粉色花瓣地毯 ────────────────────────────────────────────────
        create("pink_blossom_carpet",
                () -> new BlossomCarpetBlock(BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_PINK).noOcclusion().instabreak().randomTicks()
                        .sound(SoundType.AZALEA_LEAVES).pushReaction(PushReaction.DESTROY)));

        // ── P11：热带植被 4 个 ──────────────────────────────────────────────
        create("thunbergia_vine",
                () -> new VineBlock(BlockBehaviour.Properties.copy(Blocks.VINE)));
        create("thunbergia_jungle_leaves",
                () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.JUNGLE_LEAVES)));
        create("tropical_grass",
                () -> new TallGrassBlock(BlockBehaviour.Properties.copy(Blocks.GRASS)));
        create("tropical_fern",
                () -> new TallGrassBlock(BlockBehaviour.Properties.copy(Blocks.FERN)));

        // ── 杂项 ──────────────────────────────────────────────────────────
        create("sunflower_seed_sack",
                () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW)
                        .strength(0.5F).sound(SoundType.GRASS)), 100);
    }

    private static RegistryObject<Block> create(String name, Supplier<? extends Block> supplier) {
        return FlowerBlocks.createBlock(name, supplier);
    }

    private static RegistryObject<Block> create(String name, Supplier<? extends Block> supplier, int burnTime) {
        RegistryObject<Block> block = FlowerBlocks.BLOCKS.register(name, supplier);
        FlowerBlocks.ITEMS.register(name, () -> new net.minecraft.world.item.BlockItem(block.get(), new Item.Properties()) {
            @Override
            public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
                return burnTime;
            }
        });
        return block;
    }

    private static RegistryObject<Block> createNoItem(String name, Supplier<? extends Block> supplier) {
        return FlowerBlocks.createBlockNoItem(name, supplier);
    }
}
