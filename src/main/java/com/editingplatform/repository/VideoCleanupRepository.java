package com.editingplatform.repository;

import com.editingplatform.model.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface VideoCleanupRepository extends JpaRepository<Video, UUID> {
    @Query("select v from Video v join v.project p where p.completedAt is not null and p.completedAt <= :cutoff and v.deletedAt is null")
    List<Video> findExpired(@Param("cutoff") LocalDateTime cutoff);
}
