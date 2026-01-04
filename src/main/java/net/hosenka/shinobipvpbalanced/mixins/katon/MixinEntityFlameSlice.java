package net.hosenka.shinobipvpbalanced.mixins.katon;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.narutomod.item.ItemKaton;
import net.narutomod.entity.EntityFlameSlice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

/**
 * Safely modifies Flame Slice damage multiplier via reflection.
 */
@Mixin(value = EntityFlameSlice.EC.class, remap = false)
public class MixinEntityFlameSlice {

    /** Base multiplier applied to (1/f) term; default was 3.0F. */
    private static final float DAMAGE_SCALING_MULTIPLIER = 50.0F;

    private static final boolean DEBUG = true;

    @Inject(
            method = "<init>(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;)V",
            at = @At("RETURN")
    )
    private void onConstructed(EntityLivingBase user, ItemStack stack, CallbackInfo ci) {
        try {
            if (stack != null && stack.getItem() == ItemKaton.block) {
                float f = ((ItemKaton.RangedItem) stack.getItem())
                        .getCurrentJutsuXpModifier(stack, user);

                if (f > 0.0F) {
                    double newDamageModifier = (1.0F / f * DAMAGE_SCALING_MULTIPLIER);

                    // Reflect into superclass (EntityChakraFlow.Base)
                    Class<?> superClass = EntityFlameSlice.EC.class.getSuperclass();
                    Field field = superClass.getDeclaredField("damageModifier");
                    field.setAccessible(true);
                    field.setDouble(this, newDamageModifier);

                    if (DEBUG) {
                        System.out.println("[MixinEntityFlameSlice] (reflection) damageModifier → " + newDamageModifier);
                    }
                }
            }
        } catch (Throwable t) {
            System.err.println("[MixinEntityFlameSlice] Failed to adjust damageModifier: " + t);
        }
    }
}
