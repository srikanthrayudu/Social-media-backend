# 🧩 Dynamic Programming & String Algorithms - Implementation Guide

## Advanced Algorithm Implementations for Social Media Platform

**Target Services**: `comment-service`, `search-service`, `content-optimization`  
**Priority**: HIGH-MEDIUM 🟡  
**Timeline**: Q2-Q3 2026

---

## 📋 Table of Contents

### Part A: Dynamic Programming
1. [Comment System Algorithms](#comment-system-algorithms)
2. [Content Optimization](#content-optimization)
3. [User Behavior Prediction](#user-behavior-prediction)

### Part B: String Algorithms
4. [Search & Pattern Matching](#search--pattern-matching)
5. [Autocomplete & Suggestions](#autocomplete--suggestions)
6. [Content Filtering](#content-filtering)

---

# Part A: Dynamic Programming Algorithms

## 1. Comment System Algorithms

### 1.1 Longest Common Subsequence (LCS)

**Purpose**: Detect duplicate/copied comments, plagiarism detection

**Complexity**:
- Time: O(n × m)
- Space: O(n × m) or O(min(n,m)) with optimization

**Use Case**: If two comments have > 80% LCS ratio, flag as potential duplicate

**Implementation**:

```java
package com.socialmedia.comment.algorithms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LCSAlgorithm {
    
    /**
     * Calculate LCS length between two strings
     * @param s1 First comment text
     * @param s2 Second comment text
     * @return Length of longest common subsequence
     */
    public int lcsLength(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();
        
        int[][] dp = new int[m + 1][n + 1];
        
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        
        return dp[m][n];
    }
    
    /**
     * Space-optimized version using only O(min(m,n)) space
     */
    public int lcsLengthOptimized(String s1, String s2) {
        // Ensure s1 is the shorter string
        if (s1.length() > s2.length()) {
            String temp = s1;
            s1 = s2;
            s2 = temp;
        }
        
        int m = s1.length();
        int n = s2.length();
        
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        
        for (int j = 1; j <= n; j++) {
            for (int i = 1; i <= m; i++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    curr[i] = prev[i - 1] + 1;
                } else {
                    curr[i] = Math.max(prev[i], curr[i - 1]);
                }
            }
            // Swap arrays
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }
        
        return prev[m];
    }
    
    /**
     * Get actual LCS string (for debugging/analysis)
     */
    public String lcsString(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();
        
        int[][] dp = new int[m + 1][n + 1];
        
        // Fill DP table
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        
        // Backtrack to build LCS
        StringBuilder lcs = new StringBuilder();
        int i = m, j = n;
        
        while (i > 0 && j > 0) {
            if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                lcs.append(s1.charAt(i - 1));
                i--;
                j--;
            } else if (dp[i - 1][j] > dp[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }
        
        return lcs.reverse().toString();
    }
    
    /**
     * Calculate similarity ratio (0.0 to 1.0)
     */
    public double calculateSimilarity(String s1, String s2) {
        if (s1.isEmpty() && s2.isEmpty()) {
            return 1.0;
        }
        if (s1.isEmpty() || s2.isEmpty()) {
            return 0.0;
        }
        
        int lcsLen = lcsLength(s1, s2);
        int maxLen = Math.max(s1.length(), s2.length());
        
        return (double) lcsLen / maxLen;
    }
}
```

---

### 1.2 Edit Distance (Levenshtein Distance)

**Purpose**: Measure similarity between comments for spam detection

**Complexity**:
- Time: O(n × m)
- Space: O(n × m) or O(min(n,m)) optimized

**Use Case**: Detect near-duplicate spam comments with minor variations

**Implementation**:

```java
package com.socialmedia.comment.algorithms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EditDistanceAlgorithm {
    
    /**
     * Calculate Levenshtein distance (minimum edits to transform s1 to s2)
     * Operations: insert, delete, replace
     */
    public int editDistance(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();
        
        int[][] dp = new int[m + 1][n + 1];
        
        // Base cases
        for (int i = 0; i <= m; i++) {
            dp[i][0] = i; // Delete all characters from s1
        }
        for (int j = 0; j <= n; j++) {
            dp[0][j] = j; // Insert all characters to reach s2
        }
        
        // Fill DP table
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1]; // No operation needed
                } else {
                    dp[i][j] = 1 + Math.min(
                        dp[i - 1][j - 1], // Replace
                        Math.min(
                            dp[i - 1][j],     // Delete
                            dp[i][j - 1]      // Insert
                        )
                    );
                }
            }
        }
        
        return dp[m][n];
    }
    
    /**
     * Space-optimized version: O(min(m, n))
     */
    public int editDistanceOptimized(String s1, String s2) {
        // Ensure s1 is shorter
        if (s1.length() > s2.length()) {
            String temp = s1;
            s1 = s2;
            s2 = temp;
        }
        
        int m = s1.length();
        int n = s2.length();
        
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        
        // Initialize
        for (int i = 0; i <= m; i++) {
            prev[i] = i;
        }
        
        for (int j = 1; j <= n; j++) {
            curr[0] = j;
            
            for (int i = 1; i <= m; i++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    curr[i] = prev[i - 1];
                } else {
                    curr[i] = 1 + Math.min(
                        prev[i - 1],
                        Math.min(prev[i], curr[i - 1])
                    );
                }
            }
            
            // Swap
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }
        
        return prev[m];
    }
    
    /**
     * Calculate normalized similarity (0.0 to 1.0)
     * 0.0 = completely different, 1.0 = identical
     */
    public double calculateSimilarity(String s1, String s2) {
        if (s1.equals(s2)) {
            return 1.0;
        }
        if (s1.isEmpty() || s2.isEmpty()) {
            return 0.0;
        }
        
        int distance = editDistance(s1, s2);
        int maxLen = Math.max(s1.length(), s2.length());
        
        return 1.0 - ((double) distance / maxLen);
    }
    
    /**
     * Check if two strings are "near duplicates"
     * @param threshold Minimum similarity (e.g., 0.85 = 85% similar)
     */
    public boolean areNearDuplicates(String s1, String s2, double threshold) {
        double similarity = calculateSimilarity(s1, s2);
        return similarity >= threshold;
    }
}
```

---

### 1.3 Knapsack Problem - Comment Selection

**Purpose**: Select optimal subset of comments to display (quality vs quantity)

**Complexity**:
- Time: O(n × W) where W is capacity
- Space: O(n × W)

**Use Case**: Display top comments with limited screen space, maximizing engagement

**Implementation**:

```java
package com.socialmedia.comment.algorithms;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class CommentKnapsackAlgorithm {
    
    @Data
    @AllArgsConstructor
    public static class Comment {
        private Long id;
        private String text;
        private int length;        // "Weight" in knapsack terms
        private double score;      // "Value" - based on likes, replies, etc.
    }
    
    /**
     * 0/1 Knapsack: Select best comments within character limit
     * @param comments Available comments
     * @param maxChars Maximum total characters to display
     * @return Optimal subset of comments
     */
    public List<Comment> selectOptimalComments(List<Comment> comments, int maxChars) {
        int n = comments.size();
        
        // DP table: dp[i][w] = max value using first i items with weight <= w
        double[][] dp = new double[n + 1][maxChars + 1];
        
        // Fill DP table
        for (int i = 1; i <= n; i++) {
            Comment comment = comments.get(i - 1);
            int weight = comment.getLength();
            double value = comment.getScore();
            
            for (int w = 0; w <= maxChars; w++) {
                // Don't take this comment
                dp[i][w] = dp[i - 1][w];
                
                // Take this comment if it fits
                if (weight <= w) {
                    dp[i][w] = Math.max(
                        dp[i][w],
                        dp[i - 1][w - weight] + value
                    );
                }
            }
        }
        
        // Backtrack to find selected comments
        List<Comment> selected = new ArrayList<>();
        int w = maxChars;
        
        for (int i = n; i > 0 && w > 0; i--) {
            // If value changed, this item was included
            if (dp[i][w] != dp[i - 1][w]) {
                Comment comment = comments.get(i - 1);
                selected.add(comment);
                w -= comment.getLength();
            }
        }
        
        Collections.reverse(selected);
        return selected;
    }
    
    /**
     * Fractional Knapsack (greedy): Can show partial comments
     * @return Map of commentId -> display percentage (0.0 to 1.0)
     */
    public Map<Long, Double> selectWithFractional(List<Comment> comments, int maxChars) {
        // Sort by value-to-weight ratio (score per character)
        comments.sort((c1, c2) -> {
            double ratio1 = c1.getScore() / c1.getLength();
            double ratio2 = c2.getScore() / c2.getLength();
            return Double.compare(ratio2, ratio1); // Descending
        });
        
        Map<Long, Double> selection = new HashMap<>();
        int remainingChars = maxChars;
        
        for (Comment comment : comments) {
            if (remainingChars >= comment.getLength()) {
                // Take full comment
                selection.put(comment.getId(), 1.0);
                remainingChars -= comment.getLength();
            } else if (remainingChars > 0) {
                // Take fraction of comment
                double fraction = (double) remainingChars / comment.getLength();
                selection.put(comment.getId(), fraction);
                remainingChars = 0;
                break;
            }
        }
        
        return selection;
    }
}
```

---

### 1.4 Longest Increasing Subsequence - Trending Detection

**Purpose**: Identify comments with increasing engagement over time

**Complexity**:
- Time: O(n log n) with binary search
- Space: O(n)

**Use Case**: Detect which comment threads are "trending" (growing in popularity)

**Implementation**:

```java
package com.socialmedia.comment.algorithms;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class LISAlgorithm {
    
    @Data
    @AllArgsConstructor
    public static class EngagementPoint {
        private long timestamp;
        private int cumulativeLikes;
    }
    
    /**
     * Find longest increasing subsequence of engagement
     * Indicates sustained growth in comment popularity
     */
    public int lisLength(List<Integer> sequence) {
        if (sequence.isEmpty()) return 0;
        
        List<Integer> tails = new ArrayList<>();
        
        for (int num : sequence) {
            int pos = binarySearch(tails, num);
            
            if (pos == tails.size()) {
                tails.add(num);
            } else {
                tails.set(pos, num);
            }
        }
        
        return tails.size();
    }
    
    /**
     * Get actual LIS (for analysis)
     */
    public List<Integer> getLIS(List<Integer> sequence) {
        if (sequence.isEmpty()) return new ArrayList<>();
        
        int n = sequence.size();
        List<Integer> tails = new ArrayList<>();
        int[] parent = new int[n];
        int[] tailIndices = new int[n + 1];
        Arrays.fill(parent, -1);
        
        for (int i = 0; i < n; i++) {
            int num = sequence.get(i);
            int pos = binarySearch(tails, num);
            
            if (pos == tails.size()) {
                tails.add(num);
            } else {
                tails.set(pos, num);
            }
            
            tailIndices[pos + 1] = i;
            if (pos > 0) {
                parent[i] = tailIndices[pos];
            }
        }
        
        // Reconstruct LIS
        List<Integer> lis = new ArrayList<>();
        int idx = tailIndices[tails.size()];
        
        while (idx != -1) {
            lis.add(sequence.get(idx));
            idx = parent[idx];
        }
        
        Collections.reverse(lis);
        return lis;
    }
    
    private int binarySearch(List<Integer> tails, int target) {
        int left = 0, right = tails.size();
        
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (tails.get(mid) < target) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }
        
        return left;
    }
    
    /**
     * Detect trending comments based on engagement growth
     */
    public boolean isTrending(List<EngagementPoint> engagementHistory, 
                             double trendThreshold) {
        if (engagementHistory.size() < 3) {
            return false;
        }
        
        List<Integer> likes = engagementHistory.stream()
            .map(EngagementPoint::getCumulativeLikes)
            .toList();
        
        int lisLen = lisLength(likes);
        double trendRatio = (double) lisLen / likes.size();
        
        return trendRatio >= trendThreshold;
    }
}
```

---

## 2. Content Optimization

### 2.1 Matrix Chain Multiplication - Query Optimization

**Purpose**: Optimize order of database join operations

**Complexity**:
- Time: O(n³)
- Space: O(n²)

**Implementation**:

```java
package com.socialmedia.optimization.algorithms;

import org.springframework.stereotype.Component;

@Component
public class MatrixChainOptimization {
    
    /**
     * Find optimal order to multiply sequence of matrices (analogous to join order)
     * @param dimensions Array where matrix i has dimensions[i-1] x dimensions[i]
     * @return Minimum number of scalar multiplications needed
     */
    public int matrixChainOrder(int[] dimensions) {
        int n = dimensions.length - 1; // Number of matrices
        
        // dp[i][j] = minimum cost to multiply matrices i through j
        int[][] dp = new int[n][n];
        
        // Cost is 0 when multiplying one matrix
        for (int i = 0; i < n; i++) {
            dp[i][i] = 0;
        }
        
        // L is chain length
        for (int L = 2; L <= n; L++) {
            for (int i = 0; i < n - L + 1; i++) {
                int j = i + L - 1;
                dp[i][j] = Integer.MAX_VALUE;
                
                for (int k = i; k < j; k++) {
                    int cost = dp[i][k] + dp[k + 1][j] 
                             + dimensions[i] * dimensions[k + 1] * dimensions[j + 1];
                    
                    if (cost < dp[i][j]) {
                        dp[i][j] = cost;
                    }
                }
            }
        }
        
        return dp[0][n - 1];
    }
}
```

---

# Part B: String Algorithms

## 3. Search & Pattern Matching

### 3.1 KMP (Knuth-Morris-Pratt) Algorithm

**Purpose**: Fast pattern matching in content (hashtags, keywords, profanity filter)

**Complexity**:
- Time: O(n + m)
- Space: O(m)

**Implementation**:

```java
package com.socialmedia.search.algorithms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class KMPAlgorithm {
    
    /**
     * KMP pattern matching
     * @param text Text to search in
     * @param pattern Pattern to find
     * @return List of starting indices where pattern is found
     */
    public List<Integer> search(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();
        
        if (pattern.isEmpty() || text.length() < pattern.length()) {
            return matches;
        }
        
        int[] lps = computeLPSArray(pattern);
        
        int i = 0; // Index for text
        int j = 0; // Index for pattern
        
        while (i < text.length()) {
            if (pattern.charAt(j) == text.charAt(i)) {
                i++;
                j++;
            }
            
            if (j == pattern.length()) {
                matches.add(i - j);
                j = lps[j - 1];
            } else if (i < text.length() && pattern.charAt(j) != text.charAt(i)) {
                if (j != 0) {
                    j = lps[j - 1];
                } else {
                    i++;
                }
            }
        }
        
        return matches;
    }
    
    /**
     * Compute Longest Proper Prefix which is also Suffix array
     */
    private int[] computeLPSArray(String pattern) {
        int m = pattern.length();
        int[] lps = new int[m];
        int len = 0;
        int i = 1;
        
        lps[0] = 0;
        
        while (i < m) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else {
                if (len != 0) {
                    len = lps[len - 1];
                } else {
                    lps[i] = 0;
                    i++;
                }
            }
        }
        
        return lps;
    }
    
    /**
     * Case-insensitive search
     */
    public List<Integer> searchCaseInsensitive(String text, String pattern) {
        return search(text.toLowerCase(), pattern.toLowerCase());
    }
    
    /**
     * Count occurrences of pattern in text
     */
    public int countOccurrences(String text, String pattern) {
        return search(text, pattern).size();
    }
}
```

---

### 3.2 Aho-Corasick Algorithm

**Purpose**: Multiple pattern matching (profanity filter, keyword detection)

**Complexity**:
- Time: O(n + m + z) where n=text length, m=total pattern length, z=matches
- Space: O(m)

**Implementation**:

```java
package com.socialmedia.search.algorithms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class AhoCorasickAlgorithm {
    
    private static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        TrieNode failureLink = null;
        Set<String> output = new HashSet<>();
    }
    
    private final TrieNode root = new TrieNode();
    
    /**
     * Build Aho-Corasick automaton from patterns
     */
    public void buildAutomaton(List<String> patterns) {
        // Build trie
        for (String pattern : patterns) {
            TrieNode current = root;
            for (char ch : pattern.toCharArray()) {
                current = current.children.computeIfAbsent(ch, k -> new TrieNode());
            }
            current.output.add(pattern);
        }
        
        // Build failure links using BFS
        Queue<TrieNode> queue = new LinkedList<>();
        
        // All first level nodes have failure link to root
        for (TrieNode child : root.children.values()) {
            child.failureLink = root;
            queue.offer(child);
        }
        
        while (!queue.isEmpty()) {
            TrieNode current = queue.poll();
            
            for (Map.Entry<Character, TrieNode> entry : current.children.entrySet()) {
                char ch = entry.getKey();
                TrieNode child = entry.getValue();
                queue.offer(child);
                
                // Find failure link
                TrieNode failure = current.failureLink;
                while (failure != null && !failure.children.containsKey(ch)) {
                    failure = failure.failureLink;
                }
                
                child.failureLink = (failure != null) ? failure.children.get(ch) : root;
                
                // Merge outputs
                if (child.failureLink != null) {
                    child.output.addAll(child.failureLink.output);
                }
            }
        }
    }
    
    /**
     * Search for all patterns in text
     * @return Map of pattern -> list of positions where found
     */
    public Map<String, List<Integer>> searchAll(String text) {
        Map<String, List<Integer>> results = new HashMap<>();
        TrieNode current = root;
        
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            
            // Follow failure links until we find a match or reach root
            while (current != root && !current.children.containsKey(ch)) {
                current = current.failureLink;
            }
            
            if (current.children.containsKey(ch)) {
                current = current.children.get(ch);
            }
            
            // Record all matches at this position
            for (String pattern : current.output) {
                results.computeIfAbsent(pattern, k -> new ArrayList<>())
                      .add(i - pattern.length() + 1);
            }
        }
        
        return results;
    }
    
    /**
     * Check if text contains any banned words
     */
    public boolean containsProfanity(String text, List<String> bannedWords) {
        buildAutomaton(bannedWords);
        Map<String, List<Integer>> matches = searchAll(text.toLowerCase());
        return !matches.isEmpty();
    }
}
```

---

### 3.3 Rabin-Karp Algorithm

**Purpose**: Fast string matching with rolling hash (copyright detection)

**Complexity**:
- Time: O(n + m) average, O(n × m) worst case
- Space: O(1)

**Implementation**:

```java
package com.socialmedia.search.algorithms;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class RabinKarpAlgorithm {
    
    private static final int PRIME = 101;
    private static final int BASE = 256;
    
    /**
     * Rabin-Karp with rolling hash
     */
    public List<Integer> search(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();
        int n = text.length();
        int m = pattern.length();
        
        if (m > n) return matches;
        
        long patternHash = hash(pattern, m);
        long textHash = hash(text.substring(0, m), m);
        long h = 1;
        
        // Calculate h = BASE^(m-1) % PRIME
        for (int i = 0; i < m - 1; i++) {
            h = (h * BASE) % PRIME;
        }
        
        for (int i = 0; i <= n - m; i++) {
            if (patternHash == textHash) {
                // Hash match - verify actual string
                if (text.substring(i, i + m).equals(pattern)) {
                    matches.add(i);
                }
            }
            
            // Calculate hash for next window
            if (i < n - m) {
                textHash = (BASE * (textHash - text.charAt(i) * h) 
                          + text.charAt(i + m)) % PRIME;
                
                if (textHash < 0) {
                    textHash += PRIME;
                }
            }
        }
        
        return matches;
    }
    
    private long hash(String str, int len) {
        long hashValue = 0;
        for (int i = 0; i < len; i++) {
            hashValue = (hashValue * BASE + str.charAt(i)) % PRIME;
        }
        return hashValue;
    }
}
```

---

## 4. Autocomplete & Suggestions

### 4.1 Trie (Prefix Tree)

**Purpose**: Fast hashtag/username autocomplete

**Complexity**:
- Insert: O(m) where m = string length
- Search: O(m)
- Prefix search: O(p + n) where p = prefix length, n = results

**Implementation**:

```java
package com.socialmedia.search.datastructures;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class TrieStructure {
    
    @Data
    private static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        boolean isEndOfWord = false;
        int frequency = 0;  // For ranking suggestions
        String fullWord = null;
    }
    
    private final TrieNode root = new TrieNode();
    
    /**
     * Insert word into trie
     */
    public void insert(String word) {
        TrieNode current = root;
        
        for (char ch : word.toCharArray()) {
            current = current.children.computeIfAbsent(ch, k -> new TrieNode());
        }
        
        current.isEndOfWord = true;
        current.frequency++;
        current.fullWord = word;
    }
    
    /**
     * Search for exact word
     */
    public boolean search(String word) {
        TrieNode node = findNode(word);
        return node != null && node.isEndOfWord;
    }
    
    /**
     * Check if any word starts with prefix
     */
    public boolean startsWith(String prefix) {
        return findNode(prefix) != null;
    }
    
    /**
     * Get all words with given prefix (autocomplete)
     */
    public List<String> autocomplete(String prefix, int limit) {
        TrieNode prefixNode = findNode(prefix);
        
        if (prefixNode == null) {
            return Collections.emptyList();
        }
        
        List<String> suggestions = new ArrayList<>();
        dfsCollect(prefixNode, suggestions, limit);
        
        // Sort by frequency (most popular first)
        suggestions.sort((a, b) -> {
            TrieNode nodeA = findNode(a);
            TrieNode nodeB = findNode(b);
            return Integer.compare(nodeB.frequency, nodeA.frequency);
        });
        
        return suggestions.subList(0, Math.min(limit, suggestions.size()));
    }
    
    private TrieNode findNode(String prefix) {
        TrieNode current = root;
        
        for (char ch : prefix.toCharArray()) {
            TrieNode child = current.children.get(ch);
            if (child == null) {
                return null;
            }
            current = child;
        }
        
        return current;
    }
    
    private void dfsCollect(TrieNode node, List<String> results, int limit) {
        if (results.size() >= limit) {
            return;
        }
        
        if (node.isEndOfWord) {
            results.add(node.fullWord);
        }
        
        for (TrieNode child : node.children.values()) {
            dfsCollect(child, results, limit);
        }
    }
    
    /**
     * Delete word from trie
     */
    public boolean delete(String word) {
        return deleteRecursive(root, word, 0);
    }
    
    private boolean deleteRecursive(TrieNode current, String word, int index) {
        if (index == word.length()) {
            if (!current.isEndOfWord) {
                return false;
            }
            current.isEndOfWord = false;
            return current.children.isEmpty();
        }
        
        char ch = word.charAt(index);
        TrieNode node = current.children.get(ch);
        
        if (node == null) {
            return false;
        }
        
        boolean shouldDeleteCurrentNode = deleteRecursive(node, word, index + 1);
        
        if (shouldDeleteCurrentNode) {
            current.children.remove(ch);
            return current.children.isEmpty() && !current.isEndOfWord;
        }
        
        return false;
    }
}
```

---

## 5. Service Integration Examples

### 5.1 Spam Detection Service

```java
package com.socialmedia.comment.service;

import com.socialmedia.comment.algorithms.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpamDetectionService {
    
    private final EditDistanceAlgorithm editDistance;
    private final LCSAlgorithm lcsAlgorithm;
    private final AhoCorasickAlgorithm ahoCorasick;
    
    private static final double SPAM_THRESHOLD = 0.90; // 90% similar = spam
    private static final List<String> BANNED_WORDS = Arrays.asList(
        "spam", "scam", "click here", "buy now" // etc.
    );
    
    /**
     * Check if comment is spam
     */
    public boolean isSpam(String commentText, List<String> recentComments) {
        // Check for profanity/banned words
        if (ahoCorasick.containsProfanity(commentText, BANNED_WORDS)) {
            log.warn("Comment contains banned words");
            return true;
        }
        
        // Check similarity with recent comments
        for (String recent : recentComments) {
            double similarity = editDistance.calculateSimilarity(commentText, recent);
            
            if (similarity >= SPAM_THRESHOLD) {
                log.warn("Comment is too similar to recent comment: similarity = {}", similarity);
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Find duplicate comments
     */
    public Map<String, List<String>> findDuplicates(List<String> comments) {
        Map<String, List<String>> duplicates = new HashMap<>();
        
        for (int i = 0; i < comments.size(); i++) {
            for (int j = i + 1; j < comments.size(); j++) {
                double similarity = lcsAlgorithm.calculateSimilarity(
                    comments.get(i), 
                    comments.get(j)
                );
                
                if (similarity >= 0.80) {
                    duplicates.computeIfAbsent(comments.get(i), k -> new ArrayList<>())
                             .add(comments.get(j));
                }
            }
        }
        
        return duplicates;
    }
}
```

---

## 6. Performance Optimization Tips

### 6.1 Memoization for DP

```java
// Use caching for expensive DP computations
@Cacheable(value = "edit-distance", key = "#s1 + ':' + #s2")
public int cachedEditDistance(String s1, String s2) {
    return editDistance(s1, s2);
}
```

### 6.2 Parallel Processing

```java
// Process comments in parallel
List<Comment> filteredComments = comments.parallelStream()
    .filter(comment -> !spamDetectionService.isSpam(comment.getText(), recentComments))
    .collect(Collectors.toList());
```

---

## 7. Testing & Benchmarks

```java
@SpringBootTest
class AlgorithmPerformanceTest {
    
    @Test
    void benchmarkEditDistance() {
        String s1 = generateRandomString(1000);
        String s2 = generateRandomString(1000);
        
        long start = System.nanoTime();
        int distance = editDistance.editDistance(s1, s2);
        long end = System.nanoTime();
        
        log.info("Edit distance computed in {} ms", (end - start) / 1_000_000);
        assertTrue((end - start) / 1_000_000 < 100); // Should be < 100ms
    }
}
```

---

**Implementation Timeline**:
- Month 1-2: LCS & Edit Distance for spam detection
- Month 3-4: KMP & Aho-Corasick for search
- Month 5-6: Trie for autocomplete
- Month 7-8: Knapsack for comment optimization

---

**Last Updated**: November 13, 2025  
**Status**: 📋 Ready for Implementation

