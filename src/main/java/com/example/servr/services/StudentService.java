package com.example.servr.services;

import com.example.servr.dto.RegistrationDTO;
import com.example.servr.models.Student;
import com.example.servr.models.Teacher;
import com.example.servr.models.User;
import com.example.servr.repositories.StudentRepository;
import com.example.servr.repositories.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private RegistrationService registrationService;

    public List<Student> findAll(Authentication auth) {
        if (hasRole(auth, "ROLE_ADMIN"))
            return studentRepository.findAll();

        if (hasRole(auth, "ROLE_TEACHER")) {
            Teacher teacher = teacherRepository.findByUserUsername(auth.getName())
                    .orElseThrow(this::forbidden);
            if (teacher.getGroups().isEmpty())
                return List.of();
            //todo findByUserUsername-, use join
            return studentRepository.findAllByGroupIn(teacher.getGroups());
        }

        Student me = studentRepository.findByUserUsername(auth.getName())
                .orElseThrow(this::forbidden);
        return studentRepository.findAllByGroup(me.getGroup());
    }

    public List<Student> findByGroup(String group, Authentication auth) {
        return findAll(auth).stream()
                //todo filter to repo
                .filter(s -> group.equals(s.getGroup()))
                .toList();
    }

    public Student findById(Long id, Authentication auth) {
        Student student = find(id);
        if (!canView(auth, student))
            throw forbidden();
        return student;
    }

    public Student create(Student newStudent) {
        newStudent.setId(null);
        newStudent.setUser(registrationService.prepare(newStudent.getUser(), "ROLE_STUDENT"));
        return studentRepository.save(newStudent);
    }

    public Student register(RegistrationDTO dto) {

        //todo StringUtils.isEmpty
        if (registrationService.isEmpty(dto.getFio()) || registrationService.isEmpty(dto.getGroup()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fio and group are required");

        User user = registrationService.prepare(new User(dto.getUsername(), dto.getPassword()), "ROLE_STUDENT");

        Student student = new Student(dto.getFio().trim(), dto.getGroup().trim(), dto.getPhoneNumber(), user);
        return studentRepository.save(student);
    }

    public List<String> findAllGroups() {
        return studentRepository.findAllGroups();
    }

    public Student update(Student changingStudent, Authentication auth) {
        if (changingStudent.getId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id of changing student cannot be null");

        Student student = find(changingStudent.getId());

        if (!canEdit(auth, student))
            throw forbidden();

        student.setFio(changingStudent.getFio());
        student.setPhoneNumber(changingStudent.getPhoneNumber());

        if (hasRole(auth, "ROLE_ADMIN")) {
            student.setGroup(changingStudent.getGroup());

            if (changingStudent.getUser() != null && !registrationService.isEmpty(changingStudent.getUser().getPassword()))
                registrationService.changePassword(student.getUser(), changingStudent.getUser().getPassword());
        }

        return studentRepository.save(student);
    }

    public Long delete(Long id) {
        studentRepository.deleteById(id);
        return id;
    }

    private Student find(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "student with id: " + id + " was not found"));
    }

    //todo ??
    private boolean canView(Authentication auth, Student student) {
        return findAll(auth).stream().anyMatch(s -> s.getId().equals(student.getId()));
    }

    private boolean canEdit(Authentication auth, Student student) {
        if (hasRole(auth, "ROLE_ADMIN"))
            return true;
        if (hasRole(auth, "ROLE_TEACHER"))
            return canView(auth, student);
        return student.getUser().getUsername().equals(auth.getName());
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(role));
    }

    private ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
    }
}
