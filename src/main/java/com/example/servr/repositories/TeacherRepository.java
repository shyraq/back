package com.example.servr.repositories;

import com.example.servr.models.Teacher;
import org.springframework.data.repository.ListCrudRepository;

public interface TeacherRepository extends ListCrudRepository<Teacher, Long> {

    boolean existsByUserUsernameAndGroupsContaining(String username, String group);
}
