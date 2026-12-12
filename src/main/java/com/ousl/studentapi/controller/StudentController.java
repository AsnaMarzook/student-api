
package com.ousl.studentapi.controller;

import com.ousl.studentapi.dto.StudentRequest;
import com.ousl.studentapi.entity.Student;
import com.ousl.studentapi.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Create a student
    @PostMapping
    public ResponseEntity<Student> createStudent(
            @Valid @RequestBody StudentRequest request) {

        Student student = new Student(
                request.getName(),
                request.getEmail(),
                request.getCourse()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentService.createStudent(student));
    }

    // Retrieve all students
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {

        return ResponseEntity.ok(
                studentService.getAllStudents());
    }

    // Retrieve a student by ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                studentService.getStudentById(id));
    }

    // Update a student
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable("id") Long id,
            @Valid @RequestBody StudentRequest request) {

        Student student = new Student(
                request.getName(),
                request.getEmail(),
                request.getCourse()
        );

        return ResponseEntity.ok(
                studentService.updateStudent(id, student));
    }

    // Delete a student
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable("id") Long id) {

        studentService.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }
}
