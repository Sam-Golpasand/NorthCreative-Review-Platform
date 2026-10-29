package com.editingplatform.repository;
import com.editingplatform.dtos.ProjectSummaryDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class ProjectRepository {

    private final JdbcTemplate jdbcTemplate;
    public ProjectRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    public List<ProjectSummaryDTO> getProjectsForUser(UUID userId) {
        String sql = """
            SELECT p.id, p.title,  MAX(v.version_no) AS latest_version_no
            FROM projects p
            JOIN project_members pm
            LEFT JOIN video v ON p.id = v.project_id
            ON pm.project_id = p.id
            WHERE pm.user_id = ?
            GROUP BY p.id, p.title
        """;

        return jdbcTemplate.query(sql,
                (rs, rowNum) -> new ProjectSummaryDTO(
                        rs.getObject("id", UUID.class),
                        rs.getString("title"),
                        rs.getObject("latest_version_no", Integer.class)
                ),
                userId
        );

    }

//    public String getProjectById(UUID projectId) {
//        String sql = """
//            SELECT p.title
//            FROM projects p
//            JOIN project_members
//            WHERE p.id = ?
//        """;
//
//        return jdbcTemplate.query(sql,
//    }
}









