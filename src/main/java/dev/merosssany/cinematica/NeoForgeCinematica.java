package dev.merosssany.cinematica;

import dev.merosssany.cinematica.core.Cinematica;
import dev.merosssany.cinematica.core.FileManager;
import dev.merosssany.cinematica.core.audio.data.factory.DefaultFactories;
import dev.merosssany.cinematica.core.security.ObjectKey;
import dev.merosssany.cinematica.data.SavedDamageTypes;
import dev.merosssany.cinematica.registry.ModAttachments;
import dev.merosssany.cinematica.registry.command.CinematicaCommands;
import dev.merosssany.cinematica.registry.command.ModArgumentTypes;
import dev.merosssany.cinematica.registry.openers.CreditScreenOpener;
import dev.merosssany.cinematica.registry.openers.SlideshowScreenOpener;
import dev.merosssany.cinematica.registry.openers.VideoScreenOpener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import java.io.IOException;

@Mod(Cinematica.MODID)
public class NeoForgeCinematica {
    private static final ObjectKey key = new ObjectKey();
    
    public NeoForgeCinematica(IEventBus modEventBus) {
        Cinematica.init(key);
        var registry = Cinematica.getSceneRegistry();
        DefaultFactories.register();
        
        // Register Mod Bus variables
        ModArgumentTypes.register(modEventBus);
        modEventBus.addListener(this::registerKeyMappings);
        modEventBus.addListener(this::onClientSetup);
        ModAttachments.register(modEventBus);
        Cinematica.debug = !FMLEnvironment.production;
        
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.addListener(SavedDamageTypes::onServerClosed);
        
        try {
            FileManager.init();
            Cinematica.reloadAll(key);
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize Cinematica filesystem configurations", e);
        }
        
        registry.register(new VideoScreenOpener());
        registry.register(new SlideshowScreenOpener());
        registry.register(new CreditScreenOpener());
    }
    
    @SubscribeEvent
    public void onCommandRegister(RegisterCommandsEvent e) {
        CinematicaCommands.register(e.getDispatcher(), e.getBuildContext(), key);
    }
    
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }
    
    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        SavedDamageTypes.load(event.getServer());
    }
    
    private void registerKeyMappings(RegisterKeyMappingsEvent event) {
    
    }
    
    private void onClientSetup(FMLClientSetupEvent event) {
    }
}