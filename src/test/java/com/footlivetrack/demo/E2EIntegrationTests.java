package com.footlivetrack.demo;

import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class E2EIntegrationTests {

    @DynamicPropertySource
    static void registerDbProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", 
            () -> "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.jpa.database-platform", 
            () -> "org.hibernate.dialect.H2Dialect");
    }

    @LocalServerPort
    private int port;

    private RestTemplate rest;
    private String baseUrl;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        rest = new RestTemplate();
        baseUrl = "http://localhost:" + port;
        userRepository.deleteAll();
    }

    /**
     * Full user flow: register -> verify -> login -> access protected endpoint (/users/me)
     */
    @Test
    void userRegistrationVerificationLoginFlow() {
        // 1. Register
        Map<String, String> req = Map.of(
                "firstName", "Alice",
                "lastName", "Smith",
                "email", "alice@example.com",
                "password", "secret123"
        );
        ResponseEntity<String> regRes = rest.postForEntity(
                baseUrl + "/users/register", req, String.class);
        assertThat(regRes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(regRes.getBody()).contains("User registered successfully");

        // 2. Fetch verification token from DB
        UserEntity user = userRepository.findByEmail("alice@example.com").orElseThrow();
        String token = user.getVerificationToken();
        assertThat(token).isNotNull();

        // 3. Verify
        ResponseEntity<String> verRes = rest.getForEntity(
                baseUrl + "/users/verify/" + token, String.class);
        assertThat(verRes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(verRes.getBody()).contains("User verified successfully");

        // 4. Login
        Map<String, String> loginReq = Map.of(
                "email", "alice@example.com",
                "password", "secret123"
        );
        ResponseEntity<Map<String, String>> loginRes = rest.exchange(
                baseUrl + "/users/login",
                HttpMethod.POST,
                new HttpEntity<>(loginReq),
                new ParameterizedTypeReference<>() {});
        assertThat(loginRes.getStatusCode()).isEqualTo(HttpStatus.OK);
        String jwt = loginRes.getBody().get("token");
        assertThat(jwt).isNotBlank();

        // 5. Access protected '/users/me'
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwt);
        ResponseEntity<Map<String, Object>> response = rest.exchange(
                baseUrl + "/users/me",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                new ParameterizedTypeReference<>() {});
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().get("email")).isEqualTo("alice@example.com");
    }

    /**
     * E2E for match lifecycle: create, get all, get by id, update, delete
     */
    @Test
    void matchCrudFlow() {
        // Precondition: register+verify+login to get JWT
        userRegistrationVerificationLoginFlow();
        // perform login again to get fresh JWT
        Map<String, String> loginReq = Map.of("email","alice@example.com","password","secret123");
        String jwt = rest.postForEntity(baseUrl + "/users/login", loginReq, Map.class)
                .getBody().get("token").toString();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwt);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 1. Create a match
        Map<String, Object> matchReq = Map.of(
                "homeTeam", "TeamA",
                "awayTeam", "TeamB",
                "matchTime", LocalDateTime.now().plusDays(1).toString(),
                "imageUrl", "http://img",
                "league", "L1",
                "oddsHome", 1.5,
                "oddsDraw", 2.0,
                "oddsAway", 3.0
        );
        ResponseEntity<Map<String, Object>> createRes = rest.exchange(
                baseUrl + "/api/matches",
                HttpMethod.POST,
                new HttpEntity<>(matchReq, headers),
                new ParameterizedTypeReference<Map<String, Object>>() {});
        assertThat(createRes.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Integer id = (Integer) createRes.getBody().get("id");
        assertThat(id).isPositive();

        // 2. Get all matches
        ResponseEntity<List<Map<String, Object>>> allRes = rest.exchange(
                baseUrl + "/api/matches",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        assertThat(allRes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(allRes.getBody()).anyMatch(m -> m.get("id").equals(id));

        // 3. Get by id
        ResponseEntity<Map<String, Object>> getRes = rest.exchange(
                baseUrl + "/api/matches/" + id,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                new ParameterizedTypeReference<Map<String, Object>>() {});
        assertThat(getRes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getRes.getBody().get("homeTeam")).isEqualTo("TeamA");

        // 4. Update match scores
        Map<String, Object> updateReq = Map.of(
                "homeTeam", "TeamA",
                "awayTeam", "TeamB",
                "matchTime", LocalDateTime.now().plusDays(1).toString(),
                "imageUrl", "http://img",
                "league", "L1",
                "oddsHome", 1.5,
                "oddsDraw", 2.0,
                "oddsAway", 3.0
        );
        ResponseEntity<Map<String, Object>> updateRes = rest.exchange(
                baseUrl + "/api/matches/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateReq, headers),
                new ParameterizedTypeReference<Map<String, Object>>() {});
        assertThat(updateRes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updateRes.getBody().get("homeScore")).isEqualTo(0);

        // 5. Delete
        ResponseEntity<Void> delRes = rest.exchange(
                baseUrl + "/api/matches/" + id,
                HttpMethod.DELETE,
                new HttpEntity<>(headers),
                Void.class);
        assertThat(delRes.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}
