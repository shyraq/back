package com.example.servr.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "fio")
    private String fio;

    @Column(name = "group_of_students")
    private String group;

    @Column(name = "phone_Number")
    private String phoneNumber;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id")
    private User user;

    public Student(String fio, String group, String phoneNumber, User user) {
        this.fio = fio;
        this.group = group;
        this.phoneNumber = phoneNumber;
        this.user = user;
    }
}
