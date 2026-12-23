package com.zocker160.surstromming.client;

import com.zocker160.surstromming.CommonProxy;
import com.zocker160.surstromming.EntityThrownSurstromming;
import com.zocker160.surstromming.Surstromming;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = Surstromming.MODID, value = Side.CLIENT)
public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityThrownSurstromming.class,
                manager -> new RenderSnowball<>(manager, Surstromming.surstromming, Minecraft.getMinecraft().getRenderItem()));
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        Item item = Surstromming.surstromming;
        ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
