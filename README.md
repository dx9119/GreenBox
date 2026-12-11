# GreenBox

**GreenBox** — основа онлайн-игры, построенной на **WebSocket (STOMP)**, **Three.js**, **Spring Boot/Security** и **PostgreSQL**.

## Общая логика работы
- Команды от клиента отправляются на сервер через **WebSocket** (STOMP).
- После контроллера команды попадают в специальные **хранилища**.
- Хранилище команд реализовано через `CommandPool<T>`.
- Из хранилища команды передаются в **игровой цикл**, который:
  - вызывает сервисы для обработки команд и расчёта игровой логики,
  - работает с игровыми хранилищами, сохраняет данные из игровых сущностей в сущности БД.
- В процессе выполнения команд данные отправляются клиенту по личным **WS-каналам**.
- Клиент обновляет состояние персонажа по мере получения данных и своего игрового цикла.
- Также существуют **информационные каналы**:
  - лог PvP,
  - лог перезарядки оружия,
  - уведомления о превышении допустимой дистанции для выстрела,
  - уведомления о превышении лимита команд на атаку.
  - Архитектура контроллеров и WebSocket ([INFO.md](INFO.md))

## Структура проекта
- **config** — настройки Security, WebSocket, простого логгера.
- **gameloop** — игровой цикл сервера, работает с потоками. Сохраняет параметры игроков в БД (раз в n времени).
- **manager**
  - `combat` — расчёт PvP,
  - `environment` — расчёт видимых позиций и объектов,
  - `event` — игровые события,
  - `move` — перемещение по игровому миру.
- **model** — модели для БД, DTO, модели игрового цикла, мапперы.
- **pool** — хранилища команд, игроков, оружия и т.д. `CommandPoolInitBeen` описывает бины хранилищ.
- **world** — инициализация игроков.

## Серверная игровая логика
- Сервер знает положение игрока и после получения конечной точки от клиента рассчитывает движение, передавая каждый шаг обратно.
- Команды перемещения не накапливаются: движение выполняется только к одной конечной точке (при необходимости можно расширить до серии команд: точка A → B → C и т.д.). Скорость перемещения зависит от показателя скорости игрока.
- Игроки могут атаковать друг друга. При клике на противника отправляется команда на сервер.
- Подряд могут быть выполнены только **4 атаки**, после чего требуется время на перезарядку оружия.
- Ход боя отображается в **логе PvP**, доступном по нажатию на иконку мечей.

![Демонстрация игры](game.gif)

## Структура репозитория
- **backend/** — серверная часть (Spring Boot).
- **frontend/** — клиентская часть (React + Three.js), в разработке.
- **frontend/legacy-build/** — старый скомпилированный клиент, сохранён как референс (исходники потеряны).
- **docker/** — Caddyfile и Dockerfile для HTTPS-обвязки клиента и бекенда.
- **docker-compose.yml** — запуск всего стека через Docker.

## Запуск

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

# GreenBox

**GreenBox** is the foundation of an online game built on **WebSocket (STOMP)**, **Three.js**, **Spring Boot/Security**, and **PostgreSQL**.

## Overall Logic of Operation
- Commands from the client are sent to the server via **WebSocket** (STOMP).
- After the controller, commands go to special **repositories**.
- The command repository is implemented via `CommandPool<T>`.
- From the repository, commands are passed to the **game loop**, which:
  - calls services to process commands and calculate game logic,
  - works with game repositories, saves data from game entities to DB entities.
- During command execution, data is sent to the client via personal **WS channels**.
- The client updates the character state as it receives data and its own game loop.
- There are also **information channels**:
  - PvP log,
  - weapon reload log,
  - notifications about exceeding the allowable shooting distance,
  - notifications about exceeding the attack command limit.
  - Architecture of controllers and WebSocket ([INFO.md](INFO.md))

## Project Structure
- **config** — Security, WebSocket, and simple logger settings.
- **gameloop** — server game loop, works with threads. Saves player parameters to the DB (every n time).
- **manager**
  - `combat` — PvP calculation,
  - `environment` — calculation of visible positions and objects,
  - `event` — game events,
  - `move` — movement in the game world.
- **model** — models for DB, DTO, game loop models, mappers.
- **pool** — command repositories, players, weapons, etc. `CommandPoolInitBean` describes repository beans.
- **world** — player initialization.

## Server Game Logic
- The server knows the player's position and, after receiving the endpoint from the client, calculates the movement, passing each step back.
- Movement commands do not accumulate: movement is performed only to one endpoint (if necessary, it can be extended to a series of commands: point A → B → C, etc.). Movement speed depends on the player's speed indicator.
- Players can attack each other. Upon clicking on an opponent, a command is sent to the server.
- Only **4 attacks** can be performed in a row, after which time is required to reload the weapon.
- The battle turn is displayed in the **PvP log**, available by clicking on the swords icon.

![Game Demonstration](game.gif)

## Repository Structure
- **backend/** — server side (Spring Boot).
- **frontend/** — client side (React + Three.js), under development.
- **frontend/legacy-build/** — old compiled client, kept as a reference (sources lost).
- **docker/** — Caddyfile and Dockerfile for the HTTPS setup of client and backend.
- **docker-compose.yml** — runs the whole stack in Docker.

## Launch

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
