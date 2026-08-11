# Portfólio de projetos

API para cadastrar projetos, montar equipes e acompanhar orçamento, risco e andamento.

O projeto foi feito em Java EE seguindo MVC2. Os recursos REST recebem as requisições, os serviços cuidam das regras de negócio e os repositórios fazem o acesso ao PostgreSQL.

## Tecnologias

- Java 8
- Jaguar/jCompany 6.1.5
- Java EE 6, JAX-RS, CDI e EJB
- JPA 2.0 com Hibernate
- PostgreSQL
- JBoss AS 7.1.1.Final
- Maven
- JUnit 4 e JaCoCo

O servidor usado é o JBoss que acompanha a distribuição Jaguar/jCompany 6.1.5. O projeto não usa Spring Boot.

## Funcionalidades

- cadastro, edição, consulta e exclusão de projetos;
- cálculo automático de risco;
- mudança sequencial de status e cancelamento a qualquer momento;
- paginação e filtros na listagem;
- cadastro e consulta de membros por uma API mockada;
- validação das regras de equipe;
- relatório resumido do portfólio;
- autenticação HTTP Basic;
- tratamento centralizado de erros;
- documentação da API em OpenAPI.

## Regras principais

O fluxo normal de um projeto é:

```text
EM_ANALISE -> ANALISE_REALIZADA -> ANALISE_APROVADA -> INICIADO
-> PLANEJADO -> EM_ANDAMENTO -> ENCERRADO
```

Um projeto pode ser cancelado em qualquer etapa. Projetos nos status `INICIADO`, `EM_ANDAMENTO` ou `ENCERRADO` não podem ser excluídos.

A equipe deve ter de 1 a 10 pessoas. Somente membros com atribuição `funcionario` podem entrar na equipe, e cada membro pode participar de no máximo três projetos ativos.

O risco não é salvo no banco. Ele é calculado pelo orçamento e pelo prazo:

- baixo: até R$ 100.000 e duração de até 3 meses;
- alto: acima de R$ 500.000 ou duração maior que 6 meses;
- médio: demais casos.

## Estrutura

```text
src/main/java/br/com/portfolio
├── api          recursos REST e tratamento de erros
├── business     serviços e regras de negócio
├── domain       entidades e enums
├── dto          objetos usados na entrada e saída da API
└── persistence  acesso ao banco de dados

docs/            contrato OpenAPI
infra/           scripts do PostgreSQL e do JBoss
src/test/        testes unitários
```

## Como executar

### 1. Requisitos

- JDK 8;
- Maven 3.6 ou mais recente;
- PostgreSQL 10 ou mais recente;
- Jaguar/jCompany 6.1.5;
- JBoss AS 7.1.1.Final.

### 2. Banco de dados

Para subir o banco com Docker:

```bash
docker compose up -d postgres
```

Para criar manualmente em uma instalação nova do PostgreSQL:

```bash
psql -U postgres -c "CREATE USER portfolio WITH PASSWORD 'portfolio';"
createdb -U postgres -O portfolio portfolio
psql -U portfolio -d portfolio -f infra/postgres/001_schema.sql
```

Configuração usada pela aplicação:

```text
banco: portfolio
usuário: portfolio
senha: portfolio
porta: 5432
```

### 3. Driver do PostgreSQL no JBoss

Crie a pasta abaixo dentro do JBoss:

```text
modules/org/postgresql/main
```

Copie para essa pasta:

- `infra/jboss/modules/org/postgresql/main/module.xml`;
- `postgresql-42.2.27.jre7.jar`.

Inicie o JBoss e configure o datasource:

```powershell
& "$env:JBOSS_HOME\bin\jboss-cli.bat" --file="infra\jboss\setup.cli"
```

O datasource criado é `java:jboss/datasources/PortfolioDS`.

### 4. Compatibilidade do JBoss com Java 8

O JBoss AS 7.1.1 original tem dois problemas conhecidos no Java 8. É necessário usar o `jboss-modules` 1.1.5.GA e aplicar o ajuste que está no projeto:

```powershell
powershell -ExecutionPolicy Bypass -File .\infra\jboss\java8-compat\patch-jboss-as-7-java8.ps1 `
  -JbossHome "$env:JBOSS_HOME" `
  -JavaHome "$env:JAVA_HOME" `
  -JbossModulesJar "C:\caminho\jboss-modules-1.1.5.GA.jar"
```

O script cria uma cópia de segurança antes de alterar os arquivos do servidor.

### 5. Usuário da API

Crie um usuário de desenvolvimento no JBoss:

```powershell
$env:NOPAUSE = 'true'
& "$env:JBOSS_HOME\bin\add-user.bat" -a portfolio portfolio123 ApplicationRealm --silent=true
Add-Content "$env:JBOSS_HOME\standalone\configuration\application-roles.properties" 'portfolio=portfolio-user'
```

Credenciais locais da API:

```text
usuário: portfolio
senha: portfolio123
```

### 6. Testes e build

```bash
mvn clean verify
```

Esse comando executa os testes, valida a cobertura mínima de 70% das regras e gera o WAR em:

```text
target/portfolio-projetos.war
```

Na última execução foram executados 20 testes, com 83,54% de cobertura de linhas nas classes principais.

Se o repositório Maven do Jaguar estiver instalado, também é possível validar o perfil completo:

```powershell
mvn -Pjaguar "-Djaguar.repo=C:\caminho\jaguar615\maven\repository" clean package
```

### 7. Deploy

Copie `target/portfolio-projetos.war` para:

```text
$JBOSS_HOME/standalone/deployments
```

Depois acesse:

```text
http://localhost:8080/portfolio-projetos/
```

## Uso no Eclipse

1. Cadastre um JDK 8 em `Window > Preferences > Java > Installed JREs`.
2. Importe o projeto em `File > Import > Maven > Existing Maven Projects`.
3. Execute `Maven > Update Project`.
4. Cadastre o JBoss AS 7.1.1 na aba `Servers`.
5. Adicione o projeto ao servidor e inicie o JBoss.

Para trabalhar com o servidor pela própria IDE, a edição **Eclipse IDE for Enterprise Java and Web Developers** com JBoss Tools é a mais indicada.

## Endpoints

A URL base é `http://localhost:8080/portfolio-projetos/api`.

| Método | Endpoint | Uso |
|---|---|---|
| POST | `/mock/members` | cria um membro |
| GET | `/mock/members` | lista os membros |
| GET | `/mock/members/{id}` | consulta um membro |
| POST | `/projects` | cria um projeto |
| GET | `/projects` | lista projetos com filtros e paginação |
| GET | `/projects/{id}` | consulta um projeto |
| PUT | `/projects/{id}` | altera um projeto |
| PUT | `/projects/{id}/status` | altera o status |
| PUT | `/projects/{id}/members` | altera a equipe |
| DELETE | `/projects/{id}` | exclui um projeto quando permitido |
| GET | `/reports/summary` | mostra o relatório resumido |
| GET | `/openapi.yaml` | mostra o contrato OpenAPI |

Exemplo de consulta:

```bash
curl -u portfolio:portfolio123 \
  "http://localhost:8080/portfolio-projetos/api/projects?page=0&size=10"
```

O arquivo completo da documentação está em `docs/openapi.yaml`.

## Relatório

O endpoint `/reports/summary` retorna:

- quantidade de projetos por status;
- orçamento total por status;
- duração média dos projetos encerrados;
- total de membros únicos.

## Limitações conhecidas

- O Jaguar/jCompany 6.1.5 é uma plataforma legada e seu repositório não está no Maven Central. Por isso o perfil `jaguar` precisa apontar para uma instalação local autorizada.
- O OpenAPI é mantido como arquivo YAML, pois as bibliotecas atuais de Swagger não são compatíveis com o JAX-RS 1.1 desse servidor.
- O filtro por risco é feito na camada de negócio porque o risco é calculado em tempo de execução.
- Java 8 e JBoss AS 7 devem ser usados somente em ambiente controlado. Uma aplicação nova para produção deveria passar por modernização antes de ser exposta publicamente.
