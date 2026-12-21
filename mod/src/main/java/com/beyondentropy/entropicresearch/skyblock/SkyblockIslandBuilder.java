package com.beyondentropy.entropicresearch.skyblock;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERItems;
import com.beyondentropy.entropicresearch.research.ResearchBenchBlock;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Construit l'île de départ "faite maison" de Beyond Entropy Skyblock centrée en (0, 64, 0).
 * 1. Tente d'abord de charger une structure personnalisée `data/entropic_research/structure/skyblock_island.nbt`
 *    (modifiable par le créateur du pack via Structure Block ou KubeJS).
 * 2. Sinon sculpte l'île flottante organique sur mesure avec arbre, bassin 2x2 infini, brasero de lave,
 *    atelier Entropic Research (Banc de recherche + Tamis entropique) et coffre de survie.
 */
public final class SkyblockIslandBuilder {
    public static final BlockPos ISLAND_CENTER = new BlockPos(0, 64, 0);
    public static final BlockPos SPAWN_POS = new BlockPos(0, 65, 0);
    public static final ResourceLocation CUSTOM_STRUCTURE_ID = EntropicResearch.id("skyblock_island");

    private SkyblockIslandBuilder() {}

    public static void buildIsland(ServerLevel level) {
        // 1. Charge la structure .nbt personnalisée si présente dans un datapack / KubeJS
        Optional<StructureTemplate> customTemplate = level.getStructureManager().get(CUSTOM_STRUCTURE_ID);
        if (customTemplate.isPresent()) {
            StructureTemplate template = customTemplate.get();
            Vec3i size = template.getSize();
            BlockPos origin = new BlockPos(
                    ISLAND_CENTER.getX() - size.getX() / 2,
                    ISLAND_CENTER.getY() - Math.min(8, size.getY() / 2),
                    ISLAND_CENTER.getZ() - size.getZ() / 2
            );
            template.placeInWorld(level, origin, origin, new StructurePlaceSettings(), level.random, Block.UPDATE_ALL);
            EntropicResearch.LOGGER.info("Placed custom Skyblock island structure {} at {}", CUSTOM_STRUCTURE_ID, origin);
            return;
        }

        // 2. Île flottante organique sculptée sur mesure
        buildHandcraftedIsland(level);
        EntropicResearch.LOGGER.info("Built handcrafted Beyond Entropy Skyblock island at {}", ISLAND_CENTER);
    }

    private static void buildHandcraftedIsland(ServerLevel level) {
        int cx = ISLAND_CENTER.getX();
        int cy = ISLAND_CENTER.getY();
        int cz = ISLAND_CENTER.getZ();

        // A. Corps rocheux flottant fuselé (Y = cy - 8 .. cy)
        for (int dy = -8; dy <= 0; dy++) {
            // Profil organique évasé vers le haut
            double radius = switch (dy) {
                case 0 -> 5.6;
                case -1 -> 5.2;
                case -2 -> 4.5;
                case -3 -> 3.8;
                case -4 -> 3.0;
                case -5 -> 2.3;
                case -6 -> 1.6;
                case -7 -> 1.0;
                default -> 0.5;
            };
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    // Légère ondulation déterministe pour un bord naturel
                    double jitter = 0.45 * Math.sin(dx * 0.9 + dy * 0.7) * Math.cos(dz * 0.85 - dy * 0.5);
                    if (dist <= radius + jitter) {
                        BlockPos p = new BlockPos(cx + dx, cy + dy, cz + dz);
                        BlockState state = pickTerrainBlock(dx, dy, dz, dist);
                        level.setBlock(p, state, Block.UPDATE_ALL);
                    }
                }
            }
        }

        // B. Quelques minerais surprises cachés dans le ventre rocheux de l'île
        level.setBlock(new BlockPos(cx - 2, cy - 3, cz + 1), Blocks.COAL_ORE.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(new BlockPos(cx + 2, cy - 3, cz - 1), Blocks.COPPER_ORE.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(new BlockPos(cx, cy - 4, cz - 1), Blocks.IRON_ORE.defaultBlockState(), Block.UPDATE_ALL);
        ERMaterials.TIN.block(MaterialForm.ORE).ifPresent(tinOre ->
                level.setBlock(new BlockPos(cx + 1, cy - 4, cz + 1), tinOre.get().defaultBlockState(), Block.UPDATE_ALL));

        // C. Petit sentier en pierre moussue / coarse dirt autour du spawn (0, 64, 0)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockState path = ((dx + dz) % 2 == 0)
                        ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                        : Blocks.COARSE_DIRT.defaultBlockState();
                level.setBlock(new BlockPos(cx + dx, cy, cz + dz), path, Block.UPDATE_ALL);
            }
        }
        level.setBlock(new BlockPos(cx, cy, cz), Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), Block.UPDATE_ALL);

        // D. Bassin d'eau infini 2x2 encastré à l'Est-Nord-Est (sécurisé contre la perte d'eau)
        for (int dx = 2; dx <= 5; dx++) {
            for (int dz = -4; dz <= -1; dz++) {
                boolean rim = dx == 2 || dx == 5 || dz == -4 || dz == -1;
                BlockPos p = new BlockPos(cx + dx, cy, cz + dz);
                if (rim) {
                    if (level.getBlockState(p).isAir() || level.getBlockState(p).is(Blocks.GRASS_BLOCK)) {
                        level.setBlock(p, ((dx + dz) % 2 == 0 ? Blocks.STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS).defaultBlockState(), Block.UPDATE_ALL);
                    }
                } else {
                    level.setBlock(p.below(), Blocks.STONE_BRICKS.defaultBlockState(), Block.UPDATE_ALL);
                    level.setBlock(p, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }

        // E. Brasero de lave encastré en pierre + obsidienne au Sud-Est (générateur de cobble immédiat)
        BlockPos lavaPos = new BlockPos(cx + 3, cy, cz + 2);
        level.setBlock(lavaPos.below(), Blocks.OBSIDIAN.defaultBlockState(), Block.UPDATE_ALL);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            level.setBlock(lavaPos.relative(d), Blocks.STONE_BRICKS.defaultBlockState(), Block.UPDATE_ALL);
        }
        level.setBlock(lavaPos, Blocks.LAVA.defaultBlockState(), Block.UPDATE_ALL);

        // F. Chêne sculpté à la main au Nord-Ouest (-3, 65, -3)
        buildOakTree(level, new BlockPos(cx - 3, cy + 1, cz - 3));

        // G. Atelier Entropic Research près du spawn : Banc de recherche + Tamis entropique + Coffre de survie
        BlockPos benchPos = new BlockPos(cx - 2, cy + 1, cz + 2);
        level.setBlock(benchPos.below(), Blocks.OAK_PLANKS.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(
                benchPos,
                ERBlocks.RESEARCH_BENCH.get().defaultBlockState().setValue(ResearchBenchBlock.FACING, Direction.NORTH),
                Block.UPDATE_ALL
        );

        BlockPos sievePos = new BlockPos(cx - 1, cy + 1, cz + 2);
        level.setBlock(sievePos.below(), Blocks.OAK_PLANKS.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(sievePos, ERBlocks.ENTROPIC_SIEVE.get().defaultBlockState(), Block.UPDATE_ALL);

        BlockPos chestPos = new BlockPos(cx, cy + 1, cz + 3);
        level.setBlock(chestPos.below(), Blocks.OAK_PLANKS.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            populateStarterChest(chest);
        }

        // H. Éclairage doux (2 lanternes sur poteaux en chêne pour sécuriser la 1ʳᵉ nuit)
        placeLanternPost(level, new BlockPos(cx - 4, cy + 1, cz + 1));
        placeLanternPost(level, new BlockPos(cx + 4, cy + 1, cz - 4));

        // I. Touches naturelles & fleurs mystiques Botania si présent
        placeIfAirAboveGrass(level, new BlockPos(cx - 1, cy + 1, cz - 4), Blocks.POPPY.defaultBlockState());
        placeIfAirAboveGrass(level, new BlockPos(cx + 1, cy + 1, cz - 4), Blocks.DANDELION.defaultBlockState());
        placeIfAirAboveGrass(level, new BlockPos(cx - 4, cy + 1, cz - 1), Blocks.SHORT_GRASS.defaultBlockState());
        placeIfAirAboveGrass(level, new BlockPos(cx + 1, cy + 1, cz + 4), Blocks.SHORT_GRASS.defaultBlockState());

        placeOptionalBlock(level, new BlockPos(cx - 3, cy + 1, cz + 3), "botania:white_mystical_flower");
        placeOptionalBlock(level, new BlockPos(cx + 3, cy + 1, cz - 4), "botania:cyan_mystical_flower");
    }

    private static BlockState pickTerrainBlock(int dx, int dy, int dz, double dist) {
        if (dy == 0) {
            return Blocks.GRASS_BLOCK.defaultBlockState();
        }
        if (dy == -1) {
            return Blocks.DIRT.defaultBlockState();
        }
        if (dy <= -6) {
            return Blocks.DEEPSLATE.defaultBlockState();
        }
        int hash = Math.abs(dx * 31 + dy * 17 + dz * 13);
        if (dy == -2 && dist > 3.2 && hash % 3 == 0) {
            return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        }
        return switch (hash % 5) {
            case 0 -> Blocks.ANDESITE.defaultBlockState();
            case 1 -> Blocks.COBBLESTONE.defaultBlockState();
            default -> Blocks.STONE.defaultBlockState();
        };
    }

    private static void buildOakTree(ServerLevel level, BlockPos base) {
        level.setBlock(base.below(), Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
        for (int y = 0; y < 5; y++) {
            level.setBlock(base.above(y), Blocks.OAK_LOG.defaultBlockState(), Block.UPDATE_ALL);
        }
        // Couronne de feuilles naturelle
        for (int dy = 3; dy <= 6; dy++) {
            int rad = (dy == 6) ? 1 : (dy == 5 ? 1 : 2);
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (dx == 0 && dz == 0 && dy < 5) continue;
                    if (Math.abs(dx) == rad && Math.abs(dz) == rad && (dy == 5 || dy == 6 || ((dx + dz) == 0 && dy == 4))) {
                        continue;
                    }
                    BlockPos lp = base.offset(dx, dy, dz);
                    if (level.getBlockState(lp).isAir()) {
                        level.setBlock(lp, Blocks.OAK_LEAVES.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            }
        }
    }

    private static void placeLanternPost(ServerLevel level, BlockPos base) {
        if (level.getBlockState(base.below()).isAir()) {
            level.setBlock(base.below(), Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
        }
        level.setBlock(base, Blocks.OAK_FENCE.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(base.above(), Blocks.LANTERN.defaultBlockState(), Block.UPDATE_ALL);
    }

    private static void placeIfAirAboveGrass(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK)) {
            level.setBlock(pos, state, Block.UPDATE_ALL);
        }
    }

    private static void placeOptionalBlock(ServerLevel level, BlockPos pos, String blockId) {
        BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(blockId)).ifPresent(block ->
                placeIfAirAboveGrass(level, pos, block.defaultBlockState()));
    }

    private static void populateStarterChest(ChestBlockEntity chest) {
        int slot = 0;
        chest.setItem(slot++, new ItemStack(ERItems.FORGE_HAMMER.get(), 1));
        chest.setItem(slot++, new ItemStack(Items.LAVA_BUCKET, 1));
        chest.setItem(slot++, new ItemStack(Items.ICE, 2));
        chest.setItem(slot++, new ItemStack(Items.OAK_SAPLING, 4));
        chest.setItem(slot++, new ItemStack(Items.DIRT, 16));
        chest.setItem(slot++, new ItemStack(Items.BONE_MEAL, 6));
        chest.setItem(slot++, new ItemStack(Items.WHEAT_SEEDS, 4));
        chest.setItem(slot++, new ItemStack(Items.POTATO, 2));
        chest.setItem(slot++, new ItemStack(Items.SUGAR_CANE, 2));
        chest.setItem(slot++, new ItemStack(Items.CACTUS, 2));
        chest.setItem(slot++, new ItemStack(Items.SWEET_BERRIES, 2));
        chest.setItem(slot++, new ItemStack(Items.BREAD, 8));
        chest.setItem(slot++, new ItemStack(Items.TORCH, 8));
        // Livre FTB Quests si installé
        BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("ftbquests:book")).ifPresent(book ->
                chest.setItem(13, new ItemStack(book, 1)));
        chest.setChanged();
    }
}
