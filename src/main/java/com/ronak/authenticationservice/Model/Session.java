package com.ronak.authenticationservice.Model;


import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.support.SessionStatus;

@Getter
@Service
public class Session extends BaseModel {
    private String token;
    private String expiresAt;
    @ManyToOne
    private User user;
    @Enumerated(EnumType.ORDINAL)
    private SessionStatus sessionStatus;
}
