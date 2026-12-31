package com.beyondentropy.entropicresearch.network;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.compat.ae2.CraftingTreeNodeData;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Server-to-client payload carrying an analyzed AE2 crafting tree for a given {@code CraftConfirmMenu}.
 */
public record CraftingTreeSyncPayload(
        int containerId,
        boolean hasAnalyzer,
        @Nullable CraftingTreeNodeData root
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CraftingTreeSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(EntropicResearch.id("crafting_tree_sync"));

    private static final int MAX_LABEL_LENGTH = 256;
    private static final int MAX_DECODE_DEPTH = 32;
    private static final int MAX_DECODE_NODES = 512;

    public static final StreamCodec<RegistryFriendlyByteBuf, CraftingTreeSyncPayload> STREAM_CODEC =
            StreamCodec.of(CraftingTreeSyncPayload::encode, CraftingTreeSyncPayload::decode);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void encode(RegistryFriendlyByteBuf buf, CraftingTreeSyncPayload payload) {
        buf.writeVarInt(payload.containerId);
        buf.writeBoolean(payload.hasAnalyzer);
        boolean hasRoot = payload.root != null;
        buf.writeBoolean(hasRoot);
        if (hasRoot) {
            encodeNode(buf, payload.root);
        }
    }

    public static CraftingTreeSyncPayload decode(RegistryFriendlyByteBuf buf) {
        int containerId = buf.readVarInt();
        boolean hasAnalyzer = buf.readBoolean();
        boolean hasRoot = buf.readBoolean();
        CraftingTreeNodeData root = hasRoot ? decodeNode(buf, 0, new AtomicInteger(0)) : null;
        return new CraftingTreeSyncPayload(containerId, hasAnalyzer, root);
    }

    private static void encodeNode(RegistryFriendlyByteBuf buf, CraftingTreeNodeData node) {
        buf.writeResourceLocation(node.keyId());
        buf.writeBoolean(node.isFluid());
        String label = node.label();
        if (label.length() > MAX_LABEL_LENGTH) {
            label = label.substring(0, MAX_LABEL_LENGTH);
        }
        buf.writeUtf(label, MAX_LABEL_LENGTH);
        buf.writeVarLong(node.requested());
        buf.writeVarLong(node.fromStorage());
        buf.writeVarLong(node.toCraft());
        buf.writeVarLong(node.missing());
        buf.writeBoolean(node.truncated());

        List<CraftingTreeNodeData> children = node.children();
        buf.writeVarInt(children.size());
        for (CraftingTreeNodeData child : children) {
            encodeNode(buf, child);
        }
    }

    private static CraftingTreeNodeData decodeNode(
            RegistryFriendlyByteBuf buf,
            int depth,
            AtomicInteger nodeCount
    ) {
        if (depth > MAX_DECODE_DEPTH || nodeCount.incrementAndGet() > MAX_DECODE_NODES) {
            throw new IllegalStateException("CraftingTreeSyncPayload exceeded decode safety bounds");
        }
        ResourceLocation keyId = buf.readResourceLocation();
        boolean isFluid = buf.readBoolean();
        String label = buf.readUtf(MAX_LABEL_LENGTH);
        long requested = buf.readVarLong();
        long fromStorage = buf.readVarLong();
        long toCraft = buf.readVarLong();
        long missing = buf.readVarLong();
        boolean truncated = buf.readBoolean();

        int childCount = buf.readVarInt();
        if (childCount < 0 || childCount > MAX_DECODE_NODES) {
            throw new IllegalStateException("Invalid child count in CraftingTreeSyncPayload: " + childCount);
        }
        List<CraftingTreeNodeData> children = childCount == 0 ? List.of() : new ArrayList<>(childCount);
        for (int i = 0; i < childCount; i++) {
            children.add(decodeNode(buf, depth + 1, nodeCount));
        }

        return new CraftingTreeNodeData(
                keyId,
                isFluid,
                label,
                requested,
                fromStorage,
                toCraft,
                missing,
                children,
                truncated
        );
    }
}
