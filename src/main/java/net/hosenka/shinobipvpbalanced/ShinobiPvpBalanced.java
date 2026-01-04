package net.hosenka.shinobipvpbalanced;

import net.hosenka.shinobipvpbalanced.common.ServerEntityListener;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import net.hosenka.shinobipvpbalanced.network.interfaces.IServer;
import net.hosenka.shinobipvpbalanced.network.interfaces.ISide;
import net.hosenka.shinobipvpbalanced.proxy.CommonProxy;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.MixinEnvironment;

@Mod(
        modid = ShinobiPvpBalanced.MODID,
        name = ShinobiPvpBalanced.NAME,
        version = ShinobiPvpBalanced.VERSION,
        dependencies = ShinobiPvpBalanced.DEPENDENCIES
)
public class ShinobiPvpBalanced {

    public static final String MODID = "shinobipvpbalanced";
    public static final String NAME = "Shinobi PVP Balanced";
    public static final String VERSION = "1.2.0";
    public static final String DEPENDENCIES = "required-after:narutomod";
    public static final String CLIENT = "net.hosenka." + MODID + ".proxy.ClientProxy";
    public static final String COMMON = "net.hosenka." + MODID + ".proxy.CommonProxy";
    public static Logger LOGGER = LogManager.getLogger(MODID);


    public static final SimpleNetworkWrapper PACKET_HANDLER =
            NetworkRegistry.INSTANCE.newSimpleChannel(MODID + ":a");

    @Mod.Instance
    public static ShinobiPvpBalanced INSTANCE;

    @SidedProxy(clientSide = CLIENT, serverSide = COMMON)
    public static CommonProxy PROXY;

    public static ISide SIDE;
    public static IServer SERVER;

    private static boolean IS_DEDICATED_SERVER = false;
    public static boolean isDedicatedServer() {
        return IS_DEDICATED_SERVER;
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {

        if (event.getSide() == Side.SERVER) {
            IS_DEDICATED_SERVER = true;
        }

        PROXY.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        PROXY.init(event);
        ServerEntityListener.register();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        PROXY.postInit(event);
    }

    /* --- Dedicated Server Hooks --- */

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        PROXY.serverStarting(event);
        if (SERVER != null) SERVER.serverStarting(event);
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        if (SERVER != null) SERVER.serverStarted(event);
    }

    @Mod.EventHandler
    public void serverStopping(FMLServerStoppingEvent event) {
        if (SERVER != null) SERVER.serverStopping(event);
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        if (SERVER != null) SERVER.serverStopped(event);
    }
}
