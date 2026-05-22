package org.jujutsu.archive.web;

import org.jujutsu.archive.model.Mission;
import org.jujutsu.archive.report.ReportSection;
import org.jujutsu.archive.service.MissionArchiveService;
import org.jujutsu.archive.service.MissionImportService;
import org.jujutsu.archive.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * UI-контроллер: точка взаимодействия пользователя с архивом через браузер.
 * Возвращает Thymeleaf-страницы (templates/*.html).
 */
@Controller
@RequestMapping("/")
public class MissionWebController {

    private final MissionImportService importService;
    private final MissionArchiveService archiveService;
    private final ReportService reportService;

    public MissionWebController(MissionImportService importService,
                                MissionArchiveService archiveService,
                                ReportService reportService) {
        this.importService = importService;
        this.archiveService = archiveService;
        this.reportService = reportService;
    }

    /** Главная страница — список миссий + форма загрузки. */
    @GetMapping
    public String index(Model model) {
        model.addAttribute("missions", archiveService.findAll());
        return "index";
    }

    /** Загрузка файла миссии (multipart). */
    @PostMapping("/missions/upload")
    public String upload(@RequestParam("file") MultipartFile file, RedirectAttributes ra) {
        if (file == null || file.isEmpty()) {
            ra.addFlashAttribute("error", "Файл не выбран");
            return "redirect:/";
        }
        try {
            Mission saved = importService.importMission(file.getOriginalFilename(), file.getInputStream());
            ra.addFlashAttribute("success",
                    "Миссия сохранена в архиве: " + saved.getMissionId() +
                    " (формат: " + saved.getSourceFormat() + ")");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Ошибка загрузки: " + e.getMessage());
        }
        return "redirect:/";
    }

    /** Карточка миссии — данные из БД, форма выбора типа отчёта. */
    @GetMapping("/missions/{id}")
    public String missionView(@PathVariable Long id, Model model) {
        Mission mission = archiveService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Миссия не найдена: id=" + id));
        model.addAttribute("mission", mission);
        model.addAttribute("reportTypes", ReportService.ReportType.values());
        return "mission";
    }

    /**
     * Генерация отчёта по сохранённой миссии. Сервер достаёт миссию из БД,
     * собирает отчёт согласно выбранному типу, рендерит Thymeleaf-шаблон.
     */
    @GetMapping("/missions/{id}/report")
    public String report(@PathVariable Long id,
                         @RequestParam(defaultValue = "DETAILED") ReportService.ReportType type,
                         @RequestParam(defaultValue = "false") boolean stats,
                         Model model) {
        Mission mission = archiveService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Миссия не найдена: id=" + id));
        List<ReportSection> sections = reportService.generate(mission, type, stats);
        model.addAttribute("mission", mission);
        model.addAttribute("reportTitle", type.getTitle());
        model.addAttribute("reportType", type);
        model.addAttribute("sections", sections);
        model.addAttribute("statsIncluded", stats);
        return "report";
    }

    /** Удаление миссии из архива. */
    @PostMapping("/missions/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        archiveService.deleteById(id);
        ra.addFlashAttribute("success", "Миссия удалена");
        return "redirect:/";
    }
}
