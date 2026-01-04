package net.hosenka.shinobipvpbalanced.server;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.event.*;
import net.hosenka.shinobipvpbalanced.common.Common;
import net.hosenka.shinobipvpbalanced.network.interfaces.IServer;

public class Server extends Common implements IServer {
    public static Server INSTANCE = new Server();
    public static MinecraftServer SERVER;

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
    }

    @Override
    public void serverStarting(FMLServerStartingEvent event) {
        SERVER = event.getServer();
        IServer.super.serverStarting(event);
        this.registerCommands(event);
    }

    @Override
    public void serverStarted(FMLServerStartedEvent event) {
        IServer.super.serverStarted(event);
    }

    @Override
    public void serverStopping(FMLServerStoppingEvent event) {
        IServer.super.serverStopping(event);
    }

    @Override
    public void serverStopped(FMLServerStoppedEvent event) {
        IServer.super.serverStopped(event);
    }

    /* Registers All Server CMDS */
    public void registerCommands(FMLServerStartingEvent event) {}

    @Override
    public Object getGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        return IServer.super.getGuiElement(ID, player, world, x, y, z);
    }
}
