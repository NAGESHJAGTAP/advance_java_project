package com.project;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProjectApplicationTests {

	@LocalServerPort
	private int port;

	@Autowired
	private TestRestTemplate restTemplate;

	@Test
	void contextLoads() {
	}

	@Test
	void shouldRegisterAndUpdateUser() {
		ResponseEntity<String> registration = restTemplate.postForEntity(apiUrl("/auth/register"),
				jsonEntity("""
						{
						  "name": "Alice",
						  "email": "alice@example.com",
						  "password": "secret"
						}
						"""), String.class);

		assertThat(registration.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(JsonPath.read(registration.getBody(), "$.name").toString()).isEqualTo("Alice");

		String userId = JsonPath.read(registration.getBody(), "$.id");

		ResponseEntity<String> update = restTemplate.exchange(apiUrl("/auth/users/" + userId), HttpMethod.PUT,
				jsonEntity("""
						{
						  "name": "Alice Updated",
						  "email": "alice.updated@example.com",
						  "password": "secret-2"
						}
						"""), String.class);

		assertThat(update.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(JsonPath.read(update.getBody(), "$.name").toString()).isEqualTo("Alice Updated");
		assertThat(JsonPath.read(update.getBody(), "$.email").toString()).isEqualTo("alice.updated@example.com");

		ResponseEntity<String> fetched = restTemplate.getForEntity(apiUrl("/auth/users/" + userId), String.class);
		assertThat(fetched.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(JsonPath.read(fetched.getBody(), "$.name").toString()).isEqualTo("Alice Updated");

		ResponseEntity<Void> deleted = restTemplate.exchange(apiUrl("/auth/users/" + userId), HttpMethod.DELETE,
				HttpEntity.EMPTY, Void.class);
		assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
	}

	@Test
	void shouldBlockRequestsAfterRateLimitIsExceeded() {
		ResponseEntity<String> registration = restTemplate.postForEntity(apiUrl("/auth/register"),
				jsonEntity("""
						{
						  "name": "Rate User",
						  "email": "rate-user@example.com",
						  "password": "secret"
						}
						"""), String.class);

		assertThat(registration.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		String userId = JsonPath.read(registration.getBody(), "$.id");
		String apiKey = JsonPath.read(registration.getBody(), "$.apiKey");

		ResponseEntity<String> createdRule = restTemplate.postForEntity(apiUrl("/rate-limit"),
				jsonEntity("""
						{
						  "userId": "%s",
						  "endpoint": "/analytics/**",
						  "limitCount": 2,
						  "timeWindow": 60
						}
						""".formatted(userId)), String.class);

		assertThat(createdRule.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(JsonPath.read(createdRule.getBody(), "$.limitCount").toString()).isEqualTo("2");

		HttpHeaders headers = new HttpHeaders();
		headers.set("X-API-Key", apiKey);

		ResponseEntity<String> first = restTemplate.exchange(apiUrl("/analytics/summary"), HttpMethod.GET,
				new HttpEntity<>(headers), String.class);
		ResponseEntity<String> second = restTemplate.exchange(apiUrl("/analytics/summary"), HttpMethod.GET,
				new HttpEntity<>(headers), String.class);
		ResponseEntity<String> third = restTemplate.exchange(apiUrl("/analytics/summary"), HttpMethod.GET,
				new HttpEntity<>(headers), String.class);

		assertThat(first.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(second.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(third.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
		assertThat(JsonPath.read(third.getBody(), "$.error").toString()).isEqualTo("Rate limit exceeded");
	}

	private HttpEntity<String> jsonEntity(String body) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		return new HttpEntity<>(body, headers);
	}

	private String apiUrl(String path) {
		return "http://localhost:" + port + path;
	}
}
