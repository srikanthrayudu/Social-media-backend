package com.pm.mediaservice.application.service;

import com.pm.mediaservice.application.dto.RecordInteractionCommand;
import com.pm.mediaservice.application.dto.ReelResponse;
import com.pm.mediaservice.application.dto.UploadReelCommand;
import com.pm.mediaservice.domain.model.ReelAggregate;
import com.pm.mediaservice.domain.repository.IReelRepository;
import com.pm.mediaservice.domain.service.ReelDomainService;
import com.pm.mediaservice.infrastructure.exception.NotFoundException;
import com.pm.mediaservice.infrastructure.storage.IStorageService;
import com.pm.mediaservice.infrastructure.storage.IThumbnailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ReelApplicationService
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ReelApplicationService Tests")
class ReelApplicationServiceTest {

        @Mock
        private IReelRepository reelRepository;

        @Mock
        private ReelDomainService domainService;

        @Mock
        private IStorageService storageService;

        @Mock
        private IThumbnailService thumbnailService;

        private ReelApplicationService service;

        @BeforeEach
        void setUp() {
                service = new ReelApplicationService(reelRepository, domainService, storageService, thumbnailService);
        }

        @Test
        @DisplayName("Should upload reel successfully")
        void shouldUploadReelSuccessfully() throws Exception {
                // Given
                MultipartFile file = new MockMultipartFile(
                                "file",
                                "test-video.mp4",
                                "video/mp4",
                                "test video content".getBytes());

                UploadReelCommand command = new UploadReelCommand(
                                "user-123",
                                "Test Reel",
                                "Description",
                                Arrays.asList("tech"),
                                Arrays.asList("tutorial"),
                                Arrays.asList("Education"),
                                "en",
                                "PUBLIC",
                                "New York");

                ReelAggregate mockReel = ReelAggregate.createNew(
                                "user-123", "Test Reel", "Description",
                                Arrays.asList("tech"), Arrays.asList("tutorial"),
                                Arrays.asList("Education"), "en", "PUBLIC", "New York");

                when(reelRepository.save(any(ReelAggregate.class))).thenReturn(mockReel);
                when(thumbnailService.probeDurationSeconds(any(Path.class))).thenReturn(60L);
                when(storageService.uploadFile(anyString(), any(Path.class), anyString()))
                                .thenReturn("https://cdn.example.com/media/1.mp4");

                // When
                ReelResponse result = service.uploadReel(file, command);

                // Then
                assertNotNull(result);
                verify(reelRepository, atLeastOnce()).save(any(ReelAggregate.class));
                verify(storageService, atLeast(2)).uploadFile(anyString(), any(Path.class), anyString());
        }

        @Test
        @DisplayName("Should throw exception when file is null")
        void shouldThrowExceptionWhenFileIsNull() {
                // Given
                UploadReelCommand command = new UploadReelCommand(
                                "user-123", "Title", "Description", null, null, null, null, null, null);

                // When & Then
                assertThrows(IllegalArgumentException.class, () -> service.uploadReel(null, command));
        }

        @Test
        @DisplayName("Should throw exception when file is empty")
        void shouldThrowExceptionWhenFileIsEmpty() {
                // Given
                MultipartFile file = new MockMultipartFile("file", new byte[0]);
                UploadReelCommand command = new UploadReelCommand(
                                "user-123", "Title", "Description", null, null, null, null, null, null);

                // When & Then
                assertThrows(IllegalArgumentException.class, () -> service.uploadReel(file, command));
        }

        @Test
        @DisplayName("Should get reel by ID successfully")
        void shouldGetReelByIdSuccessfully() {
                // Given
                ReelAggregate mockReel = ReelAggregate.createNew(
                                "user-123", "Test Reel", "Description", null, null, null, null, null, null);
                when(reelRepository.findById(1L)).thenReturn(Optional.of(mockReel));

                // When
                ReelResponse result = service.getReelById(1L);

                // Then
                assertNotNull(result);
                verify(reelRepository).findById(1L);
        }

        @Test
        @DisplayName("Should throw NotFoundException when reel not found")
        void shouldThrowNotFoundExceptionWhenReelNotFound() {
                // Given
                when(reelRepository.findById(999L)).thenReturn(Optional.empty());

                // When & Then
                assertThrows(NotFoundException.class, () -> service.getReelById(999L));
        }

        @Test
        @DisplayName("Should list all reels with pagination")
        void shouldListAllReelsWithPagination() {
                // Given
                List<ReelAggregate> mockReels = Arrays.asList(
                                ReelAggregate.createNew("user-1", "Reel 1", null, null, null, null, null, null, null),
                                ReelAggregate.createNew("user-2", "Reel 2", null, null, null, null, null, null, null));
                Page<ReelAggregate> page = new PageImpl<>(mockReels);
                when(reelRepository.findAll(any(Pageable.class))).thenReturn(page);

                // When
                List<ReelResponse> result = service.listReels(0, 20);

                // Then
                assertNotNull(result);
                assertEquals(2, result.size());
                verify(reelRepository).findAll(any(Pageable.class));
        }

        @Test
        @DisplayName("Should list reels by creator")
        void shouldListReelsByCreator() {
                // Given
                List<ReelAggregate> mockReels = Arrays.asList(
                                ReelAggregate.createNew("user-123", "Reel 1", null, null, null, null, null, null,
                                                null));
                Page<ReelAggregate> page = new PageImpl<>(mockReels);
                when(reelRepository.findByCreator(eq("user-123"), any(Pageable.class)))
                                .thenReturn(page);

                // When
                List<ReelResponse> result = service.listReelsByCreator("user-123", 0, 20);

                // Then
                assertNotNull(result);
                assertEquals(1, result.size());
                verify(reelRepository).findByCreator(eq("user-123"), any(Pageable.class));
        }

        @Test
        @DisplayName("Should list reels by category")
        void shouldListReelsByCategory() {
                // Given
                List<ReelAggregate> mockReels = Arrays.asList(
                                ReelAggregate.createNew("user-123", "Reel 1", null, null, null,
                                                Arrays.asList("Education"), null, null, null));
                Page<ReelAggregate> page = new PageImpl<>(mockReels);
                when(reelRepository.findByCategory(eq("Education"), any(Pageable.class)))
                                .thenReturn(page);

                // When
                List<ReelResponse> result = service.listReelsByCategory("Education", 0, 20);

                // Then
                assertNotNull(result);
                assertEquals(1, result.size());
                verify(reelRepository).findByCategory(eq("Education"), any(Pageable.class));
        }

        @Test
        @DisplayName("Should record view interaction")
        void shouldRecordViewInteraction() {
                // Given
                ReelAggregate mockReel = ReelAggregate.createNew(
                                "user-123", "Test Reel", null, null, null, null, null, null, null);
                when(reelRepository.findById(1L)).thenReturn(Optional.of(mockReel));

                RecordInteractionCommand command = new RecordInteractionCommand(
                                1L, RecordInteractionCommand.InteractionType.VIEW);

                // When
                service.recordInteraction(command);

                // Then
                verify(reelRepository).findById(1L);
                verify(reelRepository).save(any(ReelAggregate.class));
        }

        @Test
        @DisplayName("Should record like interaction")
        void shouldRecordLikeInteraction() {
                // Given
                ReelAggregate mockReel = ReelAggregate.createNew(
                                "user-123", "Test Reel", null, null, null, null, null, null, null);
                when(reelRepository.findById(1L)).thenReturn(Optional.of(mockReel));

                RecordInteractionCommand command = new RecordInteractionCommand(
                                1L, RecordInteractionCommand.InteractionType.LIKE);

                // When
                service.recordInteraction(command);

                // Then
                verify(reelRepository).findById(1L);
                verify(reelRepository).save(any(ReelAggregate.class));
        }

        @Test
        @DisplayName("Should record share interaction")
        void shouldRecordShareInteraction() {
                // Given
                ReelAggregate mockReel = ReelAggregate.createNew(
                                "user-123", "Test Reel", null, null, null, null, null, null, null);
                when(reelRepository.findById(1L)).thenReturn(Optional.of(mockReel));

                RecordInteractionCommand command = new RecordInteractionCommand(
                                1L, RecordInteractionCommand.InteractionType.SHARE);

                // When
                service.recordInteraction(command);

                // Then
                verify(reelRepository).findById(1L);
                verify(reelRepository).save(any(ReelAggregate.class));
        }

        @Test
        @DisplayName("Should throw NotFoundException when recording interaction on non-existent reel")
        void shouldThrowNotFoundExceptionWhenRecordingInteractionOnNonExistentReel() {
                // Given
                when(reelRepository.findById(999L)).thenReturn(Optional.empty());

                RecordInteractionCommand command = new RecordInteractionCommand(
                                999L, RecordInteractionCommand.InteractionType.VIEW);

                // When & Then
                assertThrows(NotFoundException.class, () -> service.recordInteraction(command));
        }

        @Test
        @DisplayName("Should auto-generate reels")
        void shouldAutoGenerateReels() {
                // Given
                when(reelRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

                // When
                List<ReelResponse> result = service.autoGenerateReels(5);

                // Then
                assertNotNull(result);
                assertEquals(5, result.size());
                verify(reelRepository, times(1)).saveAll(anyList());
        }

        @Test
        @DisplayName("Should handle pagination correctly")
        void shouldHandlePaginationCorrectly() {
                // Given
                List<ReelAggregate> mockReels = Arrays.asList(
                                ReelAggregate.createNew("user-1", "Reel 1", null, null, null, null, null, null, null));
                Page<ReelAggregate> page = new PageImpl<>(mockReels);
                when(reelRepository.findAll(any(Pageable.class))).thenReturn(page);

                // When
                service.listReels(2, 10);

                // Then
                ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
                verify(reelRepository).findAll(pageableCaptor.capture());

                Pageable capturedPageable = pageableCaptor.getValue();
                assertEquals(2, capturedPageable.getPageNumber());
                assertEquals(10, capturedPageable.getPageSize());
        }
}
