package com.pm.feedservice.application.feed;

import com.pm.feedservice.domain.content.Reel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service responsible for ranking and merging feed items using various strategies.
 * Expects user category weights to be percentages summing to 100.
 */
@Service
public class FeedRankingService {
    private static final Logger log = LoggerFactory.getLogger(FeedRankingService.class);

    // Expected total weight from user-service (100%)
    private static final double EXPECTED_TOTAL_WEIGHT = 100.0;

    /**
     * Merge ranked lists with weights per category.
     * User weights are expected to be percentages (0-100) summing to 100.
     * If weights don't sum to 100 or are missing, falls back to uniform distribution.
     *
     * Strategy:
     * 1) Compute normalized weights over the present categories.
     * 2) Allocate target counts per category = round(weight * count / 100).
     * 3) Pull items from each ranked list up to its allocation (capped by list size).
     * 4) If underfilled, fill the remainder by simple round-robin over remaining items.
     */
    public List<Reel> weightedMerge(Map<String, List<Reel>> rankedByCategory, Map<String, Double> userWeights, int target) {
        if (rankedByCategory.isEmpty() || target <= 0) return List.of();
        List<String> cats = new ArrayList<>(rankedByCategory.keySet());

        // Build weights vector aligned to present categories
        // User weights are percentages (0-100) that should sum to 100
        double sum = 0.0;
        double[] w = new double[cats.size()];
        for (int i = 0; i < cats.size(); i++) {
            double v = Math.max(0.0, userWeights.getOrDefault(cats.get(i), 0.0));
            w[i] = v;
            sum += v;
        }

        // Log if weights don't sum to expected total (for debugging)
        if (sum > 0 && Math.abs(sum - EXPECTED_TOTAL_WEIGHT) > 1.0) {
            log.debug("User weights sum to {} instead of expected {}, will normalize", sum, EXPECTED_TOTAL_WEIGHT);
        }

        // Fall back to uniform weights if sum is zero or too small
        if (sum <= 1e-9) {
            Arrays.fill(w, EXPECTED_TOTAL_WEIGHT / cats.size());
            sum = EXPECTED_TOTAL_WEIGHT;
            log.debug("Using uniform weights for {} categories", cats.size());
        }
        double[] ideal = new double[w.length];
        int[] alloc = new int[w.length];
        double[] frac = new double[w.length];
        int allocated = 0;
        for (int i = 0; i < w.length; i++) {
            ideal[i] = (w[i] / sum) * target;
            alloc[i] = (int) Math.floor(ideal[i]);
            frac[i] = ideal[i] - alloc[i];
            allocated += alloc[i];
        }
        int remaining = target - allocated;
        // Distribute remaining by largest fractional parts
        while (remaining > 0) {
            int bestIdx = -1;
            double bestFrac = -1;
            for (int i = 0; i < frac.length; i++) {
                if (frac[i] > bestFrac) { bestFrac = frac[i]; bestIdx = i; }
            }
            if (bestIdx < 0) break;
            alloc[bestIdx] += 1;
            frac[bestIdx] = -1; // mark used
            remaining--;
        }

        // Pull from each list up to allocation, cap by list size
        List<Iterator<Reel>> iters = new ArrayList<>(cats.size());
        for (String c : cats) iters.add(rankedByCategory.get(c).iterator());

        List<Reel> result = new ArrayList<>(target);
        for (int i = 0; i < cats.size(); i++) {
            int need = Math.min(alloc[i], rankedByCategory.get(cats.get(i)).size());
            Iterator<Reel> it = iters.get(i);
            for (int k = 0; k < need && it.hasNext(); k++) {
                result.add(it.next());
            }
            alloc[i] = need;
        }

        if (result.size() < target) {
            List<Iterator<Reel>> rem = new ArrayList<>();
            for (int i = 0; i < cats.size(); i++) {
                Iterator<Reel> it = iters.get(i);
                if (it.hasNext()) rem.add(it);
            }
            int idx = 0;
            while (!rem.isEmpty() && result.size() < target) {
                Iterator<Reel> it = rem.get(idx);
                if (it.hasNext()) {
                    result.add(it.next());
                    idx = (idx + 1) % rem.size();
                } else {
                    rem.remove(idx);
                    if (!rem.isEmpty()) idx %= rem.size();
                }
            }
        }
        return result;
    }
}

