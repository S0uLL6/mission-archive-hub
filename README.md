# Mission Archive Hub

Архивный веб-хаб миссий Токийского магического колледжа. ЛР3 по «Теории и технологии программирования» (МИФИ, 4 семестр, 2026).

Развитие проекта `mission-analyzer` (Лабы 1–2): теперь миссии не просто читаются, а нормализуются, сохраняются в реляционной БД и доступны через веб-интерфейс и REST API.

## Стек

- **Java 21** + **Spring Boot 3**
- **Spring Data JPA** + **PostgreSQL** (профиль `postgres`) или **H2** in-memory (профиль `h2`)
- **Thymeleaf** — серверный рендеринг GUI
- **Jackson** (JSON, YAML) и DOM (XML) — парсеры миссий

## Архитектура

C4-схема и диаграмма последовательности — в папке `docs/` (`*.puml` + отрендеренные `*.png`).

Слои приложения:
```
web (Controllers)  →  service (Import / Archive / Report)  →  repository (JPA)  →  PostgreSQL
                                  ↓
                               parser (5 форматов)
                                  ↓
                                 model (JPA-entities)
```

## Запуск

### Профиль H2 (по умолчанию, без установки Postgres)
```bash
mvn spring-boot:run
```
БД создаётся в памяти, web-консоль H2: <http://localhost:8080/h2-console>
(URL `jdbc:h2:mem:archive`, user `sa`, без пароля).

### Профиль PostgreSQL
```bash
# 1. Поднять Postgres (Docker)
docker run --name pg-archive -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=mission_archive -p 5432:5432 -d postgres:16

# 2. Запустить с профилем postgres
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Использование

После запуска: <http://localhost:8080>

- **Загрузить миссию** — форма на главной, поддерживаются форматы `.json`, `.yaml/.yml`, `.xml`, `.txt`, `.log` и файлы без расширения с заголовком `MISSION_CREATED|...`
- **Архив** — список всех загруженных миссий
- **Карточка миссии** — детали + форма генерации отчёта
- **Отчёт** — три типа (Summary / Detailed / Risk) ± расширенная статистика (паттерн Strategy + Decorator)

Тестовые миссии в папке `test-missions/`.

## REST API

| Метод | URL                              | Описание                          |
|-------|----------------------------------|-----------------------------------|
| GET   | `/api/missions`                  | Список всех миссий                |
| GET   | `/api/missions/{id}`             | Одна миссия                       |
| POST  | `/api/missions/upload`           | Загрузка файла (multipart)        |
| DELETE| `/api/missions/{id}`             | Удаление                          |
| GET   | `/api/missions/{id}/report?type=DETAILED&stats=true` | Отчёт в JSON |

`type` ∈ `{SUMMARY, DETAILED, RISK}`.

## Структура проекта

```
mission-lab3/
├── pom.xml
├── docs/                          # C4 + Sequence (PlantUML + PNG)
├── test-missions/                 # Примеры файлов миссий
├── src/main/java/org/jujutsu/archive/
│   ├── ArchiveApplication.java
│   ├── model/                     # JPA-сущности (Mission и связанные)
│   ├── parser/                    # JsonMissionParser, XmlMissionParser, ...
│   ├── repository/                # MissionRepository (Spring Data JPA)
│   ├── report/                    # SummaryReport, DetailedReport, RiskReport, StatisticsDecorator
│   ├── service/                   # MissionImportService, MissionArchiveService, ReportService
│   └── web/                       # MissionWebController, MissionApiController
└── src/main/resources/
    ├── application.yml
    ├── templates/                 # index.html, mission.html, report.html
    └── static/css/style.css
```

## Применённые паттерны

| Паттерн          | Где                                                  |
|------------------|------------------------------------------------------|
| Registry         | `ParserRegistry` — Spring собирает все `MissionParser` |
| Strategy         | `MissionReport` (Summary / Detailed / Risk)         |
| Decorator        | `MissionReportDecorator` + `StatisticsDecorator`    |
| Template Method  | `JacksonMissionParser` — общий разбор для JSON и YAML |
| Repository       | `MissionRepository` через Spring Data JPA           |
| MVC              | Controller → Service → Repository                    |

## Автор

Ульянин Александр Юрьевич, группа Б24-902, МИФИ
