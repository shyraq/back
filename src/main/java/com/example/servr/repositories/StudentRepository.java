package com.example.servr.repositories;

import com.example.servr.models.Student;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends ListCrudRepository<Student, Long> {

    List<Student> findAllByGroup(String group);

    List<Student> findAllByGroupIn(Collection<String> groups);

    Optional<Student> findByUserUsername(String username);

    @Query("select distinct s.group from Student s where s.group is not null order by s.group")
    List<String> findAllGroups();
}
