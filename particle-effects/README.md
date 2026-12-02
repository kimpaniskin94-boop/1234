# ParticleEffects — Paper 1.21.11

Русскоязычный плагин косметических эффектов из **ванильных частиц Minecraft**. Добавляет постоянную ауру, частицы при входе/выходе, входе в vanish и смерти, удобное GUI-меню и выдачу эффектов игрокам/группам через LuckPerms.

## Требования

- Paper (или совместимая сборка) **Minecraft 1.21.11**
- **Java 21**
- LuckPerms 5.x — обязателен: плагин использует LuckPerms API для получения групп и их наследования.
- EssentialsX — необязателен, но поддерживается для определения vanish через Essentials API. Плагин также проверяет общие метаданные; для других vanish-плагинов могут потребоваться их собственные метаданные/API.

## Сборка и установка

Из каталога `particle-effects`:

```bash
mvn clean package
```

Скопируйте `target/ParticleEffects-1.0.0.jar` в `plugins/` и перезапустите сервер. При первом запуске создаются `plugins/ParticleEffects/config.yml`, `messages.yml` и `data.yml`.

> В репозитории-среде Java/Maven могут быть не установлены; для сборки используйте JDK 21 и Maven 3.9+.

## Команды

| Команда | Что делает | Право по умолчанию |
|---|---|---|
| `/effects` | Открыть меню типов и эффектов | `particleeffects.use` (все) |
| `/effects always\|join\|quit\|vanish\|death` | Открыть меню сразу для нужного типа | `particleeffects.use` + право на триггер |
| `/effects give <игрок> <эффект> [триггер]` | Назначить эффект онлайн-игроку | `particleeffects.give` (оператор) |
| `/effects remove <игрок> [эффект] [триггер]` | Убрать один эффект или все | `particleeffects.remove` (оператор) |
| `/effects clear <игрок>` | Удалить все настройки игрока | `particleeffects.remove` (оператор) |
| `/effects list [игрок\|effects]` | Посмотреть настройки или ID эффектов | `particleeffects.list` (оператор) |
| `/effects givegroup <группа> <эффект> [триггер]` | Назначить группе в config и разрешения LuckPerms | `particleeffects.givegroup` (оператор) |
| `/effects removegroup <группа> <эффект> [триггер]` | Убрать назначение группы | `particleeffects.givegroup` (оператор) |
| `/effects groups` | Показать группы LuckPerms и config | `particleeffects.admin` |
| `/effects vanish <игрок> <эффект>` | Установить игроку эффект vanish | `particleeffects.vanish` (оператор) |
| `/effects preview <эффект>` | Предпросмотр частиц на 3 секунды | `particleeffects.preview` (все) |
| `/effects reload` | Перезагрузить конфигурацию | `particleeffects.reload` (оператор) |
| `/effects help` | Показать помощь | Все |

Триггеры: `always` (постоянно), `join` (вход), `quit` (выход), `vanish` (включение режима), `death` (смерть). Для триггера допустимы английские псевдонимы и краткие русские обозначения, например `вход`.

ПКМ по эффекту в GUI показывает его на 3 секунды; ЛКМ выбирает эффект. Страницы GUI переключаются в нижней строке. Назначения сохраняются по UUID и переживают рестарт/смену ника.

## LuckPerms и EssentialsX

Установите LuckPerms и EssentialsX в папку `plugins/` и перезапустите сервер. В `plugin.yml` LuckPerms указан как зависимость, поэтому ParticleEffects загрузится после него; Essentials указан как мягкая зависимость и будет подхвачен, если установлен. В консоли при запуске появятся строки `LuckPerms: подключён` и `EssentialsX: обнаружен`.

Для эффекта при vanish включите саму функцию vanish в EssentialsX и используйте его `/vanish`. Плагин опрашивает состояние EssentialsX и реагирует на переход «не в vanish → в vanish»; он не считает обычное зелье невидимости режимом vanish. По умолчанию частицы vanish видны только самому скрытому игроку (`vanish-effect-visible-to-others: false`), чтобы не раскрывать его позицию.

## Выдача «Админ» и «Создатель»

### Способ 1 — команда (LuckPerms)

```text
/effects givegroup admin flame always
/effects givegroup admin end_rod join
/effects givegroup admin smoke quit
/effects givegroup admin soul_fire vanish
/effects givegroup creator rainbow always
/effects givegroup creator dragon join
/effects givegroup creator portal vanish
```

Команда сохраняет выбранный эффект в `config.yml` и добавляет в LuckPerms-группу права `particleeffects.effect.<id>` и `particleeffects.trigger.<тип>`. При входе участника в группу назначенные эффекты применяются автоматически. Группа должна существовать в LuckPerms.

В LuckPerms также можно выдавать доступ к выбору вручную:

```text
/lp group admin permission set particleeffects.effect.flame true
/lp group admin permission set particleeffects.trigger.always true
/lp group creator permission set particleeffects.effect.rainbow true
```

Режим ограничения выбора включён по умолчанию (`require-effect-permission: true`): в GUI отображаются только эффекты, на которые у игрока есть право `particleeffects.effect.<id>`. У permission-нод эффектов и типов в `plugin.yml` значение по умолчанию `false`, поэтому права нужно выдать через LuckPerms. Команда `/effects givegroup` автоматически выдаёт группе оба нужных права для назначаемого эффекта и триггера. Чтобы открыть группе больше вариантов на выбор, выдайте нужные ноды вручную:

```text
/lp group admin permission set particleeffects.effect.flame true
/lp group admin permission set particleeffects.effect.rainbow true
/lp group admin permission set particleeffects.trigger.always true
```

Доступ к типам можно выдавать отдельно: `particleeffects.trigger.always|join|quit|vanish|death`. Если вы хотите разрешить всем выбирать все эффекты, установите `require-effect-permission: false` в `config.yml`.

### Способ 2 — вручную через config

```yaml
groups:
  admin:
    always: flame
    join: end_rod
    quit: smoke
    vanish: soul_fire
    death: totem
  creator:
    always: rainbow
    join: dragon
    quit: smoke
    vanish: portal
    death: flash
```

Названия разделов должны совпадать с именами групп LuckPerms. Этот способ задаёт эффекты, применяемые к участникам групп; чтобы разрешить игрокам выбирать их в GUI, выдавайте права через `/effects givegroup` или команду LuckPerms из предыдущего раздела. Перезагрузите конфиг или сервер после изменений.

`settings.group-effects-overwrite: false` сохраняет личный выбор игрока, если эффект на соответствующий триггер уже был выбран. При значении `true` конфигурация группы перезаписывает личное значение при входе.

## Ванильные частицы

В комплекте доступны эффекты: `flame`, `soul_fire`, `smoke`, `campfire_smoke`, `lava`, `drip_lava`, `dragon`, `snow`, `rain`, `splash`, `drip_water`, `leaves`, `cherry`, `enchant`, `portal`, `end_rod`, `witch`, `soul`, `sculk`, `elder_guardian`, `mob_appearance`, `heart`, `happy`, `angry`, `note`, `totem`, `electric`, `slime`, `redstone`, `rainbow`, `trail`, `glow`, `dust`, `bubble`, `ink`, `sweep`, `crit`, `damage`, `flash`, `vibration`, `fishing`.

У каждого эффекта есть краткое описание в GUI, категория, иконка-предмет и форма (аура, кольцо, спираль, орбита, дождь, столб, след, волна или взрыв). В отдельных версиях/сборках Bukkit часть названий частиц может отсутствовать; такая частица пропускается, а подробность записывается в лог сервера.

## Права

- `particleeffects.admin` — полный админ-доступ.
- `particleeffects.use` — команда/GUI.
- `particleeffects.give`, `.remove`, `.givegroup`, `.reload`, `.list`, `.preview`, `.vanish` — команды управления.
- `particleeffects.trigger.always|join|quit|vanish|death` — доступ к типу эффекта.
- `particleeffects.effect.<id>` — доступ к конкретному эффекту (используется при `require-effect-permission: true`).

Подсказки команд доступны через Tab. Сообщения, названия и цвета меню можно изменить в `messages.yml` и `config.yml`.
