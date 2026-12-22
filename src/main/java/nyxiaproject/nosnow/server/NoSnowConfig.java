package nyxiaproject.nosnow.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import gabrielsynapse.util.fileutil.FileUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLPaths;
import nyxiaproject.nosnow.Global;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class NoSnowConfig {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean enabled = true;

    /** Temperatura base mínima para derreter (ex.: > 0.0F ignora biomas frios). */
    public float minTemperature = 0.0F;

    /** Raio em chunks ao redor do jogador para enfileirar alvos. */
    public int scanRadiusChunks = 8;

    /** Intervalo em ticks entre varreduras por jogador (20 ticks = 1s). */
    public int scanIntervalTicks = 20;

    /** Cooldown em ticks para não reescanear a mesma chunk repetidamente. */
    public int chunkCooldownTicks = 200;

    /** Quantos ticks o bloco espera antes de cada etapa (reduzir layer ou virar ar). */

    public int minMeltDelayTicks = 20;   // 1s mínimo
    public int maxMeltDelayTicks = 120;  // 6s máximo

    /** Limite de alterações de blocos por tick no Overworld (evita engasgos/TPS drop). */
    public int maxBlockChangesPerTick = 64;

    /** Limite de chunks varridas por tick de jogador. */
    public int maxChunksScannedPerTick = 4;
    public List<String> blockIgnoreHeight = new ArrayList<>();
    private final transient List<TagKey<Block>> blockIgnoreHeightTags = new ArrayList<>();
    private final transient List<ResourceKey<Block>> blockIgnoreHeightResourceKey = new ArrayList<>();

    public NoSnowConfig() {

    }
    public boolean hasBlockIgnore(BlockState state) {
        for(TagKey<Block> tagKey:blockIgnoreHeightTags){
            if(state.is(tagKey)){
                return true;
            }
        }
        for(ResourceKey<Block> resourceKey:blockIgnoreHeightResourceKey){
            if(state.is(resourceKey)){
                return true;
            }
        }
        return false;
    }

    public void save(){
        FileUtil.writeFile(getFileName().toAbsolutePath().toString(),GSON.toJson(this));
    }
    public static Path getFileName(){
        return FMLPaths.CONFIGDIR.get().resolve(Global.MOD_ID + ".json");
    }
    public static void reloadBlockTags(NoSnowConfig config){
        config.blockIgnoreHeightTags.clear();
        config.blockIgnoreHeightResourceKey.clear();
        for (String raw : config.blockIgnoreHeight) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String entry = raw.trim();

            if (entry.startsWith("#")) {
                String tagBody = entry.substring(1);
                int colon = tagBody.indexOf(':');
                if (colon <= 0 || colon == tagBody.length() - 1) {
                    continue;
                }

                Identifier id = Identifier.fromNamespaceAndPath(
                        tagBody.substring(0, colon),
                        tagBody.substring(colon + 1)
                );
                TagKey<Block> tagKey = TagKey.create(Registries.BLOCK, id);
                config.blockIgnoreHeightTags.add(tagKey);
                continue;
            }

            ResourceKey<Block> resourceKey = ResourceKey.create(
                    Registries.BLOCK,
                    Identifier.parse(entry)
            );
            config.blockIgnoreHeightResourceKey.add(resourceKey);
        }
    }
    public static NoSnowConfig loadOrCreate(){
        Path path = getFileName();

        String result;

        if(FileUtil.isExistFile(path.toAbsolutePath().toString())){
            //carregando recurso da pasta do servidor
            result = FileUtil.readFile(path.toAbsolutePath().toString());
        }else {
            //carregando recurso da pasta do jar
            result = JarResourceReader.readUtf8("config.json");
        }
        System.out.println("config: " + result);
        if(result == null){
            Global.error("foi possivel carregar recurso config.json!");
            return new NoSnowConfig();
        }
        NoSnowConfig config = GSON.fromJson(result,NoSnowConfig.class);
        NoSnowConfig.reloadBlockTags(config);

        config.save();
        return config;
    }
}