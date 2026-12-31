package com.beyondentropy.entropicresearch.multiblock;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Définition déclarative & sparse d'une structure multiblock orientable en 4 directions (Phase 0 Overhaul).
 *
 * Points clés :
 * - Compilation en liste sparse de {@link Cell} obligatoires à la construction : les positions '?' ne sont jamais
 *   stockées ni parcourues, permettant des mégastructures (31x37x31, 65x49x65) à coût O(blocs réels).
 * - Pré-vérification des chunks chargés : si un chunk requis n'est pas chargé, la validation retourne
 *   {@code chunksUnloaded = true} sans casser ni déformer la structure.
 * - Ancres sémantiques nommées (ex. "center", "core", "injector", "coil", "satellite", "lens") utilisées par les
 *   renderers 3D et particules au lieu de coordonnées codées en dur.
 * - Calcul exact de la bounding box pivotée ({@link #computeRenderBounds}) pour le culling client.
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

    /**
     * Cellule compilée (coordonnées absolues du pattern ET décalages relatifs au contrôleur).
     * {@code rule == null} uniquement pour la cellule contrôleur ('C').
     */
    public record Cell(
            int x,
            int y,
            int z,
            int dx,
            int dy,
            int dz,
            char symbol,
            @Nullable Rule rule,
            boolean requireAir
    ) {
        public boolean isController() {
            return symbol == 'C';
        }
    }

    public record Mismatch(BlockPos worldPos, String expectedLabel, BlockState actualState) {}

    public record ValidationResult(
            boolean valid,
            List<Mismatch> mismatches,
            List<BlockPos> structurePositions,
            StructuralTier structuralTier,
            boolean chunksUnloaded,
            int unloadedChunkCount
    ) {
        public ValidationResult(boolean valid, List<Mismatch> mismatches, List<BlockPos> structurePositions) {
            this(valid, mismatches, structurePositions, StructuralTier.NONE, false, 0);
        }

        public ValidationResult(
                boolean valid,
                List<Mismatch> mismatches,
                List<BlockPos> structurePositions,
                StructuralTier structuralTier
        ) {
            this(valid, mismatches, structurePositions, structuralTier, false, 0);
        }

        public static ValidationResult chunksNotLoaded(int unloadedCount) {
            return new ValidationResult(false, List.of(), List.of(), StructuralTier.NONE, true, unloadedCount);
        }
    }

    private final List<String[]> layers;
    private final List<Cell> cells;
    private final Map<Character, Rule> legend;
    private final Map<String, List<Vec3>> anchors; // Relatif au contrôleur (dx, dy, dz)
    private final int width;
    private final int height;
    private final int depth;
    private final int controllerX;
    private final int controllerY;
    private final int controllerZ;
    private final int minDx;
    private final int maxDx;
    private final int minDy;
    private final int maxDy;
    private final int minDz;
    private final int maxDz;

    private MultiblockPattern(
            List<String[]> layers,
            List<Cell> cells,
            Map<Character, Rule> legend,
            Map<String, List<Vec3>> anchors,
            int width,
            int height,
            int depth,
            int controllerX,
            int controllerY,
            int controllerZ,
            int minDx,
            int maxDx,
            int minDy,
            int maxDy,
            int minDz,
            int maxDz
    ) {
        this.layers = layers;
        this.cells = cells;
        this.legend = legend;
        this.anchors = anchors;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.controllerX = controllerX;
        this.controllerY = controllerY;
        this.controllerZ = controllerZ;
        this.minDx = minDx;
        this.maxDx = maxDx;
        this.minDy = minDy;
        this.maxDy = maxDy;
        this.minDz = minDz;
        this.maxDz = maxDz;
    }

    public List<String[]> layers() {
        return layers;
    }

    public List<Cell> cells() {
        return cells;
    }

    public Map<Character, Rule> legend() {
        return legend;
    }

    public int height() {
        return height;
    }

    public int depth() {
        return depth;
    }

    public int width() {
        return width;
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

    public int solidBlockCount() {
        int count = 0;
        for (Cell c : cells) {
            if (!c.requireAir()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Vérifie par parcours BFS 6-voisinage (face-à-face uniquement, aucune diagonale isolée)
     * que 100 % des blocs solides de la structure sont physiquement reliés au contrôleur.
     * Retourne la liste des cellules flottantes/déconnectées (vide si la structure est 100 % ancrée).
     */
    public List<Cell> findDisconnectedCells() {
        Map<BlockPos, Cell> solidByPos = new HashMap<>(cells.size() * 2);
        BlockPos start = null;
        for (Cell c : cells) {
            if (c.requireAir()) continue;
            BlockPos p = new BlockPos(c.x(), c.y(), c.z());
            solidByPos.put(p, c);
            if (c.isController()) {
                start = p;
            }
        }
        if (start == null) {
            return List.copyOf(solidByPos.values());
        }
        Set<BlockPos> visited = new HashSet<>(solidByPos.size() * 2);
        java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            BlockPos cur = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos nxt = cur.relative(d);
                if (solidByPos.containsKey(nxt) && visited.add(nxt)) {
                    queue.add(nxt);
                }
            }
        }
        List<Cell> disconnected = new ArrayList<>();
        for (Map.Entry<BlockPos, Cell> e : solidByPos.entrySet()) {
            if (!visited.contains(e.getKey())) {
                disconnected.add(e.getValue());
            }
        }
        return List.copyOf(disconnected);
    }

    public BlockPos toWorldPos(BlockPos controllerPos, Direction controllerFacing, int dx, int dy, int dz) {
        Direction back = controllerFacing.getOpposite();
        Direction right = controllerFacing.getCounterClockWise();
        return controllerPos.relative(right, dx).above(dy).relative(back, dz);
    }

    /**
     * Convertit un décalage flottant (dx, dy, dz) relatif au centre du bloc contrôleur vers un vecteur
     * dans le repère du BlockEntityRenderer (origine = coin inférieur NW du bloc contrôleur).
     */
    public Vec3 toRendererOffset(Direction controllerFacing, double dx, double dy, double dz) {
        Direction back = controllerFacing.getOpposite();
        Direction right = controllerFacing.getCounterClockWise();
        double ox = 0.5 + right.getStepX() * dx + back.getStepX() * dz;
        double oy = 0.5 + dy;
        double oz = 0.5 + right.getStepZ() * dx + back.getStepZ() * dz;
        return new Vec3(ox, oy, oz);
    }

    /**
     * Retourne toutes les ancres sémantiques nommées dans le repère du BlockEntityRenderer.
     */
    public List<Vec3> resolveAnchorOffsets(String name, Direction controllerFacing) {
        List<Vec3> local = anchors.get(name);
        if (local == null || local.isEmpty()) {
            return List.of();
        }
        List<Vec3> result = new ArrayList<>(local.size());
        for (Vec3 v : local) {
            result.add(toRendererOffset(controllerFacing, v.x, v.y, v.z));
        }
        return result;
    }

    /**
     * Retourne l'ancre "center" si définie, sinon le centre géométrique exact de la bounding box orientée.
     */
    public Vec3 resolvePrimaryCenterOffset(Direction controllerFacing) {
        List<Vec3> explicit = anchors.get("center");
        if (explicit != null && !explicit.isEmpty()) {
            Vec3 v = explicit.getFirst();
            return toRendererOffset(controllerFacing, v.x, v.y, v.z);
        }
        double cx = (minDx + maxDx) * 0.5;
        double cy = (minDy + maxDy) * 0.5;
        double cz = (minDz + maxDz) * 0.5;
        return toRendererOffset(controllerFacing, cx, cy, cz);
    }

    /**
     * Calcule la bounding box monde exacte de la structure pivotée (utilisée par les BlockEntityRenderers).
     */
    public AABB computeRenderBounds(BlockPos controllerPos, Direction controllerFacing, double margin) {
        BlockPos p0 = toWorldPos(controllerPos, controllerFacing, minDx, minDy, minDz);
        BlockPos p1 = toWorldPos(controllerPos, controllerFacing, maxDx, maxDy, maxDz);
        double x0 = Math.min(p0.getX(), p1.getX()) - margin;
        double y0 = Math.min(p0.getY(), p1.getY()) - margin;
        double z0 = Math.min(p0.getZ(), p1.getZ()) - margin;
        double x1 = Math.max(p0.getX(), p1.getX()) + 1.0 + margin;
        double y1 = Math.max(p0.getY(), p1.getY()) + 1.0 + margin;
        double z1 = Math.max(p0.getZ(), p1.getZ()) + 1.0 + margin;
        return new AABB(x0, y0, z0, x1, y1, z1);
    }

    /**
     * Calcule toutes les positions solides (non '?' et non ' ') occupées par la structure orientée.
     * Utilisé côté client pour enregistrer les revêtements d'un multiblock formé (textures connectées).
     */
    public Set<BlockPos> computeSolidPositions(BlockPos controllerPos, Direction controllerFacing) {
        Set<BlockPos> positions = new HashSet<>(cells.size() * 2);
        Direction back = controllerFacing.getOpposite();
        Direction right = controllerFacing.getCounterClockWise();
        int rx = right.getStepX(), rz = right.getStepZ();
        int bx = back.getStepX(), bz = back.getStepZ();
        int baseX = controllerPos.getX(), baseY = controllerPos.getY(), baseZ = controllerPos.getZ();

        for (Cell cell : cells) {
            if (cell.requireAir()) {
                continue;
            }
            if (cell.isController()) {
                positions.add(controllerPos.immutable());
            } else {
                positions.add(new BlockPos(
                        baseX + rx * cell.dx() + bx * cell.dz(),
                        baseY + cell.dy(),
                        baseZ + rz * cell.dx() + bz * cell.dz()
                ));
            }
        }
        return positions;
    }

    /**
     * Validation sparse O(blocs réels) avec protection contre les chunks non chargés.
     */
    public ValidationResult validate(Level level, BlockPos controllerPos, Direction controllerFacing) {
        Direction back = controllerFacing.getOpposite();
        Direction right = controllerFacing.getCounterClockWise();
        int rx = right.getStepX(), rz = right.getStepZ();
        int bx = back.getStepX(), bz = back.getStepZ();
        int baseX = controllerPos.getX(), baseY = controllerPos.getY(), baseZ = controllerPos.getZ();

        // 1. Vérification rapide des chunks couverts par la structure (sans forcer aucun chargement de chunk)
        LongOpenHashSet checkedChunks = new LongOpenHashSet(16);
        int unloadedChunks = 0;
        for (Cell cell : cells) {
            int wx = baseX + rx * cell.dx() + bx * cell.dz();
            int wz = baseZ + rz * cell.dx() + bz * cell.dz();
            int cx = wx >> 4;
            int cz = wz >> 4;
            long chunkKey = ChunkPos.asLong(cx, cz);
            if (checkedChunks.add(chunkKey) && !level.hasChunk(cx, cz)) {
                unloadedChunks++;
            }
        }
        if (unloadedChunks > 0) {
            return ValidationResult.chunksNotLoaded(unloadedChunks);
        }

        // 2. Validation sparse uniquement sur les cellules obligatoires compilées
        List<Mismatch> mismatches = new ArrayList<>();
        List<BlockPos> matched = new ArrayList<>(cells.size());
        StructuralTier effectiveTier = StructuralTier.NONE;

        for (Cell cell : cells) {
            if (cell.isController()) {
                matched.add(controllerPos);
                continue;
            }
            Rule rule = cell.rule();
            if (rule == null) {
                continue;
            }
            BlockPos worldPos = new BlockPos(
                    baseX + rx * cell.dx() + bx * cell.dz(),
                    baseY + cell.dy(),
                    baseZ + rz * cell.dx() + bz * cell.dz()
            );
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

        boolean valid = mismatches.isEmpty();
        return new ValidationResult(
                valid,
                List.copyOf(mismatches),
                List.copyOf(matched),
                valid ? effectiveTier : StructuralTier.NONE,
                false,
                0
        );
    }

    /** Toutes les variantes pleines de cuivre (brut, taillé, sculpté × 4 stades d'oxydation × ciré/non ciré). */
    public static final List<Block> COPPER_BLOCK_VARIANTS = List.of(
            Blocks.COPPER_BLOCK,
            Blocks.EXPOSED_COPPER,
            Blocks.WEATHERED_COPPER,
            Blocks.OXIDIZED_COPPER,
            Blocks.WAXED_COPPER_BLOCK,
            Blocks.WAXED_EXPOSED_COPPER,
            Blocks.WAXED_WEATHERED_COPPER,
            Blocks.WAXED_OXIDIZED_COPPER,
            Blocks.CUT_COPPER,
            Blocks.EXPOSED_CUT_COPPER,
            Blocks.WEATHERED_CUT_COPPER,
            Blocks.OXIDIZED_CUT_COPPER,
            Blocks.WAXED_CUT_COPPER,
            Blocks.WAXED_EXPOSED_CUT_COPPER,
            Blocks.WAXED_WEATHERED_CUT_COPPER,
            Blocks.WAXED_OXIDIZED_CUT_COPPER,
            Blocks.CHISELED_COPPER,
            Blocks.EXPOSED_CHISELED_COPPER,
            Blocks.WEATHERED_CHISELED_COPPER,
            Blocks.OXIDIZED_CHISELED_COPPER,
            Blocks.WAXED_CHISELED_COPPER,
            Blocks.WAXED_EXPOSED_CHISELED_COPPER,
            Blocks.WAXED_WEATHERED_CHISELED_COPPER,
            Blocks.WAXED_OXIDIZED_CHISELED_COPPER
    );

    public static boolean isAnyCopperBlock(BlockState state) {
        for (Block copper : COPPER_BLOCK_VARIANTS) {
            if (state.is(copper)) {
                return true;
            }
        }
        return false;
    }

    public static void spawnGuideParticles(ServerLevel level, List<Mismatch> mismatches) {
        int limit = Math.min(mismatches.size(), 16);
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
        private final Map<BlockPos, Character> sparseMap = new LinkedHashMap<>();
        private final Map<Character, Rule> legend = new HashMap<>();
        private final Map<String, List<Vec3>> rawAnchors = new HashMap<>();
        private boolean programmatic = false;

        public Builder layer(String... rows) {
            layers.add(rows);
            return this;
        }

        public Builder set(int x, int y, int z, char symbol) {
            programmatic = true;
            BlockPos key = new BlockPos(x, y, z);
            if (symbol == '?') {
                sparseMap.remove(key);
            } else {
                sparseMap.put(key, symbol);
            }
            return this;
        }

        public Builder controller(int x, int y, int z) {
            return set(x, y, z, 'C');
        }

        public Builder fill(int x0, int y0, int z0, int x1, int y1, int z1, char symbol) {
            int minX = Math.min(x0, x1), maxX = Math.max(x0, x1);
            int minY = Math.min(y0, y1), maxY = Math.max(y0, y1);
            int minZ = Math.min(z0, z1), maxZ = Math.max(z0, z1);
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (int x = minX; x <= maxX; x++) {
                        set(x, y, z, symbol);
                    }
                }
            }
            return this;
        }

        public Builder hollowBox(int x0, int y0, int z0, int x1, int y1, int z1, char wall, char interior) {
            int minX = Math.min(x0, x1), maxX = Math.max(x0, x1);
            int minY = Math.min(y0, y1), maxY = Math.max(y0, y1);
            int minZ = Math.min(z0, z1), maxZ = Math.max(z0, z1);
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (int x = minX; x <= maxX; x++) {
                        boolean edge = x == minX || x == maxX || y == minY || y == maxY || z == minZ || z == maxZ;
                        set(x, y, z, edge ? wall : interior);
                    }
                }
            }
            return this;
        }

        public Builder boxFrame(int x0, int y0, int z0, int x1, int y1, int z1, char frame) {
            int minX = Math.min(x0, x1), maxX = Math.max(x0, x1);
            int minY = Math.min(y0, y1), maxY = Math.max(y0, y1);
            int minZ = Math.min(z0, z1), maxZ = Math.max(z0, z1);
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (int x = minX; x <= maxX; x++) {
                        int onBounds = (x == minX || x == maxX ? 1 : 0)
                                + (y == minY || y == maxY ? 1 : 0)
                                + (z == minZ || z == maxZ ? 1 : 0);
                        if (onBounds >= 2) {
                            set(x, y, z, frame);
                        }
                    }
                }
            }
            return this;
        }

        public Builder pillar(int x, int y0, int y1, int z, char symbol) {
            return fill(x, y0, z, x, y1, z, symbol);
        }

        /**
         * Trace un anneau discret centré en (cx, y, cz) pour les rayons compris dans [innerR, outerR].
         */
        public Builder ringXZ(int cx, int y, int cz, double innerR, double outerR, char symbol) {
            int bound = (int) Math.ceil(outerR);
            double inner2 = innerR * innerR;
            double outer2 = outerR * outerR;
            for (int dz = -bound; dz <= bound; dz++) {
                for (int dx = -bound; dx <= bound; dx++) {
                    double d2 = dx * dx + dz * dz;
                    if (d2 >= inner2 && d2 <= outer2) {
                        set(cx + dx, y, cz + dz, symbol);
                    }
                }
            }
            return this;
        }

        /**
         * Trace un anneau octogonal/chanfreiné centré en (cx, y, cz) de demi-largeur r et chanfrein chamfer.
         */
        public Builder octagonOutlineXZ(int cx, int y, int cz, int r, int chamfer, char symbol) {
            return octagonOutline6XZ(cx, y, cz, r, chamfer, symbol);
        }

        public Builder octagonFillXZ(int cx, int y, int cz, int r, int chamfer, char symbol) {
            int maxSum = 2 * r - chamfer;
            for (int dz = -r; dz <= r; dz++) {
                for (int dx = -r; dx <= r; dx++) {
                    if (Math.abs(dx) + Math.abs(dz) <= maxSum) {
                        set(cx + dx, y, cz + dz, symbol);
                    }
                }
            }
            return this;
        }

        /**
         * Trace un segment 3D strictement 6-connecté (gradins orthogonaux face-à-face, zéro bloc flottant en diagonale).
         */
        public Builder steppedLine(int x0, int y0, int z0, int x1, int y1, int z1, char symbol) {
            int steps = Math.max(Math.abs(x1 - x0), Math.max(Math.abs(y1 - y0), Math.abs(z1 - z0)));
            int px = x0, py = y0, pz = z0;
            set(px, py, pz, symbol);
            if (steps == 0) {
                return this;
            }
            for (int i = 1; i <= steps; i++) {
                double t = (double) i / steps;
                int tx = (int) Math.round(x0 + (x1 - x0) * t);
                int ty = (int) Math.round(y0 + (y1 - y0) * t);
                int tz = (int) Math.round(z0 + (z1 - z0) * t);
                while (px != tx) {
                    px += Integer.compare(tx, px);
                    set(px, py, pz, symbol);
                }
                while (pz != tz) {
                    pz += Integer.compare(tz, pz);
                    set(px, py, pz, symbol);
                }
                while (py != ty) {
                    py += Integer.compare(ty, py);
                    set(px, py, pz, symbol);
                }
            }
            return this;
        }

        /**
         * Trace un anneau octogonal épais 6-connecté (chaque bloc partage au moins une face avec ses voisins).
         */
        public Builder octagonOutline6XZ(int cx, int y, int cz, int r, int chamfer, char symbol) {
            int maxSum = 2 * r - chamfer;
            for (int dz = -r; dz <= r; dz++) {
                for (int dx = -r; dx <= r; dx++) {
                    int ax = Math.abs(dx);
                    int az = Math.abs(dz);
                    int manhattan = ax + az;
                    if (manhattan > maxSum) continue;
                    if (ax == r || az == r || manhattan >= maxSum - 1) {
                        set(cx + dx, y, cz + dz, symbol);
                    }
                }
            }
            return this;
        }

        /**
         * Trace un segment 3D discret (Bresenham flottant) pour arches, conduites obliques et bras porteurs.
         */
        public Builder line(int x0, int y0, int z0, int x1, int y1, int z1, char symbol) {
            return steppedLine(x0, y0, z0, x1, y1, z1, symbol);
        }

        /**
         * Enregistre une ancre sémantique nommée dans les coordonnées du pattern (ex. "center", "injector", "satellite").
         */
        public Builder anchor(String name, double x, double y, double z) {
            rawAnchors.computeIfAbsent(name, k -> new ArrayList<>()).add(new Vec3(x, y, z));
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
            Map<BlockPos, Character> combined = new LinkedHashMap<>();
            if (!layers.isEmpty()) {
                for (int y = 0; y < layers.size(); y++) {
                    String[] rows = layers.get(y);
                    for (int z = 0; z < rows.length; z++) {
                        String row = rows[z];
                        for (int x = 0; x < row.length(); x++) {
                            char symbol = row.charAt(x);
                            if (symbol != '?') {
                                combined.put(new BlockPos(x, y, z), symbol);
                            }
                        }
                    }
                }
            }
            if (programmatic) {
                combined.putAll(sparseMap);
            }

            int cx = -1, cy = -1, cz = -1;
            int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
            int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
            int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;

            for (Map.Entry<BlockPos, Character> entry : combined.entrySet()) {
                BlockPos p = entry.getKey();
                char symbol = entry.getValue();
                if (symbol == 'C') {
                    cx = p.getX();
                    cy = p.getY();
                    cz = p.getZ();
                }
                if (p.getX() < minX) minX = p.getX();
                if (p.getX() > maxX) maxX = p.getX();
                if (p.getY() < minY) minY = p.getY();
                if (p.getY() > maxY) maxY = p.getY();
                if (p.getZ() < minZ) minZ = p.getZ();
                if (p.getZ() > maxZ) maxZ = p.getZ();
            }

            if (cx < 0 && !combined.containsValue('C')) {
                throw new IllegalStateException("Multiblock pattern must contain a controller marker 'C'");
            }

            // Normaliser les coordonnées pattern si un pattern programmatique commence ailleurs qu'en (0,0,0)
            int shiftX = minX;
            int shiftY = minY;
            int shiftZ = minZ;
            int normCx = cx - shiftX;
            int normCy = cy - shiftY;
            int normCz = cz - shiftZ;
            int width = maxX - minX + 1;
            int height = maxY - minY + 1;
            int depth = maxZ - minZ + 1;

            List<Cell> compiled = new ArrayList<>(combined.size());
            int minDx = 0, maxDx = 0, minDy = 0, maxDy = 0, minDz = 0, maxDz = 0;

            for (Map.Entry<BlockPos, Character> entry : combined.entrySet()) {
                BlockPos p = entry.getKey();
                char symbol = entry.getValue();
                int nx = p.getX() - shiftX;
                int ny = p.getY() - shiftY;
                int nz = p.getZ() - shiftZ;
                int dx = nx - normCx;
                int dy = ny - normCy;
                int dz = nz - normCz;

                if (symbol == 'C') {
                    compiled.add(new Cell(nx, ny, nz, 0, 0, 0, 'C', null, false));
                } else {
                    Rule rule = legend.get(symbol);
                    if (rule == null) {
                        continue;
                    }
                    boolean requireAir = (symbol == ' ');
                    compiled.add(new Cell(nx, ny, nz, dx, dy, dz, symbol, rule, requireAir));
                }
                if (dx < minDx) minDx = dx;
                if (dx > maxDx) maxDx = dx;
                if (dy < minDy) minDy = dy;
                if (dy > maxDy) maxDy = dy;
                if (dz < minDz) minDz = dz;
                if (dz > maxDz) maxDz = dz;
            }

            Map<String, List<Vec3>> relAnchors = new HashMap<>();
            for (Map.Entry<String, List<Vec3>> ae : rawAnchors.entrySet()) {
                List<Vec3> shifted = new ArrayList<>(ae.getValue().size());
                for (Vec3 v : ae.getValue()) {
                    shifted.add(new Vec3(v.x - cx, v.y - cy, v.z - cz));
                }
                relAnchors.put(ae.getKey(), List.copyOf(shifted));
            }

            return new MultiblockPattern(
                    List.copyOf(layers),
                    List.copyOf(compiled),
                    Map.copyOf(legend),
                    Map.copyOf(relAnchors),
                    width,
                    height,
                    depth,
                    normCx,
                    normCy,
                    normCz,
                    minDx,
                    maxDx,
                    minDy,
                    maxDy,
                    minDz,
                    maxDz
            );
        }
    }
}
