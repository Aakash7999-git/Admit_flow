package com.admitflow;

import com.admitflow.entity.Course;
import com.admitflow.entity.EntityStatus;
import com.admitflow.entity.Institution;
import com.admitflow.repository.CourseRepository;
import com.admitflow.repository.InstitutionRepository;
import com.admitflow.security.InstitutionPrincipal;
import com.admitflow.security.RoleCode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Focused automated test verifying multi-tenant course isolation between two institutions.
 * Authenticates requests by placing a test-only {@link InstitutionPrincipal} directly into
 * Spring Security's {@link SecurityContextHolder}, matching {@code CurrentInstitutionProvider}.
 */
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CourseCrossInstitutionIsolationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InstitutionRepository institutionRepository;

    @Autowired
    private CourseRepository courseRepository;

    private Institution institutionA;
    private Institution institutionB;
    private Course courseA;
    private Course courseB;

    @BeforeEach
    void setUp() {
        institutionA = saveInstitution("Institution Alpha", "INST_ALPHA");
        institutionB = saveInstitution("Institution Beta", "INST_BETA");

        courseA = saveCourse(institutionA, "Alpha Physics", "ALPHA_PHY");
        courseB = saveCourse(institutionB, "Beta Chemistry", "BETA_CHM");

        authenticateAsInstitution(institutionA);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        courseRepository.deleteAll();
        institutionRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /api/courses/{institutionBCourseId} returns 404 Not Found for Institution A user")
    void institutionAUserGets404WhenRequestingInstitutionBCourse() throws Exception {
        mockMvc.perform(get("/api/courses/{id}", courseB.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Course not found"))
                .andExpect(content().string(not(containsString("BETA_CHM"))))
                .andExpect(content().string(not(containsString("Beta Chemistry"))));
    }

    @Test
    @DisplayName("GET /api/courses returns only Institution A courses and excludes Institution B courses")
    void institutionAUserListExcludesInstitutionBCourse() throws Exception {
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[*].id", hasItem(courseA.getId().toString())))
                .andExpect(jsonPath("$.data.content[*].id", not(hasItem(courseB.getId().toString()))))
                .andExpect(content().string(not(containsString("BETA_CHM"))))
                .andExpect(content().string(not(containsString("Beta Chemistry"))));
    }

    private void authenticateAsInstitution(Institution institution) {
        InstitutionPrincipal principal = new InstitutionPrincipal(
                UUID.randomUUID(),
                "test-staff-inst-a",
                institution.getId(),
                Set.of(RoleCode.INSTITUTION_ADMIN),
                true
        );
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    private Institution saveInstitution(String name, String code) {
        Institution institution = new Institution();
        institution.setName(name);
        institution.setInstitutionCode(code);
        institution.setStatus(EntityStatus.ACTIVE);
        return institutionRepository.save(institution);
    }

    private Course saveCourse(Institution institution, String name, String code) {
        Course course = new Course();
        course.setInstitution(institution);
        course.setCourseName(name);
        course.setCourseCode(code);
        course.setDescription("Test course for " + name);
        course.setStatus(EntityStatus.ACTIVE);
        return courseRepository.save(course);
    }
}
