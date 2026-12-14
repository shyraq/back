package com.example.servr.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegistrationDTO {

    private String username;
    private String password;
    private String fio;
    private String group;
    private String phoneNumber;
}
