package com.example.servr.controllers;

import com.example.servr.models.Student;
import com.example.servr.services.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/base")
public class BaseController {

    @Autowired
    private StudentService studentService;

    //todo studentDto mapstruct
    @GetMapping(value = "students", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Student> getAllStudents(Authentication authentication) {
        return studentService.findAll(authentication);
    }

    @PostMapping(value = "students", produces = MediaType.APPLICATION_JSON_VALUE)
    public Student createStudent(@RequestBody Student newStudent) {
        return studentService.create(newStudent);
    }

    @PutMapping(value = "students", produces = MediaType.APPLICATION_JSON_VALUE)
    public Student changeStudent(@RequestBody Student changingStudent, Authentication authentication) {
        return studentService.update(changingStudent, authentication);
    }

    @DeleteMapping(value = "students/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Long deleteStudent(@PathVariable Long id) {
        return studentService.delete(id);
    }

    @GetMapping(value = "students/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Student getStudentById(@PathVariable Long id, Authentication authentication) {
        return studentService.findById(id, authentication);
    }

    @GetMapping(value = "students/filter", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Student> getStudentsByGroup(@RequestParam(value = "group") String group, Authentication authentication) {
        return studentService.findByGroup(group, authentication);
    }

    @GetMapping(value = "groups", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<String> getGroups() {
        return studentService.findAllGroups();
    }
}
