# SoftwareEngineering – Todo-API

[![Build with wrapper](https://github.com/yannick-pixel/SoftwareEngineering/actions/workflows/build.yml/badge.svg)](https://github.com/yannick-pixel/SoftwareEngineering/actions/workflows/build.yml)

Praxis-Projekt zur Vorlesung *Kernkonzepte und Methoden des Software-Engineering*.
Eine Spring-Boot-Anwendung, die eine einfache Todo-Liste als REST-API bereitstellt.
Die API wird nach dem Prinzip **Contract first** entwickelt: Die Schnittstelle ist in
`src/main/resources/api.yaml` (OpenAPI) beschrieben, daraus erzeugt der
OpenAPI-Generator beim Build die Interfaces und Modellklassen.

## Dokumente

- [DBeOnTime – Milestones und User Stories](docs/DBeOnTime_Milestones_und_User_Stories_Yannick.pdf)
  (Portfolio, Rolle Product Owner)

## Technik

- Java 25, Spring Boot 4
- Maven (mit Maven Wrapper `./mvnw`)
- OpenAPI-Generator (`openapi-generator-maven-plugin`)
- SpringDoc OpenAPI / Swagger UI
- JUnit 5, Mockito, MockMvc, JSONAssert
- GitHub Actions für den automatischen Build

## Projektstruktur

```
src/main/resources/api.yaml          OpenAPI-Spezifikation (Contract)
src/main/java/de/yannick/demoApp/
  DemoAppApplication.java            Startklasse
  TodoApiImpl.java                   Implementierung der generierten API
src/test/java/de/yannick/demoApp/
  TodoApiImplTest.java               Unit-Tests (Mockito)
  TodoIntegrationTests.java          Integrationstests (@SpringBootTest + MockMvc)
.github/workflows/build.yml          GitHub Action: Build und Tests bei jedem Push
docs/                                Portfolio-Dokumente
```

Die generierten Klassen (`de.yannick.demoApp.api`, `de.yannick.demoApp.model`)
liegen nach dem Build unter `target/generated-sources/openapi` und werden nicht
eingecheckt.

## Bauen und starten

```bash
./mvnw clean install
```

```bash
./mvnw spring-boot:run
```

Die Anwendung läuft danach unter `http://localhost:8080`.

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- API-Spezifikation: http://localhost:8080/v3/api-docs

## Endpunkte

| Methode | Pfad          | Beschreibung              | Antworten |
|---------|---------------|---------------------------|-----------|
| GET     | `/todos`      | Alle Todos abrufen        | 200       |
| POST    | `/todos`      | Neues Todo anlegen        | 201       |
| GET     | `/todos/{id}` | Einzelnes Todo abrufen    | 200, 404  |
| PUT     | `/todos/{id}` | Todo aktualisieren        | 200, 404  |
| DELETE  | `/todos/{id}` | Todo löschen              | 200, 404  |

Beispiel für den Request-Body bei POST und PUT:

```json
{
  "task": "Write integration test",
  "completed": false
}
```

Die Todos werden nur im Arbeitsspeicher gehalten und sind nach einem Neustart weg.

## Tests

```bash
./mvnw test
```

- **Unit-Tests** (`TodoApiImplTest`): testen `TodoApiImpl` isoliert mit Mockito,
  u. a. Anlegen, Löschen und die 404-Fälle bei unbekannter ID.
- **Integrationstests** (`TodoIntegrationTests`): starten den Spring-Kontext und
  rufen die API über MockMvc auf. Ein Todo wird angelegt, gelöscht und danach
  geprüft, dass `GET /todos/1` den Status 404 liefert.

## CI

Die GitHub Action `.github/workflows/build.yml` läuft bei jedem Push und Pull
Request und führt `./mvnw -B -ntp clean install` aus. Dabei werden die API-Klassen
generiert, der Code kompiliert und alle Tests ausgeführt.
