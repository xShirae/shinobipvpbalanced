package net.hosenka.shinobipvpbalanced.mixins.suiton;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.RayTraceResult;

import net.narutomod.entity.EntityWaterCanonball;
import net.narutomod.item.ItemSuiton;
import net.narutomod.item.ItemJutsu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

@Mixin(value = EntityWaterCanonball.EC.class, remap = false)
public abstract class MixinEntityWaterCanonball {

    // ================================
    // SIMPLE TOGGLE (CONFIG-READY)
    // ================================
    private static final boolean ENABLE_WATER_PLACEMENT = false;

    private static final float DAMAGE_MULTIPLIER = 1.75f;
    private static final double CHAKRA_MULTIPLIER = 0.7d;
    private static boolean chakraAdjusted = false;

    @Shadow private float damage;

    // =========================
    // DAMAGE + CHAKRA ADJUST
    // =========================
    @Inject(method = "<init>(Lnet/minecraft/entity/EntityLivingBase;F)V", at = @At("RETURN"))
    private void onConstructed(EntityLivingBase shooter, float power, CallbackInfo ci) {

        float oldDamage = this.damage;
        this.damage *= DAMAGE_MULTIPLIER;
        System.out.println("[MixinWaterCanonball] Damage " + oldDamage + " → " + this.damage);

        if (!chakraAdjusted) {
            try {
                ItemJutsu.JutsuEnum jutsu = ItemSuiton.WATERBOMB;

                double oldCost = jutsu.chakraUsage;
                double newCost = oldCost * CHAKRA_MULTIPLIER;

                Field f = ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
                f.setAccessible(true);
                f.setDouble(jutsu, newCost);

                chakraAdjusted = true;
                System.out.println("[MixinWaterCanonball] Chakra " + oldCost + " → " + newCost);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // =========================
    // WATER SPAWN DISABLER
    // =========================
    @Inject(
            method = "onImpact",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/narutomod/event/EventSetBlocks;<init>(Lnet/minecraft/world/World;Ljava/util/Map;JIZZ)V"
            ),
            cancellable = true
    )
    private void disableWaterSpawn(RayTraceResult result, CallbackInfo ci) {

        if (!ENABLE_WATER_PLACEMENT) {
            System.out.println("[MixinWaterCanonball] Water spawn CANCELLED.");
            ci.cancel();
        }
    }
}
