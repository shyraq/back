package com.example.servr.controllers;

import com.example.servr.models.Teacher;
import com.example.servr.services.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/base")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    @GetMapping(value = "teachers", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Teacher> getAllTeachers() {
        return teacherService.findAll();
    }

    @PostMapping(value = "teachers", produces = MediaType.APPLICATION_JSON_VALUE)
    public Teacher createTeacher(@RequestBody Teacher newTeacher) {
        return teacherService.create(newTeacher);
    }

    @PutMapping(value = "teachers", produces = MediaType.APPLICATION_JSON_VALUE)
    public Teacher changeTeacher(@RequestBody Teacher changingTeacher) {
        return teacherService.update(changingTeacher);
    }

    @DeleteMapping(value = "teachers/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Long deleteTeacher(@PathVariable Long id) {
        return teacherService.delete(id);
    }
}
