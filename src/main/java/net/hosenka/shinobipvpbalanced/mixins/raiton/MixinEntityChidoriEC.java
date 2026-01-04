package net.hosenka.shinobipvpbalanced.mixins.raiton;

import net.minecraft.util.EnumHand;
import net.narutomod.entity.EntityChidori;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = EntityChidori.EC.class, remap = false)
public abstract class MixinEntityChidoriEC {

    private static final float DAMAGE_MULTIPLIER_NO_WEAPON   = 0.50f;
    private static final float DAMAGE_MULTIPLIER_WITH_WEAPON = 10.00f;

    @ModifyArg(
            method = { "onUpdate", "func_70071_h_" },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/narutomod/entity/EntityLightningArc;" +
                            "onStruck(Lnet/minecraft/entity/Entity;" +
                            "Lnet/minecraft/util/DamageSource;" +
                            "F)Z",
                    remap = false
            ),
            index = 2,
            remap = false
    )
    private float shinobipvpbalanced$modifyChidoriDamage(float originalDamage) {
        EntityChidori.EC self = (EntityChidori.EC)(Object)this;

        boolean withWeapon = self.isHoldingWeapon(EnumHand.MAIN_HAND);

        float newDamage = withWeapon
                ? originalDamage * DAMAGE_MULTIPLIER_WITH_WEAPON
                : originalDamage * DAMAGE_MULTIPLIER_NO_WEAPON;

        System.out.println("[MixinChidoriEC] Damage " + originalDamage
                + " → " + newDamage + " (weapon=" + withWeapon + ")");

        return newDamage;
    }
}
