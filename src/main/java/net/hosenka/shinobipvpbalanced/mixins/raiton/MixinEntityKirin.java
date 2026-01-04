package net.hosenka.shinobipvpbalanced.mixins.raiton;

import net.narutomod.entity.EntityKirin;
import net.narutomod.item.ItemJutsu;
import net.narutomod.item.ItemRaiton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityKirin.EC.class, remap = false)
public abstract class MixinEntityKirin {

    // ==========================
    // CONFIG
    // ==========================
    private static final float DAMAGE_MULTIPLIER = 1.50f;   // -50% damage
    private static final double CHAKRA_MULTIPLIER = 1.00d;  // -50% chakra

    private static boolean chakraAdjusted = false;

    // ==========================================================
    //                DAMAGE PATCH (AOE DAMAGE)
    // ==========================================================
    @ModifyArg(
            method = "onImpact",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/narutomod/procedure/ProcedureAoeCommand;damageEntities(Lnet/minecraft/util/DamageSource;F)Lnet/narutomod/procedure/ProcedureAoeCommand;"
            ),
            index = 1
    )
    private float modifyDamage(float original) {

        float newDamage = original * DAMAGE_MULTIPLIER;

        System.out.println("[MixinEntityKirin] Damage " + original + " → " + newDamage);

        return newDamage;
    }


    // ==========================================================
    //          CHAKRA COST - REFLECTION PATCH
    // ==========================================================
    @Inject(method = "<init>", at = @At("RETURN"))
    private void adjustChakraCost(CallbackInfo ci) {
        if (chakraAdjusted)
            return;

        try {
            ItemJutsu.JutsuEnum jutsu = ItemRaiton.KIRIN;

            double oldCost = jutsu.chakraUsage;
            double newCost = oldCost * CHAKRA_MULTIPLIER;

            java.lang.reflect.Field field =
                    ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
            field.setAccessible(true);
            field.setDouble(jutsu, newCost);

            System.out.println("[MixinEntityKirin] Chakra cost " + oldCost + " → " + newCost);

            chakraAdjusted = true;

        } catch (Exception e) {
            System.out.println("[MixinEntityKirin] ERROR PATCHING CHAKRA");
            e.printStackTrace();
        }
    }
}
