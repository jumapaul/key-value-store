package com.datastore.dto;

public record PutValueRequest(
        Integer key,
        UserDataDto userDataDto
) {
}
