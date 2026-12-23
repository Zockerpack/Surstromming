package com.zocker160.surstromming;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

@Mod(modid = Surstromming.MODID, name = "Surströmming", version = Surstromming.VERSION, acceptedMinecraftVersions = "[1.12.2]")
@EventBusSubscriber(modid = Surstromming.MODID)
public final class Surstromming {
    public static final String MODID = "surstromming";
    public static final String VERSION = "1.0";

    @SidedProxy(clientSide = "com.zocker160.surstromming.client.ClientProxy", serverSide = "com.zocker160.surstromming.CommonProxy")
    public static CommonProxy proxy;

    public static Item surstromming;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit();
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        surstromming = new ItemSurstromming();
        event.getRegistry().register(surstromming);
    }

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
        event.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntityThrownSurstromming.class)
                .id(new ResourceLocation(MODID, "thrown_surstromming"), 0)
                .name(MODID + ".thrown_surstromming")
                .tracker(64, 10, true)
                .build());
    }
}
