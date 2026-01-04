package net.hosenka.shinobipvpbalanced.mixins.yooton;

import net.narutomod.entity.EntityMeltingJutsu;
import net.narutomod.item.ItemYooton;
import net.narutomod.item.ItemJutsu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityMeltingJutsu.EC.class, remap = false)
public abstract class MixinEntityMeltingJutsu {

    private static final float DAMAGE_MULT = 2.0f;   // tweak as you like
    private static final double CHAKRA_MULT = 0.5d;  // tweak as you like
    private static final boolean DEBUG = true;

    private static boolean chakraPatched = false;

    // ------------------------------------------------
    // DAMAGE:
    // ------------------------------------------------
    @ModifyArg(
            method = "onImpact",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;" +
                            "func_70097_a(Lnet/minecraft/util/DamageSource;F)Z",
                    remap = false
            ),
            index = 1,
            require = 0
    )
    private float patchDamage(float original) {
        float newValue = original * DAMAGE_MULT;
        if (DEBUG) {
            System.out.println("[MixinMeltingJutsu] Damage " + original + " -> " + newValue);
        }
        return newValue;
    }

    // ------------------------------------------------
    // CHAKRA COST
    // ------------------------------------------------
    @Inject(method = "<init>(Lnet/minecraft/world/World;)V", at = @At("RETURN"))
    private void patchChakraWorld(CallbackInfo ci) {
        patchChakraOnce();
    }

    @Inject(method = "<init>(Lnet/minecraft/entity/EntityLivingBase;F)V", at = @At("RETURN"))
    private void patchChakraShooter(CallbackInfo ci) {
        patchChakraOnce();
    }

    private void patchChakraOnce() {
        if (chakraPatched) return;
        chakraPatched = true;

        try {
            ItemJutsu.JutsuEnum j = ItemYooton.STREAM; // Melting Jutsu enum
            double oldCost = j.chakraUsage;
            double newCost = oldCost * CHAKRA_MULT;

            java.lang.reflect.Field f =
                    ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
            f.setAccessible(true);
            f.setDouble(j, newCost);

            if (DEBUG) {
                System.out.println("[MixinMeltingJutsu] Chakra " + oldCost + " -> " + newCost);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
