package net.hosenka.shinobipvpbalanced.mixins.suiton;

import net.minecraft.util.math.RayTraceResult;

import net.narutomod.entity.EntitySuitonShark;

import net.narutomod.item.ItemJutsu;
import net.narutomod.item.ItemSuiton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

@Mixin(value = EntitySuitonShark.EC.class, remap = false)
public abstract class MixinEntitySuitonShark {

    // --------------------------
    // CONFIG TOGGLE
    // --------------------------
    // False = do NOT spawn water on ground
    // True  = vanilla behavior (spawn water)
    private static final boolean ENABLE_WATER_PLACEMENT = false;

    private static final float DAMAGE_MULTIPLIER = 1.60f;
    private static final double CHAKRA_MULTIPLIER = 0.70d;
    private static boolean chakraAdjusted = false;

    // ---------------------------------------------------------
    // DAMAGE MULTIPLIER
    // ---------------------------------------------------------
    @ModifyArg(
            method = "onImpact",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/narutomod/procedure/ProcedureAoeCommand;" +
                            "damageEntities(Lnet/minecraft/util/DamageSource;F)" +
                            "Lnet/narutomod/procedure/ProcedureAoeCommand;"
            ),
            index = 1
    )
    private float modifyDamage(float original) {
        float newDamage = original * DAMAGE_MULTIPLIER;
        System.out.println("[MixinEntitySuitonShark] Damage " + original + " → " + newDamage);
        return newDamage;
    }

    // ---------------------------------------------------------
    // REMOVE WATER SPAWN (only that block)
    // ---------------------------------------------------------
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
            System.out.println("[MixinEntitySuitonShark] Water spawn disabled.");
            ci.cancel(); // prevents water map creation + EventSetBlocks + entity death
        }
    }

    // ---------------------------------------------------------
    // CHAKRA COST ADJUSTMENT
    // ---------------------------------------------------------
    @Inject(method = "<init>", at = @At("RETURN"))
    private void onConstructed(CallbackInfo ci) {
        if (!chakraAdjusted) {
            try {
                ItemJutsu.JutsuEnum jutsu = ItemSuiton.WATERSHARK;

                double oldCost = jutsu.chakraUsage;
                double newCost = oldCost * CHAKRA_MULTIPLIER;

                Field field = ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
                field.setAccessible(true);
                field.setDouble(jutsu, newCost);

                chakraAdjusted = true;
                System.out.println("[MixinEntitySuitonShark] Chakra " + oldCost + " → " + newCost);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
