package net.hosenka.shinobipvpbalanced.mixins.ranton;

import net.narutomod.item.ItemRanton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemRanton.EntityRaiunkuha.class, remap = false)
public abstract class MixinEntityRantonCloud {

    //DAMAGE IS IN LIGHTNING ARC
    private static final double CLOUD_CHAKRA_MULT = 10.0d; // put your multiplier

    @Shadow @Final @Mutable
    private double chakrUsage;

    @Inject(method = "<init>(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;)V",
            at = @At("RETURN"))
    private void patchChakra(CallbackInfo ci) {
        double old = this.chakrUsage;
        this.chakrUsage = old * CLOUD_CHAKRA_MULT;

        System.out.println("[RantonCloud] Chakra usage patched: " +
                old + " -> " + this.chakrUsage);
    }
}
