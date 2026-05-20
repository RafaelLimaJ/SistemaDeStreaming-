package com.Ebac.SistemaDeStreaming.repository;

import com.Ebac.SistemaDeStreaming.model.WatchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WatchHistoryRepository extends JpaRepository<WatchHistory, Long> {
    List<WatchHistory> findByUserIdOrderByWatchedAtAsc(Long userId);
}
