package nyxiaproject.nosnow;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.loading.FMLConfig;
import net.neoforged.fml.loading.FMLPaths;
import nyxiaproject.nosnow.server.NoSnowConfig;
import org.slf4j.Logger;

import java.nio.file.Path;

public class Global {
    public static final String MOD_ID = "nosnow";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static NoSnowConfig config;
    public static void info(String message){
        LOGGER.info(message);
    }
    public static void debug(String message){
        LOGGER.debug(message);
    }
    public static void error(String message){
        LOGGER.error(message);
        System.out.println("[ERROR] " + message);
    }
    public static void reloadConfig(){
        config = NoSnowConfig.loadOrCreate();
    }
    public static NoSnowConfig getConfig(){
        return config;
    }
    public static void initializeConfig(){
        LOGGER.isDebugEnabled();
        LOGGER.isErrorEnabled();
        reloadConfig();
    }
}
