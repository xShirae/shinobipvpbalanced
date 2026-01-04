package net.hosenka.shinobipvpbalanced.mixins.katon;

import net.minecraft.entity.EntityLivingBase;
import net.narutomod.entity.EntityFirestream;
import net.narutomod.item.ItemJutsu;
import net.narutomod.item.ItemKaton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

@Mixin(value = EntityFirestream.EC.class, remap = false)
public class MixinEntityFirestream {

    // ---- tuning knobs ----
    private static final float DAMAGE_MULTIPLIER = 100.5F;       // 10% less damage
    private static final double GREATFLAME_CHAKRA_MULT = 1.1D;  // 20% cheaper
    private static final double GFANNIHI_CHAKRA_MULT = 1.1D;    // 20% cheaper

    private static boolean chakraAdjusted = false;

    /**
     * EC(EntityLivingBase shooter, double width, double range)
     */
    @Inject(method = "<init>(Lnet/minecraft/entity/EntityLivingBase;DD)V", at = @At("RETURN"))
    private void onConstructed(EntityLivingBase shooter, double width, double range, CallbackInfo ci) {
        // --- scale runtime projectile damage ---
        try {
            Field dmg = EntityFirestream.EC.class.getDeclaredField("damage");
            dmg.setAccessible(true);
            float old = dmg.getFloat(this);
            float now = old * DAMAGE_MULTIPLIER;
            dmg.setFloat(this, now);
            System.out.println("[MixinEntityFirestream] Damage scaled " + old + " → " + now);
        } catch (Throwable t) {
            System.err.println("[MixinEntityFirestream] Could not scale damage: " + t);
        }

        // --- adjust chakra costs once for both ItemKaton entries that spawn Firestream ---
        if (!chakraAdjusted) {
            try {
                Field chakra = ItemJutsu.JutsuEnum.class.getDeclaredField("chakraUsage");
                chakra.setAccessible(true);

                // GREATFLAME (uses EC.Jutsu2)
                double oldGF = ItemKaton.GREATFLAME.chakraUsage;
                double newGF = oldGF * GREATFLAME_CHAKRA_MULT;
                chakra.setDouble(ItemKaton.GREATFLAME, newGF);

                // GFANNIHILATION (uses EC.Jutsu1)
                double oldGA = ItemKaton.GFANNIHILATION.chakraUsage;
                double newGA = oldGA * GFANNIHI_CHAKRA_MULT;
                chakra.setDouble(ItemKaton.GFANNIHILATION, newGA);

                chakraAdjusted = true;
                System.out.println("[MixinEntityFirestream] Chakra GREATFLAME " + oldGF + " → " + newGF
                        + " | GFANNIHILATION " + oldGA + " → " + newGA);
            } catch (Throwable t) {
                System.err.println("[MixinEntityFirestream] Could not adjust chakra usage: " + t);
            }
        }
    }
}
