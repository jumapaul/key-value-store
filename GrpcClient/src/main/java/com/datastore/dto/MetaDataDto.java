package com.datastore.dto;

import java.time.Instant;

public record MetaDataDto(
        Integer version,
        Instant timestamp,
        Integer originatingNodeId
) {
}
