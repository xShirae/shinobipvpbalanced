package net.hosenka.shinobipvpbalanced.mixins.suiton;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import net.narutomod.entity.EntityWaterStream;
import net.narutomod.item.ItemSuiton;
import net.narutomod.item.ItemJutsu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

@Mixin(value = EntityWaterStream.EC.AirPunch.class, remap = false)
public abstract class MixinEntityWaterStream_NoRemap {

    private static final boolean ENABLE_WATER_PLACEMENT = false;

    private static final double CHAKRA_MULTIPLIER = 0.6d;
    private static boolean chakraAdjusted = false;

    // =================================================
    //  CANCEL WATER PLACEMENT
    // =================================================
    @Inject(
            method = "processAffectedBlock",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/narutomod/event/EventSetBlocks;<init>(Lnet/minecraft/world/World;Ljava/util/Map;JIZZ)V"
            ),
            cancellable = true
    )
    private void disableWaterPlacement(Entity player, BlockPos pos, EnumFacing facing,
                                       CallbackInfoReturnable<EntityItem> cir) {

        if (ENABLE_WATER_PLACEMENT) {
            return; // allow original behavior
        }

        System.out.println("[WaterStream] Water placement prevented.");
        cir.setReturnValue(null);
        cir.cancel();
    }

    // =================================================
    //  CHAKRA MULTIPLIER
    // =================================================
    @Inject(method = "<init>", at = @At("RETURN"))
    private void adjustChakra(CallbackInfo ci) {
        if (!chakraAdjusted) {
            try {
                ItemJutsu.JutsuEnum jutsu = ItemSuiton.WATERBULLET;

                double oldCost = jutsu.chakraUsage;
                double newCost = oldCost * CHAKRA_MULTIPLIER;

                Field chakraField = ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
                chakraField.setAccessible(true);
                chakraField.setDouble(jutsu, newCost);

                chakraAdjusted = true;

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
