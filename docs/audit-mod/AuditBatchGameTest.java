package com.beyondentropy.entropicresearch.gametest;

import com.beyondentropy.entropicresearch.machine.crusher.CrusherBlockEntity;
import com.beyondentropy.entropicresearch.machine.upgrade.UpgradeType;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("entropic_research")
@PrefixGameTestTemplate(false)
public class AuditBatchGameTest {
    @GameTest(template = "empty_9x9x9")
    public static void compareEnergy(GameTestHelper h) {
        for (int n = 1; n <= 2; n++) {
            BlockPos p = new BlockPos(n*2, 2, 4);
            h.setBlock(p, ERBlocks.CRUSHER.get());
            CrusherBlockEntity c = h.getBlockEntity(p);
            c.getUpgrades().tryInstall(UpgradeType.PARALLEL_T1);
            c.getInventory().setStackInSlot(0, new ItemStack(Items.COBBLESTONE,n));
            c.getInventory().setStackInSlot(1, new ItemStack(Items.GRAVEL,63));
            c.getInventory().setStackInSlot(2, new ItemStack(Items.DIRT,64));
            var e = c.getEnergyStorage(null);
            int start = e.receiveEnergy(4096,false);
            for (int i=0; i<40; i++) c.serverTick(h.getLevel(),c.getBlockPos(),c.getBlockState());
            System.out.println("AUDIT inputs="+n+" remaining="+c.getInventory().getStackInSlot(0).getCount()
                +" gravel="+c.getInventory().getStackInSlot(1).getCount()+" FE="+(start-e.getEnergyStored()));
        }
        h.succeed();
    }
}
