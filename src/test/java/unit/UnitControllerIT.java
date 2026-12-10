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

    @Autowired private MockMvc mockMvc;
    @Autowired private UnitRepository unitRepository;

    @BeforeEach
    void clean() {
        unitRepository.deleteAll();
    }

    @Test
    void createUnit_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"TestUnit","status":"ASSEMBLED"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("TestUnit"));
    }

    @Test
    void createUnit_blankName_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","status":"ASSEMBLED"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    void getUnit_returns200() throws Exception {
        var unit = new Unit();
        unit.setName("GetTestUnit");
        unit.setStatus(UnitStatus.PRIMED);
        unit = unitRepository.save(unit);

        mockMvc.perform(get("/api/v1/units/{id}", unit.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("GetTestUnit"));
    }

    @Test
    void getAll_filterByStatus_returnsOnlyMatching() throws Exception {
        var unit = new Unit();
        unit.setName("TestUnitOnSprues");
        unit.setStatus(UnitStatus.ON_SPRUES);
        unitRepository.save(unit);

        mockMvc.perform(get("/api/v1/units").param("status", "ON_SPRUES"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("TestUnitOnSprues"));
    }

    @Test
    void updateStatus_changesStatus() throws Exception {
        var unit = new Unit();
        unit.setName("StatusTest");
        unit.setStatus(UnitStatus.ASSEMBLED);
        unit = unitRepository.save(unit);

        mockMvc.perform(patch("/api/v1/units/{id}/status", unit.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"FULLY_PAINTED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FULLY_PAINTED"));
    }

    @Test
    void deleteUnit_returns204() throws Exception {
        var unit = new Unit();
        unit.setName("DeletingTestUnit");
        unit.setStatus(UnitStatus.ASSEMBLED);
        unit = unitRepository.save(unit);

        mockMvc.perform(delete("/api/v1/units/{id}", unit.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void getUnit_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/units/{id}", 9999))
                .andExpect(status().isNotFound());
    }

    @Test
    void uploadPhoto_returnsPhotoUrl() throws Exception {
        var unit = new Unit();
        unit.setName("PhotoTest");
        unit.setStatus(UnitStatus.ASSEMBLED);
        unit = unitRepository.save(unit);

        var file = new MockMultipartFile("file", "testphoto.jpg", "image/jpeg", new byte[]{1, 2, 3});

        mockMvc.perform(multipart("/api/v1/units/{id}/photo", unit.getId()).file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.photoUrl").isNotEmpty());
    }

}