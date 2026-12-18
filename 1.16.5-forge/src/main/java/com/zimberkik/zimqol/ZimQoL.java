package com.zimberkik.zimqol;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(ZimQoL.MOD_ID)
public class ZimQoL {
    public static final String MOD_ID = "zimqol";
    public static final Logger LOGGER = LogManager.getLogger();
    
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public ZimQoL() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener(this::setup);
        
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            bus.addListener(this::clientSetup);
        });
        
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new com.zimberkik.zimqol.event.EventHandler());
        MinecraftForge.EVENT_BUS.register(new com.zimberkik.zimqol.event.KeyHandler());

        int id = 0;
        CHANNEL.messageBuilder(com.zimberkik.zimqol.network.JumpPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(com.zimberkik.zimqol.network.JumpPacket::toBytes)
                .decoder(com.zimberkik.zimqol.network.JumpPacket::new)
                .consumer(com.zimberkik.zimqol.network.JumpPacket::handle)
                .add();
    }

    private void setup(final FMLCommonSetupEvent event) {
        LOGGER.info("Zim QoL loaded. Super Jump enabled.");
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        ClientRegistry.registerKeyBinding(com.zimberkik.zimqol.event.KeyHandler.FULLBRIGHT_KEY);
        ClientRegistry.registerKeyBinding(com.zimberkik.zimqol.event.KeyHandler.NO_FOG_KEY);
        ClientRegistry.registerKeyBinding(com.zimberkik.zimqol.event.KeyHandler.SUPER_JUMP_KEY); // Регистрируем новую кнопку
    }
}