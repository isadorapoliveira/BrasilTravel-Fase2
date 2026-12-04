# BrasilTravel

Sistema web de agência de viagens aéreas nacionais desenvolvido em **Java Spring Boot**, **Thymeleaf** e **MongoDB**.

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-6DB33F?logo=springboot&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-view-005F0F?logo=thymeleaf&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-NoSQL-47A248?logo=mongodb&logoColor=white)

---

## Sobre o projeto

O **BrasilTravel** é uma aplicação web desenvolvida para a disciplina de **Banco de Dados II**.

O projeto foi originalmente construído sobre um banco relacional (PostgreSQL). Nesta versão, o banco foi **migrado para um banco NoSQL orientado a documentos (MongoDB)**, e toda a aplicação (consultas, gravações, transações e relatórios) foi adaptada para operar sobre ele, usando **Spring Data MongoDB** e `MongoTemplate.aggregate()`.

O sistema representa uma agência de viagens aéreas nacionais. Ele permite o gerenciamento de destinos, aeroportos, companhias aéreas, voos e solicitações de viagem. Também possui relatórios gerenciais construídos a partir das informações cadastradas no banco de dados.

A modelagem de documentos e as decisões de projeto estão em [`docs/MODELAGEM_NOSQL.md`](docs/MODELAGEM_NOSQL.md).

### Modelagem NoSQL em resumo

| Antes (relacional) | Agora (MongoDB) | Estratégia |
| --- | --- | --- |
| `usuarios`, `destinos`, `companhias_aereas` | mesmas coleções | coleção própria |
| `aeroportos` | `aeroportos` | embute o `destino` |
| `voos` | `voos` | embute companhia e aeroportos de origem/destino |
| `solicitacao_viagem` + `solicitacao_voo` | `solicitacoes_viagem` | resumo do usuário, destino principal e array `voosSolicitados` embutidos (sem JOINs) |
| IDENTITY / sequences | `contadores` | `findAndModify` + `$inc` (atômico) |
| FKs e constraints | índices únicos + `$jsonSchema` | ver `scripts/mongodb/criar-banco.js` |

---

## Funcionalidades

| Categoria | Funcionalidades |
| --- | --- |
| Destinos | Cadastro, consulta, atualização e remoção |
| Aeroportos | Cadastro, consulta, atualização e remoção |
| Companhias aéreas | Cadastro, consulta, atualização e remoção |
| Voos | Cadastro, consulta, atualização e remoção |
| Solicitações de viagem | Registro de solicitação, seleção de voos de ida e volta, acompanhamento e atualização de status |
| Relatórios | Viagens por companhia aérea, ocupação e disponibilidade de voos, demanda por destino |
| Usuários | Acesso de administrador e cliente |

---

## Tecnologias utilizadas

| Item | Tecnologia / Versão |
| --- | --- |
| Linguagem | Java JDK 21 |
| Framework | Spring Boot 3.5.16 |
| Interface | Thymeleaf |
| Banco de dados | MongoDB 7 (NoSQL, documentos) |
| Persistência | Spring Data MongoDB |
| Gerenciador de dependências | Maven Wrapper incluso no projeto |
| Servidor embutido | Apache Tomcat |

> Não é necessário instalar o Maven manualmente, pois o projeto já possui Maven Wrapper (`mvnw` e `mvnw.cmd`).

---

## Pré-requisitos

Antes de executar o projeto, é necessário ter instalado:

- Java JDK 21;
- Docker Desktop com Compose (MongoDB 7 configurado automaticamente);
- `mongosh` (opcional, para executar o script manualmente);
- Git;
- PowerShell, Prompt de Comando ou terminal equivalente.

Para conferir a versão do Java:

```powershell
java -version
```

O resultado deve indicar uma versão Java 21.

Exemplo:

```text
java version "21.x.x"
```

---

## Obter o projeto

Para a versão entregue em ZIP, extraia os arquivos em uma pasta própria e abra o terminal na pasta que contém `pom.xml` e `docker-compose.yml`. Se estiver usando o repositório, clone-o e selecione a branch que contém a versão MongoDB (não use a branch relacional).

---

## Banco de dados (MongoDB)

O script de criação do banco está em **`scripts/mongodb/criar-banco.js`**. Ele cria as coleções com validação de esquema (`$jsonSchema`), os índices, os contadores e os dados iniciais (usuários e catálogo). Pode ser executado mais de uma vez.

### Docker (recomendado)

O MongoDB precisa de um replica set para as transações de reserva e cancelamento. O Compose configura um membro local (`rs0`), sem expor o banco à rede externa.

```powershell
docker compose up -d mongo mongo-init
docker compose ps -a
docker compose logs mongo-init
```

Aguarde `mongo-init` terminar com código 0 e a mensagem `Banco brasiltravel pronto (replica set rs0).` O serviço inicializador configura o replica set, executa o script de criação uma vez e preserva os dados nos próximos inícios.

Não execute `docker compose down -v` a menos que queira apagar todo o banco de demonstração. Para MongoDB instalado fora do Docker, configure um replica set primeiro e execute o script de criação antes de iniciar a aplicação.

---

## Configuração do banco

As configurações estão em `src/main/resources/application.properties`. Por padrão:

```properties
spring.data.mongodb.uri=mongodb://localhost:27017/brasiltravel?replicaSet=rs0&directConnection=true
```

Para usar outro servidor, defina a variável de ambiente antes de executar:

```powershell
$env:SPRING_DATA_MONGODB_URI="mongodb://usuario:senha@host:27017/brasiltravel?replicaSet=rs0"
```

---

## Como executar o projeto

Abra o PowerShell na pasta onde o projeto foi salvo.

Exemplo:

```powershell
cd D:\Faculdade\BAN2\Trabalho02\BrasilTravel
```

Execute:

```powershell
.\mvnw.cmd spring-boot:run
```

Em Linux ou Mac:

```bash
./mvnw spring-boot:run
```

Garanta que o MongoDB esteja em execução (veja a seção anterior). Opcionalmente, compile antes de executar:

```powershell
.\mvnw.cmd clean package -DskipTests
```

Em Linux ou Mac: `./mvnw clean package -DskipTests`.

Aguarde a carga de dados terminar e apareça no terminal uma mensagem semelhante a:

```text
Started BrasiltravelApplication
```

Depois acesse no navegador:

```text
http://localhost:8080
```

> O terminal precisa permanecer aberto enquanto o sistema estiver em uso. Se o terminal for fechado, a aplicação será encerrada.

### Alternativa: tudo via Docker

Para subir banco, inicializador e aplicação juntos:

```powershell
docker compose up --build
```

### Passo a passo resumido

1. Instale Java JDK 21, Docker Desktop com Compose e Git (o Maven Wrapper já está incluso).
2. Extraia o projeto em uma pasta própria ou clone a branch NoSQL da equipe.
3. Abra o Docker Desktop e o PowerShell na pasta que contém `pom.xml` e `docker-compose.yml`.
4. Suba o banco: `docker compose up -d mongo mongo-init`. Confira com `docker compose ps -a` e `docker compose logs mongo-init`; o `mongo-init` deve terminar com código 0 (o MongoDB usa o replica set `rs0` para transações).
5. Compile: `.\mvnw.cmd clean package -DskipTests` (Linux/Mac: `./mvnw clean package -DskipTests`).
6. Execute: `.\mvnw.cmd spring-boot:run` (Linux/Mac: `./mvnw spring-boot:run`), aguarde a carga de dados e acesse `http://localhost:8080`.
7. Faça login com os usuários da seção [Usuários de acesso](#usuários-de-acesso).
8. Teste: ida e volta, cancelamento, CRUDs, filtros, os três relatórios e a exportação CSV. Selecione o voo de ida antes do de volta; solicitações canceladas não podem ser reativadas.
9. Consultas MongoDB: `docker compose exec -T mongo mongosh --quiet brasiltravel --file /scripts/consultas-exemplo.js`
10. Testes automatizados (usam o banco separado `brasiltravel_teste`): `.\mvnw.cmd test`
11. Para parar: `Ctrl+C` no Java e `docker compose stop mongo`. Para retomar, repita os passos 4 e 6; os dados são preservados por padrão. **Não use `docker compose down -v`** a menos que queira apagar todos os dados locais.

---

## Usuários de acesso

| Perfil | E-mail | Senha |
| --- | --- | --- |
| Administrador | `admin@brasiltravel.com` | `Admin123` |
| Cliente | `cliente@brasiltravel.com` | `Cliente123` |

---

## Dados de demonstração

Por padrão, a aplicação gera a base comercial de demonstração na primeira execução e preserva os dados nos próximos inícios.

Essa configuração está definida em:

```properties
app.dados-exemplo.recriar=${APP_DADOS_EXEMPLO_RECRIAR:false}
```

Para recriar os dados comerciais explicitamente, defina `APP_DADOS_EXEMPLO_RECRIAR=true` apenas em um banco de demonstração (isso apaga solicitações e voos anteriores).

Com a carga inicial, o sistema gera automaticamente:

- destinos brasileiros;
- aeroportos nacionais;
- companhias aéreas;
- voos futuros;
- solicitações históricas;
- dados para os relatórios.

A data de referência simulada do sistema é **27/09/2026**. O script `criar-banco.js` cria coleções, validadores, índices, contadores e catálogo; o aplicativo gera voos e solicitações na primeira inicialização.

Os voos futuros são gerados no período de:

```text
27/09/2026 a 27/10/2026
```

As solicitações históricas são distribuídas no período de:

```text
01/01/2026 a 27/09/2026
```

Os relatórios foram pensados para utilizar esse período histórico (status `FINALIZADA`) como base de demonstração.

---

## Relatórios disponíveis

O sistema possui três relatórios principais:

1. Viagens por companhia aérea;
2. Ocupação e disponibilidade de voos;
3. Demanda por destino.

Todos os relatórios possuem filtro obrigatório por status, com valor padrão:

```text
Finalizada
```

Também há filtros por período, companhia aérea e aeroportos de origem e destino, conforme o tipo de relatório. As telas e o CSV usam `MongoTemplate.aggregate()` e os mesmos pipelines de `scripts/mongodb/relatorios.json` utilizados pelo script de demonstração. Ocupação e vagas no relatório são calculadas para o recorte de status/período, não representam necessariamente as vagas operacionais atuais.

```powershell
docker compose exec -T mongo mongosh --quiet brasiltravel --file /scripts/consultas-exemplo.js
```

---

## Regras principais do sistema

### Solicitações de viagem

O cliente pode criar uma solicitação selecionando:

- aeroporto de origem;
- destino;
- data de ida;
- voo de ida;
- data de volta;
- voo de volta;
- quantidade de passageiros.

Selecione primeiro o voo de ida para liberar as opções de data e voo de volta. A data de volta deve ser posterior à data de ida. Se a volta for informada, data e voo são obrigatórios em conjunto. Solicitações canceladas não podem ser reativadas; crie outra solicitação.

### Voos

A área administrativa permite cadastrar, editar, consultar e remover voos.

A listagem administrativa de voos exibe apenas voos futuros e utiliza paginação de 20 registros por página, preservando os filtros de aeroporto de origem e destino.

### Status das solicitações

As solicitações podem ser acompanhadas por status, permitindo controle administrativo do andamento de cada pedido.

---

## Backup e restauração do banco

```bash
mongodump --uri="mongodb://localhost:27017/brasiltravel?replicaSet=rs0&directConnection=true" --out=backup
mongorestore --uri="mongodb://localhost:27017/?replicaSet=rs0&directConnection=true" backup
```

---

## Estrutura básica do projeto

```text
src/
 └── main/
     ├── java/
     │   └── br/com/brasiltravel/brasiltravel/
     │       ├── config/
     │       ├── controller/
     │       ├── model/
     │       ├── repository/
     │       └── service/
     └── resources/
         ├── templates/
         ├── static/
         └── application.properties
scripts/mongodb/
 ├── criar-banco.js          (criação do banco: coleções, validação, índices, dados iniciais)
 ├── consultas-exemplo.js    (executa os mesmos pipelines dos relatórios)
 ├── relatorios.json          (pipelines compartilhados)
 └── iniciar-replica.sh        (inicialização do replica set)
docs/MODELAGEM_NOSQL.md       (modelagem de documentos e decisões)
docker-compose.yml            (MongoDB + aplicação)
Dockerfile                    (imagem da aplicação)
```

---

## Vídeo de demonstração

Link do vídeo de apresentação:

```text
[https://youtu.be/ZvkA1D1h6o0](https://www.youtube.com/watch?v=2MjxVAXOjCg)
```

---

## Equipe

| Integrante |
| --- |
| Isadora Pimenta de Oliveira |
| Luís Felipe dos Anjos de Carvalho |

**Professora:** Rebeca Schroeder Freitas

**Disciplina:** Banco de Dados II

**Curso/Turma:** TADS 2026/02
