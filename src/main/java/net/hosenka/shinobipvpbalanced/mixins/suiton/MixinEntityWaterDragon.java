package net.hosenka.shinobipvpbalanced.mixins.suiton;

import net.minecraft.util.math.RayTraceResult;
import net.narutomod.entity.EntityWaterDragon;
import net.narutomod.item.ItemSuiton;
import net.narutomod.item.ItemJutsu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityWaterDragon.EC.class, remap = false)
public abstract class MixinEntityWaterDragon {

    // -----------------------------
    // CONFIG TOGGLE
    // -----------------------------
    // Set to false → NO WATER ON GROUND
    // Set to true  → vanilla behavior (spawn water)
    private static final boolean ENABLE_WATER_PLACEMENT = false;

    private static final float DAMAGE_MULTIPLIER = 1.75f;
    private static final double CHAKRA_MULTIPLIER = 0.6d;
    private static boolean chakraAdjusted = false;

    // -----------------------------------------------------------
    //  DAMAGE MULTIPLIER (same as before)
    // -----------------------------------------------------------
    @ModifyArg(
            method = "onImpact",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/narutomod/procedure/ProcedureAoeCommand;damageEntities(Lnet/minecraft/util/DamageSource;F)Lnet/narutomod/procedure/ProcedureAoeCommand;"
            ),
            index = 1
    )
    private float modifyDamage(float original) {
        float newDamage = original * DAMAGE_MULTIPLIER;
        System.out.println("[MixinEntityWaterDragon] Damage " + original + " → " + newDamage);
        return newDamage;
    }

    // -----------------------------------------------------------
    //  WATER SPAWN DISABLER
    // -----------------------------------------------------------
    @Inject(
            method = "onImpact",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                    shift = At.Shift.BEFORE
            ),
            cancellable = true
    )
    private void disableWaterSpawn(RayTraceResult result, CallbackInfo ci) {
        if (!ENABLE_WATER_PLACEMENT) {
            System.out.println("[MixinEntityWaterDragon] Water spawn disabled.");
            ci.cancel();
        }
    }

    // -----------------------------------------------------------
    // CHAKRA COST MODIFY (reflection)
    // -----------------------------------------------------------
    @Inject(method = "<init>", at = @At("RETURN"))
    private void onConstructed(CallbackInfo ci) {
        if (!chakraAdjusted) {
            try {
                ItemJutsu.JutsuEnum jutsu = ItemSuiton.WATERDRAGON;
                double oldCost = jutsu.chakraUsage;
                double newCost = oldCost * CHAKRA_MULTIPLIER;

                java.lang.reflect.Field chakraField =
                        ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
                chakraField.setAccessible(true);
                chakraField.setDouble(jutsu, newCost);

                System.out.println("[MixinEntityWaterDragon] Chakra usage " + oldCost + " → " + newCost);
                chakraAdjusted = true;

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
