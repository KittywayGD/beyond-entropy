package com.beyondentropy.entropicresearch.multiblock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Définition déclarative d'une structure multiblock orientable en 4 directions (MACH-06 / MACH-09 / Phase A.5).
 * Supporte des règles à grade structurel ({@link StructuralTier}) : le grade effectif de la structure
 * correspond au grade minimal rencontré sur l'ensemble des positions marquées comme critiques.
 *
 * Repère local :
 * - y : couche du bas (0) vers le haut
 * - z : profondeur depuis la face avant (0) vers l'arrière (depth - 1)
 * - x : gauche (0) vers droite (width - 1) en regardant la face avant du contrôleur
 */
public final class MultiblockPattern {
    public record Rule(
            Predicate<BlockState> predicate,
            String expectedLabel,
            @Nullable Function<BlockState, StructuralTier> tierResolver
    ) {
        public Rule(Predicate<BlockState> predicate, String expectedLabel) {
            this(predicate, expectedLabel, null);
        }
    }

    public record Mismatch(BlockPos worldPos, String expectedLabel, BlockState actualState) {}

    public record ValidationResult(
            boolean valid,
            List<Mismatch> mismatches,
            List<BlockPos> structurePositions,
            StructuralTier structuralTier
    ) {
        public ValidationResult(boolean valid, List<Mismatch> mismatches, List<BlockPos> structurePositions) {
            this(valid, mismatches, structurePositions, StructuralTier.NONE);
        }
    }

    private final List<String[]> layers;
    private final Map<Character, Rule> legend;
    private final int controllerX;
    private final int controllerY;
    private final int controllerZ;

    private MultiblockPattern(
            List<String[]> layers,
            Map<Character, Rule> legend,
            int controllerX,
            int controllerY,
            int controllerZ
    ) {
        this.layers = layers;
        this.legend = legend;
        this.controllerX = controllerX;
        this.controllerY = controllerY;
        this.controllerZ = controllerZ;
    }

    public List<String[]> layers() {
        return layers;
    }

    public int height() {
        return layers.size();
    }

    public int depth() {
        return layers.isEmpty() ? 0 : layers.getFirst().length;
    }

    public int width() {
        return (layers.isEmpty() || layers.getFirst().length == 0) ? 0 : layers.getFirst()[0].length();
    }

    public int controllerX() {
        return controllerX;
    }

    public int controllerY() {
        return controllerY;
    }

    public int controllerZ() {
        return controllerZ;
    }

    /**
     * Calcule toutes les positions solides (non '?' et non ' ') occupées par la structure orientée.
     * Utilisé côté client pour enregistrer les revêtements d'un multiblock formé (textures connectées).
     */
    public java.util.Set<BlockPos> computeSolidPositions(BlockPos controllerPos, Direction controllerFacing) {
        java.util.Set<BlockPos> positions = new java.util.HashSet<>();
        Direction back = controllerFacing.getOpposite();
        Direction right = controllerFacing.getCounterClockWise();

        for (int y = 0; y < layers.size(); y++) {
            String[] rows = layers.get(y);
            for (int z = 0; z < rows.length; z++) {
                String row = rows[z];
                for (int x = 0; x < row.length(); x++) {
                    char symbol = row.charAt(x);
                    if (symbol == '?' || symbol == ' ') {
                        continue;
                    }
                    if (symbol == 'C') {
                        positions.add(controllerPos.immutable());
                        continue;
                    }
                    int dx = x - controllerX;
                    int dy = y - controllerY;
                    int dz = z - controllerZ;
                    positions.add(controllerPos.relative(right, dx).above(dy).relative(back, dz).immutable());
                }
            }
        }
        return positions;
    }

    public ValidationResult validate(Level level, BlockPos controllerPos, Direction controllerFacing) {
        List<Mismatch> mismatches = new ArrayList<>();
        List<BlockPos> matched = new ArrayList<>();
        StructuralTier effectiveTier = StructuralTier.NONE;

        // Le contrôleur regarde vers l'extérieur (facing) ; la profondeur (+Z) va donc vers facing.getOpposite().
        Direction back = controllerFacing.getOpposite();
        Direction right = controllerFacing.getCounterClockWise();

        for (int y = 0; y < layers.size(); y++) {
            String[] rows = layers.get(y);
            for (int z = 0; z < rows.length; z++) {
                String row = rows[z];
                for (int x = 0; x < row.length(); x++) {
                    char symbol = row.charAt(x);
                    if (symbol == '?' || symbol == 'C') {
                        if (symbol == 'C') {
                            matched.add(controllerPos);
                        }
                        continue;
                    }

                    Rule rule = legend.get(symbol);
                    if (rule == null) {
                        continue;
                    }

                    int dx = x - controllerX;
                    int dy = y - controllerY;
                    int dz = z - controllerZ;

                    BlockPos worldPos = controllerPos
                            .relative(right, dx)
                            .above(dy)
                            .relative(back, dz);

                    BlockState state = level.getBlockState(worldPos);
                    if (rule.predicate().test(state)) {
                        matched.add(worldPos);
                        if (rule.tierResolver() != null) {
                            StructuralTier blockTier = rule.tierResolver().apply(state);
                            if (blockTier != null && blockTier != StructuralTier.NONE) {
                                effectiveTier = StructuralTier.minNonNone(effectiveTier, blockTier);
                            }
                        }
                    } else {
                        mismatches.add(new Mismatch(worldPos, rule.expectedLabel(), state));
                    }
                }
            }
        }

        boolean valid = mismatches.isEmpty();
        return new ValidationResult(
                valid,
                List.copyOf(mismatches),
                List.copyOf(matched),
                valid ? effectiveTier : StructuralTier.NONE
        );
    }

    public static void spawnGuideParticles(ServerLevel level, List<Mismatch> mismatches) {
        int limit = Math.min(mismatches.size(), 12);
        for (int i = 0; i < limit; i++) {
            BlockPos pos = mismatches.get(i).worldPos();
            level.sendParticles(
                    ParticleTypes.FLAME,
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5,
                    6,
                    0.2,
                    0.2,
                    0.2,
                    0.01
            );
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final List<String[]> layers = new ArrayList<>();
        private final Map<Character, Rule> legend = new HashMap<>();

        public Builder layer(String... rows) {
            layers.add(rows);
            return this;
        }

        public Builder where(char symbol, Predicate<BlockState> predicate, String expectedLabel) {
            legend.put(symbol, new Rule(predicate, expectedLabel, null));
            return this;
        }

        public Builder whereTiered(char symbol, Predicate<BlockState> predicate, String expectedLabel) {
            legend.put(symbol, new Rule(predicate, expectedLabel, StructuralTier::ofBlock));
            return this;
        }

        public Builder whereTiered(
                char symbol,
                Predicate<BlockState> predicate,
                String expectedLabel,
                Function<BlockState, StructuralTier> tierResolver
        ) {
            legend.put(symbol, new Rule(predicate, expectedLabel, tierResolver));
            return this;
        }

        public MultiblockPattern build() {
            int cx = -1;
            int cy = -1;
            int cz = -1;
            for (int y = 0; y < layers.size(); y++) {
                String[] rows = layers.get(y);
                for (int z = 0; z < rows.length; z++) {
                    String row = rows[z];
                    for (int x = 0; x < row.length(); x++) {
                        if (row.charAt(x) == 'C') {
                            cx = x;
                            cy = y;
                            cz = z;
                        }
                    }
                }
            }
            if (cx < 0) {
                throw new IllegalStateException("Multiblock pattern must contain a controller marker 'C'");
            }
            return new MultiblockPattern(List.copyOf(layers), Map.copyOf(legend), cx, cy, cz);
        }
    }
}
