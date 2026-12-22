package nyxiaproject.nosnow.server;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import nyxiaproject.nosnow.Global;

@EventBusSubscriber(modid = Global.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class PlayerEvents {
    private PlayerEvents() {
    }

    private static final NoSnowConfig config = Global.getConfig();
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        if (player.tickCount % config.scanIntervalTicks != 0) return;

        ServerLevel level = player.level();
        SnowMeltManager.enqueueChunksAround(
                level,
                player.chunkPosition(),
                config.scanRadiusChunks,
                level.getGameTime()
        );
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        SnowMeltManager.tickLevel(level);
    }
}