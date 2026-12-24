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
 * Modèle dynamique natif de verre connecté (47 états via 4 quadrants / face, feuille 64x32).
 * - Supprime les barres internes entre deux vitres identiques adjacentes tout en conservant
 *   un cadre propre sur le périmètre et des coins intérieurs sur les découpes en L ou chanfreinées.
 * - Zéro dépendance CTM externe, zéro explosion de BlockStates, compatible Vanilla / Sodium / Iris.
 */
public final class ConnectedGlassBakedModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Long> CONNECTION_MASK = new ModelProperty<>();
    private static final ChunkRenderTypeSet CUTOUT_ONLY = ChunkRenderTypeSet.of(RenderType.cutout());

    private final Block targetBlock;
    private final ResourceLocation ctmSpriteLocation;
    @Nullable
    private TextureAtlasSprite cachedSprite;

    public ConnectedGlassBakedModel(BakedModel originalModel, Block targetBlock, ResourceLocation ctmSpriteLocation) {
        super(originalModel);
        this.targetBlock = targetBlock;
        this.ctmSpriteLocation = ctmSpriteLocation;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return CUTOUT_ONLY;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        long mask = 0L;
        for (Direction face : Direction.values()) {
            FaceBasis basis = basisFor(face);
            int faceBits = 0;
            // Bits 0..3 : gauche, droite, haut, bas ; Bits 4..7 : 4 diagonales dans le plan de la face
            Direction left = basis.right.getOpposite();
            Direction right = basis.right;
            Direction up = basis.down.getOpposite();
            Direction down = basis.down;

            if (isSameGlass(level, pos.relative(left))) faceBits |= 1;
            if (isSameGlass(level, pos.relative(right))) faceBits |= 2;
            if (isSameGlass(level, pos.relative(up))) faceBits |= 4;
            if (isSameGlass(level, pos.relative(down))) faceBits |= 8;
            if (isSameGlass(level, pos.relative(left).relative(up))) faceBits |= 16;
            if (isSameGlass(level, pos.relative(right).relative(up))) faceBits |= 32;
            if (isSameGlass(level, pos.relative(left).relative(down))) faceBits |= 64;
            if (isSameGlass(level, pos.relative(right).relative(down))) faceBits |= 128;

            mask |= ((long) faceBits) << (face.ordinal() * 8);
        }
        return modelData.derive().with(CONNECTION_MASK, mask).build();
    }

    private boolean isSameGlass(BlockAndTintGetter level, BlockPos pos) {
        return level.getBlockState(pos).is(targetBlock);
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
        if (renderType != null && renderType != RenderType.cutout()) {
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

        // 4 quadrants : (qU=0 gauche, 1 droite) x (qV=0 haut, 1 bas) — skip les quadrants 100% ouverts (zéro overdraw)
        addQuadrantIfVisible(quads, side, basis, sprite, 0, 0, cLeft, cUp, cUL);
        addQuadrantIfVisible(quads, side, basis, sprite, 1, 0, cRight, cUp, cUR);
        addQuadrantIfVisible(quads, side, basis, sprite, 0, 1, cLeft, cDown, cDL);
        addQuadrantIfVisible(quads, side, basis, sprite, 1, 1, cRight, cDown, cDR);

        return quads;
    }

    private static void addQuadrantIfVisible(
            List<BakedQuad> out,
            Direction face,
            FaceBasis basis,
            TextureAtlasSprite sprite,
            int qU,
            int qV,
            boolean connH,
            boolean connV,
            boolean connDiag
    ) {
        if (connH && connV && connDiag) {
            return; // Verre totalement dégagé : aucun pixel opaque dans ce quadrant
        }
        out.add(buildQuadrantQuad(face, basis, sprite, qU, qV, connH, connV, connDiag));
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
        // Sélection de la tuile (tx, ty) dans la feuille 4x2 (64x32)
        int tx;
        int ty;
        if (!connH && !connV) {
            tx = 0; ty = 0; // Angle externe
        } else if (connH && !connV) {
            tx = 1; ty = 0; // Barre horizontale uniquement
        } else if (!connH && connV) {
            tx = 2; ty = 0; // Barre verticale uniquement
        } else if (!connDiag) {
            tx = 3; ty = 0; // Coin intérieur 2x2
        } else {
            tx = 0; ty = 1; // Verre totalement dégagé
        }

        // Coordonnées géométriques du quadrant sur la face [0..1]
        float fU0 = qU * 0.5f;
        float fU1 = fU0 + 0.5f;
        float fV0 = qV * 0.5f;
        float fV1 = fV0 + 0.5f;

        // UV dans la feuille 4x2 (chaque tuile = 0.25 en U, 0.50 en V ; chaque quadrant = 0.125 en U, 0.25 en V)
        float u0 = sprite.getU(tx * 0.25f + qU * 0.125f);
        float u1 = sprite.getU(tx * 0.25f + (qU + 1) * 0.125f);
        float v0 = sprite.getV(ty * 0.50f + qV * 0.25f);
        float v1 = sprite.getV(ty * 0.50f + (qV + 1) * 0.25f);

        float rx = basis.right.getStepX(), ry = basis.right.getStepY(), rz = basis.right.getStepZ();
        float dx = basis.down.getStepX(), dy = basis.down.getStepY(), dz = basis.down.getStepZ();
        float nx = face.getStepX(), ny = face.getStepY(), nz = face.getStepZ();

        // 4 sommets dans l'ordre CCW vu de l'extérieur : TL -> BL -> BR -> TR (invariant : down x right == normal)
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
        baker.setHasAmbientOcclusion(false);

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
