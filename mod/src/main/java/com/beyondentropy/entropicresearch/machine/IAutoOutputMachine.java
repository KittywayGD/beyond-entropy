package com.beyondentropy.entropicresearch.machine;

import net.minecraft.core.Direction;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Contrat serveur pour les machines mono-bloc disposant d'une configuration d'auto-output par face.
 */
public interface IAutoOutputMachine {
    AutoOutputConfig getAutoOutputConfig();

    AutoOutputConfig.OutputKind getAutoOutputKind();

    void onAutoOutputConfigChanged();

    static Direction facingOf(BlockState state) {
        if (state != null && state.hasProperty(AbstractMachineBlock.FACING)) {
            return state.getValue(AbstractMachineBlock.FACING);
        }
        return Direction.NORTH;
    }

    static boolean handleMenuButton(ContainerLevelAccess levelAccess, int buttonId) {
        if (!AutoOutputConfig.isSideConfigButton(buttonId)) {
            return false;
        }
        levelAccess.execute((level, pos) -> {
            if (level.getBlockEntity(pos) instanceof IAutoOutputMachine machine) {
                if (machine.getAutoOutputConfig().handleButton(buttonId)) {
                    machine.onAutoOutputConfigChanged();
                }
            }
        });
        return true;
    }
}
