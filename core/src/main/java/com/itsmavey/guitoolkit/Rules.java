package com.itsmavey.guitoolkit;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

final class Rules<K extends Enum<K>> {

    private final Class<K> type;
    private Map<K, Boolean> decisions;

    Rules(Class<K> type) {
        this.type = type;
    }

    @SafeVarargs
    final void set(boolean allowed, K... keys) {
        if (decisions == null) {
            decisions = new EnumMap<>(type);
        }
        for (K key : keys) {
            decisions.put(key, allowed);
        }
    }

    Optional<Boolean> find(K key) {
        return decisions == null ? Optional.empty() : Optional.ofNullable(decisions.get(key));
    }
}
