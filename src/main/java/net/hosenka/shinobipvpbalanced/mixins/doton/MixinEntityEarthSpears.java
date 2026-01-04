package net.hosenka.shinobipvpbalanced.mixins.doton;

import net.narutomod.item.ItemDoton;
import net.narutomod.item.ItemJutsu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.narutomod.entity.EntityEarthSpears$EC", remap = false)
public abstract class MixinEntityEarthSpears {

    private static final float DAMAGE_MULTIPLIER  = 0.50f;  // 50% damage
    private static final double CHAKRA_MULTIPLIER = 0.50d;  // 50% chakra

    private static boolean chakraAdjusted = false;

    // Shared damage scaling logic so dev/prod hooks do the same thing
    private float shinobipvpbalanced$scaleDamage(float originalDamage) {
        float newDamage = originalDamage * DAMAGE_MULTIPLIER;
        System.out.println("[MixinEarthSpears] Damage " + originalDamage + " → " + newDamage);
        return newDamage;
    }

    // =====================================================
    // DEV ENV (MCP) — onUpdate + attackEntityFrom
    // =====================================================
    @ModifyArg(
            method = "onUpdate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/EntityLivingBase;" +
                            "attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"
            ),
            index = 1,
            require = 0 // don't crash if this doesn't exist (prod)
    )
    private float shinobipvpbalanced$modifyEarthSpearsDamageDev(float originalDamage) {
        return shinobipvpbalanced$scaleDamage(originalDamage);
    }

    // =====================================================
    // PROD ENV (SRG) — func_70071_h_ + func_70097_a
    // =====================================================
    @ModifyArg(
            method = "func_70071_h_", // SRG name for onUpdate
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/EntityLivingBase;" +
                            "func_70097_a(Lnet/minecraft/util/DamageSource;F)Z"
            ),
            index = 1,
            require = 0 // don't crash if this doesn't exist (dev)
    )
    private float shinobipvpbalanced$modifyEarthSpearsDamageProd(float originalDamage) {
        return shinobipvpbalanced$scaleDamage(originalDamage);
    }

    // =====================================================
    // CHAKRA PATCH — same as your working version
    // =====================================================
    @Inject(method = "<init>", at = @At("RETURN"))
    private void shinobipvpbalanced$patchChakra(CallbackInfo ci) {
        if (chakraAdjusted) return;

        try {
            ItemJutsu.JutsuEnum jutsu = ItemDoton.SPEARS;

            double oldCost = jutsu.chakraUsage;
            double newCost = oldCost * CHAKRA_MULTIPLIER;

            java.lang.reflect.Field f =
                    ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
            f.setAccessible(true);
            f.setDouble(jutsu, newCost);

            System.out.println("[MixinEarthSpears] Chakra cost " +
                    oldCost + " → " + newCost);

            chakraAdjusted = true;
        } catch (Exception e) {
            System.err.println("[MixinEarthSpears] Failed to modify chakra usage");
            e.printStackTrace();
        }
    }
}
