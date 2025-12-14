package com.datastore.data_store;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class ConcurrentDataStore<K, V> {

    private final ConcurrentMap<K, V> datastore = new ConcurrentHashMap<>();

    public V get(K key) {
        return datastore.get(key);
    }

    public V put(K key, V value) {

        return datastore.put(key, value);
    }

    public void remove(K key) {
        datastore.remove(key);
    }

    public boolean replace(K key, V oldValue, V newValue) {
        return datastore.replace(key, oldValue, newValue);
    }
}
