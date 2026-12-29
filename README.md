# taxi-android-driver

Android-приложение для водителей такси. Минимальный стартовый скелет на Kotlin и Jetpack Compose: переключатель «На линии / Офлайн», демо-карточка заказа и сводка заработка за смену.

## Роль водителя

Водитель принимает заказы от `taxi-backend`, которые создают клиенты из `taxi-android-client`. В скелете показан только UI-каркас без сетевого слоя и авторизации.

## Стек

- Kotlin 2.0.0
- Jetpack Compose (Material 3, Compose BOM 2024.12.01)
- Android Gradle Plugin 8.7.3, Gradle 8.9+
- minSdk 24, targetSdk/compileSdk 35, Java 17

## Как запустить

1. Открыть папку в Android Studio (Ladybug или новее) и дождаться синхронизации Gradle.
2. Запустить конфигурацию `app` на эмуляторе или устройстве.

Gradle wrapper в репозиторий намеренно не добавлен (бинарник не коммитится). Android Studio предложит использовать локальный Gradle; либо создайте wrapper вручную:

```bash
gradle wrapper --gradle-version 8.9
./gradlew assembleDebug
```

## Структура

```
.
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
└── app
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main
        ├── AndroidManifest.xml
        ├── java/com/taxi/driver
        │   ├── MainActivity.kt
        │   └── Theme.kt
        └── res/values
            ├── strings.xml
            └── themes.xml
```

## Связь с backend

Сетевой слой пока не подключён. Планируемые запросы — к `taxi-backend` (`GET /api/v1/drivers/{driver_id}`, `PATCH /api/v1/drivers/{driver_id}/status`).
