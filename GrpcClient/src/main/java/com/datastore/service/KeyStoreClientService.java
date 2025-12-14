package com.datastore.service;

import com.datastore.dto.MetaDataDto;
import com.datastore.dto.PutValueRequest;
import com.datastore.dto.StoreDataResponse;
import com.datastore.dto.UserDataDto;
import com.google.protobuf.Timestamp;
import com.proto.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class KeyStoreClientService {

    private static final Logger log = LoggerFactory.getLogger(KeyStoreClientService.class);
    @GrpcClient("grpc-client")
    KeyValueServiceGrpc.KeyValueServiceBlockingStub synchronousClient;

    public StoreDataResponse getValue(Integer key) {
        StoreKey storeKey = StoreKey.newBuilder()
                .setKey(key)
                .build();

        StoreData storeData = synchronousClient.getValueByKey(storeKey);

        UserDataDto userDataDto = new UserDataDto(
                storeData.getUserData().getFirstname(),
                storeData.getUserData().getLastname(),
                storeData.getUserData().getAge(),
                storeData.getUserData().getEmail()
        );

        return getStoreDataResponse(storeData, userDataDto);
    }

    public void putData(PutValueRequest request) {

        Request request1 = extractUserData(request);

        synchronousClient.putValue(request1);
    }

    public boolean deleteValue(Integer key) {
        StoreKey storeKey = StoreKey.newBuilder()
                .setKey(key)
                .build();

        BooleanResponse response = synchronousClient.deleteValue(storeKey);

        return response.getSuccess();
    }

    public StoreDataResponse updateValue(PutValueRequest request) {
        Request request1 = extractUserData(request);
        StoreData storeData = synchronousClient.updateValue(request1);
        return getStoreDataResponse(storeData, request.userDataDto());
    }

    private Request extractUserData(PutValueRequest request) {
        UserData userData = UserData.newBuilder()
                .setFirstname(request.userDataDto().firstname())
                .setLastname(request.userDataDto().lastname())
                .setAge(request.userDataDto().age())
                .setEmail(request.userDataDto().email())
                .build();

        StoreKey storeKey = StoreKey.newBuilder()
                .setKey(request.key())
                .build();

        return Request.newBuilder()
                .setKey(storeKey)
                .setUserData(userData)
                .build();
    }

    private static StoreDataResponse getStoreDataResponse(StoreData storeData, UserDataDto userDataDto) {
        Timestamp ts = storeData.getMetaData().getTimestamp();

        Instant instant = Instant.ofEpochSecond(
                ts.getSeconds(),
                ts.getNanos()
        );

        MetaDataDto metaDataDto = new MetaDataDto(
                storeData.getMetaData().getVersion(),
                instant,
                storeData.getMetaData().getOriginatingNodeId()
        );
        return new StoreDataResponse(
                userDataDto,
                metaDataDto
        );
    }
}
