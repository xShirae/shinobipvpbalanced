package net.hosenka.shinobipvpbalanced.mixins.ranton;

import net.narutomod.entity.EntityLaserCircus;
import net.narutomod.item.ItemJutsu;
import net.narutomod.item.ItemRanton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityLaserCircus.EC.class, remap = false)
public abstract class MixinEntityLaserCircus {

    // ======================
    // TWEAKER VARIABLES
    // ======================
    private static final float DAMAGE_MULT = 1.00f;      // Example scaling
    private static final double CHAKRA_MULT = 0.80d;     // 20% cheaper
    private static final boolean DEBUG = true;

    private static boolean chakraPatched = false;

    // ======================
    // DAMAGE PATCH
    // ======================
    @ModifyVariable(
            method = "getDamage",
            at = @At("STORE"),
            ordinal = 0
    )
    private float patchDamage(float original) {
        float newVal = original * DAMAGE_MULT;

        if (DEBUG) {
            System.out.println("[LaserCircus] Damage " + original + " → " + newVal);
        }

        return newVal;
    }

    // ======================
    // CHAKRA COST PATCH
    // ======================
    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void patchChakra(CallbackInfo ci) {
        if (chakraPatched) return;

        try {
            ItemJutsu.JutsuEnum jutsu = ItemRanton.LASERCIRCUS;

            double oldCost = jutsu.chakraUsage;
            double newCost = oldCost * CHAKRA_MULT;

            java.lang.reflect.Field f =
                    ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
            f.setAccessible(true);
            f.setDouble(jutsu, newCost);

            if (DEBUG) {
                System.out.println("[LaserCircus] Chakra " + oldCost + " → " + newCost);
            }

            chakraPatched = true;

        } catch (Exception e) {
            System.out.println("[LaserCircus] ERROR PATCHING CHAKRA");
            e.printStackTrace();
        }
    }
}
