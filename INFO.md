# GreenBox — Архитектура контроллеров и WebSocket

## Контроллеры

### 1. StartGameController
**Пакет:** `com.ukhanov.greenbox.world`

| Метод | Тип | Путь | Назначение |
|-------|-----|------|------------|
| `GET /game` | HTML | `/game` | Рендерит игровой UI (Thymeleaf шаблон `index`). Передаёт username аутентифицированного пользователя в представление. Точка входа в игру. |

---

### 2. MoveController
**Пакет:** `com.ukhanov.greenbox.manager.move`

| Метод | WS-топик | Назначение |
|-------|----------|------------|
| `processMoveRequest()` | `api/v1/player/move` | Принимает команду перемещения (`MoveCommand`) от клиента. Добавляет команду в `movementPool` для обработки игровым циклом. Зависимости: `PlayerPool`, `CommandPool<MoveCommand>`, `SimpMessagingTemplate`. |

---

### 3. CombatController
**Пакет:** `com.ukhanov.greenbox.manager.combat`

| Метод | WS-топик | Назначение |
|-------|----------|------------|
| `combatInit()` | `api/v1/player/attack` | Принимает команду атаки (`AttackCommand`) от клиента. Добавляет команду в `attackPool`. Реализована rate limiting: максимум **8** незавершённых команд на атаку. Зависимости: `PlayerPool`, `CommandPool<AttackCommand>`, `SimpMessagingTemplate`. |

---

### 4. EnvironmentController
**Пакет:** `com.ukhanov.greenbox.manager.environment`

| Метод | WS-топик | Назначение |
|-------|----------|------------|
| `initPlayer()` | `api/v1/player/info` | Обрабатывает запрос данных об игроке. Извлекает игрока из `PlayerPool` и отправляет данные на `/topic/info` (личная очередь пользователя). Зависимости: `PlayerPool`, `SimpMessagingTemplate`. |

---

## WebSocket конфигурация

**Конфиг:** `WebSocketConfig` (`com.ukhanov.greenbox.config.websocket`)

**STOMP endpoint:** `/ws-game/websocket`

| Параметр | Значение |
|----------|----------|
| Application prefix | `/app` |
| User destination prefix | `/user` |
| Simple broker prefixes | `/topic`, `/queue`, `/combat`, `/move` |

---

## WebSocket топики

### Исходящие топики (сервер → клиент)

| Топик | Источник | Данные |
|-------|----------|--------|
| `/user/{username}/topic/info` | `EnvironmentController`, `EnvService` | Данные игрока (HP, позиция, инвентарь и т.д.) |
| `/user/{username}/topic/combat` | `CombatService` | Результаты PvP атак (урон, попадания, смерть) |
| `/user/{username}/topic/position` | `MoveService` | Обновления позиции игрока |
| `/user/{username}/topic/env` | `EnvService` | Видимые объекты вокруг игрока (другие игроки, враги, предметы) |

### Входящие топики (клиент → сервер)

| Топик | Обработчик | Команда |
|-------|------------|---------|
| `/app/api/v1/player/move` | `MoveController` | `MoveCommand` (целевые координаты) |
| `/app/api/v1/player/attack` | `CombatController` | `AttackCommand` (никнейм цели) |
| `/app/api/v1/player/info` | `EnvironmentController` | Запрос данных об игроке |

---

## WebSocket события (жизненный цикл соединения)

**Обработчик:** `WebSocketEvent` (`com.ukhanov.greenbox.config.websocket`)

| Событие | Действие |
|---------|----------|
| `SessionConnectEvent` | Попытка подключения |
| `SessionConnectedEvent` | Успешное подключение → регистрация игрока в `PlayerPool` (загрузка из БД) |
| `SessionDisconnectEvent` | Отключение → удаление из `PlayerPool`, пометка offline в БД |
| `SessionSubscribeEvent` | Клиент подписался на топик |
| `SessionUnsubscribeEvent` | Клиент отписался от топика |

---

## Сервисы (обработчики игрового цикла)

### MoveService
**Пакет:** `com.ukhanov.greenbox.manager.move`

- Метод: `applyMovementStep(String playerName)`
- Выполняет один шаг к целевой позиции
- Учитывает скорость игрока (cooldown)
- Отправляет обновления позиции в `/topic/position`

### CombatService
**Пакет:** `com.ukhanov.greenbox.manager.combat`

- Метод: `singleAttackInit(String attackerName)`
- Обрабатывает очередь атак игрока
- Метод: `calculatePvpDamage()` — расчёт урона
- Учитывает cooldown оружия (fire rate)
- Проверяет дистанцию до цели
- Отправляет результаты в `/topic/combat`

### EnvService
**Пакет:** `com.ukhanov.greenbox.manager.environment`

- Метод: `calculateEnv(String playerName)`
- Строит `VisibleObject` с видимыми игроками, объектами, врагами, предметами
- Отправляет данные окружения в `/topic/env`

---

## Игровой цикл (GameLoop)

**Пакет:** `com.ukhanov.gameloop`

| Задача | Интервал | Действие |
|--------|----------|----------|
| `loop()` | 200ms (fixedRate) | Обработка всех игроков: движение → атака → расчёт видимости |
| `savePlayerLoop()` | 1500ms (fixedDelay) | Сохранение состояния игроков в БД |

---

## Хранилища (Pools)

| Хранилище | Назначение |
|-----------|------------|
| `PlayerPool` | In-memory хранение активных игроков (`PlayerGL`) |
| `CommandPool<T>` | Очередь команд (MoveCommand, AttackCommand) |
| `WeaponPool` | Хранилище доступного оружия |

---

## Поток данных

```
Клиент (браузер)
    │
    ▼ WS STOMP
MoveController / CombatController / EnvironmentController
    │
    ▼
CommandPool (movementPool / attackPool)
    │
    ▼ 200ms tick
GameLoop
    │
    ├── MoveService    → /topic/position
    ├── CombatService  → /topic/combat
    └── EnvService     → /topic/env
    │
    ▼
Клиент (обновление 3D сцены)
```