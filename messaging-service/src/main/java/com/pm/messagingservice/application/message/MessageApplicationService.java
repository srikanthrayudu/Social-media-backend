package com.pm.messagingservice.application.message;

import com.pm.messagingservice.domain.conversation.Conversation;
import com.pm.messagingservice.domain.conversation.ConversationDomainService;
import com.pm.messagingservice.domain.conversation.ConversationRepository;
import com.pm.messagingservice.domain.conversation.ParticipantId;
import com.pm.messagingservice.domain.message.*;
import com.pm.messagingservice.infrastructure.messaging.WebSocketNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application Service (Use Case) for Message operations
 */
@Service
@Transactional
public class MessageApplicationService {

        private static final Logger log = LoggerFactory.getLogger(MessageApplicationService.class);

        private final MessageRepository messageRepository;
        private final ConversationRepository conversationRepository;
        private final ConversationDomainService conversationDomainService;
        private final WebSocketNotificationService webSocketNotificationService;

        public MessageApplicationService(MessageRepository messageRepository,
                        ConversationRepository conversationRepository,
                        ConversationDomainService conversationDomainService,
                        WebSocketNotificationService webSocketNotificationService) {
                this.messageRepository = messageRepository;
                this.conversationRepository = conversationRepository;
                this.conversationDomainService = conversationDomainService;
                this.webSocketNotificationService = webSocketNotificationService;
        }

        public MessageDTO sendMessage(SendMessageCommand command) {
                log.info("Sending message to conversation: {}", command.conversationId());

                // Verify conversation and participant
                Conversation conversation = conversationRepository.findById(command.conversationId())
                                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

                ParticipantId sender = ParticipantId.of(command.senderId());
                conversationDomainService.validateParticipantAccess(conversation, sender);

                // Create message
                MessageContent content = MessageContent.of(command.content());
                Message message = Message.create(
                                command.conversationId(),
                                sender,
                                content,
                                command.type(),
                                command.mediaUrl(),
                                command.encrypted());

                if (command.replyToMessageId() != null) {
                        message.setReplyTo(command.replyToMessageId());
                }

                Message savedMessage = messageRepository.save(message);
                log.info("Message saved: {}", savedMessage.getId());

                // Update conversation's last message
                conversationDomainService.updateLastMessage(conversation, savedMessage);

                // Notify via WebSocket
                webSocketNotificationService.notifyNewMessage(command.conversationId(), savedMessage);

                return MessageDTO.fromDomain(savedMessage);
        }

        public Page<MessageDTO> getMessages(String conversationId, String userId, int page, int size) {
                log.info("Fetching messages for conversation: {}", conversationId);

                // Verify user is participant
                Conversation conversation = conversationRepository.findById(conversationId)
                                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

                ParticipantId participant = ParticipantId.of(userId);
                conversationDomainService.validateParticipantAccess(conversation, participant);

                Page<Message> messages = messageRepository.findByConversationId(
                                conversationId, PageRequest.of(page, size));

                return messages.map(MessageDTO::fromDomain);
        }

        public MessageDTO markAsRead(String messageId, String userId) {
                log.info("Marking message as read: {} by user: {}", messageId, userId);

                Message message = messageRepository.findById(messageId)
                                .orElseThrow(() -> new IllegalArgumentException("Message not found"));

                // Verify user is participant
                Conversation conversation = conversationRepository.findById(message.getConversationId())
                                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

                ParticipantId reader = ParticipantId.of(userId);
                conversationDomainService.validateParticipantAccess(conversation, reader);

                message.addReadReceipt(reader);
                Message updated = messageRepository.save(message);

                // Notify via WebSocket
                webSocketNotificationService.notifyMessageUpdate(message.getConversationId(), updated);

                return MessageDTO.fromDomain(updated);
        }

        public MessageDTO addReaction(String messageId, String userId, String emoji) {
                log.info("Adding reaction to message: {} by user: {}", messageId, userId);

                Message message = messageRepository.findById(messageId)
                                .orElseThrow(() -> new IllegalArgumentException("Message not found"));

                // Verify user is participant
                Conversation conversation = conversationRepository.findById(message.getConversationId())
                                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

                ParticipantId reactor = ParticipantId.of(userId);
                conversationDomainService.validateParticipantAccess(conversation, reactor);

                message.addReaction(reactor, emoji);
                Message updated = messageRepository.save(message);

                // Notify via WebSocket
                webSocketNotificationService.notifyMessageUpdate(message.getConversationId(), updated);

                return MessageDTO.fromDomain(updated);
        }

        public MessageDTO removeReaction(String messageId, String userId) {
                log.info("Removing reaction from message: {} by user: {}", messageId, userId);

                Message message = messageRepository.findById(messageId)
                                .orElseThrow(() -> new IllegalArgumentException("Message not found"));

                // Verify user is participant
                Conversation conversation = conversationRepository.findById(message.getConversationId())
                                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

                ParticipantId reactor = ParticipantId.of(userId);
                conversationDomainService.validateParticipantAccess(conversation, reactor);

                message.removeReaction(reactor);
                Message updated = messageRepository.save(message);

                // Notify via WebSocket
                webSocketNotificationService.notifyMessageUpdate(message.getConversationId(), updated);

                return MessageDTO.fromDomain(updated);
        }

        public void deleteMessage(String messageId, String userId) {
                log.info("Deleting message: {} by user: {}", messageId, userId);

                Message message = messageRepository.findById(messageId)
                                .orElseThrow(() -> new IllegalArgumentException("Message not found"));

                ParticipantId deleter = ParticipantId.of(userId);

                if (!message.canBeDeletedBy(deleter)) {
                        throw new IllegalArgumentException("Only the sender can delete this message");
                }

                message.markAsDeleted();
                Message updated = messageRepository.save(message);

                // Notify via WebSocket
                webSocketNotificationService.notifyMessageUpdate(message.getConversationId(), updated);
        }
}
