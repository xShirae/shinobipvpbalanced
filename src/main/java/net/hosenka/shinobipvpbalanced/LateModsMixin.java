package net.hosenka.shinobipvpbalanced;

import com.google.common.collect.ImmutableList;
import net.minecraftforge.fml.common.Loader;
import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.List;
import java.util.stream.Collectors;

public class LateModsMixin implements ILateMixinLoader {

    public List<String> getMixinMods() {
        return ImmutableList.of("narutomod");
    }

    @Override
    public List<String> getMixinConfigs() {
        return getMixinMods().stream().map(mod -> ShinobiPvpBalanced.MODID +"." + mod + ".mixin.json").collect(Collectors.toList());
    }

    @Override
    public boolean shouldMixinConfigQueue(String mixinConfig) {
        return shouldEnableModMixin(mixinConfig.replace(ShinobiPvpBalanced.MODID + ".", "").replace(".mixin.json", ""));
    }

    public boolean shouldEnableModMixin(String mod) {
        if (Loader.isModLoaded(mod)) {
            ShinobiPvpBalanced.LOGGER.info(mod+" has loaded enabling Mixins");
        }

        return Loader.isModLoaded(mod);
    }
}