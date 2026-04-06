package com.example.applerank.score;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {

	private final ScoreService scoreService;

	public ScoreController(ScoreService scoreService) {
		this.scoreService = scoreService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ScoreResponse createScore(@Valid @RequestBody ScoreCreateRequest request, HttpServletRequest httpRequest) {
		return scoreService.saveScore(extractClientIp(httpRequest), request.score());
	}

	@GetMapping("/rankings")
	public RankingResponse getRankings(@RequestParam(defaultValue = "10") int limit) {
		return scoreService.getRankings(limit);
	}

	private String extractClientIp(HttpServletRequest request) {
		String forwardedFor = request.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.isBlank()) {
			return forwardedFor.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}
}
