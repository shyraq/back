package com.example.servr;

import com.example.servr.models.Student;
import com.example.servr.models.Teacher;
import com.example.servr.models.User;
import com.example.servr.repositories.StudentRepository;
import com.example.servr.repositories.TeacherRepository;
import com.example.servr.repositories.UserRepository;
import com.example.servr.services.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Initializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private RegistrationService registrationService;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0)
            return;

        userRepository.save(registrationService.prepare(new User("admin", "1234"), "ROLE_ADMIN"));

        saveTeacher("teacher", "Teacher One", List.of("IVT-241"));
        saveTeacher("teacher2", "Teacher Two", List.of("IVT-242"));

        saveStudent("student1", "Student One", "IVT-241", "+79");
        saveStudent("student2", "Student Two", "IVT-241", "+78");
        saveStudent("student3", "Student Three", "IVT-242", "+77");
        saveStudent("student4", "Student Three", "IVT-242", "+77");
    }

    private void saveTeacher(String username, String fio, List<String> groups) {
        Teacher teacher = new Teacher();
        teacher.setFio(fio);
        teacher.setUser(registrationService.prepare(new User(username, "1234"), "ROLE_TEACHER"));
        teacher.setGroups(new ArrayList<>(groups));
        teacherRepository.save(teacher);
    }

    private void saveStudent(String username, String fio, String group, String phone) {
        User user = registrationService.prepare(new User(username, "1234"), "ROLE_STUDENT");
        studentRepository.save(new Student(fio, group, phone, user));
    }
}
