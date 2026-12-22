package nyxiaproject.nosnow.server;

import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import nyxiaproject.nosnow.Global;

@Mod(value = Global.MOD_ID,dist = Dist.DEDICATED_SERVER)
public class ServerNoSnow {
    public ServerNoSnow(IEventBus eventBus, ModContainer modContainer){
        Global.info("server iniciado");
        Global.initializeConfig();
    }
}
