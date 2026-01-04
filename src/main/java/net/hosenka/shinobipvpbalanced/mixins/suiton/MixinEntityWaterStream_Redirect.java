package net.hosenka.shinobipvpbalanced.mixins.suiton;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;

import net.narutomod.entity.EntityWaterStream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EntityWaterStream.EC.AirPunch.class, remap = true)
public abstract class MixinEntityWaterStream_Redirect {

    private static final float DAMAGE_MULTIPLIER = 1.75f;

    @Redirect(
            method = "attackEntityFrom",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"
            )
    )
    private boolean redirectDamage(Entity target, DamageSource source, float amount) {
        float scaled = amount * DAMAGE_MULTIPLIER;
        return target.attackEntityFrom(source, scaled);
    }
}
