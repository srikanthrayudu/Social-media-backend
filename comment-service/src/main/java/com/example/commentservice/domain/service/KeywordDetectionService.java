package com.example.commentservice.domain.service;

import com.example.commentservice.domain.valueobject.Content;

import java.util.*;

/**
 * Domain Service: Keyword Detection using the Knuth-Morris-Pratt (KMP) Algorithm
 *
 * DDD Principles:
 * - This is a DOMAIN SERVICE because the algorithm doesn't naturally belong
 *   to any single entity or value object
 * - Operates on domain abstractions (Content value object)
 * - Framework-agnostic (no Spring annotations)
 * - Encapsulates a sophisticated domain algorithm
 *
 * Use Case:
 * Content moderation, prohibited word detection, spam filtering, etc.
 * The KMP algorithm provides efficient O(n + m) time complexity for pattern matching.
 *
 * Academic Note:
 * KMP avoids redundant comparisons by using a partial match table (failure function).
 * This makes it superior to naive string matching for multiple keyword searches.
 */
public class KeywordDetectionService {

    private final Set<String> keywords;
    private final boolean caseSensitive;

    /**
     * Constructor with keyword configuration.
     *
     * @param keywords Set of keywords to detect
     * @param caseSensitive Whether matching should be case-sensitive
     */
    public KeywordDetectionService(Set<String> keywords, boolean caseSensitive) {
        this.keywords = caseSensitive
                ? new HashSet<>(keywords)
                : normalizeKeywords(keywords);
        this.caseSensitive = caseSensitive;
    }

    /**
     * Default constructor with case-insensitive matching.
     */
    public KeywordDetectionService(Set<String> keywords) {
        this(keywords, false);
    }

    /**
     * Domain operation: Detect if content contains any prohibited keywords.
     *
     * @param content The content to analyze
     * @return DetectionResult containing whether keywords were found and which ones
     */
    public DetectionResult detectKeywords(Content content) {
        String text = caseSensitive ? content.getText() : content.getText().toLowerCase();

        List<DetectedKeyword> detectedKeywords = new ArrayList<>();

        for (String keyword : keywords) {
            List<Integer> positions = kmpSearch(text, keyword);
            if (!positions.isEmpty()) {
                detectedKeywords.add(new DetectedKeyword(keyword, positions));
            }
        }

        return new DetectionResult(detectedKeywords);
    }

    /**
     * KMP Algorithm Implementation
     *
     * Time Complexity: O(n + m) where n = text length, m = pattern length
     * Space Complexity: O(m) for the failure function
     *
     * @param text The text to search in
     * @param pattern The pattern to search for
     * @return List of starting positions where pattern is found
     */
    private List<Integer> kmpSearch(String text, String pattern) {
        List<Integer> positions = new ArrayList<>();

        if (pattern == null || pattern.isEmpty() || text.length() < pattern.length()) {
            return positions;
        }

        // Build failure function (also known as partial match table)
        int[] failureFunction = buildFailureFunction(pattern);

        int textIndex = 0;      // Index for text
        int patternIndex = 0;   // Index for pattern

        while (textIndex < text.length()) {
            if (pattern.charAt(patternIndex) == text.charAt(textIndex)) {
                textIndex++;
                patternIndex++;
            }

            if (patternIndex == pattern.length()) {
                // Pattern found at position (textIndex - patternIndex)
                positions.add(textIndex - patternIndex);
                patternIndex = failureFunction[patternIndex - 1];
            } else if (textIndex < text.length() && pattern.charAt(patternIndex) != text.charAt(textIndex)) {
                // Mismatch after patternIndex matches
                if (patternIndex != 0) {
                    // Use failure function to avoid redundant comparisons
                    patternIndex = failureFunction[patternIndex - 1];
                } else {
                    textIndex++;
                }
            }
        }

        return positions;
    }

    /**
     * Build KMP failure function (partial match table).
     *
     * The failure function tells us where to continue matching when a mismatch occurs.
     * failureFunction[i] = length of the longest proper prefix of pattern[0..i]
     *                      which is also a suffix of pattern[0..i]
     *
     * @param pattern The pattern to build failure function for
     * @return The failure function array
     */
    private int[] buildFailureFunction(String pattern) {
        int[] failureFunction = new int[pattern.length()];
        int len = 0;  // Length of previous longest prefix suffix
        int i = 1;

        failureFunction[0] = 0; // First element is always 0

        while (i < pattern.length()) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                failureFunction[i] = len;
                i++;
            } else {
                if (len != 0) {
                    len = failureFunction[len - 1];
                } else {
                    failureFunction[i] = 0;
                    i++;
                }
            }
        }

        return failureFunction;
    }

    /**
     * Helper method to normalize keywords for case-insensitive matching.
     */
    private Set<String> normalizeKeywords(Set<String> keywords) {
        Set<String> normalized = new HashSet<>();
        for (String keyword : keywords) {
            normalized.add(keyword.toLowerCase());
        }
        return normalized;
    }

    /**
     * Value Object: Represents a detected keyword with its positions.
     */
    public static class DetectedKeyword {
        private final String keyword;
        private final List<Integer> positions;

        public DetectedKeyword(String keyword, List<Integer> positions) {
            this.keyword = keyword;
            this.positions = Collections.unmodifiableList(new ArrayList<>(positions));
        }

        public String getKeyword() {
            return keyword;
        }

        public List<Integer> getPositions() {
            return positions;
        }

        public int getOccurrenceCount() {
            return positions.size();
        }

        @Override
        public String toString() {
            return "DetectedKeyword{" +
                    "keyword='" + keyword + '\'' +
                    ", occurrences=" + getOccurrenceCount() +
                    ", positions=" + positions +
                    '}';
        }
    }

    /**
     * Value Object: Represents the result of keyword detection.
     */
    public static class DetectionResult {
        private final List<DetectedKeyword> detectedKeywords;

        public DetectionResult(List<DetectedKeyword> detectedKeywords) {
            this.detectedKeywords = Collections.unmodifiableList(new ArrayList<>(detectedKeywords));
        }

        /**
         * Domain query: Check if any keywords were detected.
         */
        public boolean hasKeywords() {
            return !detectedKeywords.isEmpty();
        }

        /**
         * Domain query: Get all detected keywords.
         */
        public List<DetectedKeyword> getDetectedKeywords() {
            return detectedKeywords;
        }

        /**
         * Domain query: Get total number of keyword occurrences.
         */
        public int getTotalOccurrences() {
            return detectedKeywords.stream()
                    .mapToInt(DetectedKeyword::getOccurrenceCount)
                    .sum();
        }

        /**
         * Domain query: Get set of unique keywords detected.
         */
        public Set<String> getUniqueKeywords() {
            Set<String> unique = new HashSet<>();
            for (DetectedKeyword dk : detectedKeywords) {
                unique.add(dk.getKeyword());
            }
            return unique;
        }

        @Override
        public String toString() {
            return "DetectionResult{" +
                    "keywordsFound=" + detectedKeywords.size() +
                    ", totalOccurrences=" + getTotalOccurrences() +
                    ", keywords=" + getUniqueKeywords() +
                    '}';
        }
    }
}

