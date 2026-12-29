package com.beyondentropy.entropicresearch.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * N'active les mixins de compatibilité qu'en présence des mods concernés.
 */
public final class ERMixinPlugin implements IMixinConfigPlugin {
    private boolean hasBotaniaAndProductiveBees;
    private boolean hasPowahAndPipez;
    private boolean hasAe2;

    @Override
    public void onLoad(String mixinPackage) {
        var modList = FMLLoader.getLoadingModList();
        this.hasBotaniaAndProductiveBees = modList != null
                && modList.getModFileById("botania") != null
                && modList.getModFileById("productivebees") != null;
        this.hasPowahAndPipez = modList != null
                && modList.getModFileById("powah") != null
                && modList.getModFileById("pipez") != null;
        this.hasAe2 = modList != null
                && modList.getModFileById("ae2") != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.contains("BeePollinateGoal")) {
            return hasBotaniaAndProductiveBees;
        }
        if (mixinClassName.contains("PowahPipezCompat")) {
            return hasPowahAndPipez;
        }
        if (mixinClassName.contains("AE2SecondaryOutputs")) {
            return hasAe2;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
