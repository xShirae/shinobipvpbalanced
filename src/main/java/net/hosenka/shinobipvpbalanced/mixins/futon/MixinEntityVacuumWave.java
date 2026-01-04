package net.hosenka.shinobipvpbalanced.mixins.futon;

import net.minecraft.entity.EntityLivingBase;

import net.narutomod.entity.EntityVacuumWave;
import net.narutomod.item.ItemFuton;
import net.narutomod.item.ItemJutsu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityVacuumWave.EC.class, remap = false)
public abstract class MixinEntityVacuumWave {

    // +35% damage
    private static final float DAMAGE_MULTIPLIER = 1.35F;

    // -20% chakra cost
    private static final double CHAKRA_MULTIPLIER = 0.8D;
    private static boolean chakraAdjusted = false;

    /**
     * Scale the base 17.0F damage constant in:
     *
     * entity.attackEntityFrom(ItemJutsu.causeJutsuDamage(this, this.shootingEntity),
     *                          17.0f + MathHelper.sqrt(scale));
     */
    @ModifyConstant(
            method = { "onUpdate", "func_70071_h_" },
            constant = @Constant(floatValue = 17.0F)
    )
    private float adjustVacuumWaveBaseDamage(float original) {
        float newDamage = original * DAMAGE_MULTIPLIER;
        System.out.println("[MixinEntityVacuumWave] baseDamage " + original + " → " + newDamage);
        return newDamage;
    }

    /**
     * One-time chakra usage tweak for ItemFuton.VACWAVE
     * via reflection on ItemJutsu.JutsuEnum.chakraUsage.
     */
    @Inject(method = "<init>(Lnet/minecraft/entity/EntityLivingBase;FI)V", at = @At("RETURN"))
    private void onConstruct(EntityLivingBase user, float scale, int index, CallbackInfo ci) {
        if (chakraAdjusted) {
            return;
        }

        try {
            java.lang.reflect.Field chakraField =
                    ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
            chakraField.setAccessible(true);

            ItemJutsu.JutsuEnum jutsu = ItemFuton.VACWAVE;

            double oldCost = jutsu.chakraUsage;
            double newCost = oldCost * CHAKRA_MULTIPLIER;

            chakraField.setDouble(jutsu, newCost);
            chakraAdjusted = true;

            System.out.println("[MixinEntityVacuumWave] chakraUsage " + oldCost + " → " + newCost);
        } catch (Exception e) {
            System.err.println("[MixinEntityVacuumWave] Failed to adjust chakra cost:");
            e.printStackTrace();
        }
    }
}
