package com.example.servr.services;

import com.example.servr.models.Teacher;
import com.example.servr.repositories.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TeacherService {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private RegistrationService registrationService;

    public List<Teacher> findAll() {
        return teacherRepository.findAll();
    }

    public Teacher create(Teacher newTeacher) {
        newTeacher.setId(null);
        newTeacher.setUser(registrationService.prepare(newTeacher.getUser(), "ROLE_TEACHER"));
        return teacherRepository.save(newTeacher);
    }

    public Teacher update(Teacher changingTeacher) {
        if (changingTeacher.getId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id of changing teacher cannot be null");

        Teacher teacher = teacherRepository.findById(changingTeacher.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "teacher with id: " + changingTeacher.getId() + " was not found"));

        teacher.setFio(changingTeacher.getFio());

        if (changingTeacher.getGroups() != null) {
            teacher.getGroups().clear();
            teacher.getGroups().addAll(changingTeacher.getGroups());
        }

        if (changingTeacher.getUser() != null && StringUtils.hasText(changingTeacher.getUser().getPassword()))
            registrationService.changePassword(teacher.getUser(), changingTeacher.getUser().getPassword());

        return teacherRepository.save(teacher);
    }

    public Long delete(Long id) {
        teacherRepository.deleteById(id);
        return id;
    }
}
