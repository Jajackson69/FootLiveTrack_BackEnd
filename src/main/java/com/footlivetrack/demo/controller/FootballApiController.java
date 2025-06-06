package com.footlivetrack.demo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Controller for Football API integration
 * Acts as a proxy for API-Football endpoints
 */
@RestController
@RequestMapping("/api/football")
public class FootballApiController {

    @Value("${football.api.key:4f31d7af46c9ce81faa1c3ab3f622ec1}")
    private String apiKey;

    @Value("${football.api.base-url:https://v3.football.api-sports.io}")
    private String apiBaseUrl;

    private final RestTemplate restTemplate;

    public FootballApiController() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Helper method to create headers with API key
     * 
     * @return HttpHeaders with API key
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("x-apisports-key", apiKey);
        return headers;
    }
    
    /**
     * Get teams based on various filter parameters
     * 
     * @param id Team ID
     * @param name Team name
     * @param league League ID
     * @param season Season year (YYYY)
     * @param country Country name
     * @param code Country code
     * @param venue Venue ID
     * @param search Search term (min 3 characters)
     * @return Teams data from API-Football
     */
    @GetMapping("/teams")
    public ResponseEntity<Object> getTeams(
            @RequestParam(required = false) Integer id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer league,
            @RequestParam(required = false) Integer season,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) Integer venue,
            @RequestParam(required = false) String search) {

        // Build URL with query parameters
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(apiBaseUrl + "/teams");
        
        // Add parameters if they are not null
        if (id != null) builder.queryParam("id", id);
        if (name != null) builder.queryParam("name", name);
        if (league != null) builder.queryParam("league", league);
        if (season != null) builder.queryParam("season", season);
        if (country != null) builder.queryParam("country", country);
        if (code != null) builder.queryParam("code", code);
        if (venue != null) builder.queryParam("venue", venue);
        if (search != null) builder.queryParam("search", search);

        // Create HTTP entity with headers
        HttpEntity<String> entity = new HttpEntity<>(createHeaders());
        
        // Make the request to the API
        return restTemplate.exchange(
            builder.toUriString(),
            HttpMethod.GET,
            entity,
            Object.class
        );
    }
    
    /**
     * Get fixture rounds for a league and season
     * 
     * @param league League ID (required)
     * @param season Season year in YYYY format (required)
     * @param current Get only the current round (optional)
     * @param dates Include dates for each round (optional)
     * @param timezone Timezone for dates (optional)
     * @return Rounds data from API-Football
     */
    @GetMapping("/fixtures/rounds")
    public ResponseEntity<Object> getFixtureRounds(
            @RequestParam Integer league,
            @RequestParam Integer season,
            @RequestParam(required = false) Boolean current,
            @RequestParam(required = false) Boolean dates,
            @RequestParam(required = false) String timezone) {

        // Build URL with query parameters
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(apiBaseUrl + "/fixtures/rounds")
            .queryParam("league", league)
            .queryParam("season", season);
        
        // Add optional parameters if they are not null
        if (current != null && current) builder.queryParam("current", "true");
        if (dates != null && dates) builder.queryParam("dates", "true");
        if (timezone != null) builder.queryParam("timezone", timezone);

        // Create HTTP entity with headers
        HttpEntity<String> entity = new HttpEntity<>(createHeaders());
        
        // Make the request to the API
        return restTemplate.exchange(
            builder.toUriString(),
            HttpMethod.GET,
            entity,
            Object.class
        );
    }
    
    /**
     * Get upcoming fixtures for a team using date range (free plan compatible)
     * 
     * @param team Team ID (required)
     * @param days Number of days to look ahead (default 30)
     * @param timezone Timezone for dates (optional)
     * @return Upcoming fixtures for the team
     */
    @GetMapping("/upcoming-fixtures")
    public ResponseEntity<Object> getUpcomingFixtures(
            @RequestParam Integer team,
            @RequestParam(required = false, defaultValue = "30") Integer days,
            @RequestParam(required = false) String timezone) {

        // Calculate date range (today to X days in the future)
        LocalDate today = LocalDate.now();
        LocalDate future = today.plusDays(days);
        
        // Format dates as YYYY-MM-DD
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String fromDate = today.format(formatter);
        String toDate = future.format(formatter);
        
        // Build URL with query parameters
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(apiBaseUrl + "/fixtures")
            .queryParam("team", team)
            .queryParam("from", fromDate)
            .queryParam("to", toDate);
            
        if (timezone != null) builder.queryParam("timezone", timezone);

        // Create HTTP entity with headers
        HttpEntity<String> entity = new HttpEntity<>(createHeaders());
        
        // Make the request to the API
        return restTemplate.exchange(
            builder.toUriString(),
            HttpMethod.GET,
            entity,
            Object.class
        );
    }
    
    /**
     * Get fixtures based on various filter parameters
     * 
     * @param id Fixture ID
     * @param ids Multiple fixture IDs (comma-separated)
     * @param live Get live fixtures
     * @param date Date in YYYY-MM-DD format
     * @param league League ID
     * @param season Season year (YYYY)
     * @param team Team ID
     * @param last Get last X fixtures
     * @param next Get next X fixtures
     * @param from From date (YYYY-MM-DD)
     * @param to To date (YYYY-MM-DD)
     * @param round Round name
     * @param status Fixture status
     * @param venue Venue ID
     * @param timezone Timezone
     * @return Fixtures data from API-Football
     */
    @GetMapping("/fixtures")
    public ResponseEntity<Object> getFixtures(
            @RequestParam(required = false) Integer id,
            @RequestParam(required = false) String ids,
            @RequestParam(required = false) String live,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Integer league,
            @RequestParam(required = false) Integer season,
            @RequestParam(required = false) Integer team,
            @RequestParam(required = false) Integer last,
            @RequestParam(required = false) Integer next,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String round,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer venue,
            @RequestParam(required = false) String timezone) {

        // Build URL with query parameters
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(apiBaseUrl + "/fixtures");
        
        // Add parameters if they are not null
        if (id != null) builder.queryParam("id", id);
        if (ids != null) builder.queryParam("ids", ids);
        if (live != null) builder.queryParam("live", live);
        if (date != null) builder.queryParam("date", date);
        if (league != null) builder.queryParam("league", league);
        if (season != null) builder.queryParam("season", season);
        if (team != null) builder.queryParam("team", team);
        if (last != null) builder.queryParam("last", last);
        if (next != null) builder.queryParam("next", next);
        if (from != null) builder.queryParam("from", from);
        if (to != null) builder.queryParam("to", to);
        if (round != null) builder.queryParam("round", round);
        if (status != null) builder.queryParam("status", status);
        if (venue != null) builder.queryParam("venue", venue);
        if (timezone != null) builder.queryParam("timezone", timezone);

        // Create HTTP entity with headers
        HttpEntity<String> entity = new HttpEntity<>(createHeaders());
        
        // Make the request to the API
        return restTemplate.exchange(
            builder.toUriString(),
            HttpMethod.GET,
            entity,
            Object.class
        );
    }
}
