package com.edupulse.student_service1;

import io.restassured.module.mockmvc.RestAssuredMockMvc;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(StudentController.class)
@Import(SecurityConfig.class)
public abstract class BaseContractTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setup() {

        RestAssuredMockMvc.mockMvc(mockMvc);

        Jwt jwt = Jwt.withTokenValue("contract-token")
                .header("alg", "none")
                .claim("role", "ADMIN")
                .build();

        when(jwtDecoder.decode("contract-token"))
                .thenReturn(jwt);

        Student student = new Student();

        student.setId(1L);
        student.setRollNumber("2400040264");
        student.setFirstName("Ganesh");
        student.setLastName("Yarrabadi");
        student.setEmail("ganesh@example.com");
        student.setPhone("9876543210");
        student.setDepartment("CSE");
        student.setYear(2);
        student.setSection("A");

        when(studentService.getAllStudents())
                .thenReturn(List.of(student));
    }
}