package net.hosenka.shinobipvpbalanced.mixins.raiton;

import net.narutomod.entity.EntityLightningBeast;
import net.narutomod.item.ItemJutsu;
import net.narutomod.item.ItemRaiton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityLightningBeast.EC.class, remap = false)
public abstract class MixinEntityLightningBeast {

    private static final float DAMAGE_MULTIPLIER = 0.50f;   // 50% of vanilla
    private static final double CHAKRA_MULTIPLIER = 0.65d;  // 65% of vanilla

    private static boolean chakraAdjusted = false;

    // ==========================================
    //  DAMAGE MODIFY (attackEntityAsMob / func_70652_k)
    // ==========================================
    @ModifyArg(
            method = { "attackEntityAsMob", "func_70652_k" },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/narutomod/entity/EntityLightningArc;onStruck(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/DamageSource;F)Z"
            ),
            index = 2
    )
    private float modifyDamage(float original) {

        float newDamage = original * DAMAGE_MULTIPLIER;
        System.out.println("[MixinLightningBeast] Damage " + original + " → " + newDamage);

        return newDamage;
    }

    // ==========================================
    //  CHAKRA COST PATCH — same as you had
    // ==========================================
    @Inject(method = "<init>", at = @At("RETURN"))
    private void adjustChakraCost(CallbackInfo ci) {
        if (chakraAdjusted) return;

        try {
            ItemJutsu.JutsuEnum jutsu = ItemRaiton.CHASINGDOG;

            double oldCost = jutsu.chakraUsage;
            double newCost = oldCost * CHAKRA_MULTIPLIER;

            java.lang.reflect.Field field =
                    ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
            field.setAccessible(true);
            field.setDouble(jutsu, newCost);

            System.out.println("[MixinLightningBeast] Chakra cost " + oldCost + " → " + newCost);

            chakraAdjusted = true;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
