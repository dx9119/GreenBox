# GreenBox — быстрый запуск одной командой
# make           — поднять весь стек (HTTPS)
# make help      — список команд

.DEFAULT_GOAL := up

.PHONY: up down restart logs backend frontend build clean help

## Поднять весь стек: клиент + бекенд по HTTPS (docker compose)
up:
	docker compose up --build -d

## Остановить стек
down:
	docker compose down

## Перезапуск стека
restart: down up

## Логи бекенда
logs:
	docker compose logs -f backend

## Локальный запуск бекенда (без Docker, порт 8080)
backend:
	cd backend && mvn spring-boot:run

## Локальный запуск клиента в dev-режиме (http://localhost:5173)
frontend:
	cd frontend && npm run dev

## Собрать клиент и бекенд
build:
	cd frontend && npm run build
	cd backend && mvn -q -DskipTests package

## Очистка артефактов сборки
clean:
	cd backend && mvn -q clean
	rm -rf frontend/dist

## Список доступных команд
help:
	@awk '/^## /{d=substr($$0,4); getline l; sub(/:.*/,"",l); printf "  make %-9s — %s\n", l, d}' Makefile
