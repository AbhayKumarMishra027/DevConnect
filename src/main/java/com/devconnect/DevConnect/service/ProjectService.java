package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.ProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();
    ProjectResponseDTO getProjectByID(Long id);
    List<ProjectResponseDTO> getProjectsBySkill(String skill);
    List<ProjectResponseDTO> getProjectsByDeveloper(Long developerId);
    ProjectResponseDTO addProject(ProjectRequestDTO request);
    ProjectResponseDTO replaceProject(Long id, ProjectRequestDTO request);
    ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request);
}
