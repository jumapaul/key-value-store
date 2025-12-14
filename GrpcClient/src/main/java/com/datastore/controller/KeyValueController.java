package com.datastore.controller;

import com.datastore.dto.PutValueRequest;
import com.datastore.dto.StoreDataResponse;
import com.datastore.service.KeyStoreClientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/")
public class KeyValueController {
    private static final Logger log = LoggerFactory.getLogger(KeyValueController.class);
    private final KeyStoreClientService keyStoreService;

    public KeyValueController(KeyStoreClientService keyStoreService) {
        this.keyStoreService = keyStoreService;
    }

    @PostMapping("put")
    public ResponseEntity<String> putValue(
            @RequestBody PutValueRequest request
    ) {

        keyStoreService.putData(request);

        return ResponseEntity.status(HttpStatus.CREATED).body("Success");
    }

    @GetMapping("get")
    public ResponseEntity<StoreDataResponse> getValue(@RequestParam Integer key) {
        StoreDataResponse response = keyStoreService.getValue(key);

        if (response == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("del")
    public ResponseEntity<Boolean> removeValue(
            @RequestParam Integer key
    ) {
        boolean remove = keyStoreService.deleteValue(key);

        return ResponseEntity.ok(remove);
    }

    @PutMapping("update")
    public ResponseEntity<StoreDataResponse> updateValue(
            @RequestBody PutValueRequest updateRecordDto
    ) {
        log.info("----------->{}", updateRecordDto.userDataDto());
        StoreDataResponse response = keyStoreService.updateValue(updateRecordDto);
        return ResponseEntity.ok(response);
    }
}
