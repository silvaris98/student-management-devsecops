
package com.lab.student_management;

import com.lab.student_management.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
    }

    @Test
    void createStudent() throws Exception {
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Kasun Perera",
                        "email": "kasun@test.com",
                        "age": 23
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Kasun Perera"))
                .andExpect(jsonPath("$.email").value("kasun@test.com"))
                .andExpect(jsonPath("$.age").value(23));
    }

    @Test
    void getAllStudents() throws Exception {
        createTestStudent();

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test Student"));
    }

    @Test
    void getStudentById() throws Exception {
        Long id = createTestStudent();

        mockMvc.perform(get("/api/students/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Student"));
    }

    @Test
    void getStudentByInvalidId() throws Exception {
        mockMvc.perform(get("/api/students/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateStudent() throws Exception {
        Long id = createTestStudent();

        mockMvc.perform(put("/api/students/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Updated Student",
                        "email": "updated@test.com",
                        "age": 25
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Student"))
                .andExpect(jsonPath("$.age").value(25));
    }

    @Test
    void updateStudentNotFound() throws Exception {
        mockMvc.perform(put("/api/students/99999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Updated Student",
                        "email": "updated@test.com",
                        "age": 25
                    }
                    """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteStudent() throws Exception {
        Long id = createTestStudent();

        mockMvc.perform(delete("/api/students/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteStudentNotFound() throws Exception {
        mockMvc.perform(delete("/api/students/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectInvalidStudent() throws Exception {
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "email": "invalid-email",
                        "age": 0
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    private Long createTestStudent() {
        return studentRepository.save(
                new com.lab.student_management.entity.Student(
                        "Test Student",
                        "test@student.com",
                        20
                )
        ).getId();
    }
}
