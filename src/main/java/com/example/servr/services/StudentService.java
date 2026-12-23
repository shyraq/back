package com.example.servr.services;

import com.example.servr.dto.RegistrationDTO;
import com.example.servr.models.Student;
import com.example.servr.models.User;
import com.example.servr.repositories.StudentRepository;
import com.example.servr.repositories.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private RegistrationService registrationService;

    public List<Student> findAll(Authentication auth) {
        return findByGroup(null, auth);
    }

    public List<Student> findByGroup(String group, Authentication auth) {
        if (hasRole(auth, "ROLE_ADMIN"))
            return group == null ? studentRepository.findAll() : studentRepository.findAllByGroup(group);
        if (hasRole(auth, "ROLE_TEACHER"))
            return studentRepository.findForTeacher(auth.getName(), group);

        String ownGroup = currentStudent(auth).getGroup();
        if (group != null && !group.equals(ownGroup))
            return List.of();
        return studentRepository.findAllByGroup(ownGroup);
    }

    private Student currentStudent(Authentication auth) {
        return studentRepository.findByUserUsername(auth.getName()).orElseThrow(this::forbidden);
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
        if (!StringUtils.hasText(dto.getFio()) || !StringUtils.hasText(dto.getGroup()))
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

            if (changingStudent.getUser() != null && StringUtils.hasText(changingStudent.getUser().getPassword()))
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

    private boolean canView(Authentication auth, Student student) {
        if (hasRole(auth, "ROLE_ADMIN"))
            return true;
        if (hasRole(auth, "ROLE_TEACHER"))
            return teacherRepository.existsByUserUsernameAndGroupsContaining(auth.getName(), student.getGroup());
        return Objects.equals(currentStudent(auth).getGroup(), student.getGroup());
    }

    private boolean canEdit(Authentication auth, Student student) {
        if (hasRole(auth, "ROLE_ADMIN") || hasRole(auth, "ROLE_TEACHER"))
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
