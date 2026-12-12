
package com.ousl.studentapi.service;

import com.ousl.studentapi.entity.Student;
import com.ousl.studentapi.repository.StudentRepository;
import com.ousl.studentapi.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Create a new student
    public Student createStudent(Student student) {

        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Student email already exists"
            );
        }

        student.setId(null);
        return studentRepository.save(student);
    }

    // Retrieve all students
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // Retrieve a student by ID
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Student not found with ID: " + id
                )
            );
    }

    // Update an existing student
    public Student updateStudent(Long id, Student studentDetails) {

        Student student = getStudentById(id);

        if (!student.getEmail().equals(studentDetails.getEmail())
                && studentRepository.existsByEmail(studentDetails.getEmail())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Student email already exists"
            );
        }

        student.setName(studentDetails.getName());
        student.setEmail(studentDetails.getEmail());
        student.setCourse(studentDetails.getCourse());

        return studentRepository.save(student);
    }

    // Delete a student
    public void deleteStudent(Long id) {
        Student student = getStudentById(id);
        studentRepository.delete(student);
    }
}
