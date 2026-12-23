package com.example.servr.repositories;

import com.example.servr.models.Student;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends ListCrudRepository<Student, Long> {

    List<Student> findAllByGroup(String group);

    @Query("""
            select s from Student s left join fetch s.user
            where (:groupName is null or s.group = :groupName)
              and s.group in (select g from Teacher t join t.groups g where t.user.username = :username)
            """)
    List<Student> findForTeacher(String username, String groupName);

    Optional<Student> findByUserUsername(String username);

    @Query("select distinct s.group from Student s where s.group is not null order by s.group")
    List<String> findAllGroups();
}
