# BrasilTravel - Modelagem NoSQL (Fase 2)

Banco escolhido: **MongoDB** (modelo de documentos), acessado com **Spring Data MongoDB**.

Por que documentos? A solicitacao de viagem e sempre lida junto com seus voos, cliente e destino. No
modelo relacional isso exigia 6 JOINs; em documentos, uma unica leitura traz tudo.

## 1. Mapeamento Relacional -> Documentos

| Fase 1 (PostgreSQL)     | Fase 2 (MongoDB)            | Estrategia |
| ----------------------- | --------------------------- | ---------- |
| `usuarios`              | `usuarios`                  | colecao propria |
| `destinos`              | `destinos`                  | colecao propria |
| `companhias_aereas`     | `companhias_aereas`         | colecao propria |
| `aeroportos`            | `aeroportos`                | **embute** `destino` |
| `voos`                  | `voos`                      | **embute** `companhia`, `aeroportoOrigem`, `aeroportoDestino` (cada aeroporto com seu destino) |
| `solicitacao_viagem`    | `solicitacoes_viagem`       | **embute** resumo do `usuario`, `destinoPrincipal` e o array `voosSolicitados` |
| `solicitacao_voo`       | *(nao existe mais)*         | virou o array `voosSolicitados` dentro da solicitacao |
| IDENTITY / sequences    | `contadores`                | `findAndModify` + `$inc` (atomico) |
| FK + constraints        | indices unicos + `$jsonSchema` | ver `scripts/mongodb/criar-banco.js` |

## 2. Embutir x referenciar

* **Embutido (solicitacao -> voos)**: relacao 1:N forte, ciclo de vida igual, sempre consultada em conjunto.
  Tambem torna a gravacao da solicitacao **atomica** (um documento).
* **Retrato historico (snapshot)**: o voo dentro de `voosSolicitados` guarda os dados da epoca da reserva
  (numero, horarios, precos, companhia). Se o voo for editado depois, o historico do cliente nao muda.
* **Copias correntes** (aeroporto dentro de voo, destino dentro de aeroporto, companhia dentro de voo): sao
  mantidas por `SincronizacaoService` (`updateMulti`) quando o documento original e editado.
* **Resumo do cliente** (`usuario` na solicitacao): so `idUsuario`, `nome` e `email`. CPF e senha **nao** sao copiados.
* **Colecoes independentes** (`usuarios`, `destinos`, `companhias_aereas`): tem vida propria e sao editadas pelo admin.

Custo da denormalizacao: escrita um pouco mais trabalhosa (propagar alteracoes) em troca de leitura simples e rapida,
que e o padrao de acesso dominante do sistema (listagens, filtros e relatorios).

## 3. Exemplo de documento (solicitacoes_viagem)

```json
{
  "_id": 12,
  "usuario": { "idUsuario": 2, "nome": "Mariana Oliveira", "email": "mariana@brasiltravel.com" },
  "destinoPrincipal": { "_id": 3, "cidade": "Rio de Janeiro", "estado": "RJ", "ativo": true },
  "dataCriacao": "2026-03-04T08:00:00",
  "dataIda": "2026-03-05",
  "dataVolta": "2026-03-12",
  "statusSolicitacao": "FINALIZADA",
  "valorTotal": "3120.00 (Decimal128)",
  "voosSolicitados": [
    { "ordemVoo": 1, "qtdPassageiros": 3, "precoUnitario": "...", "precoTotal": "...",
      "voo": { "_id": 87, "numeroVoo": "AD00087",
               "companhia": { "_id": 1, "nome": "Azul Linhas Aereas" },
               "aeroportoOrigem": { "_id": 2, "codigoIata": "GRU", "destino": { "cidade": "Sao Paulo" } },
               "aeroportoDestino": { "_id": 4, "codigoIata": "GIG", "destino": { "cidade": "Rio de Janeiro" } } } },
    { "ordemVoo": 2, "...": "voo de volta" }
  ]
}
```

## 4. Equivalencia das operacoes

| Operacao | Fase 1 (SQL/JPA) | Fase 2 (MongoDB) |
| -------- | ---------------- | ---------------- |
| Chave primaria | `GenerationType.IDENTITY` | `contadores` + `BeforeConvertCallback` (`EntidadeCallback`) |
| UNIQUE (email, cpf, codigo IATA) | constraint | indice unico (`IndiceConfig` / script) |
| Listar voos futuros filtrados e paginados | JPQL com `join fetch` | `Criteria` + `skip/limit` (`VooRepositoryCustomImpl`) |
| Listar solicitacoes do cliente | `findByUsuario` + EntityGraph | `findByUsuario_IdUsuario...` (sem joins) |
| Filtro admin (status/cliente) | JPQL com parametros nulos | `Criteria` montada dinamicamente |
| Relatorios | JPQL com joins | `MongoTemplate.aggregate()` com `$match`, `$unwind`, `$group`, `$project`, `$sort`; pipelines compartilhados em `scripts/mongodb/relatorios.json` |
| Reservar vagas | `@Transactional` + UPDATE | `updateFirst` condicional com `$inc` dentro de transacao MongoDB |
| Excluir com vinculos | FK impede | consulta de contagem antes de excluir (ja existia) |
| Valores monetarios | `numeric(12,2)` | `Decimal128` (`MongoConfig`) |

## 5. Observacao sobre transacoes

O Docker Compose inicia um replica set de um membro (`rs0`), necessario para transacoes entre documentos. Reserva, gravacao da solicitacao e cancelamento usam `MongoTransactionManager` e `@Transactional`. Falhas revertem todas as gravacoes da operacao, inclusive os ajustes de vagas. O decremento usa `$inc` com filtro de disponibilidade. Uma solicitacao cancelada nao pode ser reativada. A carga historica desconta as vagas das solicitacoes nao canceladas.

As datas locais de demonstracao sao persistidas em UTC (sem conversao pelo fuso do computador). O relatorio de ocupacao considera as reservas do periodo/status escolhido e a capacidade registrada no snapshot; nao equivale ao saldo operacional atual.

Senhas novas e dados iniciais usam BCrypt. Hashes SHA-256 anteriores sao atualizados ao autenticar; nao se aceita senha armazenada em texto puro. O banco sem autenticacao e exclusivo do ambiente local, ligado a 127.0.0.1.
