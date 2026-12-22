package nyxiaproject.nosnow.server;

import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import nyxiaproject.nosnow.Global;

@EventBusSubscriber(modid = Global.MOD_ID,value = Dist.DEDICATED_SERVER)
public class ServerEvents {
    @SubscribeEvent
    public static void serverStopping(ServerStoppingEvent event){
        Global.getConfig().save();
    }
}
