package com.datastore.dto;

public record StoreDataResponse(
        UserDataDto userDataDto,
        MetaDataDto metaDataDto
) {
}
