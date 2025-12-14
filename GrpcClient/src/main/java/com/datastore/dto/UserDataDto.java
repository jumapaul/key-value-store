package com.datastore.dto;

public record UserDataDto(
        String firstname,
        String lastname,
        Integer age,
        String email
) {
}
