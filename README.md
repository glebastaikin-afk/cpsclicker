# CPS Clicker — Fabric, Minecraft 26.2 (клиентский мод)

Автокликер мыши с регулировкой CPS (1.0–30.0, шаг 0.1, по умолчанию 10.0).

## Управление (переназначается в Настройки → Управление)
- R — включить/выключить автокликер
- Right Shift — окно настроек (ползунок CPS, выбор ЛКМ/ПКМ)
- Page Up / Page Down — CPS ±1.0
- Home / End — CPS ±0.1

Автокликер кликает, пока вы физически удерживаете кнопку мыши.
Настройки: config/cpsclicker.json. Диапазон CPS меняется в ClickerConfig.java (MIN_CPS / MAX_CPS).

## Требования
Java 25, Minecraft 26.2, Fabric Loader 0.19.3+, Fabric API для 26.2.

## Как получить jar

### Вариант 1: онлайн, без установки (GitHub Actions)
1. Создайте пустой репозиторий на GitHub и загрузите в него содержимое этой папки (включая скрытую .github).
2. Вкладка Actions → build → Run workflow (или просто сделайте push).
3. Через 2–3 минуты скачайте артефакт cpsclicker-jar — внутри cpsclicker-1.0.0.jar
   (файл cpsclicker-1.0.0-sources.jar не нужен).

### Вариант 2: локально (нужны JDK 25 и Gradle 9.5+)
    gradle wrapper
    ./gradlew build
Jar: build/libs/cpsclicker-1.0.0.jar
