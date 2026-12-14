package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import java.util.List;

public record PatchProjectRequestDTO(String title, String description, ProjectStatus status,
                                      Long ownerId, List<ProjectMemberDTO> members) {
}
