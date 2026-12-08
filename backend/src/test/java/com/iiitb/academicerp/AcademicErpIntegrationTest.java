package com.iiitb.academicerp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iiitb.academicerp.dto.CourseRequest;
import com.iiitb.academicerp.dto.CourseRequest.PrerequisiteItem;
import com.iiitb.academicerp.dto.CourseRequest.ScheduleItem;
import com.iiitb.academicerp.entity.*;
import com.iiitb.academicerp.repository.*;
import com.iiitb.academicerp.security.AppUserPrincipal;
import com.iiitb.academicerp.security.JwtService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AcademicErpIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private SpecialisationRepository specialisationRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseScheduleRepository courseScheduleRepository;

    @Autowired
    private JwtService jwtService;

    private String adminToken;
    private String normalEmployeeToken;
    private String externalUserToken;

    private Specialisation aiSpecialisation;
    private Course existingCourse1;
    private Course existingCourse2;

    @BeforeEach
    void setUp() {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            entityManager.createQuery("DELETE FROM CoursePrerequisite").executeUpdate();
            entityManager.createQuery("DELETE FROM SpecialisationCourse").executeUpdate();
            entityManager.createQuery("DELETE FROM CourseSchedule").executeUpdate();
            entityManager.createQuery("DELETE FROM Course").executeUpdate();
            entityManager.createQuery("DELETE FROM Specialisation").executeUpdate();
            entityManager.createQuery("DELETE FROM Employee").executeUpdate();
            entityManager.createQuery("DELETE FROM Department").executeUpdate();

            Department adminDept = new Department(null, "Admin", 25);
            Department cseDept = new Department(null, "CSE", 150);
            entityManager.persist(adminDept);
            entityManager.persist(cseDept);

            employeeRepository.save(new Employee(
                    null, "Pulin", "Mori", "pulin.mori1@gmail.com",
                    "Academic Registrar", "/images/admin.jpg", adminDept
            ));
            employeeRepository.save(new Employee(
                    null, "Pulin", "Faculty", "pulin.mori2@gmail.com",
                    "Assistant Professor", "/images/cse.jpg", cseDept
            ));

            aiSpecialisation = specialisationRepository.save(new Specialisation(
                    null, "SPEC-AIML", "Artificial Intelligence & Machine Learning",
                    "AI and ML specialisation", 2026, 20
            ));

            Course c1 = new Course();
            c1.setCourseCode("CS-501");
            c1.setName("Algorithms and Data Structures");
            c1.setDescription("Core algorithms course");
            c1.setYear(2026);
            c1.setTerm("Term 1");
            c1.setFaculty("Prof. Meenakshi D'Souza");
            c1.setCredits(4);
            c1.setCapacity(180);
            c1.getSchedules().add(new CourseSchedule(c1, "Monday", "09:30 - 11:00", "R-101", "Ramanujan Block"));
            existingCourse1 = courseRepository.save(c1);

            Course c2 = new Course();
            c2.setCourseCode("AI-501");
            c2.setName("Mathematics for Machine Learning");
            c2.setDescription("Math foundations for ML");
            c2.setYear(2026);
            c2.setTerm("Term 1");
            c2.setFaculty("Prof. Jaya Sreevalsan-Nair");
            c2.setCredits(4);
            c2.setCapacity(150);
            existingCourse2 = courseRepository.save(c2);
        });

        AppUserPrincipal adminPrincipal = jwtService.resolveUser("pulin.mori1@gmail.com", "Pulin Mori", null);
        adminToken = jwtService.generateToken(adminPrincipal);

        AppUserPrincipal normalPrincipal = jwtService.resolveUser("pulin.mori2@gmail.com", "Pulin Faculty", null);
        normalEmployeeToken = jwtService.generateToken(normalPrincipal);

        AppUserPrincipal externalPrincipal = jwtService.resolveUser("student@gmail.com", "Student User", null);
        externalUserToken = jwtService.generateToken(externalPrincipal);
    }

    @Test
    @DisplayName("1. Verify all 3 SQL scripts execute cleanly in order")
    void sqlScriptsExecuteInOrderCleanly() throws Exception {
        String jdbcUrl = "jdbc:h2:mem:sql_scripts_verify;MODE=MySQL;NON_KEYWORDS=YEAR,DAY,TIME;DATABASE_TO_UPPER=false";
        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             Statement stmt = conn.createStatement()) {
            executeSqlScript(stmt, "sql/create_academic_erp.sql");
            executeSqlScript(stmt, "sql/alter_academic_erp.sql");
            executeSqlScript(stmt, "sql/insert_academic_erp.sql");

            assertThat(queryCount(stmt, "Departments")).isEqualTo(4);
            assertThat(queryCount(stmt, "Employees")).isEqualTo(4);
            assertThat(queryCount(stmt, "Specialisation")).isEqualTo(4);
            assertThat(queryCount(stmt, "Courses")).isEqualTo(4);
            assertThat(queryCount(stmt, "Course_Schedule")).isEqualTo(8);
            assertThat(queryCount(stmt, "Specialisation_Course")).isEqualTo(4);
            assertThat(queryCount(stmt, "Course_Prerequisite")).isEqualTo(2);
        }
    }

    @Test
    @DisplayName("2. Unauthenticated or tampered JWT requests return 401 Unauthorized JSON")
    void unauthenticatedAndTamperedTokensReturn401() throws Exception {
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer tampered.jwt.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("3. RBAC: Admin gets ROLE_ADMIN; non-admin & external users get ROLE_USER and 403 on write/delete")
    void rbacEnforcedOnCreateAndDelete() throws Exception {
        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ROLE_ADMIN"))
                .andExpect(jsonPath("$.admin").value(true));

        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + normalEmployeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ROLE_USER"))
                .andExpect(jsonPath("$.admin").value(false));

        CourseRequest validRequest = buildValidCourseRequest();

        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + normalEmployeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(delete("/api/courses/" + existingCourse2.getCourseId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + externalUserToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("4. Happy Path: Admin creates course atomically across all 4 tables")
    void adminCreatesCourseSuccessfully() throws Exception {
        long initialCourses = courseRepository.count();
        long initialSchedules = courseScheduleRepository.count();

        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildValidCourseRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseCode").value("AI-602"))
                .andExpect(jsonPath("$.schedules", hasSize(2)))
                .andExpect(jsonPath("$.specialisations", hasSize(1)))
                .andExpect(jsonPath("$.prerequisites", hasSize(2)));

        assertThat(courseRepository.count()).isEqualTo(initialCourses + 1);
        assertThat(courseScheduleRepository.count()).isEqualTo(initialSchedules + 2);
    }

    @Test
    @DisplayName("5. Delete Course: Admin deletes independent course (200), gets 404 on missing, and 409 if used as prerequisite")
    void adminDeleteCourseHandlesAllCases() throws Exception {
        // Create AI-602 which depends on existingCourse1 (CS-501) and existingCourse2 (AI-501)
        String createdJson = mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildValidCourseRequest())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long newCourseId = objectMapper.readTree(createdJson).get("courseId").asLong();

        // Trying to delete CS-501 while AI-602 requires it -> 409 Conflict
        mockMvc.perform(delete("/api/courses/" + existingCourse1.getCourseId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message", containsString("AI-602")));

        // Deleting AI-602 succeeds (200 OK) and cascades cleanup of its schedules & prereq links
        mockMvc.perform(delete("/api/courses/" + newCourseId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("deleted")));

        // Now CS-501 is no longer required by any course, or deleting already-deleted AI-602 returns 404 Not Found
        mockMvc.perform(delete("/api/courses/" + newCourseId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("6. Validation & Exception Flows: 409 duplicate code, 400 invalid fields/schedule clash, 404 missing IDs")
    void validationAndConflictErrorsReturnProperStatusCodes() throws Exception {
        // 409 Duplicate course_code
        CourseRequest dupCode = new CourseRequest(
                "cs-501", "Dup Course", null, 2026, "Term 1", "Prof. X", 4, 60,
                List.of(new ScheduleItem("Saturday", "09:30 - 11:00", "R-301", "Ramanujan Block")), null, List.of()
        );
        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dupCode)))
                .andExpect(status().isConflict());

        // 400 Bean Validation (blank code, negative credits, empty schedules)
        CourseRequest invalid = new CourseRequest("", "", null, 2026, "Term 1", "Prof. X", -4, 0, List.of(), null, List.of());
        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.credits").exists());

        // 400 Room conflict with CS-501 (Monday, 09:30 - 11:00, R-101, Ramanujan Block)
        CourseRequest roomConflict = new CourseRequest(
                "CS-777", "Conflict Test", null, 2026, "Term 1", "Prof. Z", 4, 60,
                List.of(new ScheduleItem("Monday", "09:30 - 11:00", "R-101", "Ramanujan Block")), null, List.of()
        );
        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(roomConflict)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Room R-101")));

        // 404 Non-existent specialisationId
        CourseRequest missingSpec = new CourseRequest(
                "CS-778", "Missing Spec", null, 2026, "Term 1", "Prof. Z", 4, 60,
                List.of(new ScheduleItem("Saturday", "09:30 - 11:00", "R-301", "Ramanujan Block")), 99999L, List.of()
        );
        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(missingSpec)))
                .andExpect(status().isNotFound());
    }

    private CourseRequest buildValidCourseRequest() {
        return new CourseRequest(
                "ai-602",
                "Deep Learning Systems",
                "Hardware-aware deep learning training and inference.",
                2026,
                "Term 1",
                "Prof. Dinesh Babu Jayagopi",
                4,
                120,
                List.of(
                        new ScheduleItem("Tuesday", "11:15 - 12:45", "A-202", "Aryabhatta Block"),
                        new ScheduleItem("Thursday", "11:15 - 12:45", "A-202", "Aryabhatta Block")
                ),
                aiSpecialisation.getSpecialisationId(),
                List.of(
                        new PrerequisiteItem(existingCourse1.getCourseId(), "Data structures foundation"),
                        new PrerequisiteItem(existingCourse2.getCourseId(), "Linear algebra foundation")
                )
        );
    }

    private void executeSqlScript(Statement stmt, String classpathLocation) throws Exception {
        String rawSql = new ClassPathResource(classpathLocation).getContentAsString(StandardCharsets.UTF_8);
        String cleaned = rawSql.replaceAll("(?m)^--.*$", "");
        for (String statement : cleaned.split(";")) {
            String trimmed = statement.trim();
            if (trimmed.isEmpty()) continue;
            String upper = trimmed.toUpperCase();
            if (upper.startsWith("CREATE DATABASE") || upper.startsWith("USE ")) continue;
            stmt.execute(trimmed);
        }
    }

    private int queryCount(Statement stmt, String tableName) throws Exception {
        try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
