package com.admitflow;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AdmitFlowApplicationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void contextLoadsAndHealthEndpointsReturnUp() {
        ResponseEntity<String> apiHealth = restTemplate.getForEntity("/api/health", String.class);
        assertThat(apiHealth.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(apiHealth.getBody()).contains("\"status\":\"UP\"");
        assertThat(apiHealth.getBody()).contains("\"application\":\"AdmitFlow\"");

        ResponseEntity<String> actuatorHealth = restTemplate.getForEntity("/actuator/health", String.class);
        assertThat(actuatorHealth.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(actuatorHealth.getBody()).contains("\"status\":\"UP\"");
    }

    @Test
    void protectedEndpointRejectsUnauthenticatedRequests() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/courses", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).contains("\"success\":false");
    }
}
