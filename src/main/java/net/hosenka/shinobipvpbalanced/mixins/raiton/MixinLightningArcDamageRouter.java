package net.hosenka.shinobipvpbalanced.mixins.raiton;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;

import net.narutomod.entity.EntityLightningArc;
import net.narutomod.item.ItemJutsu;
import net.narutomod.item.ItemRaiton;
import net.narutomod.item.ItemRanton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityLightningArc.Base.class, remap = false)
public abstract class MixinLightningArcDamageRouter {

    // ======================
    // DAMAGE MULTIPLIERS
    // ======================
    private static final float DMG_MULT_GIAN          = 0.60f;   // False Darkness
    private static final float DMG_MULT_CHIDORI       = 0.75f;   // Chidori Spear + Stream
    private static final float DMG_MULT_RANTON_CLOUD  = 10.75f;   // Ranton Cloud
    private static final float DMG_MULT_DEFAULT       = 1.00f;

    // ======================
    // CHAKRA MULTIPLIERS
    // ======================
    private static final double CHAKRA_MULT_GIAN          = 100.60d;
    private static final double CHAKRA_MULT_CHIDORI       = 100.75d;
    private static final double CHAKRA_MULT_RANTON_CLOUD  = 100.25d;

    private static boolean chakraAdjusted = false;

    // ==========================================================
    // DAMAGE REDIRECT
    // ==========================================================
    @Redirect(
            method = { "onUpdate", "func_70071_h_" },
            at = @At(
                    value = "INVOKE",
                    target =
                            "Lnet/narutomod/entity/EntityLightningArc;" +
                                    "onStruck(Lnet/minecraft/entity/Entity;" +
                                    "Lnet/minecraft/util/DamageSource;" +
                                    "FIZ)Z"
            ),
            remap = false
    )
    private boolean redirectOnStruck(
            Entity target,
            DamageSource source,
            float originalDamage,
            int paralysisTicks,
            boolean spreadInWater
    ) {
        float mult = pickDamageMultiplier(source);
        float newDamage = originalDamage * mult;

        System.out.println("[LightningArcRouter] dmg " + originalDamage +
                " → " + newDamage + " | src=" +
                (source.getImmediateSource() != null
                        ? source.getImmediateSource().getClass().getSimpleName()
                        : "null"));

        return EntityLightningArc.onStruck(
                target, source, newDamage, paralysisTicks, spreadInWater
        );
    }

    private float pickDamageMultiplier(DamageSource src) {
        if (src == null) return DMG_MULT_DEFAULT;
        Entity imm = src.getImmediateSource();
        if (imm == null) return DMG_MULT_DEFAULT;

        // Fully qualified name (e.g. net.narutomod.item.ItemRanton$EntityRaiunkuha)
        String n = imm.getClass().getName();

        // Gian (False Darkness)
        if (n.contains("EntityFalseDarkness")) {
            return DMG_MULT_GIAN;
        }

        // Chidori Spear / Stream
        if (n.contains("EntityChidori$Spear")) {
            return DMG_MULT_CHIDORI;
        }

        if (n.contains("EntityLaserCircus")) return DMG_MULT_DEFAULT;

        // Ranton Cloud
        if (n.contains("ItemRanton$EntityRaiunkuha") || n.contains("EntityRaiunkuha")) {
            System.out.println("[LightningArcRouter] RantonCloud detected via " + n);
            return DMG_MULT_RANTON_CLOUD;
        }

        return DMG_MULT_DEFAULT;
    }

    // ==========================================================
    // CHAKRA COST PATCH — applied ONCE using reflection
    // ==========================================================
    @Inject(method = "<init>", at = @At("RETURN"))
    private void patchChakraCosts(CallbackInfo ci) {
        if (chakraAdjusted) return;

        try {
            java.lang.reflect.Field f =
                    ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
            f.setAccessible(true);

            // ----------------------
            // False Darkness (Gian)
            // ----------------------
            {
                ItemJutsu.JutsuEnum jutsu = ItemRaiton.GIAN;
                double oldCost = jutsu.chakraUsage;
                double newCost = oldCost * CHAKRA_MULT_GIAN;

                f.setDouble(jutsu, newCost);
                System.out.println("[LightningArcRouter] FalseDarkness chakra " +
                        oldCost + " → " + newCost);
            }

            // ----------------------
            // Chidori (Spear/Stream)
            // ----------------------
            {
                ItemJutsu.JutsuEnum jutsu = ItemRaiton.CHIDORI;
                double oldCost = jutsu.chakraUsage;
                double newCost = oldCost * CHAKRA_MULT_CHIDORI;

                f.setDouble(jutsu, newCost);
                System.out.println("[LightningArcRouter] Chidori chakra " +
                        oldCost + " → " + newCost);
            }

            // ----------------------
            // Ranton Cloud
            // ----------------------
            {
                ItemJutsu.JutsuEnum jutsu = ItemRanton.CLOUD;
                double oldCost = jutsu.chakraUsage;
                double newCost = oldCost * CHAKRA_MULT_RANTON_CLOUD;

                f.setDouble(jutsu, newCost);
                System.out.println("[LightningArcRouter] RantonCloud chakra " +
                        oldCost + " → " + newCost);
            }

            chakraAdjusted = true;

        } catch (Exception e) {
            System.out.println("[LightningArcRouter] ERROR PATCHING CHAKRA");
            e.printStackTrace();
        }
    }
}
