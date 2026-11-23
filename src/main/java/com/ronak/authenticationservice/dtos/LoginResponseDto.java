package com.ronak.authenticationservice.dtos;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class LoginResponseDto {
    private String token;
    private Long id;
    private String name;
    private String email;
    private List<String> roles;

    private RequestStatus requestStatus;
}
