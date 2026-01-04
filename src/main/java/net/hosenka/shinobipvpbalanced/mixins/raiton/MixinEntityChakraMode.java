package net.hosenka.shinobipvpbalanced.mixins.raiton;

import net.minecraft.world.World;
import net.narutomod.item.ItemRaiton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemRaiton.EntityChakraMode.class, remap = false)
public abstract class MixinEntityChakraMode {

    // ------------ CLEAN GLOBAL TUNING ------------
    private static final class Tuning {
        static final double CHAKRA_BURN = 100.0D;
        static final int BASE_STRENGTH = 5;

        // The divisor for scaling, Minecraft originally uses 7.5.
        static final double STRENGTH_SCALE = 2.0D;

        static final float HUNGER = 5.0F;
        static final float DAMAGE_REDUCTION = 0.5F;
    }

    private boolean logged = false;

    private void debugOnce(String msg) {
        if (!logged) {
            System.out.println(msg);
            logged = true;
        }
    }

    // ------------ SHADOW FIELDS IN TARGET CLASS ------------
    @Shadow @Final @Mutable private double CHAKRA_BURN;
    @Shadow @Mutable private int strengthAmplifier;
    @Shadow private float modifier;

    // ------------ PATCH CONSTRUCTOR VALUES ------------
    @Inject(method = "<init>(Lnet/minecraft/world/World;)V", at = @At("RETURN"))
    private void onConstruct(World world, CallbackInfo ci) {
        this.CHAKRA_BURN = Tuning.CHAKRA_BURN;
        this.strengthAmplifier = Tuning.BASE_STRENGTH;

        debugOnce(
                "[ChakraModeTweaker] Loaded → " +
                        "ChakraBurn=" + Tuning.CHAKRA_BURN +
                        ", BaseStrength=" + Tuning.BASE_STRENGTH
        );
    }

    // ------------ STRENGTH SCALING CONSTANT (7.5D) ------------
    @ModifyConstant(
            method = {"onUpdate", "func_70071_h_"},
            constant = @Constant(doubleValue = 7.5D),
            require = 0
    )
    private double tweakStrengthScale(double original) {

        double newVal = original * Tuning.STRENGTH_SCALE;

        debugOnce(
                "[ChakraModeTweaker] Strength Scaling → " +
                        "OriginalDivisor=" + original +
                        ", NewDivisor=" + newVal +
                        " (x" + Tuning.STRENGTH_SCALE + ")"
        );

        return newVal;
    }

    // ------------ HUNGER MULTIPLIER ------------
    @ModifyArg(
            method = {"onUpdate", "func_70071_h_"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/EntityPlayer;addExhaustion(F)V"),
            index = 0,
            require = 0
    )
    private float tweakHunger(float original) {

        float newVal = original * Tuning.HUNGER;

        System.out.println(
                "[ChakraModeTweaker] Hunger Exhaustion → " +
                        original + " → " + newVal +
                        " (x" + Tuning.HUNGER + ")"
        );

        return newVal;
    }

    // SRG path
    @ModifyArg(
            method = {"onUpdate", "func_70071_h_"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/EntityPlayer;func_71020_j(F)V",
                    remap = false),
            index = 0,
            require = 0
    )
    private float tweakHungerSRG(float original) {
        return tweakHunger(original);
    }

    // ------------ DAMAGE REDUCTION ------------
    @ModifyArg(
            method = {"onUpdate", "func_70071_h_"},
            at = @At(value = "INVOKE",
                    target =
                            "Lnet/narutomod/procedure/ProcedureWhenPlayerAttcked;" +
                                    "setExtraDamageReduction(Lnet/minecraft/entity/Entity;F)V"),
            index = 1,
            require = 0
    )
    private float tweakDamageReduction(float original) {

        float newVal = original * Tuning.DAMAGE_REDUCTION;

        System.out.println(
                "[ChakraModeTweaker] Damage Reduction → " +
                        original + " → " + newVal +
                        " (x" + Tuning.DAMAGE_REDUCTION + ")"
        );

        return newVal;
    }
}
