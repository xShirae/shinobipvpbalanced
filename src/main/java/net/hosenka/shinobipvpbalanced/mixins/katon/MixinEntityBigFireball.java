package net.hosenka.shinobipvpbalanced.mixins.katon;

import net.minecraft.entity.EntityLivingBase;
import net.narutomod.item.ItemKaton;
import net.narutomod.item.ItemJutsu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

/**
 * Adjusts Great Fireball damage and chakra consumption.
 * Does NOT modify AoE scaling — only the projectile's internal damage.
 */
@Mixin(value = ItemKaton.EntityBigFireball.class, remap = false)
public class MixinEntityBigFireball {

    /** Fireball damage multiplier (1.0F = no change). */
    private static final float DAMAGE_MULTIPLIER = 1.55F;

    /** Multiplies Great Fireball chakra cost. */
    private static final double CHAKRA_MULTIPLIER = 0.80D;

    /** Ensure chakra is only adjusted one time. */
    private static boolean chakraAdjusted = false;

    /**
     * Patch constructor AFTER the base class has assigned fullScale & damage.
     */
    @Inject(
            method = "<init>(Lnet/minecraft/entity/EntityLivingBase;FZ)V",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/narutomod/item/ItemKaton$EntityBigFireball;damage:F",
                    shift = At.Shift.AFTER
            )
    )
    private void onConstructedShooter(EntityLivingBase shooter, float fullScale, boolean guided, CallbackInfo ci) {
        ItemKaton.EntityBigFireball self = (ItemKaton.EntityBigFireball)(Object)this;

        // Base mod sets: damage = fullScale * 10
        float baseDamage = fullScale * 10.0F;
        float newDamage = baseDamage * DAMAGE_MULTIPLIER;

        self.setDamage(newDamage);

        System.out.println("[MixinEntityBigFireball] Base damage = " + baseDamage);
        System.out.println("[MixinEntityBigFireball] Adjusted damage = " + newDamage);

        // Chakra patch (once)
        if (!chakraAdjusted) {
            try {
                Field chakraField = ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
                chakraField.setAccessible(true);

                ItemJutsu.JutsuEnum gf = ItemKaton.GREATFIREBALL;

                double oldCost = gf.chakraUsage;
                double newCost = oldCost * CHAKRA_MULTIPLIER;

                chakraField.setDouble(gf, newCost);
                chakraAdjusted = true;

                System.out.println("[MixinEntityBigFireball] Chakra usage " +
                        oldCost + " → " + newCost + " (mult=" + CHAKRA_MULTIPLIER + ")");
            } catch (Exception e) {
                System.err.println("[MixinEntityBigFireball] FAILED adjusting chakra cost!");
                e.printStackTrace();
            }
        }

        if (shooter instanceof net.minecraft.entity.player.EntityPlayer) {
            System.out.println(
                    "[MixinEntityBigFireball] Player " + shooter.getName() +
                            " cast Great Fireball (scale=" + fullScale + ", dmg=" + newDamage + ")"
            );
        }
    }
}
