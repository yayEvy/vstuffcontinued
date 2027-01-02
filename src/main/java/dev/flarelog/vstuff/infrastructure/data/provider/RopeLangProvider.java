package dev.flarelog.vstuff.infrastructure.data.provider;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

public class RopeLangProvider {

    public static void addTranslation(String key, String value) {
        TRANSLATIONS.put(key, value);
    }

    private static final Map<String, String> TRANSLATIONS = new ConcurrentHashMap<>();

    public static void provideLang(BiConsumer<String, String> consumer) {
        for (Map.Entry<String, String> translation : TRANSLATIONS.entrySet()) {
            consumer.accept(translation.getKey(), translation.getValue());
        }
    }

}