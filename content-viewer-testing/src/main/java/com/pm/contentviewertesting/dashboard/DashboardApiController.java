package com.pm.contentviewertesting.dashboard;

import com.pm.contentviewertesting.client.AuthServiceClient;
import com.pm.contentviewertesting.client.FeedClient;
import com.pm.contentviewertesting.config.ViewerProperties;
import com.pm.contentviewertesting.dto.ReelDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * REST API for dashboard data and analysis.
 * Provides endpoints for fetching feed data, analytics, and accuracy analysis.
 */
@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardApiController {

    private static final Logger log = LoggerFactory.getLogger(DashboardApiController.class);

    private final FeedClient feedClient;
    private final AuthServiceClient authServiceClient;
    private final String gatewayUrl;

    public DashboardApiController(FeedClient feedClient, AuthServiceClient authServiceClient, ViewerProperties properties) {
        this.feedClient = feedClient;
        this.authServiceClient = authServiceClient;
        this.gatewayUrl = properties.gatewayBaseUrl();
    }

    /**
     * Fetch feed and return with timing and analysis data
     */
    @GetMapping("/feed")
    public ResponseEntity<FeedResponse> getFeed(
            @RequestParam(defaultValue = "user1") String userId,
            @RequestParam(defaultValue = "20") int count) {

        log.info("Dashboard: Fetching feed for userId={}, count={}", userId, count);

        Instant start = Instant.now();
        List<ReelDto> reels;
        String error = null;

        try {
            reels = feedClient.getFeed(userId, count);
        } catch (Exception e) {
            log.error("Failed to fetch feed: {}", e.getMessage());
            reels = List.of();
            // error = e.getMessage(); // Removed unused assignment
        }

        long elapsedMs = Duration.between(start, Instant.now()).toMillis();

        // Analyze the feed
        FeedAnalysis analysis = analyzeFeed(reels);

        FeedResponse response = new FeedResponse();
        response.userId = userId;
        response.requestedCount = count;
        response.actualCount = reels.size();
        response.fetchTimeMs = elapsedMs;
        response.reels = reels;
        response.analysis = analysis;
        response.error = error;
        response.timestamp = Instant.now().toString();

        log.info("Dashboard: Returned {} reels in {} ms", reels.size(), elapsedMs);

        return ResponseEntity.ok(response);
    }

    // ==================== ACCURACY ANALYSIS ENDPOINTS ====================

    /**
     * Get all available viewer profiles for accuracy testing
     */
    @GetMapping("/profiles")
    public ResponseEntity<Map<String, ViewerProfileDto>> getProfiles() {
        Map<String, ViewerPreferences> profiles = ViewerPreferences.getAllProfiles();
        Map<String, ViewerProfileDto> result = new LinkedHashMap<>();

        profiles.forEach((key, pref) -> {
            ViewerProfileDto dto = new ViewerProfileDto();
            dto.id = key;
            dto.name = pref.getViewerName();
            dto.description = pref.getDescription();
            dto.categoryWeights = pref.getCategoryWeights();
            result.put(key, dto);
        });

        return ResponseEntity.ok(result);
    }

    /**
     * Analyze feed accuracy against a specific viewer profile
     */
    @GetMapping("/accuracy")
    public ResponseEntity<AccuracyResponse> analyzeAccuracy(
            @RequestParam(defaultValue = "user1") String userId,
            @RequestParam(defaultValue = "50") int count,
            @RequestParam(defaultValue = "tech") String profile) {

        log.info("Accuracy analysis: userId={}, count={}, profile={}", userId, count, profile);

        // Get viewer profile
        Map<String, ViewerPreferences> profiles = ViewerPreferences.getAllProfiles();
        ViewerPreferences preferences = profiles.getOrDefault(profile, ViewerPreferences.equalDistribution());

        Instant start = Instant.now();
        List<ReelDto> reels;
        String error = null;

        try {
            reels = feedClient.getFeed(userId, count);
        } catch (Exception e) {
            log.error("Failed to fetch feed for accuracy: {}", e.getMessage());
            reels = List.of();
            error = e.getMessage();
        }

        long elapsedMs = Duration.between(start, Instant.now()).toMillis();

        // Perform accuracy analysis
        AccuracyAnalyzer.AccuracyResult accuracyResult = AccuracyAnalyzer.analyze(reels, preferences);

        AccuracyResponse response = new AccuracyResponse();
        response.userId = userId;
        response.profileId = profile;
        response.profileName = preferences.getViewerName();
        response.profileDescription = preferences.getDescription();
        response.requestedCount = count;
        response.actualCount = reels.size();
        response.fetchTimeMs = elapsedMs;
        response.overallAccuracy = accuracyResult.overallAccuracy;
        response.weightedAccuracy = accuracyResult.weightedAccuracy;
        response.averageDeviation = accuracyResult.averageDeviation;
        response.expectedPercentages = accuracyResult.expectedPercentages;
        response.actualPercentages = accuracyResult.actualPercentages;
        response.categoryAccuracies = accuracyResult.categoryAccuracies;
        response.summary = accuracyResult.summary;
        response.error = error;
        response.timestamp = Instant.now().toString();

        log.info("Accuracy analysis complete: overall={}%, weighted={}%",
                response.overallAccuracy, response.weightedAccuracy);

        return ResponseEntity.ok(response);
    }

    /**
     * Compare accuracy across all profiles
     */
    @GetMapping("/accuracy/compare")
    public ResponseEntity<AccuracyComparisonResponse> compareAccuracy(
            @RequestParam(defaultValue = "user1") String userId,
            @RequestParam(defaultValue = "50") int count) {

        log.info("Comparing accuracy across all profiles: userId={}, count={}", userId, count);

        // Fetch feed once
        Instant start = Instant.now();
        List<ReelDto> reels;
        String error = null;

        try {
            reels = feedClient.getFeed(userId, count);
        } catch (Exception e) {
            log.error("Failed to fetch feed: {}", e.getMessage());
            return ResponseEntity.ok(new AccuracyComparisonResponse(
                    userId, count, 0, new ArrayList<>(), e.getMessage()));
        }

        long elapsedMs = Duration.between(start, Instant.now()).toMillis();

        // Analyze against all profiles
        Map<String, ViewerPreferences> profiles = ViewerPreferences.getAllProfiles();
        List<ProfileAccuracySummary> summaries = new ArrayList<>();

        for (Map.Entry<String, ViewerPreferences> entry : profiles.entrySet()) {
            AccuracyAnalyzer.AccuracyResult result = AccuracyAnalyzer.analyze(reels, entry.getValue());
            summaries.add(new ProfileAccuracySummary(
                    entry.getKey(),
                    entry.getValue().getViewerName(),
                    entry.getValue().getDescription(),
                    result.overallAccuracy,
                    result.weightedAccuracy,
                    result.summary));
        }

        // Sort by weighted accuracy (best first)
        summaries.sort((a, b) -> Double.compare(b.weightedAccuracy, a.weightedAccuracy));

        AccuracyComparisonResponse response = new AccuracyComparisonResponse(
                userId, count, elapsedMs, summaries, error);
        response.actualCount = reels.size();
        response.timestamp = Instant.now().toString();

        return ResponseEntity.ok(response);
    }

    // ==================== AUTHENTICATION ENDPOINTS ====================

    /**
     * Login with demo credentials
     */
    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String password) {

        try {
            AuthServiceClient.AuthResponse authResponse;
            if (username != null && password != null) {
                authResponse = authServiceClient.login(username, password);
            } else {
                authResponse = authServiceClient.loginWithDefaults();
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("success", true);
            result.put("username", authResponse.username());
            result.put("userId", authResponse.userId());
            result.put("token", authResponse.token().substring(0, Math.min(30, authResponse.token().length())) + "...");
            result.put("message", "Successfully authenticated");

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("success", false);
            result.put("error", e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    /**
     * Get current authentication status
     */
    @GetMapping("/auth/status")
    public ResponseEntity<Map<String, Object>> authStatus() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("authenticated", authServiceClient.isAuthenticated());
        result.put("userId", authServiceClient.getUserId());
        return ResponseEntity.ok(result);
    }

    /**
     * Get category distribution analysis
     */
    @GetMapping("/category-analysis")
    public ResponseEntity<Map<String, Object>> getCategoryAnalysis(
            @RequestParam(defaultValue = "user1") String userId,
            @RequestParam(defaultValue = "50") int count) {

        List<ReelDto> reels;
        try {
            reels = feedClient.getFeed(userId, count);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("error", e.getMessage()));
        }

        Map<String, Long> categoryCount = reels.stream()
                .collect(
                        Collectors.groupingBy(r -> r.category() != null ? r.category() : "Unknown", Collectors.counting()));

        Map<String, Double> categoryPercentage = new LinkedHashMap<>();
        int total = reels.size();
        categoryCount.forEach((cat, cnt) -> categoryPercentage.put(cat, Math.round(cnt * 1000.0 / total) / 10.0));

        // Check interleaving quality
        List<String> categorySequence = reels.stream()
                .map(r -> r.category() != null ? r.category() : "Unknown")
                .collect(Collectors.toList());

        int consecutiveCount = countConsecutiveSameCategory(categorySequence);
        double interleavingScore = 100.0 - (consecutiveCount * 100.0 / Math.max(1, reels.size() - 1));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalReels", total);
        result.put("uniqueCategories", categoryCount.size());
        result.put("categoryDistribution", categoryCount);
        result.put("categoryPercentage", categoryPercentage);
        result.put("interleavingScore", Math.round(interleavingScore * 10) / 10.0);
        result.put("categorySequence", categorySequence.subList(0, Math.min(20, categorySequence.size())));

        return ResponseEntity.ok(result);
    }

    /**
     * Simulate the feed flow step by step for presentation
     */
    @GetMapping("/simulate-flow")
    public ResponseEntity<FlowSimulation> simulateFlow(
            @RequestParam(defaultValue = "user1") String userId,
            @RequestParam(defaultValue = "10") int count) {

        FlowSimulation simulation = new FlowSimulation();
        simulation.userId = userId;
        simulation.requestedCount = count;
        simulation.steps = new ArrayList<>();

        // Step 1: User Request
        simulation.steps.add(new FlowStep(
                1, "Client Request",
                "User requests personalized feed",
                "GET /feed?userId=" + userId + "&count=" + count,
                "pending"));

        // Step 2: User Metadata
        simulation.steps.add(new FlowStep(
                2, "Fetch User Metadata",
                "Feed service fetches user preferences from User Service",
                "GET /users/" + userId + "/categories → { categoryWeights: {...} }",
                "pending"));

        // Step 3: Fetch Reels
        simulation.steps.add(new FlowStep(
                3, "Fetch Reels by Category",
                "Feed service fetches reels from Media Service for all 15 categories (WAITS FOR ALL)",
                "GET /media/reels?category=X&size=100 × 15 categories",
                "pending"));

        // Step 4: ML Ranking
        simulation.steps.add(new FlowStep(
                4, "ML Model Ranking",
                "Reels sent to ML model in batches (category by category)",
                "POST /rank/batch → { ranked_reels with scores }",
                "pending"));

        // Step 5: Weight Selection
        simulation.steps.add(new FlowStep(
                5, "Weight-based Selection",
                "Select reels proportionally based on user's category weights",
                "Tech=30%, Music=25%, Sports=20%... → allocate reels",
                "pending"));

        // Step 6: Interleaving
        simulation.steps.add(new FlowStep(
                6, "Interleave & Build Feed",
                "Mix reels from different categories (NOT grouped)",
                "[Tech, Music, Sports, Tech, Gaming...] NOT [Tech,Tech,Music,Music]",
                "pending"));

        // Now actually fetch the feed
        Instant start = Instant.now();
        try {
            List<ReelDto> reels = feedClient.getFeed(userId, count);
            simulation.fetchTimeMs = Duration.between(start, Instant.now()).toMillis();
            simulation.success = true;
            simulation.reels = reels;
            simulation.steps.forEach(s -> s.status = "completed");

            // Add analysis
            simulation.analysis = analyzeFeed(reels);

        } catch (Exception e) {
            simulation.fetchTimeMs = Duration.between(start, Instant.now()).toMillis();
            simulation.success = false;
            simulation.error = e.getMessage();
            simulation.steps.get(0).status = "completed";
            simulation.steps.subList(1, simulation.steps.size()).forEach(s -> s.status = "failed");
        }

        return ResponseEntity.ok(simulation);
    }

    /**
     * Get system health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getHealth() {
        Map<String, Object> health = new LinkedHashMap<>();
        health.put("dashboard", "UP");
        health.put("gatewayUrl", gatewayUrl);
        health.put("timestamp", Instant.now().toString());

        // Try to ping feed service
        try {
            Instant start = Instant.now();
            feedClient.getFeed("health-check", 1);
            health.put("feedService", "UP");
            health.put("feedServiceResponseMs", Duration.between(start, Instant.now()).toMillis());
        } catch (Exception e) {
            health.put("feedService", "DOWN");
            health.put("feedServiceError", e.getMessage());
        }

        return ResponseEntity.ok(health);
    }

    // === Helper Methods ===

    private FeedAnalysis analyzeFeed(List<ReelDto> reels) {
        FeedAnalysis analysis = new FeedAnalysis();

        if (reels.isEmpty()) {
            return analysis;
        }

        // Category distribution
        analysis.categoryDistribution = reels.stream()
                .collect(Collectors.groupingBy(
                        r -> r.category() != null ? r.category() : "Unknown",
                        Collectors.counting()));

        // Score statistics
        DoubleSummaryStatistics scoreStats = reels.stream()
                .mapToDouble(r -> r.score())
                .summaryStatistics();
        analysis.avgScore = Math.round(scoreStats.getAverage() * 1000) / 1000.0;
        analysis.maxScore = scoreStats.getMax();
        analysis.minScore = scoreStats.getMin();

        // Engagement statistics
        analysis.totalViews = reels.stream().mapToLong(r -> r.views()).sum();
        analysis.totalLikes = reels.stream().mapToLong(r -> r.likes()).sum();
        analysis.totalShares = reels.stream().mapToLong(r -> r.shares()).sum();

        // Interleaving analysis
        List<String> categories = reels.stream()
                .map(r -> r.category() != null ? r.category() : "Unknown")
                .collect(Collectors.toList());
        analysis.consecutiveSameCategory = countConsecutiveSameCategory(categories);
        analysis.interleavingScore = 100.0 - (analysis.consecutiveSameCategory * 100.0 / Math.max(1, reels.size() - 1));
        analysis.interleavingScore = Math.round(analysis.interleavingScore * 10) / 10.0;

        // First 10 categories for preview
        analysis.categorySequencePreview = categories.subList(0, Math.min(10, categories.size()));

        return analysis;
    }

    private int countConsecutiveSameCategory(List<String> categories) {
        if (categories.size() < 2)
            return 0;
        int count = 0;
        for (int i = 1; i < categories.size(); i++) {
            if (categories.get(i).equals(categories.get(i - 1))) {
                count++;
            }
        }
        return count;
    }

    // === DTOs ===

    public static class FeedResponse {
        public String userId;
        public int requestedCount;
        public int actualCount;
        public long fetchTimeMs;
        public List<ReelDto> reels;
        public FeedAnalysis analysis;
        public String error;
        public String timestamp;
    }

    public static class FeedAnalysis {
        public Map<String, Long> categoryDistribution = new LinkedHashMap<>();
        public double avgScore;
        public double maxScore;
        public double minScore;
        public long totalViews;
        public long totalLikes;
        public long totalShares;
        public int consecutiveSameCategory;
        public double interleavingScore;
        public List<String> categorySequencePreview = new ArrayList<>();
    }

    public static class FlowSimulation {
        public String userId;
        public int requestedCount;
        public List<FlowStep> steps;
        public boolean success;
        public long fetchTimeMs;
        public List<ReelDto> reels;
        public FeedAnalysis analysis;
        public String error;
    }

    public static class FlowStep {
        public int stepNumber;
        public String title;
        public String description;
        public String details;
        public String status;

        public FlowStep(int stepNumber, String title, String description, String details, String status) {
            this.stepNumber = stepNumber;
            this.title = title;
            this.description = description;
            this.details = details;
            this.status = status;
        }
    }

    // === Accuracy Analysis DTOs ===

    public static class ViewerProfileDto {
        public String id;
        public String name;
        public String description;
        public Map<String, Double> categoryWeights;
    }

    public static class AccuracyResponse {
        public String userId;
        public String profileId;
        public String profileName;
        public String profileDescription;
        public int requestedCount;
        public int actualCount;
        public long fetchTimeMs;
        public double overallAccuracy;
        public double weightedAccuracy;
        public double averageDeviation;
        public Map<String, Double> expectedPercentages;
        public Map<String, Double> actualPercentages;
        public List<AccuracyAnalyzer.CategoryAccuracy> categoryAccuracies;
        public String summary;
        public String error;
        public String timestamp;
    }

    public static class AccuracyComparisonResponse {
        public String userId;
        public int requestedCount;
        public int actualCount;
        public long fetchTimeMs;
        public List<ProfileAccuracySummary> profileSummaries;
        public String error;
        public String timestamp;

        public AccuracyComparisonResponse(String userId, int requestedCount, long fetchTimeMs,
                List<ProfileAccuracySummary> profileSummaries, String error) {
            this.userId = userId;
            this.requestedCount = requestedCount;
            this.fetchTimeMs = fetchTimeMs;
            this.profileSummaries = profileSummaries;
            this.error = error;
        }
    }

    public static class ProfileAccuracySummary {
        public String profileId;
        public String profileName;
        public String description;
        public double overallAccuracy;
        public double weightedAccuracy;
        public String summary;

        public ProfileAccuracySummary(String profileId, String profileName, String description,
                double overallAccuracy, double weightedAccuracy, String summary) {
            this.profileId = profileId;
            this.profileName = profileName;
            this.description = description;
            this.overallAccuracy = overallAccuracy;
            this.weightedAccuracy = weightedAccuracy;
            this.summary = summary;
        }
    }
}
