
package com.ousl.studentapi;

import com.ousl.studentapi.entity.Student;
import com.ousl.studentapi.repository.StudentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    private static final String BASE_URL = "/api/students";

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
    }

    private Student createSampleStudent() {
        return studentRepository.save(
            new Student(
                "Test Student",
                "student@example.com",
                "Software Engineering"
            )
        );
    }

    // TC01 - Create a new student
    @Test
    void testCreateStudent() throws Exception {

        String request = """
            {
                "name": "Test Student",
                "email": "student@example.com",
                "course": "Software Engineering"
            }
            """;

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Test Student"))
                .andExpect(jsonPath("$.email").value("student@example.com"));
    }

    // TC02 - Retrieve all students
    @Test
    void testGetAllStudents() throws Exception {

        createSampleStudent();

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Test Student"));
    }

    // TC03 - Retrieve a student by ID
    @Test
    void testGetStudentById() throws Exception {

        Student student = createSampleStudent();

        mockMvc.perform(get(BASE_URL + "/" + student.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Student"))
                .andExpect(jsonPath("$.email").value("student@example.com"));
    }

    // TC04 - Update student details
    @Test
    void testUpdateStudent() throws Exception {

        Student student = createSampleStudent();

        String request = """
            {
                "name": "Updated Student",
                "email": "updated@example.com",
                "course": "Cloud Computing"
            }
            """;

        mockMvc.perform(put(BASE_URL + "/" + student.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Student"))
                .andExpect(jsonPath("$.course").value("Cloud Computing"));
    }

    // TC05 - Delete a student
    @Test
    void testDeleteStudent() throws Exception {

        Student student = createSampleStudent();

        mockMvc.perform(delete(BASE_URL + "/" + student.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(BASE_URL + "/" + student.getId()))
                .andExpect(status().isNotFound());
    }

    // TC06 - Retrieve a nonexistent student
    @Test
    void testGetNonexistentStudent() throws Exception {

        mockMvc.perform(get(BASE_URL + "/999999"))
                .andExpect(status().isNotFound());
    }

    // TC07 - Create a student with a duplicate email
    @Test
    void testCreateDuplicateStudent() throws Exception {

        createSampleStudent();

        String request = """
            {
                "name": "Another Student",
                "email": "student@example.com",
                "course": "Information Technology"
            }
            """;

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isConflict());
    }

    // TC08 - Create a student with invalid data
    @Test
    void testCreateInvalidStudent() throws Exception {

        String request = """
            {
                "name": "",
                "email": "invalid-email",
                "course": ""
            }
            """;

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());
    }

    // TC09 - Update a student with a duplicate email
    @Test
    void testUpdateDuplicateEmail() throws Exception {

        createSampleStudent();

        Student secondStudent = studentRepository.save(
            new Student(
                "Second Student",
                "second@example.com",
                "Computer Science"
            )
        );

        String request = """
            {
                "name": "Second Student",
                "email": "student@example.com",
                "course": "Computer Science"
            }
            """;

        mockMvc.perform(put(BASE_URL + "/" + secondStudent.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isConflict());
    }
}
