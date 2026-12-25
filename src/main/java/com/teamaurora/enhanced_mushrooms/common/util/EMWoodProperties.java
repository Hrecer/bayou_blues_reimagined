package com.teamaurora.enhanced_mushrooms.common.util;

import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.core.Direction;

import java.util.function.Consumer;

// 洁净室重写 Blueprint PropertyUtil.WoodSetProperties，数值等价。
public record EMWoodProperties(
        MapColor woodColor,
        MapColor barkColor,
        Consumer<BlockBehaviour.Properties> basePropertiesConsumer,
        SoundType sound,
        SoundType logSound,
        SoundType chiseledBookshelfSound,
        NoteBlockInstrument instrument
) {
    public static EMWoodProperties of(MapColor color) {
        return new EMWoodProperties(color, color, BlockBehaviour.Properties::ignitedByLava,
                SoundType.WOOD, SoundType.WOOD, SoundType.CHISELED_BOOKSHELF, NoteBlockInstrument.BASS);
    }

    private BlockBehaviour.Properties base() {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
        this.basePropertiesConsumer.accept(properties);
        return properties;
    }

    public BlockBehaviour.Properties planks() {
        return this.base().mapColor(this.woodColor).instrument(this.instrument).strength(2.0F, 3.0F).sound(this.sound);
    }

    public BlockBehaviour.Properties log() {
        return this.base()
                .mapColor(state -> state.hasProperty(BlockStateProperties.AXIS) && state.getValue(BlockStateProperties.AXIS) != Direction.Axis.Y
                        ? this.barkColor : this.woodColor)
                .instrument(this.instrument).strength(2.0F).sound(this.logSound);
    }

    public BlockBehaviour.Properties pressurePlate() {
        return this.base().mapColor(this.woodColor).forceSolidOn().instrument(this.instrument)
                .noCollission().strength(0.5F).sound(this.sound).pushReaction(PushReaction.DESTROY);
    }

    public BlockBehaviour.Properties trapdoor() {
        return this.base().mapColor(this.woodColor).instrument(this.instrument)
                .strength(3.0F).noOcclusion().isValidSpawn(EMWoodProperties::never).sound(this.sound);
    }

    public BlockBehaviour.Properties button() {
        return BlockBehaviour.Properties.of().noCollission().strength(0.5F)
                .pushReaction(PushReaction.DESTROY).sound(this.sound);
    }

    public BlockBehaviour.Properties door() {
        return this.base().mapColor(this.woodColor).instrument(this.instrument)
                .strength(3.0F).noOcclusion().sound(this.sound).pushReaction(PushReaction.DESTROY);
    }

    public BlockBehaviour.Properties beehive() {
        return this.base().mapColor(this.woodColor).instrument(this.instrument).strength(0.6F).sound(this.sound);
    }

    public BlockBehaviour.Properties bookshelf() {
        return this.base().mapColor(this.woodColor).instrument(this.instrument).strength(1.5F).sound(this.sound);
    }

    public BlockBehaviour.Properties chiseledBookshelf() {
        return this.base().mapColor(this.woodColor).instrument(this.instrument).strength(1.5F).sound(this.chiseledBookshelfSound);
    }

    public BlockBehaviour.Properties ladder() {
        return BlockBehaviour.Properties.of().forceSolidOff().strength(0.4F).sound(SoundType.LADDER)
                .noOcclusion().pushReaction(PushReaction.DESTROY);
    }

    public BlockBehaviour.Properties chest() {
        return this.base().mapColor(this.woodColor).instrument(this.instrument).strength(2.5F).sound(this.sound);
    }

    public BlockBehaviour.Properties sign() {
        return BlockBehaviour.Properties.of().mapColor(this.woodColor).forceSolidOn()
                .instrument(this.instrument).noCollission().strength(1.0F);
    }

    public BlockBehaviour.Properties hangingSign() {
        return this.base().mapColor(this.woodColor).forceSolidOn()
                .instrument(this.instrument).noCollission().strength(1.0F);
    }

    private static boolean never(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos,
                                 net.minecraft.world.entity.EntityType<?> type) {
        return false;
    }
}
