package net.hosenka.shinobipvpbalanced.common;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.narutomod.Chakra;

public class ServerEntityListener {

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new ServerEntityListener());
        System.out.println("[ShinobiPVPBalanced] ServerEntityListener registered.");
    }

    @SubscribeEvent
    public void onChatted(ServerChatEvent event) {
        EntityPlayer player = event.getPlayer();
        if (player == null) return;

        String msg = event.getMessage();
        System.out.println("[ChatEvent] " + player.getName() + ": " + msg);

        double level = Chakra.getLevel(player);
        System.out.println("Level: " + level);

        Chakra.Pathway chakra = Chakra.pathway(player);
        int i = Math.max((int) ((double) MathHelper.sqrt(chakra.getAmount()) / 7.5), 9) - 9;
        System.out.println("Step 1: " + chakra.getAmount());
        System.out.println("Step 2: " + MathHelper.sqrt(chakra.getAmount()));
        System.out.println("Step 3: " + ((double) MathHelper.sqrt(chakra.getAmount()) / 7.5));
        System.out.println("Step 4: " + Math.max((int) ((double) MathHelper.sqrt(chakra.getAmount()) / 7.5), 9));
        System.out.println("Step 5: " + (Math.max((int) ((double) MathHelper.sqrt(chakra.getAmount()) / 7.5), 9) - 9));

        System.out.println("I: " + i);

        // 🔍 Find active Strength effect
        PotionEffect strength = player.getActivePotionEffect(MobEffects.STRENGTH);

        if (strength != null) {
            int amp = strength.getAmplifier();
            int duration = strength.getDuration();
            System.out.println("Strength amp: " + strength.getAmplifier());

        } else {
            System.out.println("[LightningMode Debug] Player has no active Strength effect.");
        }

        PotionEffect se = player.getActivePotionEffect(MobEffects.STRENGTH);
        System.out.println("Strength amp now: " + (se != null ? se.getAmplifier() : -1));

    }
}
