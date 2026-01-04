package net.hosenka.shinobipvpbalanced.mixins.raiton;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;

import net.narutomod.entity.EntityLightningArc;
import net.narutomod.entity.EntityLightningPanther;

import net.narutomod.item.ItemJutsu;
import net.narutomod.item.ItemRaiton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityLightningPanther.EC.class, remap = false)
public abstract class MixinEntityLightningPanther {

    private static final float DAMAGE_MULTIPLIER = 0.50f;   // 50% damage
    private static final double CHAKRA_MULTIPLIER = 0.65d;  // 65% chakra cost

    private static boolean chakraAdjusted = false;


    // ==========================================
    //   DAMAGE REDIRECT (attackEntityAsMob)
    // ==========================================
    @Redirect(
            method = { "attackEntityAsMob", "func_70652_k" },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/narutomod/entity/EntityLightningArc;onStruck(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/DamageSource;F)Z"
            )
    )
    private boolean redirectDamage(Entity entity, DamageSource source, float damage) {

        float newDamage = damage * DAMAGE_MULTIPLIER;

        System.out.println("[MixinEntityLightningPanther] Damage " + damage + " → " + newDamage);

        return EntityLightningArc.onStruck(entity, source, newDamage);
    }


    // ==========================================
    //   CHAKRA COST PATCH (reflection)
    //   Runs only once per session
    // ==========================================
    @Inject(method = "<init>", at = @At("RETURN"))
    private void adjustChakraCost(CallbackInfo ci) {
        if (chakraAdjusted) return;

        try {
            // The Panther jutsu enum (change if needed)
            ItemJutsu.JutsuEnum jutsu = ItemRaiton.BLACKPANTHER;

            double oldCost = jutsu.chakraUsage;
            double newCost = oldCost * CHAKRA_MULTIPLIER;

            java.lang.reflect.Field field =
                    ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
            field.setAccessible(true);
            field.setDouble(jutsu, newCost);

            System.out.println("[MixinEntityLightningPanther] Chakra cost " + oldCost + " → " + newCost);

            chakraAdjusted = true;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
