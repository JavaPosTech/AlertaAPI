<div align="center"> <br>
  <img align="center" alt="alertaapi-spring" height="150" width="150" src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/spring/spring-original.svg" />
</div>

<br>

<div align="center">
  Microsserviço do Zelo, projeto do Hackathon da Fase 5 da Pós-Graduação em Arquitetura e Desenvolvimento em Java da FIAP (turma 12ADJT). A AlertaAPI é quem avisa as pessoas: recebe os alertas de prazo emitidos pela JornadaAPI, decide quem deve ser avisado e por qual canal, envia o aviso e guarda o histórico de cada envio.
</div>

<br> <br>

## 🚀 Ferramentas Utilizadas

* 🌶️ Lombok

* 📜 Log4j2

* 📊 JaCoCo

* 🛫 Flyway

* 📬 Mailpit

* ☕️ Java 21

* 🧪 JUnit 5

* 🔧 Gradle 9.8.0

* 🐘 PostgreSQL 18

* 🐳 Docker Compose

* 🟢 Spring Boot 4.1.1

* 📘 Swagger (springdoc 3.1.0)

<br>

## 🎯 Objetivo

O Zelo acompanha cada paciente do SUS desde o exame alterado até o início do tratamento do câncer, contando os prazos da Lei dos 30 dias e da Lei dos 60 dias. Quando um prazo está perto de vencer, a [JornadaAPI](https://github.com/JavaPosTech/JornadaAPI) emite um alerta, e a AlertaAPI garante que ele chegue a quem pode agir.

* **Recebe** os alertas do tópico `alertas.prazos`, sem processar o mesmo alerta duas vezes

* **Decide** quem recebe cada nível de alerta (UBS, navegador, regulação e gestor) e por qual canal

* **Envia** os avisos por e-mail, que na demonstração aparecem no Mailpit, e agrupa os menos urgentes em um resumo diário

* **Registra** cada envio, com destinatário, canal e situação da entrega

<br>

## 📌 Status do Projeto

Este repositório está na base, criada a partir da LaudoAPI como primeira parte do **ZEL-31**: Gradle, Docker Compose com o Mailpit, CI, log4j2, conexão com o banco, Swagger, tratamento de erros e as classes base dos testes. As tabelas, o domínio e os endpoints chegam com as tarefas do plano de trabalho:

| Etapa | Tarefas | Resultado |
|---|---|---|
| 1. Base e envio por e-mail | ZEL-31 a ZEL-35 | Cada alerta publicado pela JornadaAPI vira um e-mail para o destinatário certo e fica registrado |
| 2. Agrupamento e robustez | ZEL-36 a ZEL-40 | Os avisos não viram excesso de mensagens, nenhum envio se perde e um canal novo entra sem mexer no resto |

<br>

## 🔎 Como Funciona

O Zelo é formado por cinco microsserviços que conversam por eventos no Apache Kafka. A AlertaAPI fica no fim do fluxo dos prazos:

```
JornadaAPI ──► Kafka (alertas.prazos) ──► AlertaAPI ──► E-mail (Mailpit) ──► UBS, navegador e gestão
                                          (decide quem
                                           avisar e envia)
```

| Nível | Quando | Quem recebe | Como |
|---|---|---|---|
| 🟡 **Atenção** | 50% do prazo | Equipe da UBS de referência | Resumo diário |
| 🟠 **Risco** | 75% do prazo | Navegador do território e regulação | Resumo diário |
| 🔴 **Crítico** | 90% do prazo | Gestor municipal | Na hora |
| ⚫ **Vencido** | 100% do prazo | Todos os anteriores | Na hora e no resumo |

A AlertaAPI usa o mesmo Kafka da LaudoAPI (container `zelo-kafka`). O Docker Compose deste repositório sobe o PostgreSQL e o Mailpit.

<br>

## ⚙️ Pré-requisitos

* JDK 21 instalada

* Docker com Docker Compose

* A [LaudoAPI](https://github.com/JavaPosTech/LaudoAPI) e a [JornadaAPI](https://github.com/JavaPosTech/JornadaAPI) rodando, para ter o Kafka do Zelo e alertas reais a partir das tarefas de mensageria

<br>

## 🔐 Variáveis de Ambiente

Copie o `.env.example` para `.env` antes de subir o Docker Compose. A API usa os mesmos valores como padrão, então roda sem configuração extra na máquina local.

| Variável | Descrição |
|---|---|
| `DATABASE_IP` | Endereço do PostgreSQL visto pela API (`localhost` fora do Docker) |
| `DATABASE_PORT` | Porta do PostgreSQL publicada pelo Docker Compose (`8752`) |
| `DATABASE_NAME` | Banco da API (`alertaapi`). O banco de testes, `alertaapi_test`, é criado junto |
| `DATABASE_USER` | Usuário do PostgreSQL |
| `DATABASE_PASSWORD` | Senha do PostgreSQL |

<br>

## ▶️ Como Executar

```bash
# Cria o arquivo de variáveis a partir do exemplo
cp .env.example .env

# Sobe o PostgreSQL e o Mailpit
docker compose up -d

# Roda a API no perfil de desenvolvimento (porta 9103)
./gradlew bootRun --args="--spring.profiles.active=dev"
```

Com a API rodando, o Swagger fica em http://localhost:9103/swagger-ui/index.html, a saúde da API em http://localhost:9103/actuator/health e a caixa de entrada do Mailpit em http://localhost:8025.

<br>

## 🧪 Testes e Build

Os testes sobem o contexto completo do Spring contra o PostgreSQL do Docker Compose, no banco `alertaapi_test`, e desfazem cada alteração no fim. As classes base (`AbstractTest`, `AbstractControllerTest` e `TestDataBaseConfig`) já estão prontas, e o `AlertaAPIApplicationTest` confere que a API sobe e responde no `/actuator/health`.

```bash
# Roda os testes e gera o relatório do JaCoCo
./gradlew test

# Gera o build completo, com testes
./gradlew build
```

<br>

## 🐳 Docker

| Serviço | Porta | Para que serve |
|---|---|---|
| 🐘 **postgres** | 8752 | Banco da AlertaAPI, no schema `alerta` |
| 📬 **mailpit** | 8025 e 1025 | Caixa de entrada da demonstração (8025) e servidor SMTP de teste (1025) |
| 🔔 **alertaapi** | 9103 | A API empacotada, só com o perfil `api` |

```bash
# Constrói a imagem e sobe a API junto com o PostgreSQL e o Mailpit
docker compose --profile api up -d --build

# Para tudo
docker compose --profile api down
```

<br>

## 🤖 Integração Contínua

| Workflow | Gatilho | O que faz |
|---|---|---|
| `workflow.yml` | Pull Request e push na `main` | Sobe um PostgreSQL, roda `./gradlew build` e falha se algum teste quebrar |

<br>

## 🔌 API

Endpoints previstos no plano de trabalho, com a tarefa que entrega cada um:

| Método | Rota | O que faz | Tarefa |
|---|---|---|---|
| `GET` | `/v1/notificacoes` | Lista os envios com paginação e filtros por destinatário, canal, situação e período | ZEL-31 e ZEL-35 |
| `GET` | `/v1/notificacoes/{id}` | Detalhe de um envio, com o texto enviado e as tentativas | ZEL-35 |
| `POST` | `/v1/notificacoes/{id}/reenvio` | Reenvia um aviso que ficou com situação de falha | ZEL-37 |

<br>

## 🏛️ Arquitetura

A API segue a Clean Architecture no mesmo padrão da LaudoAPI e do projeto da Fase 2. O `core` guarda as regras de negócio em Java puro, e a `infra` guarda tudo o que depende de framework.

* **core/domain:** entidades de domínio com as validações de negócio

* **core/usecase:** um caso de uso por ação, com o método `executar`

* **core/gateway:** interfaces que o caso de uso usa para buscar e gravar dados

* **core/controller:** fachada que reúne os casos de uso de um recurso

* **infra/controller:** controllers REST, requests com Bean Validation e Swagger

* **infra/adapter:** entidades JPA, repositórios, implementação dos gateways e mappers

* **infra/config:** criação dos casos de uso como beans, banco e Swagger

Para um endpoint novo, siga o `POST /v1/laudos` da LaudoAPI como modelo e o passo a passo do [README dela](https://github.com/JavaPosTech/LaudoAPI#readme).

<br>

## 🗺️ Plano de Trabalho

O arquivo [`Plano de Trabalho - AlertaAPI.pdf`](Plano%20de%20Trabalho%20-%20AlertaAPI.pdf) traz as duas etapas da API, as cinco tarefas de cada etapa, quem faz cada uma e o critério para considerar a etapa concluída.

<br>

## 📁 Estrutura

```
src/main/java/br/com/fiap/alertaapi
├── AlertaAPIApplication.java   # Classe de inicialização
└── infra
    ├── config                  # Banco e Swagger
    └── handler                 # Tratamento global de erros
```

Os pacotes do `core` e os demais da `infra` são criados pelas tarefas, no mesmo padrão da LaudoAPI.
