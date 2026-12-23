package com.beyondentropy.entropicresearch.machine.upgrade;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * Conteneur léger et persisté des upgrades installés sur une machine ou un contrôleur multiblock.
 * - Vitesse : jusqu'à 4 (1.75x / 2.5x / 3.25x / 4.0x), coût FE +75% par niveau (4.0x à 4 modules).
 * - Efficacité : jusqu'à 4 (-12.5% FE par niveau, jusqu'à -50% FE/t).
 * - Parallélisme : 1 module actif (Mk.I = x2, Mk.II = x4, Mk.III = x8, Mk.IV = x16 lots par cycle, FE proportionnel au lot).
 */
public final class MachineUpgradeContainer {
    public static final int MAX_SPEED = 4;
    public static final int MAX_EFFICIENCY = 4;

    private int speedCount = 0;
    private int efficiencyCount = 0;
    private int parallelTier = 0;

    public int speedCount() {
        return speedCount;
    }

    public int efficiencyCount() {
        return efficiencyCount;
    }

    public int parallelTier() {
        return parallelTier;
    }

    public int maxParallel() {
        return switch (parallelTier) {
            case 1 -> 2;
            case 2 -> 4;
            case 3 -> 8;
            case 4 -> 16;
            default -> 1;
        };
    }

    public float speedMultiplier() {
        return 1.0f + 0.75f * speedCount;
    }

    public float energyMultiplier() {
        float speedPenalty = 1.0f + 0.75f * speedCount;
        float effDiscount = Math.max(0.50f, 1.0f - 0.125f * efficiencyCount);
        return speedPenalty * effDiscount;
    }

    public int effectiveDuration(int baseDuration) {
        return Math.max(1, Math.round(baseDuration / speedMultiplier()));
    }

    public int effectiveEnergy(int baseEnergyPerTick) {
        return Math.max(1, Math.round(baseEnergyPerTick * energyMultiplier()));
    }

    public int effectiveEnergy(int baseEnergyPerTick, int batchSize) {
        long scaled = Math.round((double) baseEnergyPerTick * Math.max(1, batchSize) * energyMultiplier());
        return (int) Math.max(1L, Math.min(Integer.MAX_VALUE, scaled));
    }

    public boolean hasAny() {
        return speedCount > 0 || efficiencyCount > 0 || parallelTier > 0;
    }

    /**
     * Tente d'installer un upgrade. Retourne l'ancien module parallèle remplacé (ou EMPTY si aucun remplacement),
     * ou null si l'installation est impossible (déjà au max / même tier parallèle déjà installé).
     */
    public ItemStack tryInstall(UpgradeType type) {
        return switch (type) {
            case SPEED -> {
                if (speedCount >= MAX_SPEED) yield null;
                speedCount++;
                yield ItemStack.EMPTY;
            }
            case EFFICIENCY -> {
                if (efficiencyCount >= MAX_EFFICIENCY) yield null;
                efficiencyCount++;
                yield ItemStack.EMPTY;
            }
            case PARALLEL_T1, PARALLEL_T2, PARALLEL_T3, PARALLEL_T4 -> {
                int newTier = type.parallelTier();
                if (parallelTier == newTier) yield null;
                ItemStack previous = ItemStack.EMPTY;
                if (parallelTier > 0) {
                    UpgradeType prev = UpgradeType.parallelForTier(parallelTier);
                    if (prev != null) {
                        previous = new ItemStack(prev.item());
                    }
                }
                parallelTier = newTier;
                yield previous;
            }
        };
    }

    public ItemStack extractLast() {
        if (parallelTier > 0) {
            UpgradeType prev = UpgradeType.parallelForTier(parallelTier);
            parallelTier = 0;
            return prev != null ? new ItemStack(prev.item()) : ItemStack.EMPTY;
        }
        if (speedCount > 0) {
            speedCount--;
            return new ItemStack(UpgradeType.SPEED.item());
        }
        if (efficiencyCount > 0) {
            efficiencyCount--;
            return new ItemStack(UpgradeType.EFFICIENCY.item());
        }
        return ItemStack.EMPTY;
    }

    public List<ItemStack> toItemStacks() {
        List<ItemStack> drops = new ArrayList<>();
        if (speedCount > 0) {
            drops.add(new ItemStack(UpgradeType.SPEED.item(), speedCount));
        }
        if (efficiencyCount > 0) {
            drops.add(new ItemStack(UpgradeType.EFFICIENCY.item(), efficiencyCount));
        }
        if (parallelTier > 0) {
            UpgradeType prev = UpgradeType.parallelForTier(parallelTier);
            if (prev != null) {
                drops.add(new ItemStack(prev.item(), 1));
            }
        }
        return drops;
    }

    public void clear() {
        speedCount = 0;
        efficiencyCount = 0;
        parallelTier = 0;
    }

    public void save(CompoundTag tag) {
        if (!hasAny()) return;
        CompoundTag upg = new CompoundTag();
        upg.putInt("Speed", speedCount);
        upg.putInt("Efficiency", efficiencyCount);
        upg.putInt("ParallelTier", parallelTier);
        tag.put("Upgrades", upg);
    }

    public void load(CompoundTag tag) {
        if (tag.contains("Upgrades")) {
            CompoundTag upg = tag.getCompound("Upgrades");
            speedCount = Math.max(0, Math.min(MAX_SPEED, upg.getInt("Speed")));
            efficiencyCount = Math.max(0, Math.min(MAX_EFFICIENCY, upg.getInt("Efficiency")));
            parallelTier = Math.max(0, Math.min(4, upg.getInt("ParallelTier")));
        } else {
            clear();
        }
    }

    public void appendJadeData(CompoundTag tag) {
        if (!hasAny()) return;
        tag.putInt("er_upg_speed", speedCount);
        tag.putInt("er_upg_eff", efficiencyCount);
        tag.putInt("er_upg_par", maxParallel());
    }
}
