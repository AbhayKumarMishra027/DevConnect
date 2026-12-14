package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("""
            SELECT p FROM Project p
            WHERE EXISTS (SELECT s FROM Developer d JOIN d.skills s
                          WHERE d = p.owner AND LOWER(s.name) = LOWER(:skillName))
               OR EXISTS (SELECT s FROM ProjectMember m JOIN m.developer.skills s
                          WHERE m.project = p AND LOWER(s.name) = LOWER(:skillName))
            """)
    List<Project> findProjectsBySkill(@Param("skillName") String skill);

    @Query("""
            SELECT p FROM Project p
            WHERE p.owner.developerId = :developerId
               OR EXISTS (SELECT m FROM ProjectMember m
                          WHERE m.project = p AND m.developer.developerId = :developerId)
            """)
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
