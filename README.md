# Spring Batch Lab

[![CI](https://github.com/victorfpereira/springbatch-lab/actions/workflows/ci.yml/badge.svg)](https://github.com/victorfpereira/springbatch-lab/actions/workflows/ci.yml)

Laboratório de portfólio com **Spring Boot 3.5** e **Spring Batch**: importação de CSV de clientes em pipeline multi-step (validação → transformação → carga), resiliência (skip/retry), paralelismo controlado, disparo via API e observabilidade mínima.

Mesmo espírito de README de portfólio do [kafka-lab](https://github.com/victorfpereira/kafka-lab): badge CI no topo, o que o lab demonstra, como rodar testes e o que a CI cobre.

## O que este lab demonstra

| Capacidade | Como aparece no código |
|---|---|
| Job multi-step chunk-oriented | `validacaoStep` → `transformacaoStep` → `cargaStep` (sem tasklet) |
| Chunk vs tasklet | Pipeline 100% **chunk-oriented** (reader/processor/writer); tasklet fora de escopo |
| Restart / reexecução | `RunIdIncrementer` + parâmetro `triggeredAt` — cada disparo é uma execução nova |
| Skip | `ValidationException` no `validacaoStep` (`skip-limit` configurável); logs `[SKIP]` |
| Retry + backoff | Falhas transitórias de DB no `cargaStep` (`retry-limit` + backoff exponencial); logs `[RETRY]` |
| Paralelismo controlado | Pool de threads só no step de carga (`concurrency`) |
| Disparo sob demanda | `POST /api/jobs/importar-clientes` |
| Agendamento opcional | Spring Scheduler (desligado por padrão) |
| Observabilidade | Actuator (`health`, `metrics`, `info`) + listener de job/step |
| Qualidade | JUnit 5 + Mockito (unitários) · ITs com H2 · JaCoCo · CI GitHub Actions |

Escopo deliberadamente enxuto: um domínio (clientes), um job, infra local com Docker Compose. Sem filas, sem partitioning, sem dashboard custom.

## Stack

| Peça | Uso |
|------|-----|
| Java 21 / Spring Boot 3.5 | app única |
| Spring Batch + Data JPA | job multi-step + persistência |
| Postgres 17 (Compose) · H2 nos testes | runtime / CI |
| Maven · JaCoCo | build + cobertura (`target/site/jacoco/index.html`) |
| GitHub Actions | CI JDK 21 + `mvn -B verify` |

## Arquitetura

```
CSV (inputFile)
      │
      ▼
┌─────────────────┐
│  validacaoStep  │  lê CSV → valida nome/e-mail → validated.csv
│  (skip inválidos)│
└────────┬────────┘
         ▼
┌─────────────────┐
│transformacaoStep│  normaliza nome/e-mail → transformed.csv
└────────┬────────┘
         ▼
┌─────────────────┐
│    cargaStep    │  persiste em clientes_processados (retry + opcional multi-thread)
└────────┬────────┘
         ▼
      Postgres
```

**Disparo**

- Manual: `BatchJobController` → `JobTriggerService` → `importarClientesJob`
- Agendado (opcional): `ImportarClientesJobScheduler` (mesmo serviço de disparo)

**Pacotes principais**

| Pacote / artefato | Responsabilidade |
|---|---|
| `batch/` | Job, steps, readers/writers, processors, listeners |
| `job/` | Disparo compartilhado e scheduler |
| `web/` | Endpoint HTTP de trigger |
| `domain/` | Entidade JPA e repositório |
| `docker-compose.yml` | Postgres local |
| `.github/workflows/ci.yml` | Build + testes + JaCoCo |

Arquivos intermediários UTF-8 ficam em diretório temporário por execução (`IntermediateFileResources`).

## Como rodar a demo

**Requisitos:** Java 21, Maven 3.9+, Docker + Docker Compose.

```bash
# 1) Infra
docker compose up -d

# 2) App
mvn spring-boot:run

# 3) Disparar o job (CSV padrão no classpath)
curl -X POST "http://localhost:8080/api/jobs/importar-clientes"

# 4) (Opcional) Outro arquivo de exemplo
curl -X POST "http://localhost:8080/api/jobs/importar-clientes?inputFile=classpath:data/clientes-demo.csv"

# 5) Saúde
curl http://localhost:8080/actuator/health
```

Postgres local: `jdbc:postgresql://localhost:5432/processamento_lote` · usuário/senha `postgres`/`postgres`.

Por padrão o job **não** sobe no startup e o cron está **desligado** (`app.batch.scheduler.enabled=false`). O endpoint manual cobre a demo.

## Testes

```bash
# Unitários + integração (perfil test → H2 em memória)
mvn test

# Relatório JaCoCo
# abrir target/site/jacoco/index.html
```

Foco unitário (JUnit 5 + Mockito): processors (`validacao` / `transformacao` / `carga`), `JobTriggerService`, listeners de skip/retry/job e controller HTTP.  
Integração: job completo, skip, retry e paralelismo com Spring Batch Test + H2.

## CI

Badge no topo → workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) (`Build & Test`).

- Trigger: `push` / `pull_request` em `main` · `master` · `hom` · `dev`
- JDK 21 Temurin + cache Maven + `mvn -B verify`
- Mesmos testes unitários/integração da máquina local (H2; sem Postgres no runner)

## Destaques técnicos

- **Pipeline em três steps** com contratos intermediários claros (`CsvRecord` → `ClienteValidado` → `ClienteTransformado` → `ClienteProcessado`).
- **Skip** de `ValidationException` no step de validação; logs `[SKIP]`.
- **Retry com backoff exponencial** no `cargaStep` para falhas transitórias de acesso a dados; logs `[RETRY]`.
- **Throughput**: `chunk-size` e `concurrency` em `application.yml`; validação/transformação single-thread; carga pode usar `taskExecutor`.
- **Logs de execução**: listener de job com status, duração e resumo por step (`read`/`write`/`skip`/`commit`/`rollback`).
- **Actuator enxuto**: só `health`, `metrics` e `info`.

### Tuning rápido (opcional)

```yml
app:
  batch:
    performance:
      chunk-size: 10
      concurrency: 1   # subir 1 → 2 → 4 só se CPU/DB tiverem folga
    resilience:
      skip-limit: 100
      retry-limit: 3
    scheduler:
      enabled: false
      cron: "0 0/5 * * * *"
      input-file: classpath:data/clientes.csv
```

CSVs de exemplo: `classpath:data/clientes.csv`, `classpath:data/clientes-demo.csv`.

## Estrutura do repositório

```
.github/workflows/ci.yml
docker-compose.yml
src/main/java/.../batch/     # job multi-step + processors/listeners
src/main/java/.../job/       # trigger + scheduler
src/main/java/.../web/       # API de disparo
src/main/java/.../domain/    # persistência
src/main/resources/data/     # CSVs UTF-8
src/test/                    # unitários (JUnit5+Mockito) + ITs + JaCoCo
```

## Fora de escopo (ainda consciente)

- Tasklet steps / partitioning / remote chunking
- Restart de `JobInstance` falha (lab usa execução nova via incrementer)
- Dashboard custom / filas / multi-job
