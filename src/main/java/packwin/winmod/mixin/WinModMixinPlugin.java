package packwin.winmod.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import packwin.winmod.WinModConfig;

import java.util.List;
import java.util.Set;

/** Selects optional mixins before the target classes are transformed. */
public final class WinModMixinPlugin implements IMixinConfigPlugin {

	@Override
	public void onLoad(String mixinPackage) {
		WinModConfig.load();
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		return switch (mixinClassName) {
			case "packwin.winmod.mixin.MobAnimalMixin",
				"packwin.winmod.mixin.MobWolfMixin",
				"packwin.winmod.mixin.MobTickMixin",
				"packwin.winmod.mixin.EntityDataMixin",
				"packwin.winmod.mixin.BabyHeadMixin" -> WinModConfig.BREEDING_BACKPORT;

			case "packwin.winmod.mixin.WorldFeatureDungeonLootMixin",
				"packwin.winmod.mixin.WorldFeatureLabyrinthLootMixin" -> WinModConfig.COFFEE_LOOT_SPAWNS;

			default -> true;
		};
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass,
						 String mixinClassName, IMixinInfo mixinInfo) {}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass,
						  String mixinClassName, IMixinInfo mixinInfo) {}
}
