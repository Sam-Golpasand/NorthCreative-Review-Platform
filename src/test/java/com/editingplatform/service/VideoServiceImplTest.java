package com.editingplatform.service;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.UserRepository;
import com.editingplatform.repository.VideoRepository;

@ExtendWith(MockitoExtension.class)
class VideoServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private VideoRepository videoRepository;
    @Mock private FileStorageService fileStorageService;
    @Mock private VideoCompressionService compressionService;
    
    @InjectMocks private VideoServiceImpl videoService;

    private final UUID projectId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    // Will need time for this
    @Test
    void uploadsValidMp4AsFirstVersion() throws Exception {

    }
}