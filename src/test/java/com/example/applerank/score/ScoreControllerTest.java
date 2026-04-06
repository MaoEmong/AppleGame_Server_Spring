package com.example.applerank.score;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ScoreControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ScoreRepository scoreRepository;

	@BeforeEach
	void setUp() {
		scoreRepository.deleteAll();
	}

	@Test
	void createScoreStoresIpAndScore() throws Exception {
		mockMvc.perform(post("/api/scores")
				.contentType(MediaType.APPLICATION_JSON)
				.header("X-Forwarded-For", "203.0.113.9")
				.content("""
					{
					  "score": 120
					}
					"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.score", is(120)))
			.andExpect(jsonPath("$.ip", is("203.0.113.9")));
	}

	@Test
	void rankingsAreReturnedInScoreDescendingOrder() throws Exception {
		scoreRepository.save(new Score("203.0.113.10", 80));
		scoreRepository.save(new Score("203.0.113.11", 150));
		scoreRepository.save(new Score("203.0.113.12", 120));

		mockMvc.perform(get("/api/scores/rankings").param("limit", "2"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.rankings", hasSize(2)))
			.andExpect(jsonPath("$.rankings[0].rank", is(1)))
			.andExpect(jsonPath("$.rankings[0].score", is(150)))
			.andExpect(jsonPath("$.rankings[1].rank", is(2)))
			.andExpect(jsonPath("$.rankings[1].score", is(120)));
	}

	@Test
	void higherScoreUpdatesExistingIpRecord() throws Exception {
		mockMvc.perform(post("/api/scores")
				.contentType(MediaType.APPLICATION_JSON)
				.header("X-Forwarded-For", "203.0.113.9")
				.content("""
					{
					  "score": 120
					}
					"""))
			.andExpect(status().isCreated());

		mockMvc.perform(post("/api/scores")
				.contentType(MediaType.APPLICATION_JSON)
				.header("X-Forwarded-For", "203.0.113.9")
				.content("""
					{
					  "score": 180
					}
					"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.score", is(180)))
			.andExpect(jsonPath("$.ip", is("203.0.113.9")));

		assertEquals(1, scoreRepository.count());
		assertEquals(180, scoreRepository.findByIp("203.0.113.9").orElseThrow().getScore());
	}

	@Test
	void lowerScoreDoesNotReplaceExistingBestScore() throws Exception {
		scoreRepository.save(new Score("203.0.113.9", 180));

		mockMvc.perform(post("/api/scores")
				.contentType(MediaType.APPLICATION_JSON)
				.header("X-Forwarded-For", "203.0.113.9")
				.content("""
					{
					  "score": 120
					}
					"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.score", is(180)))
			.andExpect(jsonPath("$.ip", is("203.0.113.9")));

		assertEquals(1, scoreRepository.count());
		assertEquals(180, scoreRepository.findByIp("203.0.113.9").orElseThrow().getScore());
	}
}
