package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponseDTO(Long projectId, String title, String description, ProjectStatus status,
                                 Long ownerId, List<ProjectMemberDTO> members, LocalDateTime createdAt,
                                 LocalDateTime updatedAt) {
}
