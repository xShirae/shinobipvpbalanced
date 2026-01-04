package net.hosenka.shinobipvpbalanced.mixins.futon;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.narutomod.entity.EntityWindBlade;
import net.narutomod.item.ItemFuton;
import net.narutomod.item.ItemJutsu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Balances Futon: Wind Blade (damage + chakra usage).
 */
@Mixin(EntityWindBlade.EC.class)
public abstract class MixinEntityWindBlade {

    // ============================
    // CONFIG VALUES
    // ============================
    private static final float DAMAGE_MULTIPLIER = 1.25F;   // +25% damage
    private static final double CHAKRA_MULTIPLIER = 0.75D;  // -25% chakra cost
    private static boolean chakraAdjusted = false;

    // ============================
    // DAMAGE REDIRECT
    // ============================
    @Redirect(
            method = "onImpact",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"
            )
    )
    private boolean redirectDamage(Entity target, DamageSource source, float amount) {
        float newDamage = amount * DAMAGE_MULTIPLIER;
        System.out.println("[MixinEntityWindBlade] Damage " + amount + " → " + newDamage);
        return target.attackEntityFrom(source, newDamage);
    }

    // ============================
    // CHAKRA COST ADJUSTMENT
    // ============================
    @Inject(method = "<init>(Lnet/minecraft/entity/EntityLivingBase;F)V", at = @At("RETURN"))
    private void onConstruct(EntityLivingBase user, float scale, CallbackInfo ci) {
        if (chakraAdjusted) {
            return;
        }

        try {
            java.lang.reflect.Field chakraField =
                    ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
            chakraField.setAccessible(true);

            ItemJutsu.JutsuEnum jutsu = ItemFuton.WINDBLADE;
            double oldCost = jutsu.chakraUsage;
            double newCost = oldCost * CHAKRA_MULTIPLIER;

            chakraField.setDouble(jutsu, newCost);
            chakraAdjusted = true;

            System.out.println("[MixinEntityWindBlade] chakraUsage " +
                    oldCost + " → " + newCost);
        } catch (Exception e) {
            System.err.println("[MixinEntityWindBlade] Failed to adjust chakra cost.");
            e.printStackTrace();
        }
    }
}
