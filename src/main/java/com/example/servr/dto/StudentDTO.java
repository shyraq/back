package com.example.servr.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentDTO {
    private Long id;
    private String fio;
    private String group;
    private String phoneNumber;
    private UserDTO user;
}
