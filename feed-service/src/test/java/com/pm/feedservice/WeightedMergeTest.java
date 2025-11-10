package com.pm.feedservice;

import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.application.feed.FeedRankingService;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class WeightedMergeTest {

    private final FeedRankingService rankingService = new FeedRankingService();

    private List<Reel> makeReels(String category, int n) {
        List<Reel> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            list.add(Reel.builder()
                    .id(category + "-" + i)
                    .title("R" + i)
                    .category(category)
                    .views(100 + i)
                    .likes(10 + i)
                    .watchTime(30 + i)
                    .shares(1 + i)
                    .score(1.0 - (i * 0.01)) // already ranked
                    .build());
        }
        return list;
    }

    @Test
    void weightedMerge_prefers_heavier_category() throws Exception {
        Map<String, List<Reel>> ranked = new LinkedHashMap<>();
        ranked.put("Tech", makeReels("Tech", 50));
        ranked.put("Music", makeReels("Music", 50));

        Map<String, Double> w = Map.of("Tech", 0.8, "Music", 0.2);
        List<Reel> out = rankingService.weightedMerge(ranked, w, 10);
        assertEquals(10, out.size());
        long tech = out.stream().filter(r -> r.getCategory().equals("Tech")).count();
        long music = out.stream().filter(r -> r.getCategory().equals("Music")).count();
        assertTrue(tech >= 7 && music <= 3, "Expected Tech majority with weights 0.8/0.2, got: Tech=" + tech + ", Music=" + music);
    }

    @Test
    void weightedMerge_uniform_when_no_weights() throws Exception {
        Map<String, List<Reel>> ranked = new LinkedHashMap<>();
        ranked.put("Tech", makeReels("Tech", 50));
        ranked.put("Music", makeReels("Music", 50));

        Map<String, Double> w = Collections.emptyMap();
        List<Reel> out = rankingService.weightedMerge(ranked, w, 9);
        assertEquals(9, out.size());
        long tech = out.stream().filter(r -> r.getCategory().equals("Tech")).count();
        long music = out.stream().filter(r -> r.getCategory().equals("Music")).count();
        assertTrue(Math.abs(tech - music) <= 1, "Expected near-uniform split, got: Tech=" + tech + ", Music=" + music);
    }
}
