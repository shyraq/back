package com.example.servr.repositories;

import com.example.servr.models.Teacher;
import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface TeacherRepository extends ListCrudRepository<Teacher, Long> {

    Optional<Teacher> findByUserUsername(String username);
}
