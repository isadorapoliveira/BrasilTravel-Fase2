# BrasilTravel — Modelagem NoSQL (Fase 2)

Na Fase 2, o banco relacional (PostgreSQL) foi substituído pelo **MongoDB**, um banco orientado a documentos, acessado com **Spring Data MongoDB**. O script de criação está em `scripts/mongodb/criar-banco.js`.

**Por que documentos?** A solicitação de viagem é sempre lida junto com seus voos, cliente e destino. No modelo relacional isso exigia 6 JOINs; em documentos, uma única leitura traz tudo.

---

## 1. Mapeamento relacional → documentos

| Fase 1 (PostgreSQL) | Fase 2 (MongoDB) | Estratégia |
| --- | --- | --- |
| `usuarios`, `destinos`, `companhias_aereas` | Mesmas coleções | Coleção própria |
| `aeroportos` | `aeroportos` | Embute o `destino` |
| `voos` | `voos` | Embute companhia e aeroportos de origem e destino |
| `solicitacao_viagem` + `solicitacao_voo` | `solicitacoes_viagem` | Embute resumo do usuário, `destinoPrincipal` e o array `voosSolicitados` |
| IDENTITY / sequences | `contadores` | `findAndModify` + `$inc` (atômico) |
| Chaves estrangeiras e constraints | Índices únicos + `$jsonSchema` | Definidos no script de criação |

---

## 2. Decisões de modelagem

- **Voos embutidos na solicitação:** relação 1:N com o mesmo ciclo de vida e sempre consultada em conjunto. A gravação da solicitação fica atômica (um único documento).
- **Snapshot histórico:** cada voo em `voosSolicitados` guarda os dados da época da reserva. Se o voo for editado depois, o histórico do cliente não muda.
- **Cópias correntes:** aeroporto, destino e companhia copiados em outros documentos são atualizados pelo `SincronizacaoService` (`updateMulti`).
- **Resumo do cliente:** a solicitação guarda só `idUsuario`, `nome` e `email`. CPF e senha não são copiados.
- **Custo:** a escrita fica um pouco mais trabalhosa, em troca de leituras simples e rápidas, que são o padrão de acesso dominante do sistema.

---

## 3. Exemplo de documento (`solicitacoes_viagem`)

```json
{
  "_id": 12,
  "usuario": { "idUsuario": 2, "nome": "Mariana Oliveira", "email": "mariana@brasiltravel.com" },
  "destinoPrincipal": { "_id": 3, "cidade": "Rio de Janeiro", "estado": "RJ" },
  "dataIda": "2026-03-05",
  "dataVolta": "2026-03-12",
  "statusSolicitacao": "FINALIZADA",
  "valorTotal": "3120.00",
  "voosSolicitados": [
    {
      "ordemVoo": 1,
      "qtdPassageiros": 3,
      "voo": {
        "numeroVoo": "AD00087",
        "companhia": { "nome": "Azul Linhas Aereas" },
        "aeroportoOrigem": { "codigoIata": "GRU" },
        "aeroportoDestino": { "codigoIata": "GIG" }
      }
    },
    { "ordemVoo": 2, "...": "voo de volta" }
  ]
}
```

> Valores monetários são armazenados como `Decimal128`.

---

## 4. Equivalência das operações

| Operação | Fase 1 (SQL / JPA) | Fase 2 (MongoDB) |
| --- | --- | --- |
| Chave primária | `IDENTITY` | `contadores` + `EntidadeCallback` |
| Campos únicos (e-mail, CPF, IATA) | Constraint | Índice único |
| Listagem paginada de voos | JPQL com `join fetch` | `Criteria` + `skip`/`limit` |
| Solicitações do cliente | `findByUsuario` + EntityGraph | `findByUsuario_IdUsuario...` (sem JOINs) |
| Relatórios | JPQL com JOINs | `MongoTemplate.aggregate()` (pipelines em `scripts/mongodb/relatorios.json`) |
| Reserva de vagas | `@Transactional` + UPDATE | `updateFirst` condicional com `$inc` em transação |
| Exclusão com vínculos | Chave estrangeira impede | Contagem antes de excluir |
| Valores monetários | `numeric(12,2)` | `Decimal128` |

---

## 5. Transações, consistência e segurança

- O Docker Compose sobe um replica set de um membro (`rs0`), que o MongoDB exige para transações.
- Reserva, gravação e cancelamento de solicitações usam `@Transactional`. Se algo falhar, tudo é revertido, inclusive as vagas.
- O decremento de vagas usa `$inc` com filtro de disponibilidade. Solicitações canceladas não podem ser reativadas.
- O relatório de ocupação usa as reservas do período e status escolhidos, não o saldo atual de vagas.
- As senhas usam BCrypt. O banco sem autenticação é só local, ligado a `127.0.0.1`.
