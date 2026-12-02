package unit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import painttracker.common.UnitStatus;
import painttracker.unit.Unit;
import painttracker.unit.UnitRepository;

import java.time.Duration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = painttracker.PaintTrackerApp.class)
@AutoConfigureMockMvc
@Testcontainers
class UnitControllerIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withEnv("POSTGRES_INITDB_ARGS", "--no-sync")
            .withStartupTimeout(Duration.ofMinutes(5));

    @Container
    static GenericContainer<?> storage = new GenericContainer<>(
            DockerImageName.parse("chrislusf/seaweedfs:4.46"))
            .withCommand("mini", "-dir=/data")
            .withExposedPorts(8333)
            .withEnv("AWS_ACCESS_KEY_ID", "painttracker")
            .withEnv("AWS_SECRET_ACCESS_KEY", "painttracker-secret")
            .withEnv("S3_BUCKET", "painttracker");

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("storage.endpoint",
                () -> "http://" + storage.getHost() + ":" + storage.getMappedPort(8333));
        registry.add("storage.access-key", () -> "painttracker");
        registry.add("storage.secret-key", () -> "painttracker-secret");
        registry.add("storage.bucket", () -> "painttracker");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UnitRepository unitRepository;

    @BeforeEach
    void clean() {
        unitRepository.deleteAll();
    }

    @Test
    void create_thenGetById_shouldReturnUnit() throws Exception {
        var body = """
                {"name":"TestUnit","status":"ASSEMBLED"}
                """;

        var result = mockMvc.perform(post("/api/v1/units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("TestUnit"))
                .andExpect(jsonPath("$.status").value("ASSEMBLED"))
                .andReturn();

        String location = result.getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("TestUnit"));
    }

    @Test
    void create_withBlankName_shouldReturn400() throws Exception {
        var body = """
                {"name":"","status":"ASSEMBLED"}
                """;

        mockMvc.perform(post("/api/v1/units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    void updateStatus_shouldChangeStatus() throws Exception {
        var unit = new Unit();
        unit.setName("TestUnitChangeStatus");
        unit.setStatus(UnitStatus.ASSEMBLED);
        unit = unitRepository.save(unit);

        var body = """
                {"status":"FULLY_PAINTED"}
                """;

        mockMvc.perform(patch("/api/v1/units/{id}/status", unit.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FULLY_PAINTED"));
    }

    @Test
    void getById_whenMissing_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/units/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void stats_shouldReturnAllStatuses() throws Exception {
        mockMvc.perform(get("/api/v1/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.byStatus.ON_SPRUES").exists())
                .andExpect(jsonPath("$.byStatus.ASSEMBLED").exists())
                .andExpect(jsonPath("$.byStatus.PRIMED").exists())
                .andExpect(jsonPath("$.byStatus.PAINTING_STARTED").exists())
                .andExpect(jsonPath("$.byStatus.FULLY_PAINTED").exists());
    }

    @Test
    void filterByStatus_shouldReturnOnlyMatchingUnits() throws Exception {
        var unit = new Unit();
        unit.setName("TestUnitOnSprues");
        unit.setStatus(UnitStatus.ON_SPRUES);
        unit = unitRepository.save(unit);

        mockMvc.perform(get("/api/v1/units").param("status", "ON_SPRUES"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("TestUnitOnSprues"))
                .andExpect(jsonPath("$.content[0].status").value("ON_SPRUES"));
    }

    @Test
    void invalidStatusInQuery_shouldReturn400() throws Exception {
        mockMvc.perform(get("/api/v1/units").param("status", "NOT_A_STATUS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Некорректное значение параметра: status"));
    }

    @Test
    void uploadPhoto_shouldReturn200AndPhotoUrl() throws Exception {
        var unit = new Unit();
        unit.setName("TestUnitUploadPhoto");
        unit.setStatus(UnitStatus.ASSEMBLED);
        unit = unitRepository.save(unit);

        var file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[]{1,2,3});

        mockMvc.perform(multipart("/api/v1/units/{id}/photo", unit.getId())
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.photoUrl").isNotEmpty());
    }

}