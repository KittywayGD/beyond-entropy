package com.beyondentropy.entropicresearch.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.jetbrains.annotations.Nullable;

/**
 * Modèle dynamique natif de revêtement (casing) connecté (47 états via 4 quadrants / face, feuille 64x32),
 * actif UNIQUEMENT lorsque le bloc appartient à un multiblock actuellement formé.
 * - Hors structure formée (ou en inventaire) : rendu exact du modèle d'origine bloc par bloc.
 * - Structure formée : fusionne les bordures uniquement entre casings identiques du MÊME contrôleur formé,
 *   avec respect des arêtes concaves à 90° et éclairage Ambient Occlusion complet.
 */
public final class ConnectedCasingBakedModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Long> CONNECTION_MASK = new ModelProperty<>();
    private static final ChunkRenderTypeSet SOLID_ONLY = ChunkRenderTypeSet.of(RenderType.solid());

    private final Block targetBlock;
    private final ResourceLocation ctmSpriteLocation;
    @Nullable
    private TextureAtlasSprite cachedSprite;

    public ConnectedCasingBakedModel(BakedModel originalModel, Block targetBlock, ResourceLocation ctmSpriteLocation) {
        super(originalModel);
        this.targetBlock = targetBlock;
        this.ctmSpriteLocation = ctmSpriteLocation;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return SOLID_ONLY;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        Long controllerId = FormedStructureClientCache.getFormedController(pos);
        if (controllerId == null) {
            return modelData; // Non formé : garde le rendu individuel d'origine
        }

        long mask = 0L;
        for (Direction face : Direction.values()) {
            FaceBasis basis = basisFor(face);
            int faceBits = 0;
            Direction left = basis.right.getOpposite();
            Direction right = basis.right;
            Direction up = basis.down.getOpposite();
            Direction down = basis.down;

            if (isConnected(level, pos.relative(left), face, controllerId)) faceBits |= 1;
            if (isConnected(level, pos.relative(right), face, controllerId)) faceBits |= 2;
            if (isConnected(level, pos.relative(up), face, controllerId)) faceBits |= 4;
            if (isConnected(level, pos.relative(down), face, controllerId)) faceBits |= 8;
            if (isConnected(level, pos.relative(left).relative(up), face, controllerId)) faceBits |= 16;
            if (isConnected(level, pos.relative(right).relative(up), face, controllerId)) faceBits |= 32;
            if (isConnected(level, pos.relative(left).relative(down), face, controllerId)) faceBits |= 64;
            if (isConnected(level, pos.relative(right).relative(down), face, controllerId)) faceBits |= 128;

            mask |= ((long) faceBits) << (face.ordinal() * 8);
        }
        return modelData.derive().with(CONNECTION_MASK, mask).build();
    }

    private boolean isConnected(BlockAndTintGetter level, BlockPos neighborPos, Direction face, Long controllerId) {
        if (!level.getBlockState(neighborPos).is(targetBlock)) {
            return false;
        }
        if (!controllerId.equals(FormedStructureClientCache.getFormedController(neighborPos))) {
            return false;
        }
        // Préserve une arête nette dans les angles concaves 90° (ex: anneau accélérateur, chanfreins)
        BlockPos inFrontOfNeighbor = neighborPos.relative(face);
        return !level.getBlockState(inFrontOfNeighbor).isSolidRender(level, inFrontOfNeighbor);
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource rand,
            ModelData extraData,
            @Nullable RenderType renderType
    ) {
        if (side == null || state == null) {
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }
        if (renderType != null && renderType != RenderType.solid()) {
            return List.of();
        }
        Long maskObj = extraData.get(CONNECTION_MASK);
        if (maskObj == null) {
            return originalModel.getQuads(state, side, rand, extraData, renderType);
        }

        TextureAtlasSprite sprite = cachedSprite;
        if (sprite == null) {
            sprite = Minecraft.getInstance()
                    .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(ctmSpriteLocation);
            cachedSprite = sprite;
        }

        int bits = (int) ((maskObj >>> (side.ordinal() * 8)) & 0xFFL);
        boolean cLeft = (bits & 1) != 0;
        boolean cRight = (bits & 2) != 0;
        boolean cUp = (bits & 4) != 0;
        boolean cDown = (bits & 8) != 0;
        boolean cUL = (bits & 16) != 0;
        boolean cUR = (bits & 32) != 0;
        boolean cDL = (bits & 64) != 0;
        boolean cDR = (bits & 128) != 0;

        FaceBasis basis = basisFor(side);
        List<BakedQuad> quads = new ArrayList<>(4);

        // 4 quadrants opaques : (qU=0 gauche, 1 droite) x (qV=0 haut, 1 bas)
        quads.add(buildQuadrantQuad(side, basis, sprite, 0, 0, cLeft, cUp, cUL));
        quads.add(buildQuadrantQuad(side, basis, sprite, 1, 0, cRight, cUp, cUR));
        quads.add(buildQuadrantQuad(side, basis, sprite, 0, 1, cLeft, cDown, cDL));
        quads.add(buildQuadrantQuad(side, basis, sprite, 1, 1, cRight, cDown, cDR));

        return quads;
    }

    private static BakedQuad buildQuadrantQuad(
            Direction face,
            FaceBasis basis,
            TextureAtlasSprite sprite,
            int qU,
            int qV,
            boolean connH,
            boolean connV,
            boolean connDiag
    ) {
        int tx;
        int ty;
        if (!connH && !connV) {
            tx = 0; ty = 0; // Angle externe
        } else if (connH && !connV) {
            tx = 1; ty = 0; // Bordure horizontale uniquement
        } else if (!connH && connV) {
            tx = 2; ty = 0; // Bordure verticale uniquement
        } else if (!connDiag) {
            tx = 3; ty = 0; // Coin intérieur concave
        } else {
            tx = 0; ty = 1; // Plaque intérieure continue
        }

        float fU0 = qU * 0.5f;
        float fU1 = fU0 + 0.5f;
        float fV0 = qV * 0.5f;
        float fV1 = fV0 + 0.5f;

        float u0 = sprite.getU(tx * 0.25f + qU * 0.125f);
        float u1 = sprite.getU(tx * 0.25f + (qU + 1) * 0.125f);
        float v0 = sprite.getV(ty * 0.50f + qV * 0.25f);
        float v1 = sprite.getV(ty * 0.50f + (qV + 1) * 0.25f);

        float rx = basis.right.getStepX(), ry = basis.right.getStepY(), rz = basis.right.getStepZ();
        float dx = basis.down.getStepX(), dy = basis.down.getStepY(), dz = basis.down.getStepZ();
        float nx = face.getStepX(), ny = face.getStepY(), nz = face.getStepZ();

        float tlX = basis.ox + rx * fU0 + dx * fV0;
        float tlY = basis.oy + ry * fU0 + dy * fV0;
        float tlZ = basis.oz + rz * fU0 + dz * fV0;

        float blX = basis.ox + rx * fU0 + dx * fV1;
        float blY = basis.oy + ry * fU0 + dy * fV1;
        float blZ = basis.oz + rz * fU0 + dz * fV1;

        float brX = basis.ox + rx * fU1 + dx * fV1;
        float brY = basis.oy + ry * fU1 + dy * fV1;
        float brZ = basis.oz + rz * fU1 + dz * fV1;

        float trX = basis.ox + rx * fU1 + dx * fV0;
        float trY = basis.oy + ry * fU1 + dy * fV0;
        float trZ = basis.oz + rz * fU1 + dz * fV0;

        QuadBakingVertexConsumer baker = new QuadBakingVertexConsumer();
        baker.setSprite(sprite);
        baker.setDirection(face);
        baker.setTintIndex(-1);
        baker.setShade(true);
        baker.setHasAmbientOcclusion(true);

        putVertex(baker, tlX, tlY, tlZ, u0, v0, nx, ny, nz);
        putVertex(baker, blX, blY, blZ, u0, v1, nx, ny, nz);
        putVertex(baker, brX, brY, brZ, u1, v1, nx, ny, nz);
        putVertex(baker, trX, trY, trZ, u1, v0, nx, ny, nz);

        return baker.bakeQuad();
    }

    private static void putVertex(
            QuadBakingVertexConsumer baker,
            float x, float y, float z,
            float u, float v,
            float nx, float ny, float nz
    ) {
        baker.addVertex(x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setUv1(0, 10)
                .setUv2(0, 0)
                .setNormal(nx, ny, nz);
    }

    private record FaceBasis(float ox, float oy, float oz, Direction right, Direction down) {}

    private static FaceBasis basisFor(Direction face) {
        return switch (face) {
            case NORTH -> new FaceBasis(1.0f, 1.0f, 0.0f, Direction.WEST, Direction.DOWN);
            case SOUTH -> new FaceBasis(0.0f, 1.0f, 1.0f, Direction.EAST, Direction.DOWN);
            case WEST  -> new FaceBasis(0.0f, 1.0f, 0.0f, Direction.SOUTH, Direction.DOWN);
            case EAST  -> new FaceBasis(1.0f, 1.0f, 1.0f, Direction.NORTH, Direction.DOWN);
            case UP    -> new FaceBasis(0.0f, 1.0f, 0.0f, Direction.EAST, Direction.SOUTH);
            case DOWN  -> new FaceBasis(0.0f, 0.0f, 1.0f, Direction.EAST, Direction.NORTH);
        };
    }
}
