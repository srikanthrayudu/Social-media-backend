package com.example.commentservice.domain.service;

import com.example.commentservice.domain.valueobject.Content;

import java.util.*;

/**
 * Domain Service: Content Similarity Detection using the Rabin-Karp Algorithm
 *
 * DDD Principles:
 * - This is a DOMAIN SERVICE because similarity detection doesn't naturally
 *   belong to any single entity or value object
 * - Operates on domain abstractions (Content value object)
 * - Framework-agnostic (no Spring annotations)
 * - Encapsulates a sophisticated domain algorithm
 *
 * Use Case:
 * Detect spam, duplicate comments, or highly similar content that might indicate
 * bot activity or copy-paste spam. The Rabin-Karp algorithm efficiently finds
 * all matching substrings using rolling hash.
 *
 * Academic Note:
 * Rabin-Karp uses hashing to find pattern matches. It's particularly efficient
 * for multiple pattern searches. Average time complexity is O(n + m) but worst
 * case is O(n*m) when hash collisions are frequent.
 */
public class ContentSimilarityService {

    // Prime number for hash calculation
    private static final int PRIME = 101;
    // Large prime for modulo operation to avoid overflow
    private static final long MOD = 1_000_000_007L;

    private final int minMatchLength;
    private final double similarityThreshold;

    /**
     * Constructor with configuration.
     *
     * @param minMatchLength Minimum length of matching substring to consider
     * @param similarityThreshold Threshold (0.0 to 1.0) for considering content similar
     */
    public ContentSimilarityService(int minMatchLength, double similarityThreshold) {
        if (minMatchLength < 3) {
            throw new IllegalArgumentException("Min match length must be at least 3");
        }
        if (similarityThreshold < 0.0 || similarityThreshold > 1.0) {
            throw new IllegalArgumentException("Similarity threshold must be between 0.0 and 1.0");
        }

        this.minMatchLength = minMatchLength;
        this.similarityThreshold = similarityThreshold;
    }

    /**
     * Default constructor with sensible defaults.
     * - Minimum match length: 10 characters
     * - Similarity threshold: 0.7 (70% similar)
     */
    public ContentSimilarityService() {
        this(10, 0.7);
    }

    /**
     * Domain operation: Calculate similarity between two pieces of content.
     *
     * @param content1 First content to compare
     * @param content2 Second content to compare
     * @return SimilarityResult containing similarity score and matching substrings
     */
    public SimilarityResult calculateSimilarity(Content content1, Content content2) {
        if (content1 == null || content2 == null) {
            throw new IllegalArgumentException("Content cannot be null");
        }

        String text1 = content1.getText().toLowerCase();
        String text2 = content2.getText().toLowerCase();

        // Find all common substrings using Rabin-Karp
        List<MatchingSubstring> matches = findCommonSubstrings(text1, text2);

        // Calculate similarity score based on matching characters
        double similarityScore = calculateSimilarityScore(text1, text2, matches);

        return new SimilarityResult(
            similarityScore,
            matches,
            similarityScore >= similarityThreshold
        );
    }

    /**
     * Domain operation: Check if content is similar to any in a list of existing content.
     *
     * @param newContent The new content to check
     * @param existingContents List of existing content to compare against
     * @return DuplicationCheck result indicating if similar content was found
     */
    public DuplicationCheck checkForDuplication(
            Content newContent,
            List<Content> existingContents
    ) {
        if (newContent == null) {
            throw new IllegalArgumentException("Content cannot be null");
        }
        if (existingContents == null) {
            existingContents = Collections.emptyList();
        }

        List<SimilarityMatch> similarMatches = new ArrayList<>();

        for (int i = 0; i < existingContents.size(); i++) {
            Content existingContent = existingContents.get(i);
            SimilarityResult result = calculateSimilarity(newContent, existingContent);

            if (result.isSimilar()) {
                similarMatches.add(new SimilarityMatch(i, result));
            }
        }

        return new DuplicationCheck(similarMatches, !similarMatches.isEmpty());
    }

    /**
     * Rabin-Karp Algorithm: Find all common substrings between two texts.
     *
     * This implementation finds all matching substrings of length >= minMatchLength.
     * It uses rolling hash to efficiently compute hash values.
     *
     * Time Complexity: O(n * m) worst case, O(n + m) average case
     * Space Complexity: O(k) where k is the number of matches
     *
     * @param text1 First text
     * @param text2 Second text
     * @return List of matching substrings
     */
    private List<MatchingSubstring> findCommonSubstrings(String text1, String text2) {
        List<MatchingSubstring> matches = new ArrayList<>();

        if (text1.length() < minMatchLength || text2.length() < minMatchLength) {
            return matches;
        }

        // Use the shorter text for pattern extraction
        String pattern = text1.length() < text2.length() ? text1 : text2;
        String text = text1.length() < text2.length() ? text2 : text1;

        // Try different window sizes from max to min
        int maxLength = Math.min(pattern.length(), text.length());

        for (int windowSize = maxLength; windowSize >= minMatchLength; windowSize--) {
            Set<Integer> usedPositions = new HashSet<>();

            // Extract all substrings of current window size from pattern
            for (int i = 0; i <= pattern.length() - windowSize; i++) {
                if (usedPositions.contains(i)) continue;

                String substring = pattern.substring(i, i + windowSize);
                List<Integer> positions = rabinKarpSearch(text, substring);

                if (!positions.isEmpty()) {
                    matches.add(new MatchingSubstring(substring, positions, i));

                    // Mark positions as used to avoid overlapping matches
                    for (int j = i; j < i + windowSize; j++) {
                        usedPositions.add(j);
                    }
                }
            }
        }

        return matches;
    }

    /**
     * Rabin-Karp pattern search implementation.
     *
     * @param text The text to search in
     * @param pattern The pattern to search for
     * @return List of starting positions where pattern is found
     */
    private List<Integer> rabinKarpSearch(String text, String pattern) {
        List<Integer> positions = new ArrayList<>();

        int n = text.length();
        int m = pattern.length();

        if (m > n) {
            return positions;
        }

        // Calculate hash value for pattern and first window of text
        long patternHash = calculateHash(pattern, m);
        long textHash = calculateHash(text, m);

        // Calculate the highest power of PRIME for rolling hash
        long h = 1;
        for (int i = 0; i < m - 1; i++) {
            h = (h * PRIME) % MOD;
        }

        // Slide the pattern over text
        for (int i = 0; i <= n - m; i++) {
            // Check if hash values match
            if (patternHash == textHash) {
                // Verify character by character (to handle hash collisions)
                boolean match = true;
                for (int j = 0; j < m; j++) {
                    if (text.charAt(i + j) != pattern.charAt(j)) {
                        match = false;
                        break;
                    }
                }

                if (match) {
                    positions.add(i);
                }
            }

            // Calculate hash for next window using rolling hash
            if (i < n - m) {
                textHash = recalculateHash(
                    text,
                    i,
                    i + m,
                    textHash,
                    h,
                    m
                );
            }
        }

        return positions;
    }

    /**
     * Calculate hash value for a string.
     *
     * @param str The string to hash
     * @param length Length to consider
     * @return Hash value
     */
    private long calculateHash(String str, int length) {
        long hash = 0;
        for (int i = 0; i < length; i++) {
            hash = (hash * PRIME + str.charAt(i)) % MOD;
        }
        return hash;
    }

    /**
     * Recalculate hash using rolling hash formula.
     *
     * @param text The text
     * @param oldIndex Old starting index
     * @param newIndex New ending index
     * @param oldHash Previous hash value
     * @param h Precomputed power value
     * @param patternLength Pattern length
     * @return New hash value
     */
    private long recalculateHash(
            String text,
            int oldIndex,
            int newIndex,
            long oldHash,
            long h,
            int patternLength
    ) {
        // Remove leading character
        long newHash = (oldHash - text.charAt(oldIndex) * h) % MOD;

        // Add trailing character
        newHash = (newHash * PRIME + text.charAt(newIndex)) % MOD;

        // Make sure hash is positive
        if (newHash < 0) {
            newHash += MOD;
        }

        return newHash;
    }

    /**
     * Calculate similarity score based on matching substrings.
     *
     * Score is based on the ratio of matching characters to total characters.
     *
     * @param text1 First text
     * @param text2 Second text
     * @param matches List of matching substrings
     * @return Similarity score between 0.0 and 1.0
     */
    private double calculateSimilarityScore(
            String text1,
            String text2,
            List<MatchingSubstring> matches
    ) {
        if (matches.isEmpty()) {
            return 0.0;
        }

        // Calculate total matched characters (avoiding double-counting)
        int totalMatchedChars = matches.stream()
                .mapToInt(m -> m.getSubstring().length())
                .sum();

        // Average the similarity against both texts
        double avgLength = (text1.length() + text2.length()) / 2.0;

        return Math.min(1.0, totalMatchedChars / avgLength);
    }

    // ==================== Value Objects ====================

    /**
     * Value Object: Represents a matching substring found in both texts.
     */
    public static class MatchingSubstring {
        private final String substring;
        private final List<Integer> positions;
        private final int originalPosition;

        public MatchingSubstring(String substring, List<Integer> positions, int originalPosition) {
            this.substring = substring;
            this.positions = Collections.unmodifiableList(new ArrayList<>(positions));
            this.originalPosition = originalPosition;
        }

        public String getSubstring() {
            return substring;
        }

        public List<Integer> getPositions() {
            return positions;
        }

        public int getOriginalPosition() {
            return originalPosition;
        }

        public int getLength() {
            return substring.length();
        }

        public int getOccurrenceCount() {
            return positions.size();
        }

        @Override
        public String toString() {
            return "MatchingSubstring{" +
                    "substring='" + substring + '\'' +
                    ", length=" + getLength() +
                    ", occurrences=" + getOccurrenceCount() +
                    '}';
        }
    }

    /**
     * Value Object: Represents the similarity result between two contents.
     */
    public static class SimilarityResult {
        private final double similarityScore;
        private final List<MatchingSubstring> matches;
        private final boolean isSimilar;

        public SimilarityResult(
                double similarityScore,
                List<MatchingSubstring> matches,
                boolean isSimilar
        ) {
            this.similarityScore = similarityScore;
            this.matches = Collections.unmodifiableList(new ArrayList<>(matches));
            this.isSimilar = isSimilar;
        }

        public double getSimilarityScore() {
            return similarityScore;
        }

        public List<MatchingSubstring> getMatches() {
            return matches;
        }

        public boolean isSimilar() {
            return isSimilar;
        }

        public int getMatchCount() {
            return matches.size();
        }

        public int getTotalMatchedCharacters() {
            return matches.stream()
                    .mapToInt(MatchingSubstring::getLength)
                    .sum();
        }

        @Override
        public String toString() {
            return "SimilarityResult{" +
                    "similarityScore=" + String.format("%.2f%%", similarityScore * 100) +
                    ", matches=" + getMatchCount() +
                    ", isSimilar=" + isSimilar +
                    '}';
        }
    }

    /**
     * Value Object: Represents a similarity match with an existing content.
     */
    public static class SimilarityMatch {
        private final int contentIndex;
        private final SimilarityResult result;

        public SimilarityMatch(int contentIndex, SimilarityResult result) {
            this.contentIndex = contentIndex;
            this.result = result;
        }

        public int getContentIndex() {
            return contentIndex;
        }

        public SimilarityResult getResult() {
            return result;
        }

        @Override
        public String toString() {
            return "SimilarityMatch{" +
                    "contentIndex=" + contentIndex +
                    ", result=" + result +
                    '}';
        }
    }

    /**
     * Value Object: Represents the result of duplication checking.
     */
    public static class DuplicationCheck {
        private final List<SimilarityMatch> similarMatches;
        private final boolean isDuplicate;

        public DuplicationCheck(List<SimilarityMatch> similarMatches, boolean isDuplicate) {
            this.similarMatches = Collections.unmodifiableList(new ArrayList<>(similarMatches));
            this.isDuplicate = isDuplicate;
        }

        public List<SimilarityMatch> getSimilarMatches() {
            return similarMatches;
        }

        public boolean isDuplicate() {
            return isDuplicate;
        }

        public int getSimilarCount() {
            return similarMatches.size();
        }

        /**
         * Get the highest similarity score among all matches.
         */
        public double getMaxSimilarity() {
            return similarMatches.stream()
                    .mapToDouble(m -> m.getResult().getSimilarityScore())
                    .max()
                    .orElse(0.0);
        }

        @Override
        public String toString() {
            return "DuplicationCheck{" +
                    "isDuplicate=" + isDuplicate +
                    ", similarCount=" + getSimilarCount() +
                    ", maxSimilarity=" + String.format("%.2f%%", getMaxSimilarity() * 100) +
                    '}';
        }
    }
}

