package com.ronak.authenticationservice.Model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Entity
@Getter
@Setter
public class Session extends BaseModel {
    private String token;
    private String expiresAt;
    @ManyToOne
    private User user;
//
//    //Enumerated(EnumType.ORDINAL) is used to specify that the enum value should be stored as an ordinal (integer) in the database,
//    // rather than as a string. This can save space in the database,
//    // but it can also lead to issues if the order of the enum values changes in the future.
//    @Enumerated(EnumType.ORDINAL)
//    private SessionStutus sessionStutus;
}
