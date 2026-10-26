package com.editingplatform.repository;

import com.editingplatform.model.Marker;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class MarkerRepository {
    private final JdbcTemplate jdbcTemplate;

    public MarkerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    public List<Marker> findMarkersByProjectAndVersion(UUID projectId, UUID versionId) {
        String sql = """
            SELECT n.time_stamp, n.note_duration, n.comment, n.color
            FROM notes n
            JOIN video_versions v ON n.video_version_id = v.id
            WHERE v.project_id = ? AND v.id = ?
            ORDER BY n.time_stamp ASC
        """;

        return jdbcTemplate.query(
            sql,
            (rs, rowNum) -> new Marker(
                rs.getLong("time_stamp"),
                rs.getLong("note_duration"),
                rs.getString("comment"),
                rs.getString("color")
            ),
            projectId,
            versionId
        );
    }
}
