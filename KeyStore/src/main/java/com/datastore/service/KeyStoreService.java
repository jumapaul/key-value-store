package com.datastore.service;

import com.datastore.data_store.ConcurrentDataStore;
import com.proto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class KeyStoreService {
    private static final Logger log = LoggerFactory.getLogger(KeyStoreService.class);
    private final ConcurrentDataStore<Integer, StoreData> dataStore;

    public KeyStoreService(ConcurrentDataStore<Integer, StoreData> dataStore) {
        this.dataStore = dataStore;
    }

    public void putValue(Integer key, StoreData storeData) {

        try {
            dataStore.put(key, storeData);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    public StoreData getValue(Integer key) {
        try {
            return dataStore.get(key);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean updateValue(StoreData oldValue, Integer key, StoreData data) {
        try {
            dataStore.replace(key, oldValue, data);
            return true;
        } catch (RuntimeException e) {
            log.error(e.getMessage());
            return false;
        }
    }

    public boolean removeKey(Integer key) {
        try {
            dataStore.remove(key);

            return true;
        } catch (Exception e) {
            log.error(e.getMessage());

            return false;
        }
    }
}
