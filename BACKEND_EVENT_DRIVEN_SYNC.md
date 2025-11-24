# Event-Driven User Synchronization (Future Enhancement)

## 📋 Status: Future Implementation

This document outlines the **future** event-driven architecture for user synchronization.

**Current Implementation:** HTTP-based synchronous sync (see BACKEND_QUICK_FIX.md)  
**Future Goal:** Event-driven asynchronous sync with Kafka

---

## 🎯 Why Event-Driven?

### Current HTTP Sync Limitations

**What we have now:**
- ✅ Simple and easy to understand
- ✅ Works well for most cases
- ✅ Immediate synchronization
- ❌ Tight coupling between services
- ❌ User Service must be available during registration
- ❌ No automatic retry for failures
- ❌ Synchronous (blocks registration briefly)

**What event-driven offers:**
- ✅ **Loose Coupling**: Services don't directly depend on each other
- ✅ **Resilience**: User Service can be down temporarily
- ✅ **Automatic Retry**: Failed events are retried automatically
- ✅ **Scalability**: Can handle high load better
- ✅ **Audit Trail**: All events are logged
- ✅ **Multiple Consumers**: Other services can react to user events
- ✅ **Asynchronous**: Non-blocking operations

---

## 🏗️ Architecture Overview

### Event Flow

```
┌─────────────────┐
│    Frontend     │
│   Register      │
└────────┬────────┘
         │ POST /api/auth/register
         ▼
┌─────────────────────────────────────┐
│       API Gateway (8080)            │
└────────┬────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────┐
│    Auth Service (8084)              │
│                                     │
│  1. Create user in Auth DB          │
│  2. Publish: UserCreatedEvent       │
│     └─ Topic: user.events           │
│  3. Return success immediately      │
└────────┬────────────────────────────┘
         │
         │ Event: UserCreatedEvent
         ▼
    ┌─────────┐
    │  Kafka  │
    │ Broker  │
    └────┬────┘
         │
         │ Multiple Consumers
         ├──────────────┬──────────────┐
         │              │              │
         ▼              ▼              ▼
┌──────────────┐ ┌──────────┐ ┌──────────┐
│User Service  │ │Analytics │ │Email     │
│              │ │Service   │ │Service   │
│Create profile│ │Track user│ │Welcome   │
│              │ │signup    │ │email     │
└──────────────┘ └──────────┘ └──────────┘
```

---

## 📦 Technology Stack

### Option 1: Apache Kafka (Recommended for Production)

**Pros:**
- ✅ High throughput
- ✅ Distributed and fault-tolerant
- ✅ Message retention and replay
- ✅ Industry standard

**Cons:**
- ❌ More complex setup
- ❌ Requires ZooKeeper (or KRaft mode)
- ❌ Resource intensive

### Option 2: RabbitMQ

**Pros:**
- ✅ Easier to set up
- ✅ Good for smaller scale
- ✅ Flexible routing

**Cons:**
- ❌ Lower throughput than Kafka
- ❌ No message replay

### Option 3: Redis Streams

**Pros:**
- ✅ Lightweight
- ✅ Good for simple use cases
- ✅ Already using Redis

**Cons:**
- ❌ Limited durability
- ❌ Not designed for large-scale event streaming

---

## 🔧 Implementation Plan (Kafka)

### Phase 1: Infrastructure Setup

#### Docker Compose Addition

```yaml
services:
  zookeeper:
    image: confluentinc/cp-zookeeper:latest
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
      ZOOKEEPER_TICK_TIME: 2000
    ports:
      - "2181:2181"

  kafka:
    image: confluentinc/cp-kafka:latest
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
      - "9094:9094"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:9092,PLAINTEXT_HOST://localhost:9094
      KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT
      KAFKA_INTER_BROKER_LISTENER_NAME: PLAINTEXT
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1

  kafka-ui:
    image: provectuslabs/kafka-ui:latest
    depends_on:
      - kafka
    ports:
      - "8090:8080"
    environment:
      KAFKA_CLUSTERS_0_NAME: local
      KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS: kafka:9092
```

---

### Phase 2: Event Definitions

#### Event Models

```java
// UserCreatedEvent.java
package com.pm.events;

import java.time.Instant;

public class UserCreatedEvent {
    private String eventId;
    private Long userId;
    private String username;
    private String email;
    private String name;
    private Instant timestamp;
    
    // Constructors, getters, setters...
}

// UserUpdatedEvent.java
public class UserUpdatedEvent {
    private String eventId;
    private Long userId;
    private String username;
    private String email;
    private String name;
    private Instant timestamp;
    
    // Constructors, getters, setters...
}

// UserDeletedEvent.java
public class UserDeletedEvent {
    private String eventId;
    private Long userId;
    private Instant timestamp;
    
    // Constructors, getters, setters...
}
```

---

### Phase 3: Producer (Auth Service)

#### Dependencies

```xml
<dependency>
    <groupId>org.springframework.kafka</groupId>
    <artifactId>spring-kafka</artifactId>
</dependency>
```

#### Configuration

```properties
# Kafka Producer Configuration
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer
spring.kafka.producer.acks=all
spring.kafka.producer.retries=3
```

#### Producer Service

```java
@Service
public class UserEventProducer {
    
    private static final Logger log = LoggerFactory.getLogger(UserEventProducer.class);
    private static final String TOPIC = "user.events";
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    public UserEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    
    public void publishUserCreated(Long userId, String username, 
                                   String email, String name) {
        UserCreatedEvent event = new UserCreatedEvent(
            UUID.randomUUID().toString(),
            userId,
            username,
            email,
            name,
            Instant.now()
        );
        
        log.info("📤 Publishing UserCreatedEvent: {}", username);
        
        kafkaTemplate.send(TOPIC, userId.toString(), event)
            .whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("❌ Failed to publish event for user: {}", username, ex);
                } else {
                    log.info("✅ Event published successfully for user: {}", username);
                }
            });
    }
}
```

#### Integration in AuthService

```java
@Service
public class AuthService {
    
    private final UserEventProducer eventProducer;
    
    @Value("${services.event-driven.enabled:false}")
    private boolean eventDrivenEnabled;
    
    @Transactional
    public AppUser register(String username, String rawPassword, String email) {
        // ... existing registration logic ...
        
        u = userRepo.save(u);
        
        // Choose sync method
        if (eventDrivenEnabled) {
            // Event-driven (future)
            eventProducer.publishUserCreated(au.getId(), uname, normEmail, uname);
        } else {
            // HTTP sync (current)
            if (userServiceSyncEnabled) {
                syncUserToUserService(au.getId(), uname, normEmail, uname);
            }
        }
        
        return u;
    }
}
```

---

### Phase 4: Consumer (User Service)

#### Dependencies

```xml
<dependency>
    <groupId>org.springframework.kafka</groupId>
    <artifactId>spring-kafka</artifactId>
</dependency>
```

#### Configuration

```properties
# Kafka Consumer Configuration
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=user-service
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer
spring.kafka.consumer.properties.spring.json.trusted.packages=com.pm.events
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.enable-auto-commit=false
```

#### Consumer Service

```java
@Service
public class UserEventConsumer {
    
    private static final Logger log = LoggerFactory.getLogger(UserEventConsumer.class);
    
    private final UserService userService;
    
    public UserEventConsumer(UserService userService) {
        this.userService = userService;
    }
    
    @KafkaListener(
        topics = "user.events",
        groupId = "user-service",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleUserEvent(ConsumerRecord<String, Object> record) {
        Object event = record.value();
        
        if (event instanceof UserCreatedEvent) {
            handleUserCreated((UserCreatedEvent) event);
        } else if (event instanceof UserUpdatedEvent) {
            handleUserUpdated((UserUpdatedEvent) event);
        } else if (event instanceof UserDeletedEvent) {
            handleUserDeleted((UserDeletedEvent) event);
        }
    }
    
    private void handleUserCreated(UserCreatedEvent event) {
        log.info("📥 Received UserCreatedEvent: {}", event.getUsername());
        
        try {
            // Check if user already exists
            if (userService.exists(event.getUserId())) {
                log.info("User {} already exists, skipping", event.getUsername());
                return;
            }
            
            // Create user
            UserDtos.CreateUserRequest request = new UserDtos.CreateUserRequest();
            request.name = event.getName();
            request.email = event.getEmail();
            request.username = event.getUsername();
            request.demoUser = false;
            
            userService.create(request);
            
            log.info("✅ User created successfully: {}", event.getUsername());
            
        } catch (Exception e) {
            log.error("❌ Failed to create user from event: {}", event.getUsername(), e);
            throw e; // Will trigger retry
        }
    }
    
    private void handleUserUpdated(UserUpdatedEvent event) {
        // Implementation for user updates
        log.info("📥 Received UserUpdatedEvent: {}", event.getUsername());
        // ...
    }
    
    private void handleUserDeleted(UserDeletedEvent event) {
        // Implementation for user deletion
        log.info("📥 Received UserDeletedEvent: {}", event.getUserId());
        // ...
    }
}
```

---

## 🔄 Error Handling and Retry

### Dead Letter Queue (DLQ)

```java
@Bean
public ConcurrentKafkaListenerContainerFactory<String, Object> 
        kafkaListenerContainerFactory() {
    
    ConcurrentKafkaListenerContainerFactory<String, Object> factory =
            new ConcurrentKafkaListenerContainerFactory<>();
    
    factory.setConsumerFactory(consumerFactory());
    
    // Error handler with retry
    factory.setCommonErrorHandler(new DefaultErrorHandler(
        new DeadLetterPublishingRecoverer(kafkaTemplate(),
            (record, ex) -> new TopicPartition("user.events.dlq", record.partition())),
        new FixedBackOff(1000L, 3L) // 3 retries with 1 second delay
    ));
    
    return factory;
}
```

### Manual Retry from DLQ

```java
@KafkaListener(topics = "user.events.dlq", groupId = "user-service-dlq")
public void handleFailedEvents(ConsumerRecord<String, Object> record) {
    log.warn("⚠️ Processing failed event from DLQ");
    
    // Log for manual investigation
    log.error("Failed event details: {}", record.value());
    
    // Optionally, send to admin notification
    adminNotificationService.notifyFailedEvent(record);
}
```

---

## 📊 Monitoring and Metrics

### Kafka Metrics

```java
@Component
public class KafkaMetrics {
    
    private final MeterRegistry meterRegistry;
    
    public void recordEventPublished(String eventType) {
        meterRegistry.counter("kafka.events.published", 
                            "type", eventType).increment();
    }
    
    public void recordEventConsumed(String eventType) {
        meterRegistry.counter("kafka.events.consumed", 
                            "type", eventType).increment();
    }
    
    public void recordEventFailed(String eventType) {
        meterRegistry.counter("kafka.events.failed", 
                            "type", eventType).increment();
    }
}
```

### Health Checks

```java
@Component
public class KafkaHealthIndicator implements HealthIndicator {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Override
    public Health health() {
        try {
            // Try to get Kafka metadata
            kafkaTemplate.partitionsFor("user.events");
            return Health.up()
                        .withDetail("kafka", "connected")
                        .build();
        } catch (Exception e) {
            return Health.down()
                        .withDetail("kafka", "disconnected")
                        .withException(e)
                        .build();
        }
    }
}
```

---

## 🧪 Testing Strategy

### Integration Tests

```java
@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"user.events"})
class UserEventIntegrationTest {
    
    @Autowired
    private UserEventProducer eventProducer;
    
    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;
    
    @Test
    void testUserCreatedEventFlow() {
        // Publish event
        eventProducer.publishUserCreated(1L, "testuser", 
                                        "test@example.com", "Test User");
        
        // Wait for consumption
        await().atMost(5, SECONDS)
               .until(() -> userService.exists(1L));
        
        // Verify
        User user = userService.get(1L);
        assertEquals("testuser", user.getUsername());
    }
}
```

---

## 🚀 Migration Strategy

### Step 1: Parallel Running

Run both HTTP sync and event-driven in parallel:

```java
@Transactional
public AppUser register(String username, String rawPassword, String email) {
    // ... create user ...
    
    // Run both systems in parallel
    if (userServiceSyncEnabled) {
        syncUserToUserService(au.getId(), uname, normEmail, uname); // HTTP
    }
    
    if (eventDrivenEnabled) {
        eventProducer.publishUserCreated(au.getId(), uname, normEmail, uname); // Event
    }
    
    return u;
}
```

### Step 2: Monitor and Compare

- Track success rates of both methods
- Compare data consistency
- Monitor for any discrepancies

### Step 3: Gradual Cutover

```properties
# Week 1: Both enabled
services.user-service.sync-enabled=true
services.event-driven.enabled=true

# Week 2: Event-driven primary, HTTP fallback
services.user-service.sync-enabled=false
services.event-driven.enabled=true

# Week 3: Event-driven only
services.user-service.sync-enabled=false
services.event-driven.enabled=true
```

---

## 📚 Benefits Summary

### Immediate Benefits
- ✅ **Decoupling**: Services are independent
- ✅ **Resilience**: Survives service outages
- ✅ **Scalability**: Can handle high loads
- ✅ **Audit Trail**: All events are logged

### Long-term Benefits
- ✅ **Multiple Consumers**: Easy to add new services
- ✅ **Event Replay**: Can rebuild state from events
- ✅ **CQRS Ready**: Foundation for event sourcing
- ✅ **Analytics**: Stream processing capabilities

---

## ⏱️ Implementation Timeline

### Week 1: Setup
- [ ] Add Kafka to docker-compose
- [ ] Configure Kafka in services
- [ ] Create event models
- [ ] Set up basic producer/consumer

### Week 2: Implementation
- [ ] Implement UserEventProducer
- [ ] Implement UserEventConsumer
- [ ] Add error handling
- [ ] Write integration tests

### Week 3: Testing
- [ ] Test in development
- [ ] Load testing
- [ ] Failure scenario testing
- [ ] Performance tuning

### Week 4: Deployment
- [ ] Deploy to staging
- [ ] Run in parallel with HTTP sync
- [ ] Monitor metrics
- [ ] Gradual cutover to event-driven

---

## 🎯 Success Metrics

- ✅ 99.9% event delivery success rate
- ✅ < 100ms average event processing time
- ✅ < 1% events sent to DLQ
- ✅ Zero data inconsistencies between services
- ✅ Ability to replay events

---

## 📖 Resources

### Documentation
- [Apache Kafka Documentation](https://kafka.apache.org/documentation/)
- [Spring Kafka Reference](https://docs.spring.io/spring-kafka/reference/html/)
- [Event-Driven Architecture Patterns](https://martinfowler.com/articles/201701-event-driven.html)

### Tools
- [Kafka UI](https://github.com/provectus/kafka-ui) - Web UI for Kafka
- [Kafdrop](https://github.com/obsidiandynamics/kafdrop) - Kafka web UI
- [Conduktor](https://www.conduktor.io/) - Kafka development platform

---

## 📝 Next Steps

1. ✅ Complete HTTP-based sync implementation (DONE!)
2. ✅ Deploy and test current solution
3. 📋 Plan Kafka infrastructure setup
4. 🔧 Prototype event-driven implementation
5. 🧪 Run parallel testing
6. 🚀 Gradual migration to event-driven

---

**Status:** 📋 Planning Phase  
**Priority:** Future Enhancement  
**Complexity:** Medium-High  
**Timeline:** 4 weeks  
**Dependencies:** Current HTTP sync working

---

**Current Recommendation:**  
✅ **Use HTTP sync now** (simple, works well)  
🔄 **Plan event-driven for future** (when you need scalability)

---

**Related Documents:**
- BACKEND_QUICK_FIX.md - Current implementation
- BACKEND_FIX_USER_SERVICE_SYNC.md - Complete sync guide
- BACKEND_USER_SYNC_ENDPOINT.md - Admin sync endpoint

