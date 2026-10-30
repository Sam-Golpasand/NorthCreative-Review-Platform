package com.editingplatform.repository;

import com.editingplatform.dtos.VersionSummaryDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class VideoRepository {

    private final JdbcTemplate jdbcTemplate;

    public VideoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<VersionSummaryDTO> getVersionsForProject(UUID projectId) {
        String sql = """
            SELECT id, version_no, uploader_id, created_at
            FROM video
            WHERE project_id = ?
            ORDER BY version_no DESC
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new VersionSummaryDTO(
                        rs.getObject("id", UUID.class),
                        rs.getInt("version_no"),
                        rs.getObject("uploader_id", UUID.class),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ),
                projectId
        );
    }

    public Optional<VersionSummaryDTO> getVersion(
            UUID projectId, int versionNo) {

        String sql = """
            SELECT id, version_no, uploader_id, created_at
            FROM video
            WHERE project_id = ?
              AND version_no = ?
            """;

        List<VersionSummaryDTO> results = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new VersionSummaryDTO(
                        rs.getObject("id", UUID.class),
                        rs.getInt("version_no"),
                        rs.getObject("uploader_id", UUID.class),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ),
                projectId,
                versionNo
        );

        return results.stream().findFirst();
    }
}