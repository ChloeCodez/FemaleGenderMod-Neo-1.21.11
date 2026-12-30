package com.wildfire.checks;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@EventBusSubscriber(modid="fgm_checks")
public class ServerCheck {
    @SubscribeEvent public static void start(ServerStartedEvent event) {
        if (event.getServer().isDedicatedServer()) {
            System.out.println("FGM_SERVER_STARTED");
            event.getServer().halt(false);
        }
    }
}
