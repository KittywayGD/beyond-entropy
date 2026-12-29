package com.beyondentropy.entropicresearch.multiblock;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Plan de construction serveur-safe pour le Constructeur de multiblocks.
 * Utilise exactement le même repère orientable que MultiblockPattern (facing = direction face avant).
 */
public final class MultiblockBlueprint {
    public record Slot(
            int x,
            int y,
            int z,
            @Nullable BlockState primaryState,
            @Nullable BlockState fallbackState,
            boolean requireAir,
            @Nullable Predicate<BlockState> validExisting
    ) {
        public boolean isSatisfiedBy(BlockState state) {
            if (requireAir) {
                return state.isAir();
            }
            if (validExisting != null && validExisting.test(state)) {
                return true;
            }
            if (primaryState != null && state.is(primaryState.getBlock())) {
                return true;
            }
            return fallbackState != null && state.is(fallbackState.getBlock());
        }
    }

    private final ResourceLocation id;
    private final Block anchorBlock;
    private final int anchorX;
    private final int anchorY;
    private final int anchorZ;
    private final int width;
    private final int height;
    private final int depth;
    private final List<Slot> slots;

    public MultiblockBlueprint(
            ResourceLocation id,
            Block anchorBlock,
            int anchorX,
            int anchorY,
            int anchorZ,
            List<Slot> slots
    ) {
        this.id = id;
        this.anchorBlock = anchorBlock;
        this.anchorX = anchorX;
        this.anchorY = anchorY;
        this.anchorZ = anchorZ;
        this.slots = List.copyOf(slots);
        int minX = anchorX, maxX = anchorX;
        int minY = anchorY, maxY = anchorY;
        int minZ = anchorZ, maxZ = anchorZ;
        for (Slot s : this.slots) {
            if (s.x() < minX) minX = s.x();
            if (s.x() > maxX) maxX = s.x();
            if (s.y() < minY) minY = s.y();
            if (s.y() > maxY) maxY = s.y();
            if (s.z() < minZ) minZ = s.z();
            if (s.z() > maxZ) maxZ = s.z();
        }
        this.width = maxX - minX + 1;
        this.height = maxY - minY + 1;
        this.depth = maxZ - minZ + 1;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int depth() {
        return depth;
    }

    public int solidSlotCount() {
        int count = 0;
        for (Slot s : slots) {
            if (!s.requireAir()) count++;
        }
        return count;
    }

    public ResourceLocation id() {
        return id;
    }

    public Block anchorBlock() {
        return anchorBlock;
    }

    public int anchorX() {
        return anchorX;
    }

    public int anchorY() {
        return anchorY;
    }

    public int anchorZ() {
        return anchorZ;
    }

    public List<Slot> slots() {
        return slots;
    }

    /**
     * Convertit une coordonnée locale (x, y, z) en position monde par rapport au bloc ancre et à son orientation.
     * Identique à MultiblockPattern.validate : +X = right, +Y = up, +Z = back (facing.getOpposite()).
     */
    public BlockPos toWorldPos(BlockPos anchorWorld, Direction facing, int x, int y, int z) {
        Direction back = facing.getOpposite();
        Direction right = facing.getCounterClockWise();
        int dx = x - anchorX;
        int dy = y - anchorY;
        int dz = z - anchorZ;
        return anchorWorld.relative(right, dx).above(dy).relative(back, dz);
    }

    /**
     * Tourne un BlockState défini pour une structure face au SUD (+Z) vers la direction cible.
     */
    public static BlockState rotateFromSouth(BlockState southState, Direction targetFacing) {
        Rotation rotation = switch (targetFacing) {
            case WEST -> Rotation.CLOCKWISE_90;
            case NORTH -> Rotation.CLOCKWISE_180;
            case EAST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
        return rotation == Rotation.NONE ? southState : southState.rotate(rotation);
    }
}
