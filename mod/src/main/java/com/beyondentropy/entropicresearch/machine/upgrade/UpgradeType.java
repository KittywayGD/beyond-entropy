package com.beyondentropy.entropicresearch.machine.upgrade;

import com.beyondentropy.entropicresearch.registry.ERItems;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;

/**
 * Types d'upgrades applicables sur toutes les machines et multiblocks d'Entropic Research (MACH-03 / MACH-04 / MACH-11).
 */
public enum UpgradeType {
    SPEED("speed", () -> ERItems.SPEED_UPGRADE.get(), 0),
    EFFICIENCY("efficiency", () -> ERItems.EFFICIENCY_UPGRADE.get(), 0),
    PARALLEL_T1("parallel_t1", () -> ERItems.PARALLEL_UPGRADE_T1.get(), 1),
    PARALLEL_T2("parallel_t2", () -> ERItems.PARALLEL_UPGRADE_T2.get(), 2),
    PARALLEL_T3("parallel_t3", () -> ERItems.PARALLEL_UPGRADE_T3.get(), 3),
    PARALLEL_T4("parallel_t4", () -> ERItems.PARALLEL_UPGRADE_T4.get(), 4);

    private final String id;
    private final Supplier<Item> itemSupplier;
    private final int parallelTier;

    UpgradeType(String id, Supplier<Item> itemSupplier, int parallelTier) {
        this.id = id;
        this.itemSupplier = itemSupplier;
        this.parallelTier = parallelTier;
    }

    public String id() {
        return id;
    }

    public Item item() {
        return itemSupplier.get();
    }

    public boolean isParallel() {
        return parallelTier > 0;
    }

    public int parallelTier() {
        return parallelTier;
    }

    public int parallelFactor() {
        return switch (parallelTier) {
            case 1 -> 2;
            case 2 -> 4;
            case 3 -> 8;
            case 4 -> 16;
            default -> 1;
        };
    }

    public static UpgradeType parallelForTier(int tier) {
        return switch (tier) {
            case 1 -> PARALLEL_T1;
            case 2 -> PARALLEL_T2;
            case 3 -> PARALLEL_T3;
            case 4 -> PARALLEL_T4;
            default -> null;
        };
    }
}
