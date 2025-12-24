package com.pm.contentgeneratortesting.generator;

import com.pm.contentgeneratortesting.config.ContentGenProperties;
import com.pm.contentgeneratortesting.domain.ContentCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class RandomReelGenerator {

    private static final Logger log = LoggerFactory.getLogger(RandomReelGenerator.class);

    // Use all 15 categories from ContentCategory enum
    private static final String[] CATEGORIES = ContentCategory.getAllCategoryNamesArray();

    private static final String[] WORDS = new String[] {
            "adventure", "coding", "spring", "music", "travel", "fitness", "coffee",
            "nature", "sunset", "tutorial", "pranks", "life", "hacks", "comedy",
            "dance", "art", "gaming", "food", "pets", "motivation", "workflow"
    };

    private static final String[] LANGUAGES = new String[] {
            "en", "es", "fr", "de", "hi", "ja", "zh", "ar", "pt", "ru"
    };

    private static final String[] VISIBILITIES = new String[] {
            "PUBLIC", "PUBLIC", "PUBLIC", "PRIVATE", "UNLISTED" // More PUBLIC for realistic data
    };

    private static final String[] LOCATIONS = new String[] {
            "New York, USA", "Los Angeles, USA", "London, UK", "Paris, France",
            "Tokyo, Japan", "Mumbai, India", "Berlin, Germany", "Sydney, Australia",
            "Toronto, Canada", "Dubai, UAE", "Singapore", "Seoul, South Korea",
            "São Paulo, Brazil", "Mexico City, Mexico", "Bangkok, Thailand"
    };

    private final Random rnd = new Random();
    private final ContentGenProperties props;
    private final VideoGenerator videoGenerator;

    public RandomReelGenerator(ContentGenProperties props, VideoGenerator videoGenerator) {
        this.props = props;
        this.videoGenerator = videoGenerator;
    }

    public Payload next() throws IOException {
        return next(null);
    }

    public Payload next(String creatorId) throws IOException {
        // Use provided creatorId or generate random one if not provided
        String actualCreatorId = (creatorId != null && !creatorId.isBlank())
                ? creatorId
                : "user-" + (1000 + rnd.nextInt(9000));

        // Select 1-2 categories from the 15 available
        List<String> categories = new ArrayList<>();
        int numCategories = 1 + rnd.nextInt(2); // 1 or 2 categories
        for (int i = 0; i < numCategories; i++) {
            String category = CATEGORIES[rnd.nextInt(CATEGORIES.length)];
            if (!categories.contains(category)) {
                categories.add(category);
            }
        }

        // Use primary category in title
        String primaryCategory = categories.get(0);
        String title = capital(word()) + " " + primaryCategory + " " + capital(word()) + " #" + (1 + rnd.nextInt(999));
        String description = "Auto-generated " + primaryCategory + " content at " + Instant.now();

        // Generate hashtags related to categories
        List<String> hashtags = new ArrayList<>();
        for (String cat : categories) {
            hashtags.add("#" + cat);
        }
        // Add random hashtags
        hashtags.addAll(randomList("#" + word(), 0, 3));

        List<String> tags = randomList("@" + word(), 0, 3);

        // Generate random language, visibility, and location
        String language = LANGUAGES[rnd.nextInt(LANGUAGES.length)];
        String visibility = VISIBILITIES[rnd.nextInt(VISIBILITIES.length)];
        String location = LOCATIONS[rnd.nextInt(LOCATIONS.length)];

        byte[] bytes;
        String filename = "video-" + System.currentTimeMillis() + ".mp4";

        // Check if sample file is provided
        if (props.sampleFile() != null && !props.sampleFile().isBlank()) {
            Path p = Path.of(props.sampleFile());
            bytes = Files.readAllBytes(p);
            String name = p.getFileName().toString();
            if (name.contains("."))
                filename = name;
            log.info("Using sample file: {}", props.sampleFile());
        } else {
            // Generate a video with configured duration (default: 60 seconds = 1 minute)
            int durationSeconds = props.videoDurationSeconds();
            log.info("Generating {}s ({} minute) test video", durationSeconds, durationSeconds / 60.0);
            Path videoPath = videoGenerator.generateTestVideo(durationSeconds);
            bytes = Files.readAllBytes(videoPath);
            // Clean up temp file
            Files.deleteIfExists(videoPath);
        }

        return new Payload(bytes, filename, actualCreatorId, title, description,
                hashtags, tags, categories, language, visibility, location);
    }

    private List<String> randomList(String seed, int min, int max) {
        int n = min + rnd.nextInt(max - min + 1);
        List<String> out = new ArrayList<>();
        for (int i = 0; i < n; i++)
            out.add(seed.replace(word(), word()));
        return out;
    }

    private String word() {
        return WORDS[rnd.nextInt(WORDS.length)];
    }

    private String capital(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    public record Payload(
            byte[] bytes,
            String filename,
            String creatorId,
            String title,
            String description,
            List<String> hashtags,
            List<String> tags,
            List<String> categoryBoxes,
            String language,
            String visibility,
            String location) {
    }
}
