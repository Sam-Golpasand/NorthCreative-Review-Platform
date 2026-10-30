package com.editingplatform.repository;

import com.editingplatform.dtos.ProjectSummaryDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ProjectRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProjectRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ProjectSummaryDTO> getProjectsForUser(UUID userId) {
        String sql = """
            SELECT
                p.id,
                p.title,
                MAX(v.version_no) AS latest_version
            FROM projects p
            JOIN project_members pm
                ON pm.project_id = p.id
            LEFT JOIN video v
                ON v.project_id = p.id
            WHERE pm.user_id = ?
            GROUP BY p.id, p.title
            ORDER BY p.title
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new ProjectSummaryDTO(
                        rs.getObject("id", UUID.class),
                        rs.getString("title"),
                        rs.getObject("latest_version", Integer.class)
                ),
                userId
        );
    }

    public Optional<ProjectSummaryDTO> getProjectForUser(
            UUID projectId, UUID userId) {

        String sql = """
            SELECT
                p.id,
                p.title,
                MAX(v.version_no) AS latest_version
            FROM projects p
            JOIN project_members pm
                ON pm.project_id = p.id
            LEFT JOIN video v
                ON v.project_id = p.id
            WHERE p.id = ?
              AND pm.user_id = ?
            GROUP BY p.id, p.title
            """;

        List<ProjectSummaryDTO> results = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new ProjectSummaryDTO(
                        rs.getObject("id", UUID.class),
                        rs.getString("title"),
                        rs.getObject("latest_version", Integer.class)
                ),
                projectId,
                userId
        );

        return results.stream().findFirst();
    }
}