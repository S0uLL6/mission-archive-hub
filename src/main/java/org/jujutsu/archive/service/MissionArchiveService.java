package org.jujutsu.archive.service;

import org.jujutsu.archive.model.Mission;
import org.jujutsu.archive.repository.MissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Управление жизненным циклом миссий: чтение, листинг, удаление.
 * Загрузка вынесена в MissionImportService.
 */
@Service
public class MissionArchiveService {

    private final MissionRepository missionRepository;

    public MissionArchiveService(MissionRepository missionRepository) {
        this.missionRepository = missionRepository;
    }

    @Transactional(readOnly = true)
    public List<Mission> findAll() {
        return missionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Mission> findById(Long id) {
        // Явно прогружаем коллекции, чтобы избежать LazyInitializationException
        // в Thymeleaf при рендере шаблона.
        Optional<Mission> opt = missionRepository.findById(id);
        opt.ifPresent(this::initialize);
        return opt;
    }

    @Transactional
    public void deleteById(Long id) {
        missionRepository.deleteById(id);
    }

    private void initialize(Mission m) {
        // Касание lazy-полей — Hibernate догружает их в текущей транзакции.
        if (m.getSorcerers() != null) m.getSorcerers().size();
        if (m.getTechniques() != null) m.getTechniques().size();
        if (m.getOperationTimeline() != null) m.getOperationTimeline().size();
        if (m.getOperationTags() != null) m.getOperationTags().size();
        if (m.getSupportUnits() != null) m.getSupportUnits().size();
        if (m.getRecommendations() != null) m.getRecommendations().size();
        if (m.getArtifactsRecovered() != null) m.getArtifactsRecovered().size();
        if (m.getEvacuationZones() != null) m.getEvacuationZones().size();
        if (m.getStatusEffects() != null) m.getStatusEffects().size();
        if (m.getEnemyActivity() != null) {
            m.getEnemyActivity().getAttackPatterns().size();
            m.getEnemyActivity().getTargetPriority().size();
        }
    }
}
