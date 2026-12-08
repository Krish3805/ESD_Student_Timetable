package com.iiitb.studenttimetable;

import com.iiitb.studenttimetable.entity.UserAccount;
import com.iiitb.studenttimetable.repository.UserAccountRepository;
import com.iiitb.studenttimetable.security.JwtService;
import com.iiitb.studenttimetable.security.OAuth2LoginSuccessHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentTimetableIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

    private String tokenFor(String email) {
        UserAccount user = userAccountRepository.findByEmailIgnoreCaseWithStudent(email).orElseThrow();
        return jwtService.generateToken(user);
    }

    @Test
    void publicAuthStatusIsAccessibleWithoutJwt() throws Exception {
        mockMvc.perform(get("/api/auth/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.googleOAuthConfigured").value(true));
    }

    @Test
    void unauthenticatedTimetableRequestReturns401Json() throws Exception {
        mockMvc.perform(get("/api/student/timetable"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void studentCanFetchOwnTimetableWithCoursesFacultyRoomsAndSpecialisations() throws Exception {
        String studentToken = tokenFor("kirshades@gmail.com");

        mockMvc.perform(get("/api/student/timetable")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student.rollNumber").value("MT2026044"))
                .andExpect(jsonPath("$.student.email").value("kirshades@gmail.com"))
                .andExpect(jsonPath("$.selectedCourseCount").value(4))
                .andExpect(jsonPath("$.totalEnrolledCredits").value(14))
                .andExpect(jsonPath("$.scheduledSessionCount").value(4))
                .andExpect(jsonPath("$.unscheduledCourses", hasSize(1)))
                .andExpect(jsonPath("$.unscheduledCourses[0].courseCode").value("CS799"))
                .andExpect(jsonPath("$.timetableEntries[0].courseCode").value("CS513"))
                .andExpect(jsonPath("$.timetableEntries[0].room").value("C-101"))
                .andExpect(jsonPath("$.timetableEntries[0].facultyNames[0]").value("Professor Ananya Rao"))
                .andExpect(jsonPath("$.timetableEntries[0].specialisations", hasSize(2)));
    }

    @Test
    void studentCanInspectSelectedCourseDetailsAndIsBlockedFromUnselectedCourse() throws Exception {
        String studentToken = tokenFor("kirshades@gmail.com");

        // Selected course (CS602, id=3): multi-faculty & multi-specialisation
        mockMvc.perform(get("/api/student/courses/3")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseCode").value("CS602"))
                .andExpect(jsonPath("$.facultyMembers", hasSize(2)))
                .andExpect(jsonPath("$.specialisations", hasSize(2)))
                .andExpect(jsonPath("$.scheduleSlots[0].room").value("L-302"));

        // Unselected course (CS520, id=5): horizontal access denied -> 403
        mockMvc.perform(get("/api/student/courses/5")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("COURSE_ACCESS_DENIED"));

        // Non-existent course -> 404
        mockMvc.perform(get("/api/student/courses/99999")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COURSE_NOT_FOUND"));

        // Invalid path parameter type -> 400
        mockMvc.perform(get("/api/student/courses/not-a-number")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER_TYPE"));
    }

    @Test
    void studentWithZeroCoursesReceivesCleanEmptyTimetable() throws Exception {
        String riyaToken = tokenFor("riya.verma@iiitb.ac.in");

        mockMvc.perform(get("/api/student/timetable")
                        .header("Authorization", "Bearer " + riyaToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student.rollNumber").value("MT2026099"))
                .andExpect(jsonPath("$.selectedCourseCount").value(0))
                .andExpect(jsonPath("$.selectedCourses", hasSize(0)))
                .andExpect(jsonPath("$.timetableEntries", hasSize(0)));
    }

    @Test
    void disabledAccountTokenIsRejectedWith401() throws Exception {
        String disabledToken = tokenFor("inactive.student@iiitb.ac.in");

        mockMvc.perform(get("/api/student/timetable")
                        .header("Authorization", "Bearer " + disabledToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void rbacBlocksCrossRoleAccessBetweenAdminAndStudent() throws Exception {
        String studentToken = tokenFor("kirshades@gmail.com");
        String adminToken = tokenFor("vaghasiyakrish63@gmail.com");

        mockMvc.perform(get("/api/admin/overview")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mockMvc.perform(get("/api/student/timetable")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void oauthSuccessHandlerHandlesCaseInsensitiveEmailsAndUnregisteredEmails() throws Exception {
        // Case-insensitive Admin email: Vaghasiyakrish63@gmail.com
        OAuth2User adminOAuth = new DefaultOAuth2User(
                List.of(),
                Map.of("sub", "1001", "email", "Vaghasiyakrish63@gmail.com", "email_verified", true),
                "sub"
        );
        MockHttpServletRequest req1 = new MockHttpServletRequest();
        MockHttpServletResponse res1 = new MockHttpServletResponse();
        oAuth2LoginSuccessHandler.onAuthenticationSuccess(req1, res1, new TestingAuthenticationToken(adminOAuth, null));
        assertNotNull(res1.getRedirectedUrl());
        assertTrue(res1.getRedirectedUrl().startsWith("http://localhost:5173/oauth/callback#token="));

        // Unregistered email -> /login?error=UNREGISTERED_EMAIL
        OAuth2User unknownOAuth = new DefaultOAuth2User(
                List.of(),
                Map.of("sub", "1002", "email", "stranger@gmail.com", "email_verified", true),
                "sub"
        );
        MockHttpServletRequest req2 = new MockHttpServletRequest();
        MockHttpServletResponse res2 = new MockHttpServletResponse();
        oAuth2LoginSuccessHandler.onAuthenticationSuccess(req2, res2, new TestingAuthenticationToken(unknownOAuth, null));
        assertNotNull(res2.getRedirectedUrl());
        assertTrue(res2.getRedirectedUrl().contains("error=UNREGISTERED_EMAIL"));
    }
}
