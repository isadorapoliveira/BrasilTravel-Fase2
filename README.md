# BrasilTravel

Sistema web de agência de viagens aéreas nacionais desenvolvido em **Java Spring Boot**, **Thymeleaf** e **MongoDB**.

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-6DB33F?logo=springboot&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-view-005F0F?logo=thymeleaf&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-NoSQL-47A248?logo=mongodb&logoColor=white)

---

## Sobre o projeto

O **BrasilTravel** é uma aplicação web desenvolvida como Fase 2 do projeto da disciplina de **Banco de Dados II**, com foco em banco de dados NoSQL.

Na Fase 1, o projeto foi construído sobre um banco relacional (PostgreSQL). Nesta versão, o banco foi **migrado para o MongoDB**, e toda a aplicação (consultas, gravações, transações e relatórios) foi adaptada para operar sobre ele, utilizando **Spring Data MongoDB** e `MongoTemplate.aggregate()`.

O sistema representa uma agência de viagens aéreas nacionais. Ele permite o gerenciamento de destinos, aeroportos, companhias aéreas, voos e solicitações de viagem. Também possui relatórios gerenciais construídos a partir das informações cadastradas no banco de dados.

A modelagem de documentos e as decisões de projeto estão disponíveis em [`docs/MODELAGEM_NOSQL.md`](docs/MODELAGEM_NOSQL.md).

### Modelagem NoSQL em resumo

| Antes (relacional) | Agora (MongoDB) | Estratégia |
| --- | --- | --- |
| `usuarios`, `destinos`, `companhias_aereas` | Mesmas coleções | Coleção própria |
| `aeroportos` | `aeroportos` | Embute o `destino` |
| `voos` | `voos` | Embute companhia e aeroportos de origem e destino |
| `solicitacao_viagem` + `solicitacao_voo` | `solicitacoes_viagem` | Embute resumo do usuário, destino principal e array `voosSolicitados` (sem JOINs) |
| IDENTITY / sequences | `contadores` | `findAndModify` + `$inc` (atômico) |
| FKs e constraints | Índices únicos + `$jsonSchema` | Definidos em `scripts/mongodb/criar-banco.js` |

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
| Banco de dados | MongoDB 7 (NoSQL, orientado a documentos) |
| Persistência | Spring Data MongoDB |
| Gerenciador de dependências | Maven Wrapper incluso no projeto |
| Servidor embutido | Apache Tomcat |

> Não é necessário instalar o Maven manualmente, pois o projeto já possui Maven Wrapper (`mvnw` e `mvnw.cmd`).

---

## Pré-requisitos

Antes de executar o projeto, é necessário ter instalado:

- Java JDK 21;
- Docker Desktop com Compose;
- `mongosh` (opcional, para executar scripts manualmente);
- Git;
- PowerShell, Prompt de Comando ou terminal equivalente.

Para conferir a versão do Java:

```powershell
java -version
```

O resultado deve indicar uma versão Java 21.

---

## Como clonar o repositório

Abra o PowerShell na pasta onde deseja salvar o projeto.

Exemplo:

```powershell
cd D:\Faculdade\BAN2\Trabalho02
```

Clone o repositório:

```powershell
git clone https://github.com/isadorapoliveira/BrasilTravel-Fase2.git
```

Acesse a pasta do projeto:

```powershell
cd BrasilTravel-Fase2
```

Depois disso, siga as etapas de configuração do banco de dados e execução local descritas abaixo.

---

## Banco de dados local

O projeto utiliza MongoDB. O script de criação do banco está em:

```text
scripts/mongodb/criar-banco.js
```

Ele cria as coleções com validação de esquema (`$jsonSchema`), os índices, os contadores e os dados iniciais. O script pode ser executado mais de uma vez.

O MongoDB precisa de um replica set para as transações de reserva e cancelamento. O Docker Compose configura automaticamente um membro local (`rs0`).

Com o Docker Desktop aberto, suba o banco:

```powershell
docker compose up -d mongo mongo-init
```

Para conferir se a inicialização terminou:

```powershell
docker compose ps -a
docker compose logs mongo-init
```

O `mongo-init` deve terminar com código 0 e exibir a mensagem:

```text
Banco brasiltravel pronto (replica set rs0).
```

Os dados são preservados nos próximos inícios.

> Não execute `docker compose down -v`, a menos que queira apagar todo o banco de demonstração.

Caso utilize um MongoDB instalado fora do Docker, configure um replica set e execute o script `criar-banco.js` antes de iniciar a aplicação.

---

## Configuração do banco

As configurações principais estão no arquivo:

```text
src/main/resources/application.properties
```

Por padrão, o projeto utiliza:

```properties
spring.data.mongodb.uri=mongodb://localhost:27017/brasiltravel?replicaSet=rs0&directConnection=true
```

Caso o MongoDB esteja em outro servidor, altere essa linha ou defina a variável de ambiente antes de executar:

```powershell
$env:SPRING_DATA_MONGODB_URI="mongodb://usuario:senha@host:27017/brasiltravel?replicaSet=rs0"
```

---

## Como compilar e executar o projeto

Com o MongoDB em execução, abra o PowerShell na pasta do projeto.

Para compilar:

```powershell
.\mvnw.cmd clean package -DskipTests
```

Para executar:

```powershell
.\mvnw.cmd spring-boot:run
```

Em Linux ou Mac:

```bash
./mvnw clean package -DskipTests
./mvnw spring-boot:run
```

Aguarde a carga de dados terminar e aparecer no terminal uma mensagem semelhante a:

```text
Started BrasiltravelApplication
```

Depois acesse no navegador:

```text
http://localhost:8080
```

> O terminal precisa permanecer aberto enquanto o sistema estiver em uso. Se o terminal for fechado, a aplicação será encerrada.

Para subir banco e aplicação juntos via Docker:

```powershell
docker compose up --build
```

Para executar os testes automatizados (usam o banco separado `brasiltravel_teste`):

```powershell
.\mvnw.cmd test
```

Para parar, use `Ctrl+C` no terminal da aplicação e `docker compose stop mongo`. Os dados são preservados para a próxima execução.

---

## Usuários de acesso

| Perfil | E-mail | Senha |
| --- | --- | --- |
| Administrador | `admin@brasiltravel.com` | `Admin123` |
| Cliente | `cliente@brasiltravel.com` | `Cliente123` |

---

## Dados de demonstração

Por padrão, a aplicação gera os dados de demonstração na primeira execução e os preserva nos próximos inícios.

Essa configuração está definida em:

```properties
app.dados-exemplo.recriar=${APP_DADOS_EXEMPLO_RECRIAR:false}
```

Para recriar os dados, defina `APP_DADOS_EXEMPLO_RECRIAR=true`.

> Use essa opção apenas em um banco de demonstração, pois ela apaga as solicitações e os voos anteriores.

Com a carga inicial, o sistema gera automaticamente:

- destinos brasileiros;
- aeroportos nacionais;
- companhias aéreas;
- voos futuros;
- solicitações históricas;
- dados para os relatórios.

A data de referência simulada do sistema é **27/09/2026**.

Os voos futuros são gerados no período de:

```text
27/09/2026 a 27/10/2026
```

As solicitações históricas são distribuídas no período de:

```text
01/01/2026 a 27/09/2026
```

Os relatórios foram pensados para utilizar esse período histórico como base de demonstração.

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

Também há filtros por período, companhia aérea e aeroportos de origem e destino, conforme o tipo de relatório.

As telas e a exportação CSV utilizam os pipelines de agregação definidos em `scripts/mongodb/relatorios.json`. Para executar as mesmas consultas diretamente no MongoDB:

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

A data de volta deve ser posterior à data de ida.

Para selecionar o voo de volta, primeiro é necessário selecionar o voo de ida. Se a volta for informada, a data e o voo de volta são obrigatórios.

Solicitações canceladas não podem ser reativadas. Nesse caso, é necessário criar uma nova solicitação.

### Voos

A área administrativa permite cadastrar, editar, consultar e remover voos.

A listagem administrativa de voos exibe apenas voos futuros e utiliza paginação de 20 registros por página, preservando os filtros de aeroporto de origem e destino.

### Status das solicitações

As solicitações podem ser acompanhadas por status, permitindo controle administrativo do andamento de cada pedido.

---

## Backup e restauração do banco

Para gerar um backup do banco local:

```powershell
mongodump --uri="mongodb://localhost:27017/brasiltravel?replicaSet=rs0&directConnection=true" --out=backup
```

Para restaurar o backup em outro ambiente local:

```powershell
mongorestore --uri="mongodb://localhost:27017/?replicaSet=rs0&directConnection=true" backup
```

---

## Estrutura básica do projeto

```text
BrasilTravel-Fase2/
 ├── src/
 │   ├── main/
 │   │   ├── java/
 │   │   │   └── br/com/brasiltravel/brasiltravel/
 │   │   │       ├── config/
 │   │   │       ├── controller/
 │   │   │       │   └── advice/
 │   │   │       ├── dto/
 │   │   │       ├── model/
 │   │   │       │   └── enums/
 │   │   │       ├── repository/
 │   │   │       └── service/
 │   │   └── resources/
 │   │       ├── templates/
 │   │       ├── static/
 │   │       └── application.properties
 │   └── test/
 │       └── java/br/com/brasiltravel/brasiltravel/
 ├── scripts/
 │   └── mongodb/
 │       ├── criar-banco.js
 │       ├── consultas-exemplo.js
 │       ├── relatorios.json
 │       ├── verificar-banco.js
 │       └── iniciar-replica.sh
 ├── docs/
 │   └── MODELAGEM_NOSQL.md
 ├── docker-compose.yml
 ├── Dockerfile
 ├── pom.xml
 ├── mvnw
 └── mvnw.cmd
```

---

## Vídeo de demonstração

Clique na imagem abaixo para assistir ao vídeo de apresentação no YouTube:

[![Vídeo de demonstração do BrasilTravel](https://img.youtube.com/vi/2MjxVAXOjCg/hqdefault.jpg)](https://www.youtube.com/watch?v=2MjxVAXOjCg)

Link direto: <https://www.youtube.com/watch?v=2MjxVAXOjCg>

---

## Equipe

| Integrante |
| --- |
| Isadora Pimenta de Oliveira |
| Luís Felipe dos Anjos de Carvalho |

**Professora:** Rebeca Schroeder Freitas

**Disciplina:** Banco de Dados II

**Curso/Turma:** TADS 2026/02
