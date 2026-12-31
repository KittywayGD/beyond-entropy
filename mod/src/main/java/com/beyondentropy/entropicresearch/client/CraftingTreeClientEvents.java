package com.beyondentropy.entropicresearch.client;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.compat.ae2.CraftingTreeNodeData;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Injects the "Crafting Tree" button into AE2's {@code CraftConfirmScreen} when an active
 * ME Crafting Tree Analyzer is present on the network, and opens {@link CraftingTreeScreen}.
 */
@EventBusSubscriber(modid = EntropicResearch.MOD_ID, value = Dist.CLIENT)
public final class CraftingTreeClientEvents {
    private static final String AE2_CRAFT_CONFIRM_SCREEN =
            "appeng.client.gui.me.crafting.CraftConfirmScreen";
    private static final int BUTTON_WIDTH = 92;
    private static final int BUTTON_HEIGHT = 20;

    private static WeakReference<Screen> trackedScreen = new WeakReference<>(null);
    private static @Nullable Button trackedButton;

    private CraftingTreeClientEvents() {}

    @SubscribeEvent
    public static void onScreenInitPost(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (!AE2_CRAFT_CONFIRM_SCREEN.equals(screen.getClass().getName())
                || !(screen instanceof AbstractContainerScreen<?> containerScreen)) {
            return;
        }

        int x = containerScreen.getGuiLeft() + containerScreen.getXSize() + 4;
        int y = containerScreen.getGuiTop() + 6;
        if (x + BUTTON_WIDTH > screen.width - 4) {
            x = Math.max(4, screen.width - BUTTON_WIDTH - 4);
        }
        y = Math.max(4, Math.min(y, screen.height - BUTTON_HEIGHT - 4));

        Button button = Button.builder(
                        Component.translatable("screen.entropic_research.crafting_tree.button"),
                        btn -> {
                            CraftingTreeNodeData root = CraftingTreeClientCache.getTreeForScreen(screen);
                            if (root != null) {
                                Minecraft.getInstance().setScreen(new CraftingTreeScreen(screen, root));
                            }
                        }
                )
                .bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                .tooltip(Tooltip.create(
                        Component.translatable("screen.entropic_research.crafting_tree.button_tooltip")))
                .build();

        button.visible = CraftingTreeClientCache.hasTreeForScreen(screen);
        event.addListener(button);

        trackedScreen = new WeakReference<>(screen);
        trackedButton = button;
    }

    @SubscribeEvent
    public static void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        Screen current = event.getScreen();
        if (trackedButton != null && current == trackedScreen.get()) {
            trackedButton.visible = CraftingTreeClientCache.hasTreeForScreen(current);
        }
    }

    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        CraftingTreeClientCache.clear();
        trackedScreen = new WeakReference<>(null);
        trackedButton = null;
    }
}
