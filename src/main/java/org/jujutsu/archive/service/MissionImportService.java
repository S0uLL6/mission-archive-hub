package org.jujutsu.archive.service;

import org.jujutsu.archive.model.Mission;
import org.jujutsu.archive.parser.MissionParser;
import org.jujutsu.archive.parser.ParserRegistry;
import org.jujutsu.archive.repository.MissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;

/**
 * Принимает входной файл, выбирает подходящий парсер, нормализует
 * данные в Mission и сохраняет в БД. Если миссия с таким missionId
 * уже есть — обновляет существующую (повторная загрузка / частичное
 * обновление, как требует задание).
 */
@Service
public class MissionImportService {

    private final ParserRegistry parserRegistry;
    private final MissionRepository missionRepository;

    public MissionImportService(ParserRegistry parserRegistry, MissionRepository missionRepository) {
        this.parserRegistry = parserRegistry;
        this.missionRepository = missionRepository;
    }

    @Transactional
    public Mission importMission(String filename, InputStream input) throws Exception {
        MissionParser parser = parserRegistry.getParser(filename);
        Mission parsed = parser.parse(input);
        parsed.setSourceFormat(parser.formatName());

        if (parsed.getMissionId() == null || parsed.getMissionId().isBlank()) {
            throw new IllegalArgumentException("В файле отсутствует обязательное поле missionId");
        }

        // Если миссия уже существует — заменяем содержимое (upsert по missionId)
        return missionRepository.findByMissionId(parsed.getMissionId())
                .map(existing -> mergeInto(existing, parsed))
                .orElseGet(() -> missionRepository.save(parsed));
    }

    /**
     * Переносит данные из свежераспарсенной миссии в уже существующую.
     * orphanRemoval на коллекциях вычистит старые записи Sorcerer/Technique/etc.
     */
    private Mission mergeInto(Mission existing, Mission incoming) {
        existing.setDate(incoming.getDate());
        existing.setLocation(incoming.getLocation());
        existing.setOutcome(incoming.getOutcome());
        existing.setDamageCost(incoming.getDamageCost());
        existing.setMissionAge(incoming.getMissionAge());
        existing.setNote(incoming.getNote());
        existing.setSourceFormat(incoming.getSourceFormat());

        existing.setCurse(incoming.getCurse());
        existing.setSorcerers(incoming.getSorcerers());
        existing.setTechniques(incoming.getTechniques());

        existing.setEconomicAssessment(incoming.getEconomicAssessment());
        existing.setCivilianImpact(incoming.getCivilianImpact());
        existing.setEnemyActivity(incoming.getEnemyActivity());
        existing.setEnvironmentConditions(incoming.getEnvironmentConditions());
        existing.setOperationTimeline(incoming.getOperationTimeline());

        existing.setOperationTags(incoming.getOperationTags());
        existing.setSupportUnits(incoming.getSupportUnits());
        existing.setRecommendations(incoming.getRecommendations());
        existing.setArtifactsRecovered(incoming.getArtifactsRecovered());
        existing.setEvacuationZones(incoming.getEvacuationZones());
        existing.setStatusEffects(incoming.getStatusEffects());

        return missionRepository.save(existing);
    }
}
