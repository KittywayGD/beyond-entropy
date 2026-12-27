package com.beyondentropy.entropicresearch.machine;

import net.minecraft.core.BlockPos;

/**
 * Contrat côté menu permettant au panneau UI de configuration des faces ({@code SideConfigWidget})
 * de fonctionner de manière identique sur toutes les machines mono-bloc.
 */
public interface IAutoOutputMenu {
    int getAutoOutputPacked();

    BlockPos getMachinePos();

    AutoOutputConfig.OutputKind getAutoOutputKind();
}
