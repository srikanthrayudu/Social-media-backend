package com.pm.feedservice.application.feed;

import com.pm.feedservice.domain.content.Reel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service responsible for ranking and merging feed items using various strategies.
 */
@Service
public class FeedRankingService {
    private static final Logger log = LoggerFactory.getLogger(FeedRankingService.class);

    /**
     * Merge ranked lists with weights per category. If user weights are missing or zero, falls back to uniform.
     * Strategy:
     * 1) Compute normalized weights over the present categories.
     * 2) Allocate target counts per category = round(weight * count).
     * 3) Pull items from each ranked list up to its allocation (capped by list size).
     * 4) If underfilled, fill the remainder by simple round-robin over remaining items.
     */
    public List<Reel> weightedMerge(Map<String, List<Reel>> rankedByCategory, Map<String, Double> userWeights, int target) {
        if (rankedByCategory.isEmpty() || target <= 0) return List.of();
        List<String> cats = new ArrayList<>(rankedByCategory.keySet());

        // Build weights vector aligned to present categories
        double sum = 0.0;
        double[] w = new double[cats.size()];
        for (int i = 0; i < cats.size(); i++) {
            double v = Math.max(0.0, userWeights.getOrDefault(cats.get(i), 0.0));
            w[i] = v;
            sum += v;
        }
        if (sum <= 1e-9) {
            // Uniform if no weights
            Arrays.fill(w, 1.0);
            sum = w.length;
        }
        // Normalize and compute initial allocations (largest remainder method)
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
            alloc[i] = need; // track used
        }

        // If still short, fill via simple round-robin over remaining items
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

