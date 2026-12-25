package com.beyondentropy.entropicresearch.multiblock.port;

import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Entité du Port Redstone universel pour les 15 multiblocks d'Entropic Research.
 */
public final class RedstonePortBlockEntity extends BlockEntity {
    public enum RedstoneMode {
        PAUSE_ON_HIGH("message.entropic_research.redstone_port.pause_high", "jade.entropic_research.redstone_mode.pause_high"),
        ACTIVE_ON_HIGH("message.entropic_research.redstone_port.active_high", "jade.entropic_research.redstone_mode.active_high");

        private final String messageKey;
        private final String jadeKey;

        RedstoneMode(String messageKey, String jadeKey) {
            this.messageKey = messageKey;
            this.jadeKey = jadeKey;
        }

        public String messageKey() {
            return messageKey;
        }

        public String jadeKey() {
            return jadeKey;
        }

        public static RedstoneMode byOrdinal(int ord) {
            RedstoneMode[] vals = values();
            return ord >= 0 && ord < vals.length ? vals[ord] : PAUSE_ON_HIGH;
        }
    }

    private RedstoneMode mode = RedstoneMode.PAUSE_ON_HIGH;
    private int comparatorSignal = 0;

    public RedstonePortBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.REDSTONE_PORT.get(), pos, state);
    }

    public RedstoneMode getMode() {
        return mode;
    }

    public void setMode(RedstoneMode mode) {
        this.mode = mode;
        setChanged();
    }

    public RedstoneMode cycleMode() {
        this.mode = (this.mode == RedstoneMode.PAUSE_ON_HIGH)
                ? RedstoneMode.ACTIVE_ON_HIGH
                : RedstoneMode.PAUSE_ON_HIGH;
        setChanged();
        return this.mode;
    }

    public boolean isPowered(Level level) {
        return level.hasNeighborSignal(worldPosition);
    }

    public boolean shouldPause(Level level) {
        boolean powered = isPowered(level);
        return mode == RedstoneMode.PAUSE_ON_HIGH ? powered : !powered;
    }

    public int getComparatorSignal() {
        return comparatorSignal;
    }

    public void updateComparatorSignal(Level level, int signal) {
        int clamped = Mth.clamp(signal, 0, 15);
        if (this.comparatorSignal != clamped) {
            this.comparatorSignal = clamped;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Mode", mode.ordinal());
        tag.putInt("Comparator", comparatorSignal);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.mode = RedstoneMode.byOrdinal(tag.getInt("Mode"));
        this.comparatorSignal = Mth.clamp(tag.getInt("Comparator"), 0, 15);
    }
}
