package com.editingplatform.repository;

import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.model.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VideoRepository extends JpaRepository<Video, UUID> {

    @Query("""
        SELECT new com.editingplatform.dtos.VersionSummaryDTO(v.id, v.versionNo, v.uploader.id, v.createdAt)
        FROM Video v
        WHERE v.project.id = :projectId
        ORDER BY v.versionNo DESC
        """)
    List<VersionSummaryDTO> getVersionsForProject(@Param("projectId") UUID projectId);

    @Query("""
        SELECT new com.editingplatform.dtos.VersionSummaryDTO(v.id, v.versionNo, v.uploader.id, v.createdAt)
        FROM Video v
        WHERE v.project.id = :projectId AND v.versionNo = :versionNo
        """)
    Optional<VersionSummaryDTO> getVersion(@Param("projectId") UUID projectId,
                                           @Param("versionNo") int versionNo);

    @Query("select v.filePath from Video v where v.project.id = :projectId")
    List<String> findFilePathsByProjectId(@Param("projectId") UUID projectId);

    @Query("select v.filePath from Video v where v.project.id = :projectId and v.versionNo = :versionNo and v.deletedAt is null")
    Optional<String> findFilePath(@Param("projectId") UUID projectId, @Param("versionNo") int versionNo);

    Optional<Video> findByProject_IdAndVersionNo(UUID projectId, int versionNo);
}