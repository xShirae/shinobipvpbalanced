package net.hosenka.shinobipvpbalanced.network.interfaces;

import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;

public interface IServer extends ISide {
    default void serverStarting(FMLServerStartingEvent event) {};
    default void serverStarted(FMLServerStartedEvent event) {};
    default void serverStopping(FMLServerStoppingEvent event) {};
    default void serverStopped(FMLServerStoppedEvent event) {};
}
