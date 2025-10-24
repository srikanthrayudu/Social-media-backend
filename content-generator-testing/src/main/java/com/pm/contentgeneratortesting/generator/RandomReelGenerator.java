package com.pm.contentgeneratortesting.generator;

import com.pm.contentgeneratortesting.config.ContentGenProperties;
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

    private static final String[] WORDS = new String[]{
            "adventure", "coding", "spring", "music", "travel", "fitness", "coffee",
            "nature", "sunset", "tutorial", "pranks", "life", "hacks", "comedy",
            "dance", "art", "gaming", "food", "pets", "motivation", "workflow"
    };

    private final Random rnd = new Random();
    private final ContentGenProperties props;

    public RandomReelGenerator(ContentGenProperties props) {
        this.props = props;
    }

    public Payload next() throws IOException {
        String creatorId = "user-" + (1000 + rnd.nextInt(9000));
        String title = capital(word()) + " " + capital(word()) + " " + (1 + rnd.nextInt(99));
        String description = "Auto-upload at " + Instant.now();
        List<String> hashtags = randomList("#" + word(), 0, 5);
        List<String> tags = randomList("@" + word(), 0, 3);
        List<String> categories = randomList("cat-" + word(), 0, 2);

        byte[] bytes;
        String filename = "video-" + System.currentTimeMillis() + ".mp4";
        if (props.getSampleFile() != null && !props.getSampleFile().isBlank()) {
            Path p = Path.of(props.getSampleFile());
            bytes = Files.readAllBytes(p);
            String name = p.getFileName().toString();
            if (name.contains(".")) filename = name;
        } else {
            // Fallback: tiny placeholder bytes (not a valid video). Intended for mocked tests.
            bytes = new byte[512];
            rnd.nextBytes(bytes);
        }

        return new Payload(bytes, filename, creatorId, title, description, hashtags, tags, categories);
    }

    private List<String> randomList(String seed, int min, int max) {
        int n = min + rnd.nextInt(max - min + 1);
        List<String> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(seed.replace(word(), word()));
        return out;
    }

    private String word() { return WORDS[rnd.nextInt(WORDS.length)]; }
    private String capital(String s) { return s.substring(0,1).toUpperCase() + s.substring(1); }

    public record Payload(
            byte[] bytes,
            String filename,
            String creatorId,
            String title,
            String description,
            List<String> hashtags,
            List<String> tags,
            List<String> categoryBoxes
    ) {}
}
