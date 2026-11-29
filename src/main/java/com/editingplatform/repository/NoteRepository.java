package com.editingplatform.repository;
import com.editingplatform.model.Note;
import com.editingplatform.model.Status;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, UUID> {
    @Query("""
        SELECT n FROM Note n
        WHERE n.video.project.id = :projectId
            AND n.video.versionNo = :versionId            
            AND n.isPublished = true
            AND n.status = :status
        ORDER BY n.timeStamp ASC
    """)

    List<Note> findExportableNotes(
        @Param("projectId") UUID projectId,
        @Param("versionId") int versionId,
        @Param("status") Status status
    );

    @Query("""
        SELECT n FROM Note n
        WHERE n.video.project.id = :projectId
            AND n.video.versionNo = :versionId
            AND n.isPublished = :published
        ORDER BY n.timeStamp ASC
    """)
    List<Note> findByVideoAndPublished(
        @Param("projectId") UUID projectId,
        @Param("versionId") int versionId,
        @Param("published") boolean published
    );

    @Query("""
        SELECT n FROM Note n
        WHERE n.video.project.id = :projectId
            AND n.video.versionNo = :versionId
            AND n.isPublished = false
            AND n.author.id = :authorId
        ORDER BY n.timeStamp ASC
    """)
    List<Note> findDrafts(
        @Param("projectId") UUID projectId,
        @Param("versionId") int versionId,
        @Param("authorId") UUID authorId
    );
}
