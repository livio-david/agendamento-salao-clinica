# ADR-0001 — Escolha da Stack Tecnológica e Arquitetura

**Status:** Accepted  
**Date:** 2026-12-15  

## Context

O projeto consiste em um sistema de agendamento para salão, barbearia ou clínica com foco em portfólio profissional para desenvolvedor intermediário. O sistema requer confiabilidade na persistência de horários e regras de concorrência/conflito de agenda, clareza arquitetural defensável em entrevistas técnicas, execução simples tanto via Docker Compose quanto em ambiente de desenvolvimento local com PostgreSQL já instalado.

## Decision

Utilizamos **Java 21**, **Spring Boot 3.x** e **PostgreSQL** com **Flyway** no backend, e **React 18/19**, **TypeScript** e **Vite** no frontend, orquestrados opcionalmente via **Docker Compose**.

## Consequences

- **Positivas:**
  - Tipagem estática fim a fim (Java no backend e TypeScript no frontend) reduz erros em tempo de execução.
  - Spring Boot 3 + Java 21 oferece ecossistema maduro, suporte a Virtual Threads e Jakarta EE padronizado.
  - Flyway garante versionamento determinístico das migrações do banco de dados.
  - Separação clara entre backend (API REST) e frontend (SPA Vite).
- **Custos aceitos:**
  - Maior verbosidade comparada a stacks dinâmicas (Node.js/Python).
  - Necessidade de sincronizar tipos de dados entre os contratos REST da API e as interfaces TypeScript.

## Alternatives considered

- **Node.js + NestJS / Express** — descartado para atender ao requisito mandatório de domínio do ecossistema Java corporativo.
- **Next.js (Fullstack)** — descartado para manter a separação nítida das camadas e facilitar a defesa de arquitetura backend pura.
- **Liquibase** — descartado em favor do Flyway por simplicidade e uso direto de SQL puro nas migrações.
