package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponseDTO> getAllDevelopers();
    DeveloperResponseDTO getDeveloperByID(Long id);
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);
    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO request);
    DeveloperResponseDTO replaceDeveloper(Long id, CreateDeveloperRequestDTO request);
    DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request);
}
