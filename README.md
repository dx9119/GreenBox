# GreenBox

**GreenBox** — сервер онлайн-игры: игровая логика, движение, PvP-бой и окружение. Построен на **Spring Boot/Security**, **WebSocket (STOMP)** и **H2** (in-memory; СУБД меняется в `backend/src/main/resources/application.properties`).

Клиент лежит в **frontend/** — написан на **React + Three.js**; в этом README подробно не описывается.

## Общая логика работы
- Команды от клиента приходят на сервер через **WebSocket** (STOMP).
- После контроллера команды попадают в специальные **хранилища**.
- Хранилище команд реализовано через `CommandPool<T>`.
- Из хранилища команды передаются в **игровой цикл**, который:
  - вызывает сервисы для обработки команд и расчёта игровой логики,
  - работает с игровыми хранилищами, сохраняет данные из игровых сущностей в сущности БД.
- В процессе выполнения команд данные отправляются клиенту по личным **WS-каналам**.
- Также существуют **информационные каналы**:
  - лог PvP,
  - лог перезарядки оружия,
  - уведомления о превышении допустимой дистанции для выстрела,
  - уведомления о превышении лимита команд на атаку.
- Архитектура контроллеров и WebSocket: [INFO.md](INFO.md).

## Структура бекенда
- **config** — настройки Security, WebSocket, логгера и игровые конфиги (`game`: длина тика, параметры лечения и т.п.).
- **gameloop** — игровой цикл сервера: разбор очередей команд по тикам, расчёт логики, периодическое сохранение состояния в БД.
- **manager**
  - `combat` — расчёт PvP: дистанция, урон, кулдаун и лимит атак,
  - `environment` — расчёт видимых позиций и объектов, личная инфо персонажа,
  - `event` — игровые события (результаты PvP, лечение),
  - `heal` — постепенное лечение победителя,
  - `move` — перемещение по игровому миру.
- **model** — модели для БД, DTO, модели игрового цикла, мапперы.
- **pool** — хранилища команд, игроков, оружия и т.д. `CommandPoolInitBeen` описывает бины хранилищ.
- **world** — инициализация игроков.
- **exception** — игровые исключения.

## Серверная игровая логика

### Движение
- Сервер — единственный источник истины: клиент присылает только конечную точку, сервер считает шаги (тик 200 мс, ±1 по каждой из осей) и возвращает позицию.
- Скорость шага зависит от характеристики скорости игрока. Команды не накапливаются: движение выполняется только к одной конечной точке.

### Бой
- При клике на противника отправляется команда на сервер; сервер проверяет **дистанцию** (евклидово расстояние не больше дальности оружия; ровно на границе — попадание) и **кулдаун**.
- Подряд могут быть выполнены не более **4 атак** без кулдауна, дальше — перезарядка по `shootSpeed` оружия.
- Характеристики оружия (включая дальность) входят в info-сообщение, которое сервер отправляет только владельцу через его канал `/user/topic/info`; другим игрокам они не приходят.
- Ход боя отображается в **логе PvP**, доступном по нажатию на иконку мечей.

### Персонажи
- Все характеристики (HP, maxHP, скорость, позиция) хранятся только на сервере.
- Смерть — респаун с HP 10. Победитель PvP лечится: 25% от maxHP проигравшего за 60 секунд по тикам, потолок — его собственный maxHP.

### WS-каналы
- **личные** — инфо о персонаже и оружии, собственная позиция, результаты команд;
- **общий окружение (env)** — то, что видно игроку;
- **боевые уведомления** — лог PvP, кулдаун оружия, превышение дистанции, лимит атак.

![Демонстрация игры](game.gif)

## Структура репозитория
- **backend/** — серверная часть (Spring Boot), основа проекта.
- **frontend/** — клиентская часть (React + Three.js).
- **docker/** — Caddyfile и Dockerfile для HTTPS-обвязки.
- **docker-compose.yml** — запуск всего стека через Docker.
- **Makefile** — быстрый запуск одной командой (`make`, `make help`).

## Зависимости и версии

### Бекенд (`backend/pom.xml`)
| Библиотека | Версия |
|---|---|
| Java | 25 |
| Spring Boot (parent, включая Spring Framework, Security, WebSocket, JPA, Validation) | 4.1.3 |
| MapStruct | 1.6.3 |
| H2 | 2.5.252 |
| PostgreSQL JDBC | 42.7.15 |
| JUnit Jupiter | 6.1.3 |
| Mockito (+ JUnit Jupiter интеграция) | 5.25.0 |
| spring-security-test | управляется Spring Boot |

### Клиент (`frontend/package.json`)
| Библиотека | Версия |
|---|---|
| React / React DOM | 19.3.1 |
| Three.js | 0.187.0 |
| @stomp/stompjs | 7.5.0 |
| TypeScript | 7.0.2 |
| Vite | 8.4.2 |
| @vitejs/plugin-react | 6.3.1 |
| @types/react / @types/react-dom / @types/three | 19.3.3 / 19.3.0 / 0.187.0 |

### Сборка и Docker
| Инструмент | Версия (образ) |
|---|---|
| Maven (сборка бекенда) | 3.9.16 (eclipse-temurin-25-alpine) |
| JRE бекенда | eclipse-temurin 25-alpine |
| Node (сборка клиента) | 24-alpine |
| Caddy (HTTPS-прокси) | 2.11-alpine |

## Запуск

### Быстро (Makefile)
```bash
make          # поднять весь стек по HTTPS (docker compose up --build -d)
make down     # остановить
make logs     # логи бекенда
make help     # список всех команд
```

### Бекенд
```bash
cd backend
mvn spring-boot:run
```

### Фронтенд
```bash
cd frontend
npm install
npm run dev
```
- Открыть [http://localhost:5173](http://localhost:5173) и войти как `user1:1234`.
- Клиент обращается к бекенду напрямую (по умолчанию `http://localhost:8080`). Адрес задаётся в `frontend/src/config/BackendConfig.ts` через env-переменные `VITE_BACKEND_HOST`, `VITE_BACKEND_PORT`, `VITE_BACKEND_SECURE` (пример в `frontend/.env.example`). CORS на бекенде уже настроен.
- Сборка клиента: `npm run build` (результат в `frontend/dist/`).

### Docker (клиент + бекенд по HTTPS)
```bash
docker compose up --build
```
- Открыть [https://localhost](https://localhost) — статика клиента и API/WS идут через Caddy по HTTPS, `http://localhost` → редирект на HTTPS.
- Сертификат для `localhost` выпусается внутренним CA Caddy: браузер покажет предупреждение; корневой CA можно получить так: `docker compose exec caddy cat /data/caddy/pki/authorities/local/root.crt`.
- Бекенд наружу не публикуется — только внутренняя сеть compose; клиент в образ собирается с `VITE_BACKEND_HOST=same-origin` (адрес берётся из адреса страницы).
- Логи: `docker compose logs -f backend`.
- Инициализация игроков находится в пакете **world**, класс **PlayerInitializer**.

---

# GreenBox

**GreenBox** is the server of an online game: game logic, movement, PvP combat and environment. Built with **Spring Boot/Security**, **WebSocket (STOMP)** and **H2** (in-memory; the DB is switched in `backend/src/main/resources/application.properties`).

The client lives in **frontend/** — written with **React + Three.js**; it is not covered in detail in this README.

## Overall Logic of Operation
- Commands from the client are sent to the server via **WebSocket** (STOMP).
- After the controller, commands go to special **repositories**.
- The command repository is implemented via `CommandPool<T>`.
- From the repository, commands are passed to the **game loop**, which:
  - calls services to process commands and calculate game logic,
  - works with game repositories, saves data from game entities to DB entities.
- During command execution, data is sent to the client via personal **WS channels**.
- There are also **information channels**:
  - PvP log,
  - weapon reload log,
  - notifications about exceeding the allowable shooting distance,
  - notifications about exceeding the attack command limit.
- Architecture of controllers and WebSocket: [INFO.md](INFO.md).

## Backend Structure
- **config** — Security, WebSocket and logger settings plus game configs (`game`: tick length, healing parameters, etc.).
- **gameloop** — server game loop: processes command queues on every tick, calculates game logic, periodically saves state to the DB.
- **manager**
  - `combat` — PvP calculation: distance, damage, cooldown and attack limit,
  - `environment` — calculation of visible positions and objects, personal character info,
  - `event` — game events (PvP results, healing),
  - `heal` — gradual healing of the winner,
  - `move` — movement in the game world.
- **model** — models for DB, DTO, game loop models, mappers.
- **pool** — command, player, weapon repositories, etc. `CommandPoolInitBean` describes repository beans.
- **world** — player initialization.
- **exception** — game exceptions.

## Server Game Logic

### Movement
- The server is the single source of truth: the client sends only an endpoint; the server calculates the steps (200 ms tick, ±1 per axis) and returns the position.
- Step speed depends on the player's speed stat. Movement commands do not accumulate: movement goes only to a single endpoint.

### Combat
- Clicking an opponent sends a command to the server; the server checks the **distance** (Euclidean distance must not exceed the weapon range; exactly on the boundary counts as a hit) and the **cooldown**.
- Up to **4 attacks** can be performed in a row without a cooldown, after which the weapon reloads according to its `shootSpeed`.
- Weapon stats (including range) are part of the info message the server sends only to its owner over `/user/topic/info`; other players never receive them.
- The battle turn is displayed in the **PvP log**, available by clicking on the swords icon.

### Characters
- All stats (HP, maxHP, speed, position) live only on the server.
- Death results in a respawn with HP 10. The PvP winner is healed: 25% of the loser's maxHP over 60 seconds in ticks, capped at the winner's own maxHP.

### WS Channels
- **personal** — character and weapon info, own position, command results;
- **shared environment (env)** — what the player can see;
- **combat notifications** — PvP log, weapon cooldown, out-of-range warnings, attack limit.

![Game Demonstration](game.gif)

## Repository Structure
- **backend/** — server side (Spring Boot), the core of the project.
- **frontend/** — client side (React + Three.js).
- **docker/** — Caddyfile and Dockerfile for the HTTPS setup.
- **docker-compose.yml** — runs the whole stack in Docker.
- **Makefile** — one-command quick start (`make`, `make help`).

## Dependencies and Versions

### Backend (`backend/pom.xml`)
| Library | Version |
|---|---|
| Java | 25 |
| Spring Boot (parent; includes Spring Framework, Security, WebSocket, JPA, Validation) | 4.1.3 |
| MapStruct | 1.6.3 |
| H2 | 2.5.252 |
| PostgreSQL JDBC | 42.7.15 |
| JUnit Jupiter | 6.1.3 |
| Mockito (+ JUnit Jupiter integration) | 5.25.0 |
| spring-security-test | managed by Spring Boot |

### Frontend (`frontend/package.json`)
| Library | Version |
|---|---|
| React / React DOM | 19.3.1 |
| Three.js | 0.187.0 |
| @stomp/stompjs | 7.5.0 |
| TypeScript | 7.0.2 |
| Vite | 8.4.2 |
| @vitejs/plugin-react | 6.3.1 |
| @types/react / @types/react-dom / @types/three | 19.3.3 / 19.3.0 / 0.187.0 |

### Build & Docker
| Tool | Version (image) |
|---|---|
| Maven (backend build) | 3.9.16 (eclipse-temurin-25-alpine) |
| Backend JRE | eclipse-temurin 25-alpine |
| Node (frontend build) | 24-alpine |
| Caddy (HTTPS proxy) | 2.11-alpine |

## Launch

### Quick start (Makefile)
```bash
make          # bring the whole stack up over HTTPS (docker compose up --build -d)
make down     # stop it
make logs     # backend logs
make help     # list all commands
```

### Backend
```bash
cd backend
mvn spring-boot:run
```

### Frontend
```bash
cd frontend
npm install
npm run dev
```
- Open [http://localhost:5173](http://localhost:5173) and log in as `user1:1234`.
- The client talks to the backend directly (default `http://localhost:8080`). The address is configured in `frontend/src/config/BackendConfig.ts` via the `VITE_BACKEND_HOST`, `VITE_BACKEND_PORT`, `VITE_BACKEND_SECURE` env variables (see `frontend/.env.example`). CORS is already enabled on the backend.
- Client production build: `npm run build` (output in `frontend/dist/`).

### Docker (client + backend over HTTPS)
```bash
docker compose up --build
```
- Open [https://localhost](https://localhost) — static client files and API/WS are served through Caddy over HTTPS; `http://localhost` redirects to HTTPS.
- The certificate for `localhost` is issued by Caddy's internal CA: the browser will show a warning; get the root CA with: `docker compose exec caddy cat /data/caddy/pki/authorities/local/root.crt`.
- The backend is not published to the host — it is only reachable inside the compose network; the client image is built with `VITE_BACKEND_HOST=same-origin` (address taken from the page URL).
- Logs: `docker compose logs -f backend`.
- Player initialization is in the **world** package, class **PlayerInitializer**.
