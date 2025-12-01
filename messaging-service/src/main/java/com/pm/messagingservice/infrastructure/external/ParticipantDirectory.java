package com.pm.messagingservice.infrastructure.external;

import java.util.List;

/**
 * Abstraction for validating that participants exist.
 *
 * LOCAL_ONLY mode should validate against messaging-service's own MongoDB user read-model.
 */
public interface ParticipantDirectory {

    /**
     * Validate that all provided users exist.
     *
     * @param userIds list of user IDs as strings
     * @return list of invalid user IDs
     */
    List<String> validateUsers(List<String> userIds);

    /**
     * @param userId user id
     * @return true if the user exists
     */
    boolean userExists(String userId);
}

