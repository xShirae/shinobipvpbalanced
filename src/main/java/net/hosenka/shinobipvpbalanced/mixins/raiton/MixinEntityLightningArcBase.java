package net.hosenka.shinobipvpbalanced.mixins.raiton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.narutomod.entity.EntityLightningArc;

@Mixin(value = EntityLightningArc.Base.class, remap = false)
public abstract class MixinEntityLightningArcBase {

    private static final float DAMAGE_MULTIPLIER = 0.50f;

    @ModifyArg(
            method = "onUpdate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/narutomod/entity/EntityLightningArc;onStruck(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/DamageSource;FIZ)Z"
            ),
            index = 2
    )
    private float modifyLightningDamage(float originalDamage) {

        float newDamage = originalDamage * DAMAGE_MULTIPLIER;

        System.out.println("[MixinLightningArcBase] Damage " +
                originalDamage + " → " + newDamage);

        return newDamage;
    }
}
