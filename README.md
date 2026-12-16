# Моё расписание — Android

Нативное Android-приложение на Kotlin и Jetpack Compose. Расписание хранится локально на устройстве. Виджет главного экрана показывает уроки текущего дня и обновляется после сохранения изменений.

## Сборка APK через GitHub Actions

При каждом push в `main` автоматически запускается workflow **Android APK**. После успешной сборки откройте репозиторий → **Actions** → последний успешный запуск → **Artifacts** → `moe-raspisanie-debug-apk`. Внутри будет `app-debug.apk`.

Также сборку можно запустить вручную через **Actions → Android APK → Run workflow**.

## Технические параметры

- Kotlin 2.0.21, Android Gradle Plugin 8.7.3
- Gradle 8.9, JDK 17, Android SDK 35
- minSdk 26 (Android 8.0)
- Приложение: `ru.moeraspisanie.app`
