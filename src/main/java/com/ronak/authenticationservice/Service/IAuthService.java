package com.ronak.authenticationservice.Service;

import com.ronak.authenticationservice.Exception.UserAlreadyExists;
import com.ronak.authenticationservice.Model.User;
import org.antlr.v4.runtime.misc.Pair;

public interface IAuthService {
    User signUp(String name, String email, String password, String phone) throws UserAlreadyExists;
    Pair<User, String> login(String email, String password) throws UserAlreadyExists;

    Boolean validateToken(String token);
}
