package com.ronak.authenticationservice.Controller;



import com.ronak.authenticationservice.Exception.UserAlreadyExists;
import com.ronak.authenticationservice.Model.Role;
import com.ronak.authenticationservice.Model.User;
import com.ronak.authenticationservice.Service.AuthService;
import com.ronak.authenticationservice.Service.IAuthService;
import com.ronak.authenticationservice.dtos.*;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    IAuthService authService;
    @Autowired
    BCryptPasswordEncoder bCryptPasswordEncoder;


    // Constructor
//    public AuthController(AuthService authService, BCryptPasswordEncoder bCryptPasswordEncoder) {
//        this.authService = authService;
//        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
//    }



    @PostMapping("/Signup")
    public ResponseEntity<UserDto> signup(
            @RequestBody SignUpRequestDto signUpRequestDto) throws UserAlreadyExists {

        User user = authService.signUp(
                signUpRequestDto.getName(),
                signUpRequestDto.getEmail(),
                signUpRequestDto.getPassword(),
                signUpRequestDto.getPhonenumber()
        );

        UserDto responseDto = MappertoUserDto(user);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);

    }


    @PostMapping("/Login")
    public ResponseEntity<UserDto> login(@RequestBody LoginRequestDto loginRequestDto) throws UserAlreadyExists {

        Pair<User, String> response = authService.login(loginRequestDto.getEmail(),
                loginRequestDto.getPassword());

        User user = response.a;
        String token = response.b;

        UserDto userDto = MappertoUserDto(user);
        MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
        headers.add(HttpHeaders.SET_COOKIE, "auth_session_id=" + token);
        return new ResponseEntity<>(userDto, headers, HttpStatus.OK);

    }

    @PostMapping("/validateToken")
    public ResponseEntity<Boolean> validateToken(@RequestBody TokenValidationRequestDto tokenValidationRequestDto){
        return ResponseEntity.ok(authService.validateToken(tokenValidationRequestDto.getToken()));

    }











//        SignupResponseDto response = new SignupResponseDto();
//
//        try {
//            boolean created = authService.signUp(
//                    signUpRequestDto.getEmail(),
//                    signUpRequestDto.getPassword()
//            );
//
//            response.setRequestStatus(
//                    created ? RequestStatus.SUCCESS : RequestStatus.FAILURE
//            );
//
//            return ResponseEntity.status(HttpStatus.CREATED).body(response);
//
//        } catch (Exception e) {
//            response.setRequestStatus(RequestStatus.FAILURE);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//    @PostMapping("/Login")
//    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto loginRequestDto) {
//        try {
//            String token = authService.login(loginRequestDto.getEmail(), loginRequestDto.getPassword());
//            LoginResponseDto loginDto = new LoginResponseDto();
//            loginDto.setToken(token);
//            loginDto.setRequestStatus(RequestStatus.SUCCESS);
////        MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
////        headers.add("Auth_Token", token);
//            HttpHeaders headers = new HttpHeaders();
//            headers.add("Auth_Token", token);
//
//            ResponseEntity<LoginResponseDto> response =
//                    new ResponseEntity<>(loginDto, headers, HttpStatus.OK);
//
//            return response;
//        }
//        catch (Exception e) {
//            LoginResponseDto loginDto = new LoginResponseDto();
//            loginDto.setRequestStatus(RequestStatus.FAILURE);
//            ResponseEntity<LoginResponseDto> response =
//                    new ResponseEntity<>(loginDto, null, HttpStatus.BAD_REQUEST);
//
//
//            return response;
//
//        }
//    }

    // Mapper function to convert User entity to SignupResponseDto
    private UserDto MappertoUserDto(User user) {

            UserDto userDto = new UserDto();

            userDto.setId(user.getId());
            userDto.setName(user.getName());
            userDto.setEmail(user.getEmail());
            List<String> roles = new ArrayList<>();
            for (Role role : user.getRoles()) {
                roles.add(role.getRoleName());
            }
            userDto.setRoles(roles);

            return userDto;
        }


//        private LoginResponseDto mapToLoginResponseDto(User user){
//            LoginResponseDto userloginDto = new LoginResponseDto();
//            userloginDto.setId(user.getId());
//            userloginDto.setName(user.getName());
//            userloginDto.setEmail(user.getEmail());
//            List<String> roles = new ArrayList<>();
//            for (Role role : user.getRoles()) {
//                roles.add(role.getRoleName());
//            }
//            userloginDto.setRoles(roles);
//            return userloginDto;
//        }
    }

