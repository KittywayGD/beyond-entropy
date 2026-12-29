package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Spécification déclarative d'une preview 3D de multiblock dans EMI.
 * Supporte aussi bien les petits multiblocks (3x3x3) que les mégastructures (97x129x97)
 * grâce à l'occlusion culling automatique et au décimating LOD en vue complète.
 */
public final class MultiblockPreviewSpec {
    private static final int MAX_OVERVIEW_BLOCKS = 2400;

    public record BlockEntry(int x, int y, int z, BlockState state) {}

    private final ResourceLocation id;
    private final Block controllerBlock;
    private final int width;
    private final int height;
    private final int depth;
    private final List<BlockEntry> blocks;
    private final List<BlockEntry> overviewBlocks;
    private final float overviewBlockScale;
    private final Map<Block, Integer> billOfMaterials;
    private final String noteKey;

    private MultiblockPreviewSpec(
            ResourceLocation id,
            Block controllerBlock,
            int width,
            int height,
            int depth,
            List<BlockEntry> blocks,
            List<BlockEntry> overviewBlocks,
            float overviewBlockScale,
            Map<Block, Integer> billOfMaterials,
            String noteKey
    ) {
        this.id = id;
        this.controllerBlock = controllerBlock;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.blocks = blocks;
        this.overviewBlocks = overviewBlocks;
        this.overviewBlockScale = overviewBlockScale;
        this.billOfMaterials = billOfMaterials;
        this.noteKey = noteKey;
    }

    public static MultiblockPreviewSpec of(
            ResourceLocation id,
            Block controllerBlock,
            MultiblockPattern pattern,
            Map<Character, BlockState> symbolStates,
            Map<BlockPos, BlockState> portShowcase,
            String noteKey
    ) {
        BlockState controllerState = faceSouth(controllerBlock.defaultBlockState());
        List<BlockEntry> entries = new ArrayList<>(pattern.cells().size());

        for (MultiblockPattern.Cell cell : pattern.cells()) {
            if (cell.requireAir()) {
                continue;
            }
            BlockState state;
            if (cell.isController()) {
                state = controllerState;
            } else {
                BlockPos localPos = new BlockPos(cell.x(), cell.y(), cell.z());
                state = portShowcase.getOrDefault(localPos, symbolStates.get(cell.symbol()));
            }
            if (state != null && !state.isAir()) {
                entries.add(new BlockEntry(cell.x(), cell.y(), cell.z(), state));
            }
        }

        return fromEntries(id, controllerBlock, entries, noteKey);
    }

    public static MultiblockPreviewSpec fromBlueprint(
            ResourceLocation id,
            com.beyondentropy.entropicresearch.multiblock.MultiblockBlueprint blueprint,
            String noteKey
    ) {
        BlockState controllerState = faceSouth(blueprint.anchorBlock().defaultBlockState());
        List<BlockEntry> entries = new ArrayList<>(blueprint.slots().size() + 1);
        entries.add(new BlockEntry(blueprint.anchorX(), blueprint.anchorY(), blueprint.anchorZ(), controllerState));
        for (com.beyondentropy.entropicresearch.multiblock.MultiblockBlueprint.Slot slot : blueprint.slots()) {
            if (slot.requireAir() || slot.primaryState() == null || slot.primaryState().isAir()) {
                continue;
            }
            entries.add(new BlockEntry(slot.x(), slot.y(), slot.z(), slot.primaryState()));
        }
        return fromEntries(id, blueprint.anchorBlock(), entries, noteKey);
    }

    public static MultiblockPreviewSpec fromPatternStrings(
            ResourceLocation id,
            Block controllerBlock,
            List<String[]> layers,
            Map<Character, BlockState> legend,
            String noteKey
    ) {
        List<BlockEntry> entries = new ArrayList<>();
        for (int y = 0; y < layers.size(); y++) {
            String[] rows = layers.get(y);
            for (int z = 0; z < rows.length; z++) {
                String row = rows[z];
                for (int x = 0; x < row.length(); x++) {
                    char symbol = row.charAt(x);
                    if (symbol == ' ' || symbol == '?') {
                        continue;
                    }
                    BlockState state = legend.get(symbol);
                    if (state != null && !state.isAir()) {
                        entries.add(new BlockEntry(x, y, z, state));
                    }
                }
            }
        }
        return fromEntries(id, controllerBlock, entries, noteKey);
    }

    public static MultiblockPreviewSpec fromEntries(
            ResourceLocation id,
            Block controllerBlock,
            List<BlockEntry> rawEntries,
            String noteKey
    ) {
        if (rawEntries.isEmpty()) {
            return new MultiblockPreviewSpec(
                    id, controllerBlock, 1, 1, 1, List.of(), List.of(), 1.0F,
                    Map.of(controllerBlock, 1), noteKey
            );
        }

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;

        for (BlockEntry e : rawEntries) {
            if (e.x() < minX) minX = e.x();
            if (e.y() < minY) minY = e.y();
            if (e.z() < minZ) minZ = e.z();
            if (e.x() > maxX) maxX = e.x();
            if (e.y() > maxY) maxY = e.y();
            if (e.z() > maxZ) maxZ = e.z();
        }

        int width = maxX - minX + 1;
        int height = maxY - minY + 1;
        int depth = maxZ - minZ + 1;

        List<BlockEntry> normalized = new ArrayList<>(rawEntries.size());
        Map<Block, Integer> counts = new LinkedHashMap<>();
        counts.put(controllerBlock, 0);

        Set<Long> opaquePositions = new HashSet<>(rawEntries.size() * 2);
        for (BlockEntry e : rawEntries) {
            if (e.state() == null || e.state().isAir()) {
                continue;
            }
            int nx = e.x() - minX;
            int ny = e.y() - minY;
            int nz = e.z() - minZ;
            BlockEntry norm = new BlockEntry(nx, ny, nz, e.state());
            normalized.add(norm);
            counts.merge(e.state().getBlock(), 1, Integer::sum);
            if (e.state().canOcclude()) {
                opaquePositions.add(packPos(nx, ny, nz));
            }
        }
        if (counts.getOrDefault(controllerBlock, 0) == 0) {
            counts.remove(controllerBlock);
        }

        // 1. Occlusion culling : masque les blocs opaques entièrement enfermés sur leurs 6 faces
        List<BlockEntry> surface = new ArrayList<>(normalized.size());
        for (BlockEntry e : normalized) {
            if (e.state().canOcclude() && isFullyOccluded(opaquePositions, e.x(), e.y(), e.z())) {
                continue;
            }
            surface.add(e);
        }

        // 2. Décimation spatiale douce pour les mégastructures géantes (> 2 400 blocs visibles)
        List<BlockEntry> overview = surface;
        float overviewScale = 1.0F;
        if (surface.size() > MAX_OVERVIEW_BLOCKS) {
            int stride = (surface.size() > 14000) ? 3 : 2;
            List<BlockEntry> lod = new ArrayList<>(MAX_OVERVIEW_BLOCKS);
            for (BlockEntry e : surface) {
                boolean isController = e.state().getBlock() == controllerBlock;
                if (isController || ((e.x() % stride == 0) && (e.y() % stride == 0) && (e.z() % stride == 0))) {
                    lod.add(e);
                }
            }
            // Si la grille 3D décimée reste trop dense, échantillonnage uniforme déterministe
            if (lod.size() > MAX_OVERVIEW_BLOCKS) {
                List<BlockEntry> sampled = new ArrayList<>(MAX_OVERVIEW_BLOCKS);
                double step = (double) lod.size() / MAX_OVERVIEW_BLOCKS;
                for (int i = 0; i < MAX_OVERVIEW_BLOCKS; i++) {
                    sampled.add(lod.get((int) (i * step)));
                }
                overview = sampled;
            } else {
                overview = lod;
            }
            overviewScale = Math.min(stride * 0.92F, 2.4F);
        }

        return new MultiblockPreviewSpec(
                id,
                controllerBlock,
                width,
                height,
                depth,
                List.copyOf(normalized),
                List.copyOf(overview),
                overviewScale,
                Map.copyOf(counts),
                noteKey
        );
    }

    private static boolean isFullyOccluded(Set<Long> opaque, int x, int y, int z) {
        return opaque.contains(packPos(x + 1, y, z))
                && opaque.contains(packPos(x - 1, y, z))
                && opaque.contains(packPos(x, y + 1, z))
                && opaque.contains(packPos(x, y - 1, z))
                && opaque.contains(packPos(x, y, z + 1))
                && opaque.contains(packPos(x, y, z - 1));
    }

    private static long packPos(int x, int y, int z) {
        return (((long) x & 0x1FFFFFL) << 42) | (((long) y & 0x1FFFFFL) << 21) | ((long) z & 0x1FFFFFL);
    }

    private static BlockState faceSouth(BlockState state) {
        if (state.hasProperty(AbstractMachineBlock.FACING)) {
            return state.setValue(AbstractMachineBlock.FACING, Direction.SOUTH);
        }
        return state;
    }

    public ResourceLocation id() {
        return id;
    }

    public Block controllerBlock() {
        return controllerBlock;
    }

    public List<BlockEntry> blocks() {
        return blocks;
    }

    public List<BlockEntry> overviewBlocks() {
        return overviewBlocks;
    }

    public float overviewBlockScale() {
        return overviewBlockScale;
    }

    public Map<Block, Integer> billOfMaterials() {
        return billOfMaterials;
    }

    public String noteKey() {
        return noteKey;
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
}
