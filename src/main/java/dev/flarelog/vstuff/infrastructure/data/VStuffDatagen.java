package dev.flarelog.vstuff.infrastructure.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.simibubi.create.foundation.utility.FilesHelper;
import com.tterrag.registrate.providers.ProviderType;
import dev.flarelog.vstuff.VStuff;
import dev.flarelog.vstuff.content.ropes.VStuffRopeCategories;
import dev.flarelog.vstuff.content.ropes.VStuffRopeStyles;
import dev.flarelog.vstuff.infrastructure.data.provider.RopeLangProvider;
import dev.flarelog.vstuff.infrastructure.data.provider.VStuffDatapackEntriesProvider;
import dev.flarelog.vstuff.infrastructure.data.provider.VStuffWeightsProvider;
import dev.flarelog.vstuff.infrastructure.registry.VStuffRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.data.event.GatherDataEvent;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class VStuffDatagen {

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        gatherAllLang(lookupProvider);

        generator.addProvider(event.includeServer(), new VStuffWeightsProvider(generator));
        generator.addProvider(event.includeServer(), new VStuffDatapackEntriesProvider(output, lookupProvider));
    }

    private static void gatherAllLang(CompletableFuture<HolderLookup.Provider> lookupProvider) {
        VStuff.registrate().addDataGenerator(ProviderType.LANG, registrateLangProvider -> {
            BiConsumer<String, String> langConsumer = registrateLangProvider::add;

            provideDefaultLang("default", langConsumer);

            // Yes we are running ts twice but fuck it, it works (probably)
            runRopeBootstraps(lookupProvider.join());
            RopeLangProvider.provideLang(langConsumer);
        });
    }

    private static void runRopeBootstraps(HolderLookup.Provider vanilla) {
        new RegistrySetBuilder()
                .add(VStuffRegistries.ROPE_CATEGORY, VStuffRopeCategories::bootstrap)
                .add(VStuffRegistries.ROPE_STYLE, VStuffRopeStyles::bootstrap)
                .buildPatch(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY), vanilla);
    }

    private static void provideDefaultLang(String fileName, BiConsumer<String, String> consumer) {
        String path = "assets/" + VStuff.MOD_ID + "/lang/" + fileName + ".json";
        JsonElement jsonElement = FilesHelper.loadJsonResource(path);
        if (jsonElement == null) {
            throw new IllegalStateException("Could not find default lang file: " + path);
        }
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue().getAsString();
            consumer.accept(key, value);
        }
    }
}
