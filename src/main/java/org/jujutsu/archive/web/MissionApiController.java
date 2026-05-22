package org.jujutsu.archive.web;

import org.jujutsu.archive.model.Mission;
import org.jujutsu.archive.report.ReportSection;
import org.jujutsu.archive.service.MissionArchiveService;
import org.jujutsu.archive.service.MissionImportService;
import org.jujutsu.archive.service.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * REST API над тем же архивом. Любой внешний клиент может загружать
 * миссии, получать список, удалять и запрашивать сгенерированные отчёты в JSON.
 */
@RestController
@RequestMapping("/api/missions")
public class MissionApiController {

    private final MissionImportService importService;
    private final MissionArchiveService archiveService;
    private final ReportService reportService;

    public MissionApiController(MissionImportService importService,
                                MissionArchiveService archiveService,
                                ReportService reportService) {
        this.importService = importService;
        this.archiveService = archiveService;
        this.reportService = reportService;
    }

    @GetMapping
    public List<Mission> listAll() {
        return archiveService.findAll();
    }

    @GetMapping("/{id}")
    public Mission getOne(@PathVariable Long id) {
        return archiveService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Миссия не найдена: id=" + id));
    }

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Файл не выбран"));
        }
        try {
            Mission saved = importService.importMission(file.getOriginalFilename(), file.getInputStream());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        archiveService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** Сгенерированный отчёт в виде списка секций (JSON). */
    @GetMapping("/{id}/report")
    public List<ReportSection> report(@PathVariable Long id,
                                      @RequestParam(defaultValue = "DETAILED") ReportService.ReportType type,
                                      @RequestParam(defaultValue = "false") boolean stats) {
        Mission m = archiveService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Миссия не найдена: id=" + id));
        return reportService.generate(m, type, stats);
    }
}
