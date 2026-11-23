package com.ronak.authenticationservice.Model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;


import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
public class User extends BaseModel{
    private String name;
    private String email;
    private String Password;
    private String phonenumber;
    @ManyToMany(fetch = FetchType.EAGER)
    private List<Role> roles;
}
