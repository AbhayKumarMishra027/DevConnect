package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperByID(Long id) {
        return toResponse(findDeveloper(id));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill is required");
        }
        return developerRepository.findDevelopersBySkill(skill.trim()).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO request) {
        return saveDeveloper(new Developer(), request);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long id, CreateDeveloperRequestDTO request) {
        return saveDeveloper(findDeveloper(id), request);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);
        CreateDeveloperRequestDTO values = new CreateDeveloperRequestDTO(
                Objects.requireNonNullElse(request.name(), developer.getName()),
                Objects.requireNonNullElse(request.email(), developer.getEmail()),
                Objects.requireNonNullElse(request.phoneNumber(), developer.getPhoneNumber()),
                Objects.requireNonNullElse(request.bio(), developer.getBio()),
                request.city() == null ? developer.getCity() : request.city(),
                request.yearsOfExperience() == null ? developer.getYearsOfExperience() : request.yearsOfExperience(),
                request.gitHubUrl() == null ? developer.getGithubInURL() : request.gitHubUrl(),
                request.linkedInUrl() == null ? developer.getLinkedInURL() : request.linkedInUrl(),
                request.skillIds() == null ? skillIds(developer) : request.skillIds());
        return saveDeveloper(developer, values);
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private DeveloperResponseDTO saveDeveloper(Developer developer, CreateDeveloperRequestDTO request) {
        if (request.name() == null || request.name().isBlank()
                || request.email() == null || request.email().isBlank()
                || request.phoneNumber() == null || request.phoneNumber().isBlank()
                || request.bio() == null || request.bio().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name, email, phone number and bio are required");
        }
        for (String value : new String[]{request.name(), request.email(), request.phoneNumber(), request.bio(),
                request.city(), request.gitHubUrl(), request.linkedInUrl()}) {
            if (value != null && value.length() > 255) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Text fields allow up to 255 characters");
            }
        }
        if (request.yearsOfExperience() != null
                && (!Double.isFinite(request.yearsOfExperience()) || request.yearsOfExperience() < 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Years of experience must be nonnegative");
        }

        List<Skill> skills = new ArrayList<>();
        if (request.skillIds() != null) {
            for (Long skillId : new LinkedHashSet<>(request.skillIds())) {
                if (skillId == null || skillId <= 0) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill IDs must be positive");
                }
                skills.add(skillRepository.findById(skillId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found")));
            }
        }

        if (developerRepository.findByEmail(request.email())
                .filter(other -> !other.getDeveloperId().equals(developer.getDeveloperId())).isPresent()
                || developerRepository.findByPhoneNumber(request.phoneNumber())
                .filter(other -> !other.getDeveloperId().equals(developer.getDeveloperId())).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number already in use");
        }
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setGithubInURL(request.gitHubUrl());
        developer.setLinkedInURL(request.linkedInUrl());
        if (!skillIds(developer).equals(skills.stream().map(Skill::getSkillId).sorted().toList())) {
            developer.getSkills().clear();
            developer.getSkills().addAll(skills);
            developer.setUpdatedAt(LocalDateTime.now().truncatedTo(ChronoUnit.MICROS));
        }

        try {
            return toResponse(developerRepository.saveAndFlush(developer));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer conflicts with an existing record", e);
        }
    }

    private List<Long> skillIds(Developer developer) {
        return developer.getSkills().stream().map(Skill::getSkillId).distinct().sorted().toList();
    }

    private DeveloperResponseDTO toResponse(Developer developer) {
        return new DeveloperResponseDTO(developer.getDeveloperId(), developer.getName(), developer.getEmail(),
                developer.getPhoneNumber(), developer.getBio(), developer.getCity(), developer.getYearsOfExperience(),
                developer.getGithubInURL(), developer.getLinkedInURL(), skillIds(developer), developer.getCreatedAt(),
                developer.getUpdatedAt());
    }
}
