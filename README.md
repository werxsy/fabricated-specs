# Fabricated Specs

A client-side Fabric mod for Minecraft **1.21.11** that fakes the values shown on the **F3 debug screen**:

- **FPS** — frame rate (static or dynamic);
- **CPU** — processor name;
- **GPU** — graphics card name (the renderer string).

The fake values are shown only on your client — the server and other players still see the real ones (or rather, don't see them at all).

Source code: https://github.com/werxsy/fabricated-specs

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.20.1+
- Fabric API 0.141.6+1.21.11
- Java 21

## Installation

1. Install **Fabric Loader** for Minecraft **1.21.11**.
2. Download **Fabric API** for 1.21.11 and put it into your `mods` folder.
3. Download **Fabricated Specs** from CurseForge or Modrinth and put the jar into the same `mods` folder.
4. Launch the game.

On Windows the folder is usually `%appdata%\.minecraft\mods`. If you play through a launcher such as CurseForge, Prism or MultiMC, use the `mods` folder of that instance.

## Usage

- **F6** — open the Fabricated Specs menu.
- The **Fake data: ON/OFF** button enables or disables all replacements at once.
- **FPS**: `0` or an empty field shows the real FPS.
- The **Dynamic FPS: ON/OFF** button enables dynamic mode. The FPS field is replaced by two fields — **Min FPS** and **Max FPS**: the displayed value drifts inside that range using random targets, a bit of noise and occasional dips.
- **CPU / GPU**: an empty field shows the real value.
- Settings are saved to `config/fabricatedspecs.json` inside your profile folder. The old `config/fakepc.json` is migrated automatically on first launch.

## Development

- `.\gradlew.bat runClient` — launch the test client.
- `.\gradlew.bat build` — build the remapped jar (the output is `build/libs/fabricatedspecs-1.0.0.jar`).
- Loom **1.14.10** is used because Loom 1.19+ requires Java 25 to run Gradle, while the mod targets Java 21.
- Mappings are official Mojang mappings (`loom.officialMojangMappings()`).

## How it works

- `DebugEntryFpsMixin` redirects the `Minecraft.getFps()` call inside the F3 FPS entry.
- `DebugEntrySystemSpecsMixin` redirects `GLX._getCpuInfo()` and `GpuDevice.getRenderer()` inside the F3 system information entry.

## License

MIT. Created by [werxsy](https://github.com/werxsy).

---

## Русский

Клиентский мод для Minecraft **1.21.11 (Fabric)**, который подменяет значения на экране отладки F3:

- **FPS** — число кадров в секунду (статичное или динамическое);
- **CPU** — название процессора;
- **GPU** — название видеокарты (строка renderer).

Подмена работает только на вашем клиенте: другие игроки и сервер видят настоящие значения (точнее, не видят их вообще).

Исходный код: https://github.com/werxsy/fabricated-specs

### Требования

- Minecraft 1.21.11
- Fabric Loader 0.20.1+
- Fabric API 0.141.6+1.21.11
- Java 21

### Установка

1. Установите **Fabric Loader** для Minecraft **1.21.11**.
2. Скачайте **Fabric API** для 1.21.11 и положите в папку `mods`.
3. Скачайте **Fabricated Specs** на CurseForge или Modrinth и положите jar в ту же папку `mods`.
4. Запустите игру.

На Windows папка обычно находится по пути `%appdata%\.minecraft\mods`. Если играете через CurseForge, Prism или MultiMC — используйте папку `mods` соответствующего профиля.

### Использование

- **F6** — открыть меню Fabricated Specs.
- Кнопка **Fake data: ON/OFF** включает и выключает подмену целиком.
- **FPS**: `0` или пустое поле — показывать реальный FPS.
- Кнопка **Dynamic FPS: ON/OFF** включает динамический режим. Поле FPS при этом заменяется на два поля — **Min FPS** и **Max FPS**: значение плавно меняется в этом диапазоне (случайные цели, небольшой шум и редкие просадки).
- **CPU / GPU**: пустое поле — показывать реальное значение.
- Настройки сохраняются в `config/fabricatedspecs.json` внутри папки профиля. Старый `config/fakepc.json` автоматически переносится при первом запуске.

### Разработка

- `.\gradlew.bat runClient` — запуск тестового клиента.
- `.\gradlew.bat build` — сборка remapped-джара (результат в `build/libs/fabricatedspecs-1.0.0.jar`).
- Используется Loom **1.14.10**, потому что Loom 1.19+ требует Java 25 для запуска Gradle, а мод компилируется под Java 21.
- Маппинги — официальные Mojang (`loom.officialMojangMappings()`).

### Как это устроено

- `DebugEntryFpsMixin` подменяет вызов `Minecraft.getFps()` внутри F3-записи FPS.
- `DebugEntrySystemSpecsMixin` подменяет `GLX._getCpuInfo()` и `GpuDevice.getRenderer()` внутри F3-записи системной информации.
