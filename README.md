# PaintTracker

Бэкенд-приложение для учета и отслеживания статуса покраски коллекционных миниатюр

Некоммерческий пэт-проект

[![CI](https://github.com/AlexandrPozhidaev/PaintTracker/actions/workflows/ci.yml/badge.svg)](https://github.com/AlexandrPozhidaev/PaintTracker/actions/workflows/ci.yml)

## О проекте

- CRUD для юнитов (миниатюр)
- Управление статусами покраски
- Загрузка фото юнитов в S3-совместимое хранилище
- Статистика по коллекции: количество юнитов по статусам
- Пагинация и фильтрация списка юнитов
- Обработка ошибок в едином формате JSON

**Стек:**
Java 21 - Spring Boot 3.3.5 - Spring Data JPA - PostgreSQL 16 - Flyway -
AWS SDK v2 - SeaweedFS (S3) - MapStruct - Lombok - SpringDoc OpenAPI -
JUnit 5 - Mockito - Testcontainers - Docker Compose - GitHub Actions

## Требования
- JDK 21
- Docker Desktop
- Maven

## Быстрый старт

Требования: JDK 21, Maven, Docker Desktop

```bash
# 1. Поднять PostgreSQL и SeaweedFS в Docker
docker compose up -d

# 2. Запустить приложение
mvn spring-boot:run
```