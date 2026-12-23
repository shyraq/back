package com.example.servr.controllers;

import com.example.servr.dto.StudentDTO;
import com.example.servr.models.Student;
import com.example.servr.services.StudentService;
import org.modelmapper.ModelMapper;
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

    @Autowired
    private ModelMapper mapper;

    private StudentDTO toDto(Student student) {
        return mapper.map(student, StudentDTO.class);
    }

    @GetMapping(value = "students", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<StudentDTO> getAllStudents(Authentication authentication) {
        return studentService.findAll(authentication).stream().map(this::toDto).toList();
    }

    @PostMapping(value = "students", produces = MediaType.APPLICATION_JSON_VALUE)
    public StudentDTO createStudent(@RequestBody StudentDTO newStudent) {
        return toDto(studentService.create(mapper.map(newStudent, Student.class)));
    }

    @PutMapping(value = "students", produces = MediaType.APPLICATION_JSON_VALUE)
    public StudentDTO changeStudent(@RequestBody StudentDTO changingStudent, Authentication authentication) {
        return toDto(studentService.update(mapper.map(changingStudent, Student.class), authentication));
    }

    @DeleteMapping(value = "students/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Long deleteStudent(@PathVariable Long id) {
        return studentService.delete(id);
    }

    @GetMapping(value = "students/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public StudentDTO getStudentById(@PathVariable Long id, Authentication authentication) {
        return toDto(studentService.findById(id, authentication));
    }

    @GetMapping(value = "students/filter", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<StudentDTO> getStudentsByGroup(@RequestParam(value = "group") String group, Authentication authentication) {
        return studentService.findByGroup(group, authentication).stream().map(this::toDto).toList();
    }

    @GetMapping(value = "groups", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<String> getGroups() {
        return studentService.findAllGroups();
    }
}
