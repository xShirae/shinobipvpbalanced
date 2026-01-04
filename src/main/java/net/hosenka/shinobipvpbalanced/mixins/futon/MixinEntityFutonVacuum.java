package net.hosenka.shinobipvpbalanced.mixins.futon;

import net.minecraft.entity.EntityLivingBase;
import net.narutomod.entity.EntityFutonVacuum;
import net.narutomod.item.ItemFuton;
import net.narutomod.item.ItemJutsu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Balances Fūton: Vacuum (damage, duration, chakra usage) and logs the real damage.
 */
@Mixin(value = EntityFutonVacuum.EC.class, remap = false)
public abstract class MixinEntityFutonVacuum {

    /** Multiplies base damage modifier. */
    private static final float DAMAGE_MULTIPLIER = 1.5f;

    /** Duration multiplier (1.0 = unchanged). */
    private static final float DURATION_MULTIPLIER = 1.25f;

    /** Chakra usage multiplier (1.0 = unchanged). */
    private static final double CHAKRA_MULTIPLIER = 0.75d;

    private static boolean chakraAdjusted = false;

    // --- Shadowed fields from EntityFutonVacuum.EC ---
    @Shadow private float damageModifier;  // starts at 0.5f
    @Shadow private int maxDuration;       // set from power in ctor
    @Shadow private float power;           // power passed to ctor

    @Shadow public abstract void setDamageModifier(float dm);

    /**
     * Called when the FutonVacuum entity is created.
     */
    @Inject(method = "<init>(Lnet/minecraft/entity/EntityLivingBase;F)V", at = @At("RETURN"))
    private void onConstructed(EntityLivingBase user, float power, CallbackInfo ci) {
        // Snapshot old values
        float oldDamageMod = this.damageModifier;
        int oldDuration = this.maxDuration;

        // Compute final damage BEFORE tweak (this is what AirStream uses)
        float oldFinalDamage = power * oldDamageMod;

        // Apply our tweaks
        setDamageModifier(oldDamageMod * DAMAGE_MULTIPLIER);
        this.maxDuration = Math.round(oldDuration * DURATION_MULTIPLIER);

        // Compute final damage AFTER tweak
        float newFinalDamage = power * this.damageModifier;

        // Log real numbers, not just modifiers
        System.out.println(
                "[MixinEntityFutonVacuum] damage " + oldFinalDamage + " → " + newFinalDamage +
                        " | modifier " + oldDamageMod + " → " + this.damageModifier +
                        " | power " + power
        );
        System.out.println(
                "[MixinEntityFutonVacuum] duration " + oldDuration + " → " + this.maxDuration
        );

        // Chakra usage tweak (only once, global)
        if (!chakraAdjusted) {
            try {
                java.lang.reflect.Field chakraField =
                        ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
                chakraField.setAccessible(true);

                ItemJutsu.JutsuEnum futonVacuum = ItemFuton.VACUUMS;

                double oldCost = futonVacuum.chakraUsage;
                double newCost = oldCost * CHAKRA_MULTIPLIER;
                chakraField.setDouble(futonVacuum, newCost);

                chakraAdjusted = true;
                System.out.println(
                        "[MixinEntityFutonVacuum] chakraUsage " + oldCost + " → " + newCost
                );
            } catch (Exception e) {
                System.err.println("[MixinEntityFutonVacuum] Failed to adjust chakra cost:");
                e.printStackTrace();
            }
        }
    }
}
