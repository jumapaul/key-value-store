package com.grpc_server;

import com.datastore.service.KeyStoreService;
import com.google.protobuf.Empty;
import com.google.protobuf.Timestamp;
import com.proto.*;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@GrpcService
public class GrpcKeyStoreService extends KeyValueServiceGrpc.KeyValueServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(GrpcKeyStoreService.class);
    private final KeyStoreService keyStoreService;

    public GrpcKeyStoreService(KeyStoreService keyStoreService) {
        this.keyStoreService = keyStoreService;
    }

    @Override
    public void getValueByKey(StoreKey request, StreamObserver<StoreData> responseObserver) {
        try {
            StoreData data = keyStoreService.getValue(request.getKey());

            if (data == null) {
                responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("Key not found")
                                .asRuntimeException()
                );

                return;
            }
            responseObserver.onNext(data);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void putValue(Request request, StreamObserver<Empty> responseObserver) {
        try {
            LocalDateTime now = LocalDateTime.now();
            Instant instant = now.toInstant(ZoneOffset.UTC);
            Timestamp protoTimestamp = Timestamp.newBuilder()
                    .setSeconds(instant.getEpochSecond())
                    .build();
            MetaData metaData = MetaData.newBuilder()
                    .setVersion(1)
                    .setTimestamp(protoTimestamp)
                    .setOriginatingNodeId(1)
                    .build();
            StoreData storeData = StoreData.newBuilder()
                    .setMetaData(metaData)
                    .setUserData(request.getUserData())
                    .build();
            keyStoreService.putValue(request.getKey().getKey(), storeData);
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (RuntimeException exception) {
            log.error("---------->put error is: {}", exception.getMessage());
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription(exception.getMessage())
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void deleteValue(StoreKey key, StreamObserver<BooleanResponse> responseObserver) {
        try {
            boolean response = keyStoreService.removeKey(key.getKey());

            BooleanResponse response1 = BooleanResponse.newBuilder()
                    .setSuccess(response)
                    .build();
            responseObserver.onNext(response1);
            responseObserver.onCompleted();
        } catch (RuntimeException exception) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription(exception.getMessage())
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void updateValue(Request request, StreamObserver<StoreData> responseObserver) {
        try {

            StoreData oldUser = keyStoreService.getValue(request.getKey().getKey());
            LocalDateTime now = LocalDateTime.now();
            Instant instant = now.toInstant(ZoneOffset.UTC);
            Timestamp protoTimestamp = Timestamp.newBuilder()
                    .setSeconds(instant.getEpochSecond())
                    .build();
            MetaData metaData = MetaData.newBuilder()
                    .setVersion(oldUser.getMetaData().getVersion() + 1)
                    .setTimestamp(protoTimestamp)
                    .setOriginatingNodeId(oldUser.getMetaData().getOriginatingNodeId())
                    .build();
            StoreData storeData = StoreData.newBuilder()
                    .setUserData(request.getUserData())
                    .setMetaData(metaData)
                    .build();
            keyStoreService.updateValue(oldUser, request.getKey().getKey(), storeData);

            responseObserver.onNext(storeData);
            responseObserver.onCompleted();

        } catch (Exception exception) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription(exception.getMessage())
                            .asRuntimeException()
            );
        }
    }
}