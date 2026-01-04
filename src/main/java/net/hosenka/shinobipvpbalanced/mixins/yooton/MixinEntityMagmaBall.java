package net.hosenka.shinobipvpbalanced.mixins.yooton;

import net.narutomod.item.ItemYooton;
import net.narutomod.item.ItemJutsu;
import net.narutomod.item.ItemYooton.EntityMagmaBall;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityMagmaBall.class, remap = false)
public abstract class MixinEntityMagmaBall {

    private static final float DAMAGE_MULT = 10.0f;
    private static final float EXPLOSION_MULT = 0.80f;
    private static final double CHAKRA_MULT = 1.0d;
    private static final boolean DEBUG = true;

    @Shadow @Final @Mutable
    private int explosionSize;

    @Shadow @Mutable
    private float damage;

    private static boolean chakraPatched = false;

    // --------------------------
    // DAMAGE + EXPLOSION
    // --------------------------
    @Inject(
            method = "<init>(Lnet/minecraft/entity/EntityLivingBase;F)V",
            at = @At("RETURN")
    )
    private void afterConstruct(CallbackInfo ci) {
        float oldDamage = this.damage;
        int oldExplosion = this.explosionSize;

        this.damage *= DAMAGE_MULT;
        this.explosionSize = (int)(this.explosionSize * EXPLOSION_MULT);

        if (DEBUG) {
            System.out.println("[MixinMagmaBall] Damage: " + oldDamage + " -> " + this.damage);
            System.out.println("[MixinMagmaBall] Explosion: " + oldExplosion + " -> " + this.explosionSize);
        }
    }

    // --------------------------
    // CHAKRA COST
    // --------------------------
    @Inject(
            method = "<init>(Lnet/minecraft/world/World;)V",
            at = @At("RETURN"),
            require = 0
    )
    private void patchChakraWorld(CallbackInfo ci) {
        patchChakraOnce();
    }

    @Inject(
            method = "<init>(Lnet/minecraft/entity/EntityLivingBase;F)V",
            at = @At("RETURN"),
            require = 0
    )
    private void patchChakraShooter(CallbackInfo ci) {
        patchChakraOnce();
    }

    private void patchChakraOnce() {
        if (chakraPatched) return;
        chakraPatched = true;

        try {
            ItemJutsu.JutsuEnum enumObj = ItemYooton.ROCKS;
            double oldCost = enumObj.chakraUsage;
            double newCost = oldCost * CHAKRA_MULT;

            java.lang.reflect.Field f =
                    ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
            f.setAccessible(true);
            f.setDouble(enumObj, newCost);

            if (DEBUG)
                System.out.println("[MixinMagmaBall] Chakra: " + oldCost + " -> " + newCost);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
