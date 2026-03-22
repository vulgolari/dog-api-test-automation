# Dog API — Suite de Testes Automatizados

[![Dog API Tests](https://img.shields.io/badge/API-Dog%20CEO-brightgreen)](https://dog.ceo/dog-api)
[![Java](https://img.shields.io/badge/Java-11-orange)](https://openjdk.org/projects/jdk/11/)
[![Maven](https://img.shields.io/badge/Maven-3.8%2B-blue)](https://maven.apache.org/)
[![RestAssured](https://img.shields.io/badge/RestAssured-5.4.0-green)](https://rest-assured.io/)
[![TestNG](https://img.shields.io/badge/TestNG-7.9.0-red)](https://testng.org/)
[![Allure](https://img.shields.io/badge/Allure-2.25.0-yellow)](https://allurereport.org/)

Suite de testes de API automatizados desenvolvida para o processo seletivo de QA.  
Cobre os endpoints da [Dog API](https://dog.ceo/dog-api/documentation) com foco em contrato, dados, erros e performance.

---

## Sumário

- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Endpoints Testados](#endpoints-testados)
- [Mapa de Casos de Teste](#mapa-de-casos-de-teste)
- [Configuração do Ambiente](#configuração-do-ambiente)
- [Executando os Testes](#executando-os-testes)
- [Relatório Allure](#relatório-allure)
- [Pipeline CI/CD](#pipeline-cicd)
- [Decisões Técnicas](#decisões-técnicas)

---

## Tecnologias

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Java | 11 | Linguagem principal |
| Maven | 3.8+ | Build e gerenciamento de dependências |
| RestAssured | 5.4.0 | Requisições HTTP e asserções de API |
| TestNG | 7.9.0 | Framework de testes e suites |
| Allure | 2.25.0 | Relatórios interativos |
| Jackson | 2.16.1 | Deserialização de JSON |
| Logback | 1.4.14 | Logging estruturado |

---

## Pré-requisitos

| Ferramenta | Versão mínima | Verificação |
|---|---|---|
| JDK | 11 | `java -version` |
| Maven | 3.8 | `mvn -version` |
| Allure CLI *(opcional)* | 2.x | `allure --version` |

> **Java**: [Baixar OpenJDK 11](https://adoptium.net/)  
> **Maven**: [Baixar Maven](https://maven.apache.org/download.cgi)  
> **Allure CLI** *(para visualização local)*:
> ```bash
> # macOS
> brew install allure
>
> # Linux (via npm)
> npm install -g allure-commandline
>
> # Windows (via Scoop)
> scoop install allure
> ```

---

## Estrutura do Projeto

```
dog-api-tests/
├── .github/
│   └── workflows/
│       └── ci.yml                    # Pipeline GitHub Actions
├── src/
│   └── test/
│       ├── java/
│       │   └── com/dogapi/
│       │       ├── models/
│       │       │   └── DogApiResponse.java     # POJOs de resposta
│       │       ├── tests/
│       │       │   ├── BreedsListAllTest.java  # Testes /breeds/list/all
│       │       │   ├── BreedImagesTest.java    # Testes /breed/{breed}/images
│       │       │   └── RandomImageTest.java    # Testes /breeds/image/random
│       │       └── utils/
│       │           ├── ApiConstants.java       # Constantes da API
│       │           └── BaseTest.java           # Configuração base (RestAssured)
│       └── resources/
│           ├── testng.xml                      # Suite TestNG
│           └── logback-test.xml                # Configuração de log
├── pom.xml                                     # Build Maven
└── README.md
```

---

## Endpoints Testados

| Endpoint | Método | Descrição |
|---|---|---|
| `/breeds/list/all` | GET | Lista todas as raças e sub-raças |
| `/breed/{breed}/images` | GET | Lista imagens de uma raça específica |
| `/breeds/image/random` | GET | Retorna uma imagem aleatória |

---

## Mapa de Casos de Teste

### `GET /breeds/list/all` — `BreedsListAllTest`

| ID | Descrição | Severidade |
|---|---|---|
| TC-BLA-01 | HTTP 200 | BLOCKER |
| TC-BLA-02 | `status` = `success` | CRITICAL |
| TC-BLA-03 | `message` presente e não nulo | CRITICAL |
| TC-BLA-04 | `message` é Map com ≥1 raça | CRITICAL |
| TC-BLA-05 | Raças conhecidas existem (labrador, husky, bulldog) | NORMAL |
| TC-BLA-06 | Sub-raças são listas (inclusive vazias) | NORMAL |
| TC-BLA-07 | Nenhuma chave de raça nula ou em branco | NORMAL |
| TC-BLA-08 | Content-Type = `application/json` | MINOR |
| TC-BLA-09 | Tempo de resposta < 5 s | MINOR |

### `GET /breed/{breed}/images` — `BreedImagesTest`

| ID | Descrição | Severidade |
|---|---|---|
| TC-BRI-01 | HTTP 200 para raça válida | BLOCKER |
| TC-BRI-02 | `status` = `success` | CRITICAL |
| TC-BRI-03 | `message` é lista não vazia | CRITICAL |
| TC-BRI-04 | URLs com extensão de imagem válida | NORMAL |
| TC-BRI-05 | URLs do domínio `images.dog.ceo` | NORMAL |
| TC-BRI-06 | Data-driven: labrador, husky, bulldog | NORMAL |
| TC-BRI-07 | Raça inválida → HTTP 404 | CRITICAL |
| TC-BRI-08 | Raça inválida → corpo de erro válido | NORMAL |
| TC-BRI-09 | Nome em maiúsculas → 404 (case-sensitive) | MINOR |

### `GET /breeds/image/random` — `RandomImageTest`

| ID | Descrição | Severidade |
|---|---|---|
| TC-RND-01 | HTTP 200 | BLOCKER |
| TC-RND-02 | `status` = `success` | CRITICAL |
| TC-RND-03 | `message` é URL não vazia com `https://` | CRITICAL |
| TC-RND-04 | URL pertence ao domínio `images.dog.ceo` | NORMAL |
| TC-RND-05 | URL com extensão de imagem válida | NORMAL |
| TC-RND-06 | 5 chamadas retornam ≥2 URLs distintas | NORMAL |
| TC-RND-07 | Content-Type = `application/json` | MINOR |
| TC-RND-08 | Tempo de resposta < 5 s | MINOR |

**Total: 26 casos de teste**

---

## Configuração do Ambiente

### 1. Clonar o repositório

```bash
git clone https://github.com/<seu-usuario>/dog-api-tests.git
cd dog-api-tests
```

### 2. Verificar pré-requisitos

```bash
java -version    # deve ser 11 ou superior
mvn  -version    # deve ser 3.8 ou superior
```

### 3. Baixar dependências

```bash
mvn dependency:resolve
```

---

## Executando os Testes

### Executar toda a suite

```bash
mvn clean test
```

### Executar apenas um grupo de testes

```bash
# Somente /breeds/list/all
mvn clean test -Dtest=BreedsListAllTest

# Somente /breed/{breed}/images
mvn clean test -Dtest=BreedImagesTest

# Somente /breeds/image/random
mvn clean test -Dtest=RandomImageTest
```

### Executar testes em paralelo (threads)

```bash
mvn clean test -Dparallel=methods -DthreadCount=4
```

---

## Relatório Allure

### Gerar e abrir no navegador (requer Allure CLI)

```bash
mvn clean test
allure serve target/allure-results
```

### Gerar HTML estático (sem CLI)

```bash
mvn clean test allure:report
# Relatório em: target/site/allure-maven-plugin/index.html
```

O relatório Allure exibe:
- Dashboard com taxa de aprovação/falha
- Testes organizados por **Epic → Feature → Story**
- Request/Response completos de cada teste
- Tempo de execução por teste
- Severidade e histórico de execuções

---

## Pipeline CI/CD

O projeto inclui pipeline GitHub Actions (`.github/workflows/ci.yml`) que:

1. **Dispara** em push/PR para `main`/`master` e diariamente às 06:00 UTC
2. **Configura** JDK 11 com cache Maven
3. **Executa** `mvn clean test`
4. **Gera** relatório Allure HTML
5. **Publica** artefatos (results, report, logs) na aba **Actions → Artifacts**
6. **Deploy** do relatório HTML no GitHub Pages (branch `main`)

Para habilitar o GitHub Pages, vá em:  
`Settings → Pages → Source: Deploy from a branch → gh-pages`

---

## Decisões Técnicas

| Decisão | Justificativa |
|---|---|
| **RestAssured** | DSL fluente e madura para testes de API REST em Java, fácil integração com Allure |
| **TestNG** | Suporte nativo a `@DataProvider`, `SoftAssert`, `@BeforeSuite` e suites XML |
| **Allure** | Relatórios interativos com rastreabilidade completa (request/response por teste) |
| **SoftAssert** | Permite acumular múltiplas falhas num único teste sem interromper na primeira |
| **Data-Driven (TC-BRI-06)** | Testa múltiplas raças com o mesmo código, evitando duplicação e aumentando cobertura |
| **BaseTest** | Centraliza configuração do RestAssured — alteração de base URL/headers em um único lugar |
| **ApiConstants** | Elimina magic strings; facilita manutenção quando endpoints ou valores mudam |

---

## Contato

Desenvolvido como parte do processo seletivo de QA Sênior.  
Dúvidas técnicas: abra uma *issue* no repositório.
