# Диаграммы UML - Система управления кинотеатром

**Язык:** PlantUML

## Список диаграмм

| # | Файл | Тип | Описание |
|---|------|-----|----------|
| 1 | `01-use-case-diagram.puml` | Use Case | Варианты использования для 3 ролей (ADMIN, CASHIER, CLIENT) |
| 2 | `02-class-diagram.puml` | Class | Сущности, Use Cases, валидаторы (Strategy Pattern) |
| 3 | `03-er-diagram.puml` | ER | Структура БД (5 таблиц, связи, каскадное удаление) |
| 4 | `04-sequence-sell-ticket.puml` | Sequence | Продажа билета: GUI -> Controller -> UseCase -> Repository |
| 5 | `05-activity-create-session.puml` | Activity | Создание сеанса с проверкой конфликтов времени |
| 6 | `06-component-diagram.puml` | Component | Архитектура системы: все компоненты клиента и сервера |
| 7 | `07-deployment-diagram.puml` | Deployment | Инфраструктура: JavaFX -> Spring Boot -> Docker SQL Server |
| 8 | `08-sequence-analytics.puml` | Sequence | Аналитический модуль: дашборд, статистика кассира, статистика клиента |

## Как посмотреть диаграммы

### Онлайн (быстро)

1. Открыть **[PlantUML Online Editor](http://www.plantuml.com/plantuml/uml/)**
2. Скопировать содержимое `.puml` файла
3. Вставить в редактор - диаграмма отобразится справа
4. Сохранить как PNG / SVG / PDF

### IntelliJ IDEA (рекомендуется)

1. `File -> Settings -> Plugins -> Поиск "PlantUML integration" -> Install`
2. Открыть `.puml` файл - панель превью появится справа
3. `ПКМ -> Save Diagram As...` для экспорта

### VS Code

1. `Extensions -> Поиск "PlantUML" (jebbs) -> Install`
2. Открыть `.puml` файл
3. `Alt+D` - превью, `Ctrl+Shift+P -> PlantUML: Export` - экспорт

### Командная строка

```bash
# Скачать plantuml.jar из https://plantuml.com/download
java -jar plantuml.jar -tpng diagrams/*.puml     # PNG
java -jar plantuml.jar -tsvg diagrams/*.puml     # SVG
java -jar plantuml.jar -tpdf diagrams/*.puml     # PDF
```
