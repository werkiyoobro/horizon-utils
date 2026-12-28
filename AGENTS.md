# Проект: Horizon Utils (мод для Minecraft)

## Описание
Клиентский мод для Minecraft 1.21.11 на Fabric. Пять функций в одном меню:
привязка команд и сообщений к клавишам, локальный проигрыватель пластинок
с плейлистами и повтором, оверлей с FPS и пингом, вкладка PvP (Low Fire,
Low Shield/Totem, ArmorHUD, FullBright, Static FOV, Totem Counter, HurtCam,
отключение частиц).

- Mod ID: `horizon-utils`
- Название: Horizon Utils
- Пакет: `com.horizonutils`
- Версия: 1.3.0

## Технологии
- Java 21
- Fabric API (`fabric-key-binding-api-v1`, `fabric-lifecycle-events-v1`,
  `fabric-rendering-v1`)
- Yarn-маппинги 1.21.11 (`1.21.11+build.1`), Gradle + Fabric Loom

## Структура проекта
- `src/main/java/com/horizonutils/HorizonUtils.java` — точка входа: регистрация
  клавиши меню, обработка нажатий, кулдаун 1.5 с, отправка команд в чат.
- `src/main/java/com/horizonutils/MainScreen.java` — главное меню: панель 300×220,
  заголовок, вкладки «Команды» / «Музыка» / «FPS и Пинг» / «PvP». Во вкладке
  команд — кнопка «+ Добавить команду», список с кнопками ✏/✖ и прокруткой;
  во вкладке музыки — список пластинок с ▶/■, кнопки «Повтор», «Плейлисты» и
  «Стоп», строка «сейчас играет»; во вкладке FPS и пинга — переключатели,
  предпросмотр оверлея, «Переместить» и «Сбросить»; во вкладке PvP — циклер
  огня (Без/Мелкий/Ванильный), переключатели Low Shield, Low Totem, ArmorHUD,
  Totem Counter, FullBright, Static FOV, Particle Toggle и выбор силы HurtCam.
- `src/main/java/com/horizonutils/AddCommandScreen.java` — создание/редактирование
  команды: поле ввода, выбор клавиши, проверка конфликтов, кнопки «Готово»/«Отмена».
- `src/main/java/com/horizonutils/MusicPlayer.java` — клиентский плеер пластинок:
  читает реестр `RegistryKeys.JUKEBOX_SONG`, играет через `SoundManager`,
  звук без затухания по расстоянию, играет и после закрытия меню. Держит очередь
  (один трек или плейлист), сам переключает треки и повторяет по настройке.
- `src/main/java/com/horizonutils/MusicConfig.java` — настройки музыки в
  `config/horizon-utils-music.json`: флаг повтора и плейлисты (имя + id треков).
- `src/main/java/com/horizonutils/PlaylistListScreen.java` — список плейлистов:
  создать, играть/стоп, изменить, удалить, прокрутка.
- `src/main/java/com/horizonutils/PlaylistEditScreen.java` — создание/редактирование
  плейлиста: название и выбор пластинок кнопками ✔/+, сохранение/отмена.
- `src/main/java/com/horizonutils/Notifications.java` — всплывающие сообщения
  сверху экрана (HUD-элемент и отрисовка в меню).
- `src/main/java/com/horizonutils/Ui.java` — общая отрисовка панели и скроллбара.
- `src/main/java/com/horizonutils/ConfigManager.java` — загрузка/сохранение команд
  в `config/horizon-utils.json` (при первом запуске переносит старый `quickcommands.json`).
- `src/main/java/com/horizonutils/HudConfig.java` — настройки оверлея FPS/пинга
  в `config/horizon-utils-hud.json`: видимость индикаторов и позиция (доли 0..1).
- `src/main/java/com/horizonutils/HudOverlay.java` — отрисовка оверлея поверх HUD,
  FPS через `client.getCurrentFps()`, пинг через `PlayerListEntry.getLatency()`.
- `src/main/java/com/horizonutils/HudPositionScreen.java` — режим перемещения:
  оверлей перетаскивается мышью, позиция сохраняется.
- `src/main/java/com/horizonutils/PvpConfig.java` — настройки вкладки PvP в
  `config/horizon-utils-pvp.json`: `lowFire` (0/1/2), `lowShield`, `lowTotem`,
  `armorHud`, `fullbright`, `staticFov`, `totemCounter`, `hurtCam` (0..1),
  `particles`.
- `src/main/java/com/horizonutils/ArmorHud.java` — HUD-элемент ArmorHUD слева от
  хотбара: 4 слота брони компактно, процент прочности; при прочности меньше 10%
  периодически играет звук сломано́го предмета (как у сломанной удочки), пока
  броню не починят или не снимут.
- `src/main/java/com/horizonutils/TotemCounter.java` — HUD-элемент счётчика
  тотемов: инвентарь (36 слотов) + вторая рука; главная рука уже в инвентаре.
- `src/main/java/com/horizonutils/mixin/*` — клиентские миксины (подключаются
  через `horizon-utils.mixins.json`, блок `client`): Low Fire
  (`InGameOverlayRenderer.renderFireOverlay`), Low Shield/Totem
  (`HeldItemRenderer.renderFirstPersonItem` + `InGameOverlayRenderer.renderFloatingItem`),
  FullBright (`LightmapTextureManager.update`, гамма в настройках не меняется),
  Static FOV и HurtCam (`GameRenderer.getFov` / `tiltViewWhenHurt`),
  Particle Toggle (`ParticleManager.addParticle`/`addEmitter`).
- `src/main/resources/horizon-utils.mixins.json` — единый конфиг миксинов
  (`package: com.horizonutils.mixin`, клиентские миксины в списке `client`).
  Подключён в `fabric.mod.json` через `"mixins": ["horizon-utils.mixins.json"]`.
- `src/main/resources/assets/horizon-utils/lang/` — языковые файлы (en_us, ru_ru).

## Сборка
```
gradlew build
```
Готовый мод: `build/libs/horizon-utils-1.3.0.jar`.

## Сделано
1. Непрозрачный фон заменён на аккуратную панель 300×200 с рамкой, тенью и
   заголовком; по краям виден стандартный фон Майнкрафта (мир/размытие).
2. Кнопка-карандаш открывает `AddCommandScreen` в режиме редактирования
   с уже заполненными текстом команды и клавишей.
3. Проверка конфликтов клавиш:
   - нельзя назначить клавишу, занятую другой командой мода;
   - нельзя назначить клавишу, занятую в текущих настройках игры
     (сравнение с реально назначенной клавишей, а не с дефолтной).
4. Кулдаун 1.5 с на каждую команду, чтобы удержание клавиши не спамило чат.
5. Панельный стиль в обоих экранах, прокрутка списка колесом мыши,
   версия мода, переименование проекта в Horizon Utils.
6. Вкладка «Музыка»: список всех пластинок из реестра мира (ванильные и модовые),
   название, длительность, кнопка ▶/■ на каждой строке, «сейчас играет» и «Стоп».
   Пластинка продолжает играть после закрытия меню, ванильная фоновая музыка
   на это время глушится. Воспроизведение локальное — слышит только игрок.
7. Вкладка «FPS и пинг»: переключатели FPS/пинга, живой предпросмотр, кнопки
   «Переместить» и «Сбросить». Оверлей рисуется в правом верхнем углу по
   умолчанию; в режиме перемещения перетаскивается мышью, позиция и видимость
   сохраняются в конфиг.
8. Музыка: кнопка «Повтор» рядом со «Стоп» (повторяет трек или плейлист по кругу)
   и всплывающее сообщение сверху «Эта музыка теперь будет повторяться».
   Плейлисты: отдельный экран со списком, создание/редактирование (название +
   выбор пластинок), последовательное воспроизведение, автопереход к следующему
   треку и повтор всего плейлиста. Всё хранится в `horizon-utils-music.json`.
9. Вкладка «PvP» (версия 1.3.0): Low Fire (3 позиции: без огня / мелкий /
   ванильный), Low Shield (щит ниже и меньше в первой руке), Low Totem (анимация
   тотема меньше и ниже), ArmorHUD слева от хотбара (процент прочности; при
   прочности брони < 10% раз в 2.5 с играет звук `ENTITY_ITEM_BREAK`, пока
   броню не починят), Totem Counter (инвентарь + вторая рука), FullBright через
   lightmap (гамма в настройках не меняется), Static FOV (FOV из настроек, без
   спринта/эффектов/подводных искажений), HurtCam (Обычная/Слабая/Выкл — сила
   тряски камеры при уроне), Particle Toggle (полное отключение частиц, включая
   взрывы TNT). Настройки в `horizon-utils-pvp.json`.

## Важные нюансы версии 1.21.11
- `Screen.renderBackground(...)` вызывается движком автоматически
  (`renderWithTooltip` → `renderBackground` → `render`), поэтому вручную
  в `render()` его вызывать не нужно — иначе фон рисуется дважды.
  Чтобы изменить фон, переопределяйте `renderBackground`, а не зовите его.
- Цвета текста и заливок — ARGB: белый это `0xFFFFFFFF`, а не `0xFFFFFF`
  (иначе альфа 0 и текст не виден).
- Нажатия клавиш: `InputUtil.isKeyPressed(client.getWindow(), keyCode)`.
- Названия клавиш: `InputUtil.Type.KEYSYM.createFromCode(code).getLocalizedText().getString()`.
- У `KeyBinding` нет публичного геттера текущей клавиши; для проверки конфликтов
  используется `getBoundKeyTranslationKey()` и `InputUtil.Key.getTranslationKey()`.
- `KeyBinding.wasPressed()` для клавиши меню, `KeyBinding.Category.MISC` при регистрации.
- Кнопки: `ButtonWidget.builder(Text, action).dimensions(x, y, w, h).build()`,
  добавление на экран — `addDrawableChild(...)`.
- Текст: `DrawContext.drawTextWithShadow` / `drawCenteredTextWithShadow`,
  обрезка длинных строк — `TextRenderer.trimToWidth(text, width)`.
- Пластинки: реестр `RegistryKeys.JUKEBOX_SONG` берётся из
  `client.world.getRegistryManager().getOrThrow(...)` (`JukeboxSong` лежит в
  `net.minecraft.block.jukebox`); у песни есть `description()`, `lengthInSeconds()`,
  `soundEvent()`. Играть — `client.getSoundManager().play(...)`, стоп —
  `stop(instance)`. `PositionedSoundInstance.record(...)` даёт затухание по
  расстоянию, поэтому используется свой `AbstractSoundInstance` с
  `AttenuationType.NONE` и `SoundCategory.RECORDS`.
- Ванильную музыку глушим через `client.getMusicTracker().stop()` в тике,
  пока играет пластинка (иначе `MusicTracker` может снова запустить трек).
- Очередь музыки: `MusicPlayer.tick(client)` вызывается в `END_CLIENT_TICK`;
  по `endTime` переходит к следующему треку, повторяет очередь при
  `MusicConfig.isRepeat()` или останавливается. Плейлисты хранят id треков
  и разрешаются через реестр текущего мира (отсутствующие пропускаются).
  Конец трека определяется ещё и по фактической остановке звука
  (`SoundManager.isPlaying`) — звук часто обрывается раньше `endTime`,
  и раньше это «съедало» повтор.
- HUD: `HudElementRegistry.addLast(Identifier.of("horizon-utils", "fps_ping"),
  HudOverlay::render)`; у `HudElement` метод `render(DrawContext, RenderTickCounter)`.
  Второй HUD-элемент `notifications` рисует всплывающие сообщения сверху.
- FPS: `MinecraftClient.getCurrentFps()`. Пинг:
  `client.getNetworkHandler().getPlayerListEntry(client.player.getUuid()).getLatency()`;
  если данных нет (одиночная игра, ещё не пришёл ответ) — возвращаем -1.
- Мышь в 1.21.11: не `mouseClicked(double, double, int)`, а
  `mouseClicked(Click, boolean)`, где `Click` — record с `x()`, `y()`, `button()`;
  перетаскивание — `mouseDragged(Click, double, double)`, отпускание — `mouseReleased(Click)`.
  `Screen` их не переопределяет, они приходят из `ParentElement`/`Element`,
  поэтому `super.mouseClicked(...)` корректно передаёт клик кнопкам.

## Идеи на будущее
- Настройка модификаторов Ctrl/Alt/Shift в GUI (поля в `CommandEntry` уже есть,
  но интерфейс их не редактирует).
- Переключатель `enabled` прямо в списке команд.
- Локализация текстов интерфейса (сейчас строки захардкожены по-русски).
- Схема/валидация конфига и импорт-экспорт команд.
- Музыка: пауза/продолжить, случайный порядок, перетаскивание треков в плейлисте.
- Серверный режим пластинок: реальный джукбокс в мире, чтобы слышали все игроки.
- Оверлей: настройка цветов/фона, показ координат и CPS, предупреждение о низком FPS.
