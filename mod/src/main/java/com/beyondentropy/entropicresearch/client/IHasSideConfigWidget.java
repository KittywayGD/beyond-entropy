package com.beyondentropy.entropicresearch.client;

import org.jetbrains.annotations.Nullable;

/**
 * Marqueur pour les écrans de machines mono-bloc exposant un {@link SideConfigWidget}
 * (utilisé notamment par EMI pour déclarer la zone d'exclusion dynamique du panneau).
 */
public interface IHasSideConfigWidget {
    @Nullable
    SideConfigWidget getSideConfigWidget();
}
