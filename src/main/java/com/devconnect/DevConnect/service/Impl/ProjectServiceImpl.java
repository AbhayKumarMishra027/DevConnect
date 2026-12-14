package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberDTO;
import com.devconnect.DevConnect.dto.project.ProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ProjectResponseDTO getProjectByID(Long id) {
        return toResponse(findProject(id));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill is required");
        }
        return projectRepository.findProjectsBySkill(skill.trim()).stream().map(this::toResponse).toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloper(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(ProjectRequestDTO request) {
        return saveProject(new Project(), request, true);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, ProjectRequestDTO request) {
        return saveProject(findProject(id), request, true);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);
        ProjectRequestDTO values = new ProjectRequestDTO(
                request.title() == null ? project.getTitle() : request.title(),
                request.description() == null ? project.getDescription() : request.description(),
                request.status() == null ? project.getStatus() : request.status(),
                request.ownerId() == null ? project.getOwner().getDeveloperId() : request.ownerId(),
                request.members());
        return saveProject(project, values, request.members() != null);
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private Developer findDeveloper(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Developer ID must be positive");
        }
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private ProjectResponseDTO saveProject(Project project, ProjectRequestDTO request, boolean replaceMembers) {
        if (request.title() == null || request.title().isBlank() || request.title().length() > 255
                || request.description() == null || request.description().isBlank()
                || request.description().length() > 255 || request.status() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Title and description (up to 255 characters) and status are required");
        }

        Developer owner = findDeveloper(request.ownerId());
        if (replaceMembers) {
            replaceMembers(project, request.members() == null ? List.of() : request.members());
        }
        project.setOwner(owner);
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setStatus(request.status());

        try {
            return toResponse(projectRepository.saveAndFlush(project));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Project relationship conflict", e);
        }
    }

    private void replaceMembers(Project project, List<ProjectMemberDTO> members) {
        Map<Long, ProjectMemberDTO> requested = new LinkedHashMap<>();
        for (ProjectMemberDTO member : members) {
            if (member == null || member.developerId() == null || member.developerId() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Member developer ID must be positive");
            }
            if (requested.putIfAbsent(member.developerId(), member) != null) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer is listed twice as a member");
            }
        }

        boolean changed = project.getMembers().removeIf(member -> !requested.containsKey(member.getDeveloper().getDeveloperId()));
        for (ProjectMember member : project.getMembers()) {
            ProjectMemberDTO values = requested.remove(member.getDeveloper().getDeveloperId());
            if (member.getMemberRole() != values.role()) {
                member.setMemberRole(values.role());
                changed = true;
            }
        }
        for (ProjectMemberDTO values : requested.values()) {
            ProjectMember member = new ProjectMember();
            member.setProject(project);
            member.setDeveloper(findDeveloper(values.developerId()));
            member.setMemberRole(values.role());
            project.getMembers().add(member);
        }
        if (changed || !requested.isEmpty()) {
            project.setUpdatedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MICROS));
        }
    }

    private ProjectResponseDTO toResponse(Project project) {
        List<ProjectMemberDTO> members = project.getMembers().stream()
                .map(member -> new ProjectMemberDTO(member.getDeveloper().getDeveloperId(), member.getMemberRole()))
                .sorted(Comparator.comparing(ProjectMemberDTO::developerId))
                .toList();
        return new ProjectResponseDTO(project.getProjectId(), project.getTitle(), project.getDescription(),
                project.getStatus(), project.getOwner().getDeveloperId(), members,
                project.getCreatedAt(), project.getUpdatedAt());
    }
}
