/**
 * Presentation layer DTOs (Data Transfer Objects) for HTTP API boundary.
 *
 * <p>These DTOs serve as the external contract for the REST API:</p>
 * <ul>
 *   <li>Request DTOs: Incoming JSON payloads with Jakarta Validation constraints</li>
 *   <li>Response DTOs: Outgoing JSON payloads with consistent structure</li>
 * </ul>
 *
 * <p><strong>Design Principles:</strong></p>
 * <ul>
 *   <li>Immutable Java records (no setters, thread-safe)</li>
 *   <li>No Jackson annotations - field names match JSON property names</li>
 *   <li>Validation via Jakarta Validation annotations only</li>
 *   <li>Mapping to/from domain models via explicit mappers</li>
 * </ul>
 *
 * <p><strong>Architecture:</strong> HTTP JSON → DTO → Mapper → Domain</p>
 *
 * @see com.pm.mediaservice.application.mapper
 */
@org.jspecify.annotations.NullMarked
package com.pm.mediaservice.presentation.dto;

