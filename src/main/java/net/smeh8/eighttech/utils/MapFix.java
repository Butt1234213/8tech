package net.smeh8.eighttech.utils;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

public class MapFix {
    @SafeVarargs
    @Contract(pure = true)
    public static<K, V> @NotNull Map<@NotNull K, @NotNull V> ordered_mapOfEntries(Map.Entry<K, V>... values) {
        Map<K, V> map = new LinkedHashMap<>();

        for (Map.Entry<K, V> value : values) {
            map.put(value.getKey(), value.getValue());
        }

        return map;
    }
}
