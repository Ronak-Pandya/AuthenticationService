package com.ronak.authenticationservice.Service;

import browserstack.shaded.org.bouncycastle.crypto.tls.MACAlgorithm;
import com.ronak.authenticationservice.Exception.UserAlreadyExists;
import com.ronak.authenticationservice.Exception.UserNotFoundException;
import com.ronak.authenticationservice.Exception.WrongPasswordException;
import com.ronak.authenticationservice.Model.Role;
import com.ronak.authenticationservice.Model.Session;
import com.ronak.authenticationservice.Model.SessionStutus;
import com.ronak.authenticationservice.Model.User;
import com.ronak.authenticationservice.Repos.RoleRepo;
import com.ronak.authenticationservice.Repos.SessionRepo;
import com.ronak.authenticationservice.Repos.UserRepo;
import io.jsonwebtoken.ClaimJwtException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import jdk.jshell.Snippet;
import org.antlr.v4.runtime.misc.Pair;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.support.SessionStatus;

import javax.crypto.SecretKey;
import java.util.*;

@Service
public class AuthService implements IAuthService {

    @Autowired
    private UserRepo userRepo;
    @Autowired
    private RoleRepo roleRepo;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private SessionRepo sessionRepo;

    @Autowired
    private SecretKey secretKey;


    public User signUp(String name, String Email, String password, String phone) throws UserAlreadyExists {

        if (userRepo.findByEmail(Email).isPresent()) {
            throw new UserAlreadyExists("User already exists with this " + Email);
        }

        // AuthService.java
        if (userRepo.findByPhonenumber(phone).isPresent()) {
            throw new UserAlreadyExists("User already exists with this " + phone);
        }

        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(Email);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setPhonenumber(phone);

        Role role;
        //RoleRepo is used to find the role by value. If the role is not found then it will throw an exception. If the role is found then it will return the role object.
        Optional<Role> roleOptional =
                roleRepo.findByRoleName("Non_Admin_USER");
        if (roleOptional.isEmpty()) {
            role = new Role();
            role.setRoleName("Non_Admin_USER");
            //.save method is used to save the role object in the database. It will return the saved role object.
            roleRepo.save(role);

        } else {
            // Else it will get the role object from the Optional and assign it to the role variable.
            role = roleOptional.get();

        }

        List<Role> roleList = new ArrayList<>();
        roleList.add(role);
        newUser.setRoles(roleList);


        return userRepo.save(newUser);


    }

    public Pair<User, String> login(String email, String password) throws UserAlreadyExists {
        Optional<User> userOptional = userRepo.findByEmail(email);

        if(userOptional.isEmpty()) {
            throw new UserAlreadyExists("User with email " + email + " not found");
        }
        User user = userOptional.get();
        if(!passwordEncoder.matches(password, user.getPassword())) {
            throw new WrongPasswordException("Incorrect password");
        }

        //Generate JWT
        //Creating payLoad
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", user.getId());
        payload.put("name", user.getName());
        Long currentTimeMillis = System.currentTimeMillis();
        payload.put("iat", currentTimeMillis);
        payload.put("exp", currentTimeMillis + 10000000);
        List<String> roles = new ArrayList<>();
        for(Role role : user.getRoles()){
            roles.add(role.getRoleName());
        }
        payload.put("roles", roles);

        // From above think how payload will visibl
        /*
        {
            "id": 1,
            "name": "John Doe",
            "iat": 1620000000,
            "exp": 1620003600,
            "roles": ["Non_Admin_USER"]
         */

        //Using MacAlgorithm to sign the JWT. MacAlgorithm is an interface which is used to sign the JWT.
        // It has different implementations like HmacSHA256, HmacSHA512 etc.
        // We can use any of them to sign the JWT. In this case we are using HmacSHA256.
        // Using the algorithm to generate a secret key. The secret key is used to sign the JWT.



        // Generate JWT using Jwts.builder() and set the payload
        String token = Jwts.builder().claims(payload).signWith(secretKey).compact();

        // Create a new Session object and set the token, expiration time, and user


        //Below code is used to create a new session object and save it to the database. The session object contains the token, expiration time, and user object. The expiration time is set to 1000000 milliseconds from the current time. The session object is then saved to the database using the sessionRepo.save() method.
        Session s = new Session();
        //Adding the token to the session object and setting the expiration time to 1000000 milliseconds from the current time.
        s.setToken(token);
        s.setExpiresAt(String.valueOf(currentTimeMillis + 1000000));
        s.setUser(user);

        // Save the session object to the database using sessionRepo
        sessionRepo.save(s);




        // Return a Pair containing the User object and the generated token
        return new Pair<>(user, token);
    }

    public Boolean validateToken(String token) {
      //Validate Token

        Optional<Session> session = sessionRepo.findByToken(token);
        if(session.isEmpty()) {
            // If the token is found in the database, it means it's valid
            return false;
        }

        //JWTparser is to used to unsign the JWT and verify its authenticity. It takes the secret key used to sign the JWT as a parameter. If the token is valid, it will return a JwtParser object that can be used to parse the token and extract its claims. If the token is invalid, it will throw an exception.
        //How it goint ot work
        //There is sign token and in parse we will unsign that token and verify it with the secret key. If the token is valid then it will return the claims of the token. If the token is invalid then it will throw an exception.
        JwtParser jwtParser = Jwts.parser().verifyWith(secretKey).build();
        Claims claims = jwtParser.parseClaimsJws(token).getPayload();

        Long expirationTime = (Long) claims.get("exp");
        Long currentTimeMillis = System.currentTimeMillis();

        System.out.println("Expiration Time: " + expirationTime);
        System.out.println("Current Time: " + currentTimeMillis);


        if(expirationTime < currentTimeMillis) {
            Session s = session.get();
            // Delete the session from the database


            //below is code where your session get disabled after the token is expired. So that user can not use the same token again. It will be marked as INACTIVE in the database.
//            s.setSessionStutus(SessionStutus.INACTIVE);
//            sessionRepo.save(s);

            //Below code is used to delete the session from the database if the token is expired. It will delete the session from the database and return false. It will also print the expiration time and current time in the console.
            sessionRepo.deleteById(session.get().getId());

            System.out.printf("Token has expired. Expiration Time: %d, Current Time: %d%n", expirationTime, currentTimeMillis);
            return false;
        }



        return true;

    }
}

        //in Optional<User> Optional is a container object which may or may not contain a non-null value. If a value is present, isPresent() will return true and get() will return the value.
        // This somewhere is memort retrived the user from the database and check if the user is present or not. If not present then it will throw an exception. If present then it will check the password and return the user object.
        //Like User email and password is stored in the database. When user login with email and password then it will check if the email is present in the database or not. If present then it will check the password. If password is correct then it will return the user object. If password is incorrect then it will throw an exception.
//        Optional<User> userOptional = userRepo.findByEmail(email);
//
//
//        if (userOptional.isEmpty()) {
//            throw new UserAlreadyExists("User with email " + email + " not found");
//        }
//
//        // Retrieve the User object from the Optional
//        User user = userOptional.get();
//        if (!user.getPassword().equals(password)) {
//
//            throw new UserAlreadyExists("Incorrect password for user with email " + email);
//        }
//
//        //Optional<User> is present, so we can safely call get() to retrieve the User object
//        return userOptional.get();
//
//    }
//}

//       if(userRepo.findByEmail(Email).isPresent()) {
//           throw new RuntimeException("User already exists with this " + Email);
//       }
//
//       User newUser = new User();
//         newUser.setEmail(Email);
//         newUser.setPassword(bCryptPasswordEncoder.encode(password));
//         userRepo.save(newUser);
//
//        // Logic for signing up a user
//        return;
//
//    }

//    public User login(String Email, String password) throws UserNotFoundException, WrongPasswordException {
//        }
//        }
////        Optional<User> userOptional = userRepo.findByEmail(Email);
////        if (userOptional.isEmpty()) {
////            throw new UserNotFoundException("User with email " + Email + " not found");
////
////        }
////
////        boolean matches = bCryptPasswordEncoder.matches(password, userOptional.get().getPassword());
////
////        if (!matches) {
////            throw new WrongPasswordException("Incorrect password for user with email " + Email);
////        }
////        return "token"; // Return a token or any other response as needed
////    }
//}
