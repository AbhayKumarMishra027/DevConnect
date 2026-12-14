package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;

public record ProjectMemberDTO(Long developerId, MemberRole role) {
}
