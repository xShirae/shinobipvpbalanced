package net.hosenka.shinobipvpbalanced.common;

import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.hosenka.shinobipvpbalanced.network.interfaces.ISide;

public class Common implements ISide {
    public static Common INSTANCE = new Common();

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        ISide.super.preInit(event);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        ISide.super.init(event);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        ISide.super.postInit(event);
    }
}
