package com.admitflow;

import com.admitflow.dto.request.BatchRequest;
import com.admitflow.dto.request.CourseRequest;
import com.admitflow.dto.request.InstitutionRequest;
import com.admitflow.dto.request.StaffRoleRequest;
import com.admitflow.security.InstitutionPrincipal;
import com.admitflow.security.RoleCode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end PostgreSQL integration and tenant-isolation security tests covering Flyway V1-V3,
 * composite FK safeguards, RBAC, inactive entities, and cross-institution 404 isolation.
 *
 * <p>Uses Testcontainers PostgreSQL automatically when Docker is available. Otherwise connects
 * to the external PostgreSQL test database specified via {@code TEST_DB_URL}, {@code TEST_DB_USERNAME},
 * and {@code TEST_DB_PASSWORD} environment variables.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class MultiTenantSecurityIntegrationTest {

    private static PostgreSQLContainer<?> postgresContainer;
    private static String jdbcUrl;
    private static String username;
    private static String password;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void registerDatabaseProperties(DynamicPropertyRegistry registry) {
        String externalUrl = System.getenv("TEST_DB_URL");
        if (externalUrl != null && !externalUrl.isBlank()) {
            jdbcUrl = externalUrl;
            username = System.getenv().getOrDefault("TEST_DB_USERNAME", "postgres");
            password = System.getenv().getOrDefault("TEST_DB_PASSWORD", "");
        } else if (DockerClientFactory.instance().isDockerAvailable()) {
            postgresContainer = new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("admitflow_test")
                    .withUsername("test_user")
                    .withPassword("test_pass");
            postgresContainer.start();
            jdbcUrl = postgresContainer.getJdbcUrl();
            username = postgresContainer.getUsername();
            password = postgresContainer.getPassword();
        } else {
            throw new IllegalStateException(
                    "No Docker daemon or TEST_DB_URL configured for PostgreSQL integration tests");
        }

        registry.add("spring.datasource.url", () -> jdbcUrl);
        registry.add("spring.datasource.username", () -> username);
        registry.add("spring.datasource.password", () -> password);
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("spring.flyway.clean-disabled", () -> "true");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    private InstitutionPrincipal platformAdmin() {
        return new InstitutionPrincipal(UUID.randomUUID(), "platform-admin", null,
                Set.of(RoleCode.PLATFORM_ADMIN), true);
    }

    private InstitutionPrincipal institutionUser(UUID institutionId, String roleCode) {
        return new InstitutionPrincipal(UUID.randomUUID(), roleCode.toLowerCase() + "-user",
                institutionId, Set.of(roleCode), true);
    }

    private UUID createInstitution(String suffix) throws Exception {
        InstitutionRequest req = new InstitutionRequest(
                "Institution " + suffix,
                "INST_" + suffix.toUpperCase(),
                suffix.toLowerCase() + "@example.edu",
                "9000000001",
                "Test Address " + suffix
        );
        MvcResult result = mockMvc.perform(post("/api/institutions")
                        .with(user(platformAdmin()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return UUID.fromString(root.path("data").path("id").asText());
    }

    private UUID createCourse(InstitutionPrincipal actor, UUID spoofInstitutionId, String code) throws Exception {
        CourseRequest req = new CourseRequest(spoofInstitutionId, "Course " + code, code, "Desc " + code);
        MvcResult result = mockMvc.perform(post("/api/courses")
                        .with(user(actor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("id").asText());
    }

    private UUID createBatch(InstitutionPrincipal actor, UUID courseId, String name) throws Exception {
        BatchRequest req = new BatchRequest(
                null,
                courseId,
                name,
                "2026-2027",
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2027, 4, 30),
                40
        );
        MvcResult result = mockMvc.perform(post("/api/batches")
                        .with(user(actor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("id").asText());
    }

    private UUID createRole(InstitutionPrincipal actor, String code) throws Exception {
        StaffRoleRequest req = new StaffRoleRequest(null, "Role " + code, code, "Role description");
        MvcResult result = mockMvc.perform(post("/api/staff-roles")
                        .with(user(actor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("id").asText());
    }

    @Test
    @DisplayName("TEST 1 & 2: Flyway V1-V3 ran and created all required tables")
    void flywayMigrationsAndSchemaTablesExist() {
        List<String> versions = jdbcTemplate.queryForList(
                "SELECT version FROM flyway_schema_history WHERE success = true AND version IS NOT NULL ORDER BY installed_rank",
                String.class);
        assertThat(versions).contains("1", "2", "3");

        List<String> tables = jdbcTemplate.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'",
                String.class);
        assertThat(tables).contains("institutions", "courses", "batches", "staff_roles");
    }

    @Test
    @DisplayName("TEST 3-10: Strict cross-institution isolation (404 on cross-tenant access and scoped lists)")
    void crossInstitutionIsolationAcrossCoursesBatchesAndRoles() throws Exception {
        String tag = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        UUID instA = createInstitution("A_" + tag);
        UUID instB = createInstitution("B_" + tag);

        InstitutionPrincipal adminA = institutionUser(instA, RoleCode.INSTITUTION_ADMIN);
        InstitutionPrincipal adminB = institutionUser(instB, RoleCode.INSTITUTION_ADMIN);

        UUID courseA = createCourse(adminA, null, "PCM_" + tag);
        UUID courseB = createCourse(adminB, null, "PCB_" + tag);
        UUID batchA = createBatch(adminA, courseA, "Batch-A-" + tag);
        UUID batchB = createBatch(adminB, courseB, "Batch-B-" + tag);
        UUID roleA = createRole(adminA, "ADMISSION_OFFICER");
        UUID roleB = createRole(adminB, "ADMISSION_OFFICER");

        // TEST 3 & 4: Own course access succeeds
        mockMvc.perform(get("/api/courses/" + courseA).with(user(adminA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(courseA.toString()));
        mockMvc.perform(get("/api/courses/" + courseB).with(user(adminB)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(courseB.toString()));

        // TEST 5: Institution A cannot retrieve Institution B's course (404)
        mockMvc.perform(get("/api/courses/" + courseB).with(user(adminA)))
                .andExpect(status().isNotFound());

        // TEST 6: Institution A cannot update Institution B's course (404)
        CourseRequest updateReq = new CourseRequest(null, "Tampered", "TAMP_" + tag, "desc");
        mockMvc.perform(put("/api/courses/" + courseB)
                        .with(user(adminA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isNotFound());

        // TEST 7: Institution A cannot delete Institution B's course (404)
        mockMvc.perform(delete("/api/courses/" + courseB).with(user(adminA)))
                .andExpect(status().isNotFound());

        // TEST 8: Institution A cannot retrieve Institution B's batch (404)
        mockMvc.perform(get("/api/batches/" + batchB).with(user(adminA)))
                .andExpect(status().isNotFound());

        // TEST 9: Institution A cannot retrieve Institution B's staff role (404)
        mockMvc.perform(get("/api/staff-roles/" + roleB).with(user(adminA)))
                .andExpect(status().isNotFound());

        // Cross-tenant institution detail returns 404
        mockMvc.perform(get("/api/institutions/" + instB).with(user(adminA)))
                .andExpect(status().isNotFound());

        // TEST 10: List endpoints only return the caller's own institution records
        mockMvc.perform(get("/api/courses").with(user(adminA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value(courseA.toString()));

        mockMvc.perform(get("/api/batches").with(user(adminA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value(batchA.toString()));

        mockMvc.perform(get("/api/staff-roles").with(user(adminA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value(roleA.toString()));
    }

    @Test
    @DisplayName("TEST 11: Spoofing institutionId in request body is rejected with 403")
    void spoofingInstitutionIdCannotBypassTenantIsolation() throws Exception {
        String tag = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        UUID instA = createInstitution("SPOOF_A_" + tag);
        UUID instB = createInstitution("SPOOF_B_" + tag);
        InstitutionPrincipal adminA = institutionUser(instA, RoleCode.INSTITUTION_ADMIN);

        CourseRequest spoofed = new CourseRequest(instB, "Spoofed Course", "SPF_" + tag, "desc");
        mockMvc.perform(post("/api/courses")
                        .with(user(adminA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(spoofed)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("TEST 12: Inactive institutions, inactive roles, and unauthorized roles are blocked")
    void inactiveInstitutionInactiveRoleAndRbacEnforced() throws Exception {
        String tag = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        UUID instId = createInstitution("INACT_" + tag);
        InstitutionPrincipal admin = institutionUser(instId, RoleCode.INSTITUTION_ADMIN);
        InstitutionPrincipal viewer = institutionUser(instId, RoleCode.VIEWER);

        // VIEWER cannot create a course (403)
        CourseRequest req = new CourseRequest(null, "Blocked", "BLK_" + tag, "desc");
        mockMvc.perform(post("/api/courses")
                        .with(user(viewer))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());

        // Deactivate VIEWER role definition -> even read access by VIEWER is denied (403)
        UUID viewerRoleId = createRole(admin, RoleCode.VIEWER);
        mockMvc.perform(patch("/api/staff-roles/" + viewerRoleId + "/deactivate").with(user(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));
        mockMvc.perform(get("/api/courses").with(user(viewer)))
                .andExpect(status().isForbidden());

        // Deactivate institution -> institution admin access is denied (403)
        mockMvc.perform(patch("/api/institutions/" + instId + "/deactivate").with(user(platformAdmin())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));
        mockMvc.perform(get("/api/courses").with(user(admin)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("TEST 13: Cross-institution FK rejected by both API (404) and PostgreSQL composite FK")
    void invalidForeignKeyRejectedAtApiAndDatabaseLevels() throws Exception {
        String tag = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        UUID instA = createInstitution("FK_A_" + tag);
        UUID instB = createInstitution("FK_B_" + tag);
        InstitutionPrincipal adminA = institutionUser(instA, RoleCode.INSTITUTION_ADMIN);
        InstitutionPrincipal adminB = institutionUser(instB, RoleCode.INSTITUTION_ADMIN);
        UUID courseB = createCourse(adminB, null, "FKB_" + tag);

        // API layer rejects linking Inst A batch to Inst B course with 404
        BatchRequest crossTenantBatch = new BatchRequest(
                null, courseB, "CrossBatch", "2026-2027",
                LocalDate.of(2026, 6, 1), LocalDate.of(2027, 4, 30), 30);
        mockMvc.perform(post("/api/batches")
                        .with(user(adminA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(crossTenantBatch)))
                .andExpect(status().isNotFound());

        // Direct PostgreSQL insert violating composite FK (course_id, institution_id) MUST fail
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO batches (id, institution_id, course_id, batch_name, academic_year, start_date, end_date, intake_capacity, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), instA, courseB, "IllegalDirect", "2026-2027",
                LocalDate.of(2026, 6, 1), LocalDate.of(2027, 4, 30), 30, "ACTIVE"
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("TEST 14 & 15: Duplicate institution codes return 409; invalid data returns 400")
    void duplicateCodeAndValidationErrors() throws Exception {
        String tag = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String code = "DUP_" + tag;
        InstitutionRequest req = new InstitutionRequest("First", code, "a@b.edu", "1234567", "Addr");
        mockMvc.perform(post("/api/institutions")
                        .with(user(platformAdmin()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());

        // Duplicate (different case) -> 409 CONFLICT
        InstitutionRequest dup = new InstitutionRequest("Second", code.toLowerCase(), "c@d.edu", "1234567", "Addr");
        mockMvc.perform(post("/api/institutions")
                        .with(user(platformAdmin()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dup)))
                .andExpect(status().isConflict());

        // Invalid request body -> 400 BAD REQUEST
        InstitutionRequest invalid = new InstitutionRequest("", "bad code!", "not-an-email", null, null);
        mockMvc.perform(post("/api/institutions")
                        .with(user(platformAdmin()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.institutionCode").exists())
                .andExpect(jsonPath("$.errors.email").exists());

        // Invalid UUID path variable -> 400 BAD REQUEST
        UUID instId = createInstitution("VAL_" + tag);
        mockMvc.perform(get("/api/courses/not-a-uuid").with(user(institutionUser(instId, RoleCode.INSTITUTION_ADMIN))))
                .andExpect(status().isBadRequest());

        // Invalid batch date range (endDate < startDate) -> 400 BAD REQUEST
        InstitutionPrincipal admin = institutionUser(instId, RoleCode.INSTITUTION_ADMIN);
        UUID courseId = createCourse(admin, null, "VALC_" + tag);
        BatchRequest badDates = new BatchRequest(
                null, courseId, "BadDates", "2026-2027",
                LocalDate.of(2027, 5, 1), LocalDate.of(2026, 5, 1), 25);
        mockMvc.perform(post("/api/batches")
                        .with(user(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badDates)))
                .andExpect(status().isBadRequest());
    }
}
