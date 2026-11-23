package com.ronak.authenticationservice.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TokenValidationRequestDto {
    private String token;
}
