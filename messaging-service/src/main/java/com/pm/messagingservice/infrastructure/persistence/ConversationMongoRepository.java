package com.pm.messagingservice.infrastructure.persistence;

import com.pm.messagingservice.domain.conversation.Conversation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data MongoDB Repository for Conversation
 * Infrastructure Layer - Implementation detail
 */
public interface ConversationMongoRepository extends MongoRepository<Conversation, String> {

    @Query("{ 'participants': { $elemMatch: { 'value': ?0 } } }")
    List<Conversation> findByParticipantValue(String participantValue);

    @Query("{ 'type': 'ONE_TO_ONE', 'participants': { $all: [{ $elemMatch: { 'value': ?0 } }, { $elemMatch: { 'value': ?1 } }] } }")
    Optional<Conversation> findOneToOneByParticipantValues(String value1, String value2);
}

