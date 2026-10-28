package com.ronak.authenticationservice.Controller;



import com.ronak.authenticationservice.dtos.LoginRequestDto;
import com.ronak.authenticationservice.dtos.LoginResponseDto;
import com.ronak.authenticationservice.dtos.SignUpRequestDto;
import com.ronak.authenticationservice.dtos.SignupResponseDto;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @PostMapping("/Signup")
    public SignupResponseDto signup(SignUpRequestDto signUpRequestDto) {
        return null;
    }

    @PostMapping("/Login")
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        return null;
    }
}
