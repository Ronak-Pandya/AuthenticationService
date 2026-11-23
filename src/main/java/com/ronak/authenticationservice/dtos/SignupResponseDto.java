package com.ronak.authenticationservice.dtos;

import com.ronak.authenticationservice.Model.SessionStutus;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SignupResponseDto {
    private Long id;
    private String name;
    private String email;
    private List<String> roles;



}
