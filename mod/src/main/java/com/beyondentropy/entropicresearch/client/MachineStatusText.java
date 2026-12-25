package com.beyondentropy.entropicresearch.client;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.MachineDiagnosis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Ligne de statut des interfaces de multiblocks : le diagnostic remplace « En attente ». */
public final class MachineStatusText {
    private static final int BLOCKED_COLOR = 0xD84315;

    private MachineStatusText() {}

    private static boolean isBlocked(MachineState state, @Nullable MachineDiagnosis diagnosis) {
        return state == MachineState.IDLE && diagnosis != null;
    }

    public static Component label(MachineState state, @Nullable MachineDiagnosis diagnosis) {
        return isBlocked(state, diagnosis) ? diagnosis.label() : Component.translatable(state.translationKey());
    }

    public static int color(MachineState state, @Nullable MachineDiagnosis diagnosis) {
        return isBlocked(state, diagnosis) ? BLOCKED_COLOR : state.colorRgb();
    }

    /** Détail complet au survol du libellé dessiné en ({@code x}, {@code y}). */
    public static void renderTooltip(
            GuiGraphics graphics,
            Font font,
            MachineState state,
            @Nullable MachineDiagnosis diagnosis,
            int x,
            int y,
            int mouseX,
            int mouseY
    ) {
        if (!isBlocked(state, diagnosis)) {
            return;
        }
        int width = font.width(diagnosis.label());
        if (mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + font.lineHeight) {
            graphics.renderComponentTooltip(
                    font,
                    diagnosis.problems().stream().map(MachineDiagnosis.Problem::detail).toList(),
                    mouseX,
                    mouseY);
        }
    }
}
