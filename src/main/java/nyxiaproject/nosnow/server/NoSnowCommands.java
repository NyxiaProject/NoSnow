package nyxiaproject.nosnow.server;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import nyxiaproject.nosnow.Global;

@EventBusSubscriber(modid = Global.MOD_ID,value = Dist.DEDICATED_SERVER)
public class NoSnowCommands {
    private static NoSnowConfig config = Global.getConfig();
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event){

        event.getDispatcher().register(Commands.literal("nosnow")
                .requires(Commands.hasPermission(Commands.LEVEL_ADMINS))
                .then(Commands.literal("status")
                        .executes(context -> {

                            String msg = String.format(
                                    "NoSnow: enabled=%s | minDelay=%d | maxDelay=%d | budget=%d",
                                    config.enabled,
                                    config.minMeltDelayTicks,
                                    config.maxMeltDelayTicks,
                                    config.maxBlockChangesPerTick
                            );
                            context.getSource().sendSuccess(() -> Component.literal(msg), true);
                            return Command.SINGLE_SUCCESS;
                        })
                ).then(Commands.literal("enable")
                        .executes(context -> {

                            if(config.enabled){
                                context.getSource().sendSuccess(() -> Component.literal("noSnow ja esta ativado"),true);
                                return Command.SINGLE_SUCCESS;
                            }
                            config.enabled = true;
                            Global.getConfig().save();
                            context.getSource().sendSuccess(() -> Component.literal("noSnow ativado"),true);
                            return Command.SINGLE_SUCCESS;
                        })
                ).then(Commands.literal("disable")
                        .executes(context -> {
                            if(!config.enabled){
                                context.getSource().sendSuccess(() -> Component.literal("noSnow ja esta desativado"),true);
                                return Command.SINGLE_SUCCESS;
                            }
                            config.enabled = false;
                            Global.getConfig().save();
                            context.getSource().sendSuccess(() -> Component.literal("noSnow desativado"),true);
                            return Command.SINGLE_SUCCESS;
                        })
                ).then(Commands.literal("reload")
                        .executes(context -> {
                            Global.reloadConfig();
                            context.getSource().sendSuccess(() -> Component.literal("noSnow Recarregando"),true);
                            return Command.SINGLE_SUCCESS;
                        })
                )
        );
    }
}
