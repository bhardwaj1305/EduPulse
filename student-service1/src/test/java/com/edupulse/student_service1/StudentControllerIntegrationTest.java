package com.edupulse.student_service1;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.Mockito.*;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;


    // 1. CREATE STUDENT
    @Test
    void testAddStudent() throws Exception {

        when(studentService.addStudent(any(Student.class)))
                .thenReturn(null);

        mockMvc.perform(post("/students")
                .with(jwt().jwt(token -> token.claim("role", "ADMIN"))
                        .authorities(() -> "ROLE_ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))

                .andExpect(status().isOk());

        verify(studentService).addStudent(any(Student.class));
    }


    // 2. GET ALL STUDENTS
    @Test
    void testGetAllStudents() throws Exception {

        when(studentService.getAllStudents())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/students")
                .with(jwt().jwt(token -> token.claim("role", "ADMIN"))
                        .authorities(() -> "ROLE_ADMIN")))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(studentService).getAllStudents();
    }


    // 3. GET STUDENT BY ID
    @Test
    void testGetStudentById() throws Exception {

        when(studentService.getStudentById(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/students/1")
                .with(jwt().jwt(token -> token
                        .claim("role", "STUDENT")
                        .claim("studentId", 1L))
                        .authorities(() -> "ROLE_STUDENT")))

                .andExpect(status().isNotFound());

        verify(studentService).getStudentById(1L);
    }


    // 4. STUDENT ACCESSING ANOTHER STUDENT PROFILE
    @Test
    void testStudentAccessForbidden() throws Exception {

        mockMvc.perform(get("/students/2")
                .with(jwt().jwt(token -> token
                        .claim("role", "STUDENT")
                        .claim("studentId", 1L))
                        .authorities(() -> "ROLE_STUDENT")))

                .andExpect(status().isForbidden());

        verify(studentService, never()).getStudentById(2L);
    }


    // 5. UPDATE STUDENT
    @Test
    void testUpdateStudent() throws Exception {

        when(studentService.updateStudent(eq(1L), any(Student.class)))
                .thenReturn(null);

        mockMvc.perform(put("/students/1")
                .with(jwt().jwt(token -> token.claim("role", "ADMIN"))
                        .authorities(() -> "ROLE_ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))

                .andExpect(status().isOk());

        verify(studentService).updateStudent(eq(1L), any(Student.class));
    }


    // 6. DELETE STUDENT
    @Test
    void testDeleteStudent() throws Exception {

        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/students/1")
                .with(jwt().jwt(token -> token.claim("role", "ADMIN"))
                        .authorities(() -> "ROLE_ADMIN")))

                .andExpect(status().isOk())
                .andExpect(content().string("Student deleted successfully"));

        verify(studentService).deleteStudent(1L);
    }

}