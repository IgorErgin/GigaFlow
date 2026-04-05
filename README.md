# GigaFlow — Android AI Assistant

**GigaFlow** — это современное нативное Android-приложение, представляющее собой интеллектуальный клиент для работы с API **GigaChat**. Приложение построено на принципах **Clean Architecture** с использованием многомодульной структуры и паттерна **MVI** (Model-View-Intent).

##  Скриншоты:
<p align="center">
<img src="https://github.com/user-attachments/assets/c7c37555-e173-4582-93e1-3266740281b0" width="200" />
<img src="https://github.com/user-attachments/assets/b64118ba-3494-452f-9f4a-92f3ef43abed" width="200" />
<img src="https://github.com/user-attachments/assets/84fe03e8-ddec-4cf2-86ff-fd21cd92d3dc" width="200" />
</p>
<p align="center">
<img src="https://github.com/user-attachments/assets/25d31263-2bf0-4523-b47d-884f38da57fd" width="200" />
<img src="https://github.com/user-attachments/assets/660d5807-6857-4f85-b6ab-d039388cbb5e" width="200" />
<img src="https://github.com/user-attachments/assets/2d91b939-6524-4447-96e2-57b0980f92f5" width="200" />
</p>

Видео-демонстрация: https://drive.google.com/file/d/1vlVWFJVafmdOeNc0Se0YCPDkEgd-Kozm/view?usp=sharing

## 🚀 Стек технологий

- **Language:** Kotlin 2.3.20 (Coroutines, Flow, Context Parameters).
    
- **UI:** Jetpack Compose + Material 3.
    
- **DI:** Hilt
    
- **Database:** Room (Local Cache для сообщений и сессий).
    
- **Networking:** Retrofit 3.0 + Kotlinx Serialization.
    
- **Auth & Storage:** Firebase Auth, Firebase Storage + Credential Manager (Google Sign-In).
    
- **Navigation:** Jetpack Navigation Compose.
    
- **Images:** Coil (с поддержкой кастомных `ImageLoader`).
    
- **Architecture:** Multi-module Clean Architecture (API/Impl split).
    

## 📂 Структура проекта

Проект разделен на логические слои для обеспечения инверсии зависимостей и упрощения тестирования:

### 1. Features (Функциональные модули)

Каждая фича разделена на `api` (интерфейсы и модели) и `impl` (реализация, UI, бизнес-логика):

- `:feature:auth` — Авторизация (Email/Password, Google Sign-In через Credential Manager).
    
- `:feature:chat` — Основной функционал чата: работа с сессиями, история сообщений, интеграция с GigaChat API и локальное хранилище Room.
    
- `:feature:profile` — Управление профилем пользователя, загрузка аватаров и смена темы приложения.
    

### 2. Core (Базовые модули)

- `:core:common` — Общие утилиты, обертки над Dispatchers, базовые классы.
    
- `:core:mvi` — Базовая реализация MVI (`BaseViewModel`, `UiState`, `UiIntent`).
    
- `:core:network` — Настройка Retrofit, OkHttp и общих интерцепторов.
    
- `:core:ui` — Общая дизайн-система, темы и переиспользуемые компоненты.
    

## 🛠 Реализованный функционал

### 🔐 Авторизация (Auth)

- Вход и регистрация через Firebase Auth.
    
- Интеграция с **Google Sign-In** через **Credential Manager API**.
    
- Реактивное наблюдение за состоянием сессии пользователя.
    

### 💬 Чат (Chat)

- **Локальное хранение:** Полная синхронизация с базой данных Room (Offline-first).
    
- **Интеграция с GigaChat:** Отправка сообщений, получение ответов от AI, выбор модели.

- **Выбор моделей** Возможность выбрать одну из трез моделей для ответа
    
- **Поддержка медиа:** Парсинг тегов `<img>` в ответах AI для отображения сгенерированных изображений.
	P.S - АПИ ГигаЧат не выдает изображения на любых моделях(
    
- **Поиск:** Фильтрация списка чатов по названию в реальном времени.
    

### 👤 Профиль и Темизация (Profile & Theme)

- Редактирование данных пользователя (имя, фото, почта).
    
- **Local Image Storage:** Сохранение аватаров во внутреннем хранилище приложения.
    
- **Глобальная тема:** Переключение между светлой и темной темами с сохранением состояния в `ThemeRepository`.

## 🧪 Тестирование (Unit Tests)

В проекте реализовано покрытие тестами ключевых компонентов:

1. **ViewModels:** Тестирование логики MVI, переключения состояний и обработки Side-effects с помощью библиотеки `Turbine`.
    
2. **UseCases:** Проверка бизнес-логики в изоляции от репозиториев.
    
3. **Mappers:** Валидация корректности преобразования DTO -> Entity -> Domain.
    
4. **Repositories:** Мокирование Firebase и сетевых запросов через `MockK`.
    

## 🏗 Настройка проекта

Для корректной работы необходимо настроить окружение:

1. **Firebase:** Добавьте файл `google-services.json` в папку `app/`.
    
2. **API Keys:** В файле `local.properties` добавьте:
    
    ```
    GOOGLE_SERVER_CLIENT_ID="ваш_google_client_id"
    ```
    
3. **GigaChat API:** Убедитесь, что ваш `AUTH_TOKEN` прописан в сетевом модуле или передан через `BuildConfig`.

## 📜 Правила разработки (Coding Standards)

- **UDF:** Весь UI должен быть Stateless. Состояние передается через `StateFlow`.
    
- **Clean:** Никаких зависимостей от Android (Context, Patterns) внутри ViewModel или UseCase (используйте инжекцию или обертки).
    
- **Error Handling:** Все исключения в репозиториях должны мапиться в доменные ошибки (sealed interfaces).
    
- **Coroutines:** Обязательная инжекция диспетчеров и перехват `CancellationException`.

## Что требует доработки:
- Генерация изображений.
- Анимация логотипа при входе.
- В случае отсутствия сети сообщение об ошибке с кнопкой «Повторить».
- Состояние remember me или автовход.
- Позволять поделиться ответом ассистента через системное меню Share.
- Поддерживать повторную отправку сообщения в случае ошибки.
- На данный момент фактическая реализация выгрузеи аватара на firebase отсутствует, ввиду платного тарифа, но кодовая база под это уже готова
