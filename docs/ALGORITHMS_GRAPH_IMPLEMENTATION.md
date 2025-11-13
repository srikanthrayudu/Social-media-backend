# 📊 Graph Algorithms Implementation Guide

## Social Graph Service - Detailed Design

**Service Name**: `social-graph-service`  
**Port**: `8086`  
**Database**: PostgreSQL (graphdb)  
**Priority**: HIGH 🔴  
**Timeline**: Q1 2026

---

## 📋 Table of Contents
1. [Service Architecture](#service-architecture)
2. [Database Schema](#database-schema)
3. [Algorithm Implementations](#algorithm-implementations)
4. [API Endpoints](#api-endpoints)
5. [Performance Optimization](#performance-optimization)
6. [Testing Strategy](#testing-strategy)

---

## 🏗️ Service Architecture

### Technology Stack
```yaml
Framework: Spring Boot 3.2+
Language: Java 23
Database: PostgreSQL 16
Cache: Redis 7
Message Queue: RabbitMQ
Service Discovery: Eureka
API Gateway: Spring Cloud Gateway
```

### Service Structure
```
social-graph-service/
├── src/main/java/com/socialmedia/graph/
│   ├── SocialGraphApplication.java
│   ├── config/
│   │   ├── RedisConfig.java
│   │   ├── SecurityConfig.java
│   │   └── GraphConfig.java
│   ├── domain/
│   │   ├── entity/
│   │   │   ├── UserNode.java
│   │   │   ├── Connection.java
│   │   │   ├── Community.java
│   │   │   └── InfluenceScore.java
│   │   ├── enums/
│   │   │   ├── ConnectionType.java      // FOLLOW, FRIEND, BLOCK
│   │   │   ├── ConnectionStatus.java    // PENDING, ACCEPTED, REJECTED
│   │   │   └── PrivacyLevel.java        // PUBLIC, PRIVATE, FRIENDS_ONLY
│   │   └── graph/
│   │       ├── Graph.java               // Graph representation
│   │       ├── AdjacencyList.java
│   │       └── WeightedEdge.java
│   ├── algorithms/
│   │   ├── traversal/
│   │   │   ├── BFSAlgorithm.java
│   │   │   ├── DFSAlgorithm.java
│   │   │   └── BidirectionalBFS.java
│   │   ├── shortest_path/
│   │   │   ├── DijkstraAlgorithm.java
│   │   │   ├── BellmanFordAlgorithm.java
│   │   │   └── FloydWarshallAlgorithm.java
│   │   ├── mst/
│   │   │   ├── KruskalAlgorithm.java
│   │   │   └── PrimAlgorithm.java
│   │   ├── scc/
│   │   │   ├── TarjanSCC.java
│   │   │   └── KosarajuSCC.java
│   │   ├── community/
│   │   │   ├── LouvainMethod.java
│   │   │   ├── GirvanNewman.java
│   │   │   └── LabelPropagation.java
│   │   └── ranking/
│   │       ├── PageRankAlgorithm.java
│   │       ├── HITSAlgorithm.java
│   │       └── BetweennessCentrality.java
│   ├── repository/
│   │   ├── UserNodeRepository.java
│   │   ├── ConnectionRepository.java
│   │   ├── CommunityRepository.java
│   │   └── InfluenceScoreRepository.java
│   ├── service/
│   │   ├── GraphService.java
│   │   ├── FriendRecommendationService.java
│   │   ├── CommunityDetectionService.java
│   │   ├── InfluenceAnalysisService.java
│   │   ├── PathFindingService.java
│   │   └── GraphBuildingService.java
│   ├── controller/
│   │   ├── SocialGraphController.java
│   │   ├── RecommendationController.java
│   │   └── AnalyticsController.java
│   └── dto/
│       ├── FriendSuggestionDTO.java
│       ├── ConnectionPathDTO.java
│       ├── CommunityDTO.java
│       └── InfluenceScoreDTO.java
├── src/test/java/
│   ├── algorithms/
│   │   ├── BFSAlgorithmTest.java
│   │   └── PageRankTest.java
│   └── integration/
│       └── GraphServiceIntegrationTest.java
└── pom.xml
```

---

## 🗄️ Database Schema

### PostgreSQL Schema (graphdb)

```sql
-- Users representation in graph
CREATE TABLE user_nodes (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,          -- FK to users.id in userdb
    username VARCHAR(50) NOT NULL,
    influence_score DOUBLE PRECISION DEFAULT 0.0,
    follower_count INTEGER DEFAULT 0,
    following_count INTEGER DEFAULT 0,
    privacy_level VARCHAR(20) DEFAULT 'PUBLIC',
    is_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Connections/Edges in the graph
CREATE TABLE connections (
    id BIGSERIAL PRIMARY KEY,
    from_user_id BIGINT NOT NULL,            -- Source user
    to_user_id BIGINT NOT NULL,              -- Target user
    connection_type VARCHAR(20) NOT NULL,     -- FOLLOW, FRIEND, BLOCK, MUTE
    status VARCHAR(20) DEFAULT 'ACCEPTED',    -- PENDING, ACCEPTED, REJECTED
    weight DOUBLE PRECISION DEFAULT 1.0,      -- Connection strength (0.0 - 1.0)
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_from_user FOREIGN KEY (from_user_id) REFERENCES user_nodes(user_id),
    CONSTRAINT fk_to_user FOREIGN KEY (to_user_id) REFERENCES user_nodes(user_id),
    CONSTRAINT unique_connection UNIQUE (from_user_id, to_user_id, connection_type)
);

-- Indexes for performance
CREATE INDEX idx_connections_from ON connections(from_user_id);
CREATE INDEX idx_connections_to ON connections(to_user_id);
CREATE INDEX idx_connections_type ON connections(connection_type);
CREATE INDEX idx_connections_status ON connections(status);
CREATE INDEX idx_user_influence ON user_nodes(influence_score DESC);

-- Communities detected by algorithms
CREATE TABLE communities (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100),
    description TEXT,
    member_count INTEGER DEFAULT 0,
    detection_algorithm VARCHAR(50),          -- LOUVAIN, LABEL_PROPAGATION, etc.
    modularity_score DOUBLE PRECISION,        -- Quality metric
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Community memberships
CREATE TABLE community_members (
    id BIGSERIAL PRIMARY KEY,
    community_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    join_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_community FOREIGN KEY (community_id) REFERENCES communities(id),
    CONSTRAINT fk_member FOREIGN KEY (user_id) REFERENCES user_nodes(user_id),
    CONSTRAINT unique_membership UNIQUE (community_id, user_id)
);

-- Pre-computed influence scores
CREATE TABLE influence_scores (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    algorithm VARCHAR(50) NOT NULL,           -- PAGERANK, HITS, BETWEENNESS
    score DOUBLE PRECISION NOT NULL,
    rank INTEGER,
    computed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_influence FOREIGN KEY (user_id) REFERENCES user_nodes(user_id),
    CONSTRAINT unique_user_algorithm UNIQUE (user_id, algorithm)
);

CREATE INDEX idx_influence_algorithm_score ON influence_scores(algorithm, score DESC);

-- Shortest paths cache (for frequently queried paths)
CREATE TABLE shortest_paths_cache (
    id BIGSERIAL PRIMARY KEY,
    from_user_id BIGINT NOT NULL,
    to_user_id BIGINT NOT NULL,
    path_length INTEGER,
    path_nodes BIGINT[],                      -- Array of user IDs in path
    computed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,
    CONSTRAINT unique_path UNIQUE (from_user_id, to_user_id)
);

CREATE INDEX idx_shortest_paths_from ON shortest_paths_cache(from_user_id);
CREATE INDEX idx_shortest_paths_expires ON shortest_paths_cache(expires_at);
```

---

## 🧮 Algorithm Implementations

### 1. Breadth-First Search (BFS)

**Purpose**: Friend suggestions (friends-of-friends), shortest path in unweighted graphs

**Complexity**: 
- Time: O(V + E)
- Space: O(V)

**Implementation**:

```java
package com.socialmedia.graph.algorithms.traversal;

import com.socialmedia.graph.domain.graph.Graph;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class BFSAlgorithm {
    
    /**
     * Find all users within K degrees of separation
     * @param graph The social graph
     * @param startUserId Starting user
     * @param maxDepth Maximum degrees of separation (typically 2-3)
     * @return Map of userId -> distance from start
     */
    public Map<Long, Integer> findUsersWithinDegrees(
            Graph graph, 
            Long startUserId, 
            int maxDepth) {
        
        Map<Long, Integer> distances = new HashMap<>();
        Queue<Long> queue = new LinkedList<>();
        
        queue.offer(startUserId);
        distances.put(startUserId, 0);
        
        while (!queue.isEmpty()) {
            Long currentUser = queue.poll();
            int currentDistance = distances.get(currentUser);
            
            // Stop if we've reached max depth
            if (currentDistance >= maxDepth) {
                continue;
            }
            
            // Explore neighbors
            for (Long neighbor : graph.getNeighbors(currentUser)) {
                if (!distances.containsKey(neighbor)) {
                    distances.put(neighbor, currentDistance + 1);
                    queue.offer(neighbor);
                }
            }
        }
        
        log.info("BFS found {} users within {} degrees of user {}", 
                distances.size(), maxDepth, startUserId);
        
        return distances;
    }
    
    /**
     * Find shortest path between two users (unweighted)
     * @return List of user IDs representing the path, or empty if no path exists
     */
    public List<Long> findShortestPath(Graph graph, Long fromUserId, Long toUserId) {
        if (fromUserId.equals(toUserId)) {
            return List.of(fromUserId);
        }
        
        Map<Long, Long> parent = new HashMap<>();
        Queue<Long> queue = new LinkedList<>();
        Set<Long> visited = new HashSet<>();
        
        queue.offer(fromUserId);
        visited.add(fromUserId);
        parent.put(fromUserId, null);
        
        while (!queue.isEmpty()) {
            Long current = queue.poll();
            
            if (current.equals(toUserId)) {
                // Reconstruct path
                return reconstructPath(parent, fromUserId, toUserId);
            }
            
            for (Long neighbor : graph.getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    queue.offer(neighbor);
                }
            }
        }
        
        log.warn("No path found between user {} and user {}", fromUserId, toUserId);
        return Collections.emptyList();
    }
    
    private List<Long> reconstructPath(Map<Long, Long> parent, Long start, Long end) {
        List<Long> path = new ArrayList<>();
        Long current = end;
        
        while (current != null) {
            path.add(current);
            current = parent.get(current);
        }
        
        Collections.reverse(path);
        return path;
    }
    
    /**
     * Bidirectional BFS - faster for finding paths in large graphs
     * Complexity: O(b^(d/2)) instead of O(b^d)
     */
    public List<Long> findShortestPathBidirectional(
            Graph graph, 
            Long fromUserId, 
            Long toUserId) {
        
        if (fromUserId.equals(toUserId)) {
            return List.of(fromUserId);
        }
        
        // Forward search from start
        Map<Long, Long> parentForward = new HashMap<>();
        Queue<Long> queueForward = new LinkedList<>();
        Set<Long> visitedForward = new HashSet<>();
        
        // Backward search from end
        Map<Long, Long> parentBackward = new HashMap<>();
        Queue<Long> queueBackward = new LinkedList<>();
        Set<Long> visitedBackward = new HashSet<>();
        
        queueForward.offer(fromUserId);
        visitedForward.add(fromUserId);
        parentForward.put(fromUserId, null);
        
        queueBackward.offer(toUserId);
        visitedBackward.add(toUserId);
        parentBackward.put(toUserId, null);
        
        while (!queueForward.isEmpty() && !queueBackward.isEmpty()) {
            // Expand from the smaller frontier
            if (queueForward.size() <= queueBackward.size()) {
                Long meetingPoint = expandLevel(graph, queueForward, visitedForward, 
                                               parentForward, visitedBackward);
                if (meetingPoint != null) {
                    return reconstructBidirectionalPath(parentForward, parentBackward, 
                                                       fromUserId, toUserId, meetingPoint);
                }
            } else {
                Long meetingPoint = expandLevel(graph, queueBackward, visitedBackward, 
                                               parentBackward, visitedForward);
                if (meetingPoint != null) {
                    return reconstructBidirectionalPath(parentForward, parentBackward, 
                                                       fromUserId, toUserId, meetingPoint);
                }
            }
        }
        
        return Collections.emptyList();
    }
    
    private Long expandLevel(Graph graph, Queue<Long> queue, Set<Long> visited, 
                            Map<Long, Long> parent, Set<Long> otherVisited) {
        int levelSize = queue.size();
        
        for (int i = 0; i < levelSize; i++) {
            Long current = queue.poll();
            
            for (Long neighbor : graph.getNeighbors(current)) {
                if (otherVisited.contains(neighbor)) {
                    return neighbor; // Meeting point found!
                }
                
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    queue.offer(neighbor);
                }
            }
        }
        
        return null;
    }
    
    private List<Long> reconstructBidirectionalPath(
            Map<Long, Long> parentForward,
            Map<Long, Long> parentBackward,
            Long start, Long end, Long meetingPoint) {
        
        List<Long> pathFromStart = new ArrayList<>();
        Long current = meetingPoint;
        while (current != null) {
            pathFromStart.add(current);
            current = parentForward.get(current);
        }
        Collections.reverse(pathFromStart);
        
        List<Long> pathFromEnd = new ArrayList<>();
        current = parentBackward.get(meetingPoint);
        while (current != null) {
            pathFromEnd.add(current);
            current = parentBackward.get(current);
        }
        
        pathFromStart.addAll(pathFromEnd);
        return pathFromStart;
    }
}
```

---

### 2. Depth-First Search (DFS)

**Purpose**: Community detection, connected components, cycle detection

**Complexity**:
- Time: O(V + E)
- Space: O(V)

**Implementation**:

```java
package com.socialmedia.graph.algorithms.traversal;

import com.socialmedia.graph.domain.graph.Graph;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class DFSAlgorithm {
    
    /**
     * Find all connected components in the graph
     * @return List of components, each component is a set of user IDs
     */
    public List<Set<Long>> findConnectedComponents(Graph graph) {
        Set<Long> visited = new HashSet<>();
        List<Set<Long>> components = new ArrayList<>();
        
        for (Long userId : graph.getAllNodes()) {
            if (!visited.contains(userId)) {
                Set<Long> component = new HashSet<>();
                dfsRecursive(graph, userId, visited, component);
                components.add(component);
            }
        }
        
        log.info("Found {} connected components", components.size());
        return components;
    }
    
    private void dfsRecursive(Graph graph, Long userId, 
                             Set<Long> visited, Set<Long> component) {
        visited.add(userId);
        component.add(userId);
        
        for (Long neighbor : graph.getNeighbors(userId)) {
            if (!visited.contains(neighbor)) {
                dfsRecursive(graph, neighbor, visited, component);
            }
        }
    }
    
    /**
     * Iterative DFS using stack
     */
    public Set<Long> dfsIterative(Graph graph, Long startUserId) {
        Set<Long> visited = new HashSet<>();
        Stack<Long> stack = new Stack<>();
        
        stack.push(startUserId);
        
        while (!stack.isEmpty()) {
            Long current = stack.pop();
            
            if (!visited.contains(current)) {
                visited.add(current);
                
                // Add neighbors to stack
                for (Long neighbor : graph.getNeighbors(current)) {
                    if (!visited.contains(neighbor)) {
                        stack.push(neighbor);
                    }
                }
            }
        }
        
        return visited;
    }
    
    /**
     * Detect cycles in directed graph
     */
    public boolean hasCycle(Graph graph) {
        Set<Long> visited = new HashSet<>();
        Set<Long> recursionStack = new HashSet<>();
        
        for (Long userId : graph.getAllNodes()) {
            if (!visited.contains(userId)) {
                if (hasCycleDFS(graph, userId, visited, recursionStack)) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    private boolean hasCycleDFS(Graph graph, Long userId, 
                               Set<Long> visited, Set<Long> recursionStack) {
        visited.add(userId);
        recursionStack.add(userId);
        
        for (Long neighbor : graph.getNeighbors(userId)) {
            if (!visited.contains(neighbor)) {
                if (hasCycleDFS(graph, neighbor, visited, recursionStack)) {
                    return true;
                }
            } else if (recursionStack.contains(neighbor)) {
                return true; // Back edge found - cycle detected
            }
        }
        
        recursionStack.remove(userId);
        return false;
    }
}
```

---

### 3. Dijkstra's Shortest Path

**Purpose**: Shortest weighted path (e.g., considering connection strength)

**Complexity**:
- Time: O((V + E) log V) with priority queue
- Space: O(V)

**Implementation**:

```java
package com.socialmedia.graph.algorithms.shortest_path;

import com.socialmedia.graph.domain.graph.Graph;
import com.socialmedia.graph.domain.graph.WeightedEdge;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class DijkstraAlgorithm {
    
    /**
     * Find shortest weighted path using Dijkstra's algorithm
     * Weight represents connection strength: higher weight = stronger connection
     * We use (1 - weight) as distance so that stronger connections are preferred
     */
    public Map<Long, Double> findShortestDistances(
            Graph graph, 
            Long startUserId) {
        
        Map<Long, Double> distances = new HashMap<>();
        PriorityQueue<NodeDistance> pq = new PriorityQueue<>(
            Comparator.comparingDouble(nd -> nd.distance)
        );
        
        // Initialize distances
        for (Long userId : graph.getAllNodes()) {
            distances.put(userId, Double.MAX_VALUE);
        }
        distances.put(startUserId, 0.0);
        
        pq.offer(new NodeDistance(startUserId, 0.0));
        
        while (!pq.isEmpty()) {
            NodeDistance current = pq.poll();
            Long currentUser = current.userId;
            double currentDistance = current.distance;
            
            // Skip if we've found a better path
            if (currentDistance > distances.get(currentUser)) {
                continue;
            }
            
            // Explore neighbors
            for (WeightedEdge edge : graph.getWeightedEdges(currentUser)) {
                Long neighbor = edge.getToUserId();
                double edgeWeight = 1.0 - edge.getWeight(); // Convert to distance
                double newDistance = currentDistance + edgeWeight;
                
                if (newDistance < distances.get(neighbor)) {
                    distances.put(neighbor, newDistance);
                    pq.offer(new NodeDistance(neighbor, newDistance));
                }
            }
        }
        
        return distances;
    }
    
    /**
     * Find shortest path with actual path reconstruction
     */
    public PathResult findShortestPath(
            Graph graph, 
            Long fromUserId, 
            Long toUserId) {
        
        Map<Long, Double> distances = new HashMap<>();
        Map<Long, Long> previous = new HashMap<>();
        PriorityQueue<NodeDistance> pq = new PriorityQueue<>(
            Comparator.comparingDouble(nd -> nd.distance)
        );
        
        // Initialize
        for (Long userId : graph.getAllNodes()) {
            distances.put(userId, Double.MAX_VALUE);
        }
        distances.put(fromUserId, 0.0);
        pq.offer(new NodeDistance(fromUserId, 0.0));
        
        while (!pq.isEmpty()) {
            NodeDistance current = pq.poll();
            Long currentUser = current.userId;
            
            // Found target
            if (currentUser.equals(toUserId)) {
                break;
            }
            
            double currentDistance = current.distance;
            if (currentDistance > distances.get(currentUser)) {
                continue;
            }
            
            for (WeightedEdge edge : graph.getWeightedEdges(currentUser)) {
                Long neighbor = edge.getToUserId();
                double edgeWeight = 1.0 - edge.getWeight();
                double newDistance = currentDistance + edgeWeight;
                
                if (newDistance < distances.get(neighbor)) {
                    distances.put(neighbor, newDistance);
                    previous.put(neighbor, currentUser);
                    pq.offer(new NodeDistance(neighbor, newDistance));
                }
            }
        }
        
        // Reconstruct path
        List<Long> path = reconstructPath(previous, fromUserId, toUserId);
        double totalDistance = distances.getOrDefault(toUserId, Double.MAX_VALUE);
        
        return new PathResult(path, totalDistance, path.isEmpty() ? 0 : path.size() - 1);
    }
    
    private List<Long> reconstructPath(Map<Long, Long> previous, Long start, Long end) {
        List<Long> path = new ArrayList<>();
        Long current = end;
        
        while (current != null && !current.equals(start)) {
            path.add(current);
            current = previous.get(current);
        }
        
        if (current == null) {
            return Collections.emptyList(); // No path found
        }
        
        path.add(start);
        Collections.reverse(path);
        return path;
    }
    
    // Helper classes
    private static class NodeDistance {
        Long userId;
        double distance;
        
        NodeDistance(Long userId, double distance) {
            this.userId = userId;
            this.distance = distance;
        }
    }
    
    public static class PathResult {
        private final List<Long> path;
        private final double totalDistance;
        private final int hopCount;
        
        public PathResult(List<Long> path, double totalDistance, int hopCount) {
            this.path = path;
            this.totalDistance = totalDistance;
            this.hopCount = hopCount;
        }
        
        public List<Long> getPath() { return path; }
        public double getTotalDistance() { return totalDistance; }
        public int getHopCount() { return hopCount; }
        public boolean pathExists() { return !path.isEmpty(); }
    }
}
```

---

### 4. PageRank Algorithm

**Purpose**: Identify influential users in the network

**Complexity**:
- Time: O(k · (V + E)) where k = number of iterations (typically 10-20)
- Space: O(V)

**Implementation**:

```java
package com.socialmedia.graph.algorithms.ranking;

import com.socialmedia.graph.domain.graph.Graph;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class PageRankAlgorithm {
    
    private static final double DAMPING_FACTOR = 0.85;
    private static final double CONVERGENCE_THRESHOLD = 1e-6;
    private static final int MAX_ITERATIONS = 100;
    
    /**
     * Calculate PageRank scores for all users
     * @param graph The social graph
     * @return Map of userId -> PageRank score
     */
    public Map<Long, Double> calculatePageRank(Graph graph) {
        Set<Long> nodes = graph.getAllNodes();
        int n = nodes.size();
        
        if (n == 0) {
            return Collections.emptyMap();
        }
        
        // Initialize all scores to 1/n
        Map<Long, Double> pageRank = new HashMap<>();
        Map<Long, Double> newPageRank = new HashMap<>();
        
        for (Long userId : nodes) {
            pageRank.put(userId, 1.0 / n);
        }
        
        int iteration = 0;
        double maxDiff;
        
        do {
            maxDiff = 0.0;
            
            // Calculate new PageRank for each node
            for (Long userId : nodes) {
                double sum = 0.0;
                
                // Sum contributions from incoming edges
                for (Long incomingUser : graph.getIncomingNeighbors(userId)) {
                    int outDegree = graph.getOutDegree(incomingUser);
                    if (outDegree > 0) {
                        sum += pageRank.get(incomingUser) / outDegree;
                    }
                }
                
                // PageRank formula: (1-d)/n + d * sum
                double newRank = (1.0 - DAMPING_FACTOR) / n + DAMPING_FACTOR * sum;
                newPageRank.put(userId, newRank);
                
                // Track convergence
                double diff = Math.abs(newRank - pageRank.get(userId));
                maxDiff = Math.max(maxDiff, diff);
            }
            
            // Swap maps
            Map<Long, Double> temp = pageRank;
            pageRank = newPageRank;
            newPageRank = temp;
            
            iteration++;
            
            if (iteration % 10 == 0) {
                log.debug("PageRank iteration {}: max diff = {}", iteration, maxDiff);
            }
            
        } while (maxDiff > CONVERGENCE_THRESHOLD && iteration < MAX_ITERATIONS);
        
        log.info("PageRank converged after {} iterations with max diff = {}", 
                iteration, maxDiff);
        
        return pageRank;
    }
    
    /**
     * Get top K influential users by PageRank
     */
    public List<UserScore> getTopInfluencers(Graph graph, int topK) {
        Map<Long, Double> pageRank = calculatePageRank(graph);
        
        PriorityQueue<UserScore> topUsers = new PriorityQueue<>(
            (a, b) -> Double.compare(b.score, a.score)
        );
        
        for (Map.Entry<Long, Double> entry : pageRank.entrySet()) {
            topUsers.offer(new UserScore(entry.getKey(), entry.getValue()));
        }
        
        List<UserScore> result = new ArrayList<>();
        for (int i = 0; i < topK && !topUsers.isEmpty(); i++) {
            result.add(topUsers.poll());
        }
        
        return result;
    }
    
    /**
     * Personalized PageRank - biased towards specific users
     * Useful for personalized friend recommendations
     */
    public Map<Long, Double> calculatePersonalizedPageRank(
            Graph graph, 
            Long targetUserId,
            Set<Long> seedUsers) {
        
        Set<Long> nodes = graph.getAllNodes();
        int n = nodes.size();
        
        Map<Long, Double> pageRank = new HashMap<>();
        Map<Long, Double> newPageRank = new HashMap<>();
        Map<Long, Double> personalization = new HashMap<>();
        
        // Initialize personalization vector
        for (Long userId : nodes) {
            if (seedUsers.contains(userId)) {
                personalization.put(userId, 1.0 / seedUsers.size());
            } else {
                personalization.put(userId, 0.0);
            }
            pageRank.put(userId, personalization.get(userId));
        }
        
        int iteration = 0;
        double maxDiff;
        
        do {
            maxDiff = 0.0;
            
            for (Long userId : nodes) {
                double sum = 0.0;
                
                for (Long incomingUser : graph.getIncomingNeighbors(userId)) {
                    int outDegree = graph.getOutDegree(incomingUser);
                    if (outDegree > 0) {
                        sum += pageRank.get(incomingUser) / outDegree;
                    }
                }
                
                // Use personalization vector instead of uniform distribution
                double newRank = (1.0 - DAMPING_FACTOR) * personalization.get(userId) 
                               + DAMPING_FACTOR * sum;
                newPageRank.put(userId, newRank);
                
                double diff = Math.abs(newRank - pageRank.get(userId));
                maxDiff = Math.max(maxDiff, diff);
            }
            
            Map<Long, Double> temp = pageRank;
            pageRank = newPageRank;
            newPageRank = temp;
            
            iteration++;
            
        } while (maxDiff > CONVERGENCE_THRESHOLD && iteration < MAX_ITERATIONS);
        
        log.info("Personalized PageRank converged after {} iterations", iteration);
        
        return pageRank;
    }
    
    public static class UserScore {
        private final Long userId;
        private final double score;
        
        public UserScore(Long userId, double score) {
            this.userId = userId;
            this.score = score;
        }
        
        public Long getUserId() { return userId; }
        public double getScore() { return score; }
    }
}
```

---

## 📡 API Endpoints

### REST API Specification

```java
@RestController
@RequestMapping("/api/v1/graph")
@RequiredArgsConstructor
@Slf4j
public class SocialGraphController {
    
    private final FriendRecommendationService recommendationService;
    private final PathFindingService pathFindingService;
    private final InfluenceAnalysisService influenceService;
    
    /**
     * GET /api/v1/graph/recommendations
     * Get friend suggestions for current user
     */
    @GetMapping("/recommendations")
    public ResponseEntity<FriendSuggestionsResponse> getFriendSuggestions(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "2") int maxDegrees) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        List<FriendSuggestionDTO> suggestions = 
            recommendationService.getSuggestions(currentUserId, maxDegrees, limit);
        
        return ResponseEntity.ok(new FriendSuggestionsResponse(suggestions));
    }
    
    /**
     * GET /api/v1/graph/path/{targetUserId}
     * Find connection path to another user
     */
    @GetMapping("/path/{targetUserId}")
    public ResponseEntity<ConnectionPathResponse> findConnectionPath(
            @PathVariable Long targetUserId) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        ConnectionPathDTO path = pathFindingService.findPath(currentUserId, targetUserId);
        
        return ResponseEntity.ok(new ConnectionPathResponse(path));
    }
    
    /**
     * GET /api/v1/graph/influencers
     * Get top influential users
     */
    @GetMapping("/influencers")
    public ResponseEntity<InfluencersResponse> getTopInfluencers(
            @RequestParam(defaultValue = "100") int limit) {
        
        List<InfluenceScoreDTO> influencers = influenceService.getTopInfluencers(limit);
        return ResponseEntity.ok(new InfluencersResponse(influencers));
    }
    
    /**
     * GET /api/v1/graph/communities
     * Get detected communities
     */
    @GetMapping("/communities")
    public ResponseEntity<CommunitiesResponse> getCommunities() {
        List<CommunityDTO> communities = communityService.getAllCommunities();
        return ResponseEntity.ok(new CommunitiesResponse(communities));
    }
    
    /**
     * POST /api/v1/graph/follow/{targetUserId}
     * Follow a user (creates edge in graph)
     */
    @PostMapping("/follow/{targetUserId}")
    public ResponseEntity<Void> followUser(@PathVariable Long targetUserId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        graphService.createConnection(currentUserId, targetUserId, ConnectionType.FOLLOW);
        return ResponseEntity.ok().build();
    }
    
    /**
     * DELETE /api/v1/graph/follow/{targetUserId}
     * Unfollow a user
     */
    @DeleteMapping("/follow/{targetUserId}")
    public ResponseEntity<Void> unfollowUser(@PathVariable Long targetUserId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        graphService.removeConnection(currentUserId, targetUserId, ConnectionType.FOLLOW);
        return ResponseEntity.ok().build();
    }
}
```

---

## ⚡ Performance Optimization

### Caching Strategy

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class GraphCachingService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final String CACHE_PREFIX = "graph:";
    private static final Duration CACHE_TTL = Duration.ofHours(6);
    
    /**
     * Cache friend suggestions (expensive BFS computation)
     */
    @Cacheable(value = "friend-suggestions", key = "#userId")
    public List<FriendSuggestionDTO> getCachedSuggestions(Long userId) {
        // Will be populated by @Cacheable if not in cache
        return null;
    }
    
    /**
     * Cache PageRank scores (computed periodically)
     */
    @Cacheable(value = "pagerank", key = "'all'")
    public Map<Long, Double> getCachedPageRank() {
        return null;
    }
    
    /**
     * Invalidate cache when graph changes
     */
    public void invalidateUserCache(Long userId) {
        redisTemplate.delete(CACHE_PREFIX + "suggestions:" + userId);
        redisTemplate.delete(CACHE_PREFIX + "paths:" + userId + ":*");
    }
}
```

### Batch Processing

```java
@Service
@Slf4j
public class GraphBatchProcessor {
    
    /**
     * Compute PageRank for all users (scheduled job)
     */
    @Scheduled(cron = "0 0 2 * * *") // 2 AM daily
    public void computePageRankBatch() {
        log.info("Starting batch PageRank computation");
        
        Graph graph = graphBuildingService.buildFullGraph();
        Map<Long, Double> pageRank = pageRankAlgorithm.calculatePageRank(graph);
        
        // Store in database
        influenceScoreRepository.saveAll(
            pageRank.entrySet().stream()
                .map(entry -> new InfluenceScore(
                    entry.getKey(), 
                    "PAGERANK", 
                    entry.getValue()
                ))
                .collect(Collectors.toList())
        );
        
        log.info("Completed PageRank computation for {} users", pageRank.size());
    }
    
    /**
     * Detect communities (scheduled job)
     */
    @Scheduled(cron = "0 0 3 * * *") // 3 AM daily
    public void detectCommunitiesBatch() {
        log.info("Starting community detection");
        
        Graph graph = graphBuildingService.buildFullGraph();
        List<Set<Long>> communities = communityDetectionAlgorithm.detect(graph);
        
        // Store communities
        communityService.saveCommunities(communities);
        
        log.info("Detected {} communities", communities.size());
    }
}
```

---

## 🧪 Testing Strategy

### Unit Tests

```java
@SpringBootTest
class BFSAlgorithmTest {
    
    @Test
    void testFriendSuggestions_TwoDegrees() {
        // Given: User A -> User B -> User C
        Graph graph = createTestGraph();
        graph.addEdge(1L, 2L);
        graph.addEdge(2L, 3L);
        
        BFSAlgorithm bfs = new BFSAlgorithm();
        
        // When: Find users within 2 degrees of User A
        Map<Long, Integer> result = bfs.findUsersWithinDegrees(graph, 1L, 2);
        
        // Then: Should find User B (1 degree) and User C (2 degrees)
        assertEquals(3, result.size());
        assertEquals(0, result.get(1L)); // Self
        assertEquals(1, result.get(2L)); // Direct friend
        assertEquals(2, result.get(3L)); // Friend of friend
    }
    
    @Test
    void testShortestPath_DirectConnection() {
        Graph graph = createTestGraph();
        graph.addEdge(1L, 2L);
        
        BFSAlgorithm bfs = new BFSAlgorithm();
        List<Long> path = bfs.findShortestPath(graph, 1L, 2L);
        
        assertEquals(Arrays.asList(1L, 2L), path);
    }
    
    @Test
    void testShortestPath_NoConnection() {
        Graph graph = createTestGraph();
        graph.addEdge(1L, 2L);
        graph.addEdge(3L, 4L);
        
        BFSAlgorithm bfs = new BFSAlgorithm();
        List<Long> path = bfs.findShortestPath(graph, 1L, 3L);
        
        assertTrue(path.isEmpty());
    }
}
```

### Performance Benchmarks

```java
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
public class GraphAlgorithmBenchmark {
    
    private Graph smallGraph;   // 1,000 users
    private Graph mediumGraph;  // 10,000 users
    private Graph largeGraph;   // 100,000 users
    
    @Setup
    public void setup() {
        smallGraph = GraphGenerator.generate(1000, 0.01);
        mediumGraph = GraphGenerator.generate(10000, 0.001);
        largeGraph = GraphGenerator.generate(100000, 0.0001);
    }
    
    @Benchmark
    public void bfsSmallGraph(Blackhole blackhole) {
        BFSAlgorithm bfs = new BFSAlgorithm();
        Map<Long, Integer> result = bfs.findUsersWithinDegrees(smallGraph, 1L, 2);
        blackhole.consume(result);
    }
    
    @Benchmark
    public void pageRankMediumGraph(Blackhole blackhole) {
        PageRankAlgorithm pageRank = new PageRankAlgorithm();
        Map<Long, Double> result = pageRank.calculatePageRank(mediumGraph);
        blackhole.consume(result);
    }
}
```

---

## 📈 Monitoring & Metrics

```java
@Component
@RequiredArgsConstructor
public class GraphMetrics {
    
    private final MeterRegistry meterRegistry;
    
    public void recordBFSExecution(long executionTime, int nodesVisited) {
        Timer.builder("graph.bfs.execution")
            .tag("algorithm", "bfs")
            .register(meterRegistry)
            .record(executionTime, TimeUnit.MILLISECONDS);
            
        Counter.builder("graph.bfs.nodes.visited")
            .register(meterRegistry)
            .increment(nodesVisited);
    }
    
    public void recordPageRankComputation(int iterations, double convergence) {
        Gauge.builder("graph.pagerank.iterations", () -> iterations)
            .register(meterRegistry);
            
        Gauge.builder("graph.pagerank.convergence", () -> convergence)
            .register(meterRegistry);
    }
}
```

---

**Next Steps**:
1. Implement basic graph structure and BFS
2. Add unit tests
3. Integrate with user-service
4. Deploy and monitor performance
5. Iterate based on metrics

---

**Last Updated**: November 13, 2025  
**Status**: 📋 Implementation Roadmap

