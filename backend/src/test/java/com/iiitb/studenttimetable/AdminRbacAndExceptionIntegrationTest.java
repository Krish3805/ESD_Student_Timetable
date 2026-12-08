package com.iiitb.studenttimetable;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iiitb.studenttimetable.entity.UserAccount;
import com.iiitb.studenttimetable.repository.UserAccountRepository;
import com.iiitb.studenttimetable.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminRbacAndExceptionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken() {
        UserAccount admin = userAccountRepository.findByEmailIgnoreCaseWithStudent("vaghasiyakrish63@gmail.com").orElseThrow();
        return jwtService.generateToken(admin);
    }

    @Test
    void adminOverviewAndStudentInspectionWorkEndToEnd() throws Exception {
        String token = adminToken();

        mockMvc.perform(get("/api/admin/overview")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.students.length()").value(4))
                .andExpect(jsonPath("$.courses.length()").value(7));

        mockMvc.perform(get("/api/admin/students/1/timetable")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student.rollNumber").value("MT2026044"));

        mockMvc.perform(get("/api/admin/students/99999/timetable")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("STUDENT_NOT_FOUND"));
    }

    @Test
    void enrollmentEnforcesDuplicateCapacityAndStudentTimetableClash() throws Exception {
        String token = adminToken();

        // Duplicate enrollment (Krish already in CS513) -> 409 ALREADY_ENROLLED
        mockMvc.perform(post("/api/admin/enrollments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"courseId\":1,\"comments\":\"dup\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_ENROLLED"));

        // Capacity exceeded (CS705 capacity=1 already taken by Aarav) -> 409 COURSE_CAPACITY_EXCEEDED
        mockMvc.perform(post("/api/admin/enrollments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"courseId\":7}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COURSE_CAPACITY_EXCEEDED"));

        // Student timetable clash (CS690 Mon 09:30-11:00 clashes with Krish's CS513 Mon 09:30-11:00) -> 409 STUDENT_TIME_CONFLICT
        mockMvc.perform(post("/api/admin/enrollments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"courseId\":6}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("STUDENT_TIME_CONFLICT"));

        // Valid enrollment (Krish into CS520 Mon 14:00-15:30) -> 201, then delete -> 200
        MvcResult created = mockMvc.perform(post("/api/admin/enrollments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"courseId\":5,\"comments\":\"Live test\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseCode").value("CS520"))
                .andReturn();

        JsonNode node = objectMapper.readTree(created.getResponse().getContentAsString());
        int enrollmentId = node.get("enrollmentId").asInt();

        mockMvc.perform(delete("/api/admin/enrollments/" + enrollmentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deleted").value(true));
    }

    @Test
    void scheduleCreationEnforcesRoomFacultyStudentClashesAndValidation() throws Exception {
        String token = adminToken();

        // Room clash: C-101 Ramanujan Block Monday 10:00-11:30 overlaps CS513
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":5,\"day\":\"MONDAY\",\"time\":\"10:00 - 11:30\",\"room\":\"C-101\",\"building\":\"Ramanujan Block\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ROOM_TIME_CONFLICT"));

        // Faculty clash: CS520 taught by Meera Iyer, who teaches CS690 Mon 09:30-11:00
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":5,\"day\":\"MONDAY\",\"time\":\"10:00 - 11:30\",\"room\":\"Z-999\",\"building\":\"Annex\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FACULTY_TIME_CONFLICT"));

        // Student clash: CS799 (course 4, taught by Vikram Mehta Tue 11:15-12:45 free? No, Vikram teaches CS511 Tue 11:15!)
        // Check CS511 (course 2, enrolled Krish who has CS513 Mon 09:30-11:00, taught by Vikram who is FREE Mon 09:30-11:00!)
        // Adding CS511 on Mon 09:30-11:00 in Room Z-999 triggers STUDENT_TIME_CONFLICT because Krish already has CS513 then!
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":2,\"day\":\"MONDAY\",\"time\":\"09:30 - 11:00\",\"room\":\"Z-999\",\"building\":\"Annex\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("STUDENT_TIME_CONFLICT"));

        // Invalid time range -> 400 INVALID_TIME_RANGE
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":5,\"day\":\"SATURDAY\",\"time\":\"15:00 - 13:00\",\"room\":\"Z-999\",\"building\":\"Annex\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_TIME_RANGE"));

        // Invalid day -> 400 INVALID_DAY
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":5,\"day\":\"SUNDAY\",\"time\":\"13:00 - 14:00\",\"room\":\"Z-999\",\"building\":\"Annex\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_DAY"));

        // Malformed JSON -> 400 MALFORMED_REQUEST_BODY
        mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST_BODY"));

        // Valid schedule + delete roundtrip
        MvcResult created = mockMvc.perform(post("/api/admin/schedules")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":5,\"day\":\"SATURDAY\",\"time\":\"14:00 - 15:30\",\"room\":\"Z-999\",\"building\":\"Annex\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.day").value("SATURDAY"))
                .andReturn();

        int scheduleId = objectMapper.readTree(created.getResponse().getContentAsString()).get("scheduleId").asInt();
        mockMvc.perform(delete("/api/admin/schedules/" + scheduleId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void userProvisioningValidatesDuplicatesStudentLinkageAndSelfLockout() throws Exception {
        String token = adminToken();

        // Duplicate email -> 409 EMAIL_ALREADY_EXISTS
        mockMvc.perform(post("/api/admin/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"vaghasiyakrish63@gmail.com\",\"fullName\":\"Dup Admin\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));

        // Student role without studentId -> 400 STUDENT_ID_REQUIRED
        mockMvc.perform(post("/api/admin/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new.student@iiitb.ac.in\",\"fullName\":\"New Student\",\"role\":\"STUDENT\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("STUDENT_ID_REQUIRED"));

        // Admin self-lockout prevention (admin userId=1) -> 400 SELF_LOCKOUT_PREVENTED
        mockMvc.perform(patch("/api/admin/users/1")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\",\"active\":false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("SELF_LOCKOUT_PREVENTED"));
    }
}
