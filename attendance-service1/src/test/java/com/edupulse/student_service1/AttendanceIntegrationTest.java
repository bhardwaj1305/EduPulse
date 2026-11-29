
package com.edupulse.student_service1;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:attendance_test",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false"
})
@AutoConfigureMockMvc
class AttendanceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AttendanceRepository attendanceRepository;

    @MockitoBean
    private StudentClient studentClient;

    // Test 1: Get all attendance with ADMIN token
    @Test
    void testGetAllAttendance() throws Exception {

        Attendance attendance = new Attendance();
        attendance.setId(1L);
        attendance.setStudentId(101L);
        attendance.setSubject("Java");
        attendance.setStatus("PRESENT");

        when(attendanceRepository.findAll())
                .thenReturn(List.of(attendance));

        mockMvc.perform(get("/attendance")
                        .with(jwt()
                                .jwt(token -> token.claim("role", "ADMIN"))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                        )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(101))
                .andExpect(jsonPath("$[0].subject").value("Java"));
    }

    // Test 2: Mark attendance
    @Test
    void testMarkAttendance() throws Exception {

        Attendance saved = new Attendance();
        saved.setId(1L);
        saved.setStudentId(101L);
        saved.setSubject("Java");
        saved.setStatus("PRESENT");

        Student student = new Student();
        student.setId(101L);

        when(studentClient.getStudentById(101L))
                .thenReturn(student);

        when(attendanceRepository.save(any(Attendance.class)))
                .thenReturn(saved);

        mockMvc.perform(post("/attendance")
                        .with(jwt()
                                .jwt(token -> token.claim("role", "ADMIN"))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId": 101,
                                  "subject": "Java",
                                  "status": "PRESENT"
                                }
                                """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(101))
                .andExpect(jsonPath("$.status").value("PRESENT"));
    }

    // Test 3: Student accesses own attendance
    @Test
    void testStudentAccessOwnAttendance() throws Exception {

        Attendance attendance = new Attendance();
        attendance.setStudentId(101L);
        attendance.setSubject("Java");
        attendance.setStatus("PRESENT");

        when(attendanceRepository.findByStudentId(101L))
                .thenReturn(List.of(attendance));

        mockMvc.perform(get("/attendance/student/101")
                        .with(jwt()
                                .jwt(token -> token
                                        .claim("role", "STUDENT")
                                        .claim("studentId", 101L))
                                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))
                        )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(101));
    }

    // Test 4: Student cannot access another student's attendance
    @Test
    void testStudentCannotAccessOtherAttendance() throws Exception {

        mockMvc.perform(get("/attendance/student/102")
                        .with(jwt()
                                .jwt(token -> token
                                        .claim("role", "STUDENT")
                                        .claim("studentId", 101L))
                                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))
                        )
                )
                .andExpect(status().isForbidden());

        verify(attendanceRepository, never())
                .findByStudentId(102L);
    }

    // Test 5: Student cannot access all attendance
    @Test
    void testStudentCannotAccessAllAttendance() throws Exception {

        mockMvc.perform(get("/attendance")
                        .with(jwt()
                                .jwt(token -> token
                                        .claim("role", "STUDENT")
                                        .claim("studentId", 101L))
                                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))
                        )
                )
                .andExpect(status().isForbidden());
    }

    // Test 6: Attendance percentage
    @Test
    void testAttendancePercentage() throws Exception {

        Attendance a1 = new Attendance();
        a1.setStatus("PRESENT");

        Attendance a2 = new Attendance();
        a2.setStatus("ABSENT");

        when(attendanceRepository.findByStudentId(101L))
                .thenReturn(List.of(a1, a2));

        mockMvc.perform(get("/attendance/student/101/percentage")
                        .with(jwt()
                                .jwt(token -> token
                                        .claim("role", "STUDENT")
                                        .claim("studentId", 101L))
                                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))
                        )
                )
                .andExpect(status().isOk())
                .andExpect(content().string("50.0"));
    }

    // Test 7: Request without JWT token
    @Test
    void testUnauthorizedRequest() throws Exception {

        mockMvc.perform(get("/attendance"))
                .andExpect(status().isUnauthorized());
    }
}
