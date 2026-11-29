
package com.edupulse.student_service1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private StudentClient studentClient;

    @InjectMocks
    private AttendanceService attendanceService;

    private Attendance attendance;

    @BeforeEach
    void setUp() {
        attendance = new Attendance();
        attendance.setId(1L);
        attendance.setStudentId(101L);
        attendance.setDate(LocalDate.now());
        attendance.setSubject("Java");
        attendance.setStatus("PRESENT");
    }

    // Test 1: Mark attendance successfully
    @Test
    void testMarkAttendanceSuccess() {

        Student student = new Student();
        student.setId(101L);

        when(studentClient.getStudentById(101L))
                .thenReturn(student);

        when(attendanceRepository.save(attendance))
                .thenReturn(attendance);

        Attendance result =
                attendanceService.markAttendance(attendance);

        assertNotNull(result);
        assertEquals(101L, result.getStudentId());
        assertEquals("PRESENT", result.getStatus());

        verify(studentClient).getStudentById(101L);
        verify(attendanceRepository).save(attendance);
    }

    // Test 2: Student does not exist
    @Test
    void testMarkAttendanceStudentNotFound() {

        when(studentClient.getStudentById(101L))
                .thenReturn(null);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> attendanceService.markAttendance(attendance)
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verify(attendanceRepository, never()).save(any());
    }

    // Test 3: Get all attendance records
    @Test
    void testGetAllAttendance() {

        List<Attendance> records = List.of(attendance);

        when(attendanceRepository.findAll())
                .thenReturn(records);

        List<Attendance> result =
                attendanceService.getAllAttendance();

        assertEquals(1, result.size());
        assertEquals("Java", result.get(0).getSubject());

        verify(attendanceRepository).findAll();
    }

    // Test 4: Get attendance by student ID
    @Test
    void testGetStudentAttendance() {

        when(attendanceRepository.findByStudentId(101L))
                .thenReturn(List.of(attendance));

        List<Attendance> result =
                attendanceService.getStudentAttendance(101L);

        assertEquals(1, result.size());
        assertEquals(101L, result.get(0).getStudentId());

        verify(attendanceRepository).findByStudentId(101L);
    }

    // Test 5: Calculate attendance percentage
    @Test
    void testGetAttendancePercentage() {

        Attendance a1 = new Attendance();
        a1.setStatus("PRESENT");

        Attendance a2 = new Attendance();
        a2.setStatus("PRESENT");

        Attendance a3 = new Attendance();
        a3.setStatus("ABSENT");

        Attendance a4 = new Attendance();
        a4.setStatus("ABSENT");

        when(attendanceRepository.findByStudentId(101L))
                .thenReturn(List.of(a1, a2, a3, a4));

        double percentage =
                attendanceService.getAttendancePercentage(101L);

        assertEquals(50.0, percentage);

        verify(attendanceRepository).findByStudentId(101L);
    }

    // Test 6: Empty attendance records
    @Test
    void testGetAttendancePercentageWhenNoRecords() {

        when(attendanceRepository.findByStudentId(101L))
                .thenReturn(List.of());

        double percentage =
                attendanceService.getAttendancePercentage(101L);

        assertEquals(0.0, percentage);
    }
}
