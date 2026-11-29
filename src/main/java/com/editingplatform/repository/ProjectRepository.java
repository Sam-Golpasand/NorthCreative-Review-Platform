package com.editingplatform.repository;

import com.editingplatform.dtos.ProjectMemberDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {

    @Query("""
        SELECT new com.editingplatform.dtos.ProjectSummaryDTO(p.id, p.title, MAX(v.versionNo))
        FROM Project p
        JOIN p.users u
        LEFT JOIN Video v ON v.project = p
        WHERE u.id = :userId
        GROUP BY p.id, p.title
        ORDER BY p.title
        """)
    List<ProjectSummaryDTO> getProjectsForUser(@Param("userId") UUID userId);

    @Query("""
        SELECT new com.editingplatform.dtos.ProjectSummaryDTO(p.id, p.title, MAX(v.versionNo))
        FROM Project p
        JOIN p.users u
        LEFT JOIN Video v ON v.project = p
        WHERE p.id = :projectId AND u.id = :userId
        GROUP BY p.id, p.title
        """)
    Optional<ProjectSummaryDTO> getProjectForUser(@Param("projectId") UUID projectId,
                                                  @Param("userId") UUID userId);

    boolean existsByIdAndCreatedById(@Param("projectId") UUID projectId,
                                     @Param("userId") UUID userId);

    @Query("""
    SELECT new com.editingplatform.dtos.ProjectMemberDTO(
        u.id, u.email, u.role
    )
    FROM Project p
    JOIN p.users u
    WHERE p.id = :projectId
    ORDER BY u.email
    """)
    List<ProjectMemberDTO> findProjectMembers(@Param("projectId") UUID projectId);
}