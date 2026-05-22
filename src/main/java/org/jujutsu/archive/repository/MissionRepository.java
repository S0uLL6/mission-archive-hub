package org.jujutsu.archive.repository;

import org.jujutsu.archive.model.Mission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MissionRepository extends JpaRepository<Mission, Long> {
    Optional<Mission> findByMissionId(String missionId);
    boolean existsByMissionId(String missionId);
}
