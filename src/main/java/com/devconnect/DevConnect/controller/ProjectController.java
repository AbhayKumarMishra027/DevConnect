package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.ProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<ProjectResponseDTO> getAllProjects() {
        return projectService.getAllProjects();
    }

    @GetMapping("/{id}")
    public ProjectResponseDTO getProjectByID(@PathVariable Long id) {
        return projectService.getProjectByID(id);
    }

    @GetMapping("/search")
    public List<ProjectResponseDTO> getProjectsBySkill(@RequestParam String skill) {
        return projectService.getProjectsBySkill(skill);
    }

    @GetMapping("/developer/{developerId}")
    public List<ProjectResponseDTO> getProjectsByDeveloper(@PathVariable Long developerId) {
        return projectService.getProjectsByDeveloper(developerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponseDTO addProject(@RequestBody ProjectRequestDTO request) {
        return projectService.addProject(request);
    }

    @PutMapping("/{id}")
    public ProjectResponseDTO replaceProject(@PathVariable Long id, @RequestBody ProjectRequestDTO request) {
        return projectService.replaceProject(id, request);
    }

    @PatchMapping("/{id}")
    public ProjectResponseDTO updateProject(@PathVariable Long id, @RequestBody PatchProjectRequestDTO request) {
        return projectService.updateProject(id, request);
    }
}
