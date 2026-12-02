/*
 * BrasilTravel - Fase 2 (NoSQL / MongoDB)
 * Script de criacao do banco de dados: colecoes, validacao de esquema ($jsonSchema),
 * indices, contadores e dados iniciais (usuarios + catalogo).
 *
 * Como executar (qualquer uma das opcoes):
 *   mongosh scripts/mongodb/criar-banco.js
 *   mongosh "mongodb://localhost:27017" --file scripts/mongodb/criar-banco.js
 *   docker compose up -d mongo mongo-init (inicializa replica set e executa o script)
 *
 * O script cria a base de demonstracao. Nao reexecute sobre uma base editada sem backup.
 * Os voos e as solicitacoes de demonstracao sao gerados pela aplicacao ao iniciar
 * (classe config/DadosIniciaisConfig), pois sao milhares de documentos calculados por regra.
 *
 * Mapeamento relacional -> documentos (resumo; detalhes em docs/MODELAGEM_NOSQL.md):
 *   usuarios            -> colecao usuarios
 *   destinos            -> colecao destinos
 *   companhias_aereas   -> colecao companhias_aereas
 *   aeroportos          -> colecao aeroportos           (destino EMBUTIDO)
 *   voos                -> colecao voos                 (companhia e aeroportos EMBUTIDOS)
 *   solicitacao_viagem  -> colecao solicitacoes_viagem  (usuario resumido, destino e voos EMBUTIDOS)
 *   solicitacao_voo     -> deixou de existir: virou o array voosSolicitados dentro da solicitacao
 *   (sequences/IDENTITY)-> colecao contadores
 */

var bd = db.getSiblingDB("brasiltravel");
var ID = ["int", "long"];

function criarOuAtualizarColecao(nome, esquema) {
  var validador = { $jsonSchema: esquema };
  if (nome === "voos") validador = { $and: [validador, { $expr: { $lte: ["$vagasDisponiveis", "$capacidadeTotal"] } }] };
  var opcoes = { validator: validador, validationLevel: "strict", validationAction: "error" };
  if (bd.getCollectionNames().indexOf(nome) === -1) {
    bd.createCollection(nome, opcoes);
    print("Colecao criada: " + nome);
  } else {
    bd.runCommand({ collMod: nome, validator: opcoes.validator, validationLevel: "strict", validationAction: "error" });
    print("Colecao ja existia, validador atualizado: " + nome);
  }
}

// ---------------------------------------------------------------------------
// 1) COLECOES E VALIDACAO DE ESQUEMA
// ---------------------------------------------------------------------------

criarOuAtualizarColecao("contadores", {
  bsonType: "object",
  required: ["_id", "seq"],
  properties: {
    _id: { bsonType: "string" },
    seq: { bsonType: ID, minimum: 0 }
  }
});

criarOuAtualizarColecao("usuarios", {
  bsonType: "object",
  required: ["_id", "nome", "email", "senhaHash", "cpf", "tipoUsuario", "dataCadastro", "ativo"],
  properties: {
    _id: { bsonType: ID },
    nome: { bsonType: "string", minLength: 1, maxLength: 120 },
    email: { bsonType: "string", pattern: "^[^@\\s]+@[^@\\s]+$", maxLength: 120 },
    senhaHash: { bsonType: "string" },
    cpf: { bsonType: "string", minLength: 1, maxLength: 20 },
    telefone: { bsonType: "string", maxLength: 25 },
    tipoUsuario: { enum: ["CLIENTE", "ADMIN"] },
    dataCadastro: { bsonType: "date" },
    ativo: { bsonType: "bool" }
  }
});

criarOuAtualizarColecao("destinos", {
  bsonType: "object",
  required: ["_id", "cidade", "estado", "ativo"],
  properties: {
    _id: { bsonType: ID },
    cidade: { bsonType: "string", minLength: 1, maxLength: 100 },
    estado: { bsonType: "string", minLength: 2, maxLength: 2 },
    descricao: { bsonType: "string" },
    ativo: { bsonType: "bool" }
  }
});

criarOuAtualizarColecao("companhias_aereas", {
  bsonType: "object",
  required: ["_id", "nome", "codigoIata", "ativo"],
  properties: {
    _id: { bsonType: ID },
    nome: { bsonType: "string", minLength: 1, maxLength: 120 },
    codigoIata: { bsonType: "string", minLength: 2, maxLength: 3 },
    site: { bsonType: "string", maxLength: 160 },
    telefone: { bsonType: "string", maxLength: 25 },
    ativo: { bsonType: "bool" }
  }
});

criarOuAtualizarColecao("aeroportos", {
  bsonType: "object",
  required: ["_id", "destino", "codigoIata", "nome", "ativo"],
  properties: {
    _id: { bsonType: ID },
    destino: {                                   // documento embutido (copia de destinos)
      bsonType: "object",
      required: ["_id", "cidade", "estado"],
      properties: { _id: { bsonType: ID }, cidade: { bsonType: "string" }, estado: { bsonType: "string" } }
    },
    codigoIata: { bsonType: "string", minLength: 3, maxLength: 3 },
    nome: { bsonType: "string", minLength: 1, maxLength: 160 },
    endereco: { bsonType: "string", maxLength: 255 },
    ativo: { bsonType: "bool" }
  }
});

var esquemaAeroportoEmbutido = {
  bsonType: "object",
  required: ["_id", "codigoIata", "nome", "destino"],
  properties: {
    _id: { bsonType: ID },
    codigoIata: { bsonType: "string" },
    nome: { bsonType: "string" },
    destino: {
      bsonType: "object",
      required: ["_id", "cidade", "estado"],
      properties: { _id: { bsonType: ID }, cidade: { bsonType: "string" }, estado: { bsonType: "string" } }
    }
  }
};

criarOuAtualizarColecao("voos", {
  bsonType: "object",
  required: ["_id", "companhia", "aeroportoOrigem", "aeroportoDestino", "numeroVoo",
             "dataHoraPartida", "dataHoraChegada", "precoBase", "capacidadeTotal",
             "vagasDisponiveis", "classe", "ativo"],
  properties: {
    _id: { bsonType: ID },
    companhia: {                                 // documento embutido (copia de companhias_aereas)
      bsonType: "object",
      required: ["_id", "nome", "codigoIata"],
      properties: { _id: { bsonType: ID }, nome: { bsonType: "string" }, codigoIata: { bsonType: "string" } }
    },
    aeroportoOrigem: esquemaAeroportoEmbutido,   // documentos embutidos (copias de aeroportos)
    aeroportoDestino: esquemaAeroportoEmbutido,
    numeroVoo: { bsonType: "string", minLength: 1, maxLength: 12 },
    dataHoraPartida: { bsonType: "date" },
    dataHoraChegada: { bsonType: "date" },
    precoBase: { bsonType: "decimal", minimum: 0 },
    capacidadeTotal: { bsonType: ID, minimum: 1 },
    vagasDisponiveis: { bsonType: ID, minimum: 0 },
    classe: { enum: ["ECONOMICA", "EXECUTIVA", "PRIMEIRA_CLASSE"] },
    ativo: { bsonType: "bool" }
  }
});

criarOuAtualizarColecao("solicitacoes_viagem", {
  bsonType: "object",
  required: ["_id", "usuario", "destinoPrincipal", "dataCriacao", "dataIda",
             "statusSolicitacao", "valorTotal", "voosSolicitados"],
  properties: {
    _id: { bsonType: ID },
    usuario: {                                   // resumo do cliente (sem CPF e sem senha)
      bsonType: "object",
      required: ["idUsuario", "nome", "email"],
      properties: { idUsuario: { bsonType: ID }, nome: { bsonType: "string" }, email: { bsonType: "string" } }
    },
    destinoPrincipal: {
      bsonType: "object",
      required: ["_id", "cidade", "estado"],
      properties: { _id: { bsonType: ID }, cidade: { bsonType: "string" }, estado: { bsonType: "string" } }
    },
    dataCriacao: { bsonType: "date" },
    dataIda: { bsonType: "date" },
    dataVolta: { bsonType: "date" },
    statusSolicitacao: {
      enum: ["AGUARDANDO_ATENDIMENTO", "EM_ATENDIMENTO", "PENDENTE_CLIENTE", "CONFIRMADA", "CANCELADA", "FINALIZADA"]
    },
    valorTotal: { bsonType: "decimal", minimum: 0 },
    observacoes: { bsonType: "string" },
    voosSolicitados: {                           // antiga tabela solicitacao_voo, agora EMBUTIDA
      bsonType: "array",
      minItems: 1,
      items: {
        bsonType: "object",
        required: ["voo", "qtdPassageiros", "ordemVoo", "precoUnitario", "precoTotal"],
        properties: {
          voo: { bsonType: "object", required: ["_id", "numeroVoo"] },
          qtdPassageiros: { bsonType: ID, minimum: 1 },
          ordemVoo: { bsonType: ID, minimum: 1 },
          precoUnitario: { bsonType: "decimal", minimum: 0 },
          precoTotal: { bsonType: "decimal", minimum: 0 }
        }
      }
    }
  }
});

// ---------------------------------------------------------------------------
// 2) INDICES (mesmos nomes criados pela aplicacao em config/IndiceConfig)
// ---------------------------------------------------------------------------

bd.usuarios.createIndex({ email: 1 }, { name: "uk_usuarios_email", unique: true });
bd.usuarios.createIndex({ cpf: 1 }, { name: "uk_usuarios_cpf", unique: true });
bd.companhias_aereas.createIndex({ codigoIata: 1 }, { name: "uk_companhias_codigo_iata", unique: true });
bd.aeroportos.createIndex({ codigoIata: 1 }, { name: "uk_aeroportos_codigo_iata", unique: true });

bd.aeroportos.createIndex({ "destino._id": 1 }, { name: "ix_aeroportos_destino" });
bd.destinos.createIndex({ cidade: 1, estado: 1 }, { name: "ix_destinos_cidade_estado" });
bd.voos.createIndex({ numeroVoo: 1 }, { name: "ix_voos_numero" });
bd.voos.createIndex({ dataHoraPartida: 1 }, { name: "ix_voos_partida" });
bd.voos.createIndex({ "aeroportoOrigem._id": 1, dataHoraPartida: 1 }, { name: "ix_voos_origem_partida" });
bd.voos.createIndex({ "aeroportoDestino._id": 1, dataHoraPartida: 1 }, { name: "ix_voos_destino_partida" });
bd.voos.createIndex({ "companhia._id": 1 }, { name: "ix_voos_companhia" });
bd.solicitacoes_viagem.createIndex({ "usuario.idUsuario": 1, dataCriacao: 1 }, { name: "ix_sol_usuario_data" });
bd.solicitacoes_viagem.createIndex({ statusSolicitacao: 1, dataCriacao: 1 }, { name: "ix_sol_status_data" });
bd.solicitacoes_viagem.createIndex({ "voosSolicitados.voo._id": 1 }, { name: "ix_sol_voo" });
bd.solicitacoes_viagem.createIndex({ "destinoPrincipal._id": 1 }, { name: "ix_sol_destino" });
print("Indices criados/verificados.");

// ---------------------------------------------------------------------------
// 3) DADOS INICIAIS (idempotente: so insere se o _id ainda nao existe)
// ---------------------------------------------------------------------------

function inserirSeNaoExiste(colecao, doc) {
  var resto = {};
  Object.keys(doc).forEach(function (k) { if (k !== "_id") { resto[k] = doc[k]; } });
  bd.getCollection(colecao).updateOne({ _id: doc._id }, { $setOnInsert: resto }, { upsert: true });
}

var agora = new Date();

// Usuarios. Senhas gravadas como BCrypt (salt individual), igual ao SenhaService da aplicacao.
//   admin@brasiltravel.com   / Admin123
//   demais clientes          / Cliente123
var usuarios = [
  { _id: NumberLong(1), nome: "Administrador BrasilTravel", email: "admin@brasiltravel.com", senhaHash: "$2a$10$O3TJoC8GMpz5/p2QsAOlu.YgWyOB3pvD8CNq/T2l/GQd2BwipN2Uu", cpf: "000.000.000-00", telefone: "(47) 3433-0000", tipoUsuario: "ADMIN", dataCadastro: agora, ativo: true },
  { _id: NumberLong(2), nome: "Cliente Demonstração", email: "cliente@brasiltravel.com", senhaHash: "$2a$10$i8Y/MLFfumvKsPBZEDY/eORlM9hA/ljBP1bAjTfVUbmhIDutEXP22", cpf: "111.111.111-11", telefone: "(47) 99999-1111", tipoUsuario: "CLIENTE", dataCadastro: agora, ativo: true },
  { _id: NumberLong(3), nome: "Mariana Oliveira", email: "mariana@brasiltravel.com", senhaHash: "$2a$10$UWwjTSsbp/XSmvD.e1HY1.z5xns78eEEvfYGCRasCUMt6.fbN9wAS", cpf: "222.222.222-22", telefone: "(11) 98888-2222", tipoUsuario: "CLIENTE", dataCadastro: agora, ativo: true },
  { _id: NumberLong(4), nome: "Rafael Souza", email: "rafael@brasiltravel.com", senhaHash: "$2a$10$/RhOv5CkxY3lbc6o9JXW3uwMcWjpmN44JhrvHBY6nsHsVjuuKjkJa", cpf: "333.333.333-33", telefone: "(21) 97777-3333", tipoUsuario: "CLIENTE", dataCadastro: agora, ativo: true },
  { _id: NumberLong(5), nome: "Camila Ferreira", email: "camila@brasiltravel.com", senhaHash: "$2a$10$152Z9kOG9bupkIpn3vhDduaH7nhXT.bMZWpF8Z9yu4kNjIOu52fdK", cpf: "444.444.444-44", telefone: "(41) 96666-4444", tipoUsuario: "CLIENTE", dataCadastro: agora, ativo: true },
  { _id: NumberLong(6), nome: "Bruno Almeida", email: "bruno@brasiltravel.com", senhaHash: "$2a$10$tAxwvWUFQKFOpPM5BOJwBuizAv.TGlHJyLW8pxYIZqLOiIC8CX2L6", cpf: "555.555.555-55", telefone: "(31) 95555-5555", tipoUsuario: "CLIENTE", dataCadastro: agora, ativo: true },
  { _id: NumberLong(7), nome: "Fernanda Costa", email: "fernanda@brasiltravel.com", senhaHash: "$2a$10$mqZ/msp8qkrDBLAYz93BIeDxMDpscf/IumK.bgNjXb3M8KjZhRelu", cpf: "666.666.666-66", telefone: "(81) 94444-6666", tipoUsuario: "CLIENTE", dataCadastro: agora, ativo: true },
  { _id: NumberLong(8), nome: "Lucas Martins", email: "lucas@brasiltravel.com", senhaHash: "$2a$10$H.tpX93C0LGHpx9SARBUHO86OTwHY5HyRy5jmA5gOVmADxJDGTVFe", cpf: "777.777.777-77", telefone: "(85) 93333-7777", tipoUsuario: "CLIENTE", dataCadastro: agora, ativo: true },
  { _id: NumberLong(9), nome: "Patrícia Lima", email: "patricia@brasiltravel.com", senhaHash: "$2a$10$Mo76t6IhyXBHDWViVhRzAuPTfkdwTt7gXc6MJtjWlxfAdVKGLevnu", cpf: "888.888.888-88", telefone: "(62) 92222-8888", tipoUsuario: "CLIENTE", dataCadastro: agora, ativo: true }
];
usuarios.forEach(function (u) { inserirSeNaoExiste("usuarios", u); });

var destinos = [
  { _id: NumberLong(1), cidade: "Joinville", estado: "SC", descricao: "Origem regional para conexões nacionais pelo Sul e Sudeste.", ativo: true },
  { _id: NumberLong(2), cidade: "São Paulo", estado: "SP", descricao: "Principal centro de conexões aéreas do país.", ativo: true },
  { _id: NumberLong(3), cidade: "Rio de Janeiro", estado: "RJ", descricao: "Destino nacional de lazer, eventos e negócios.", ativo: true },
  { _id: NumberLong(4), cidade: "Salvador", estado: "BA", descricao: "Destino do Nordeste com forte demanda turística.", ativo: true },
  { _id: NumberLong(5), cidade: "Foz do Iguaçu", estado: "PR", descricao: "Destino de natureza, lazer e fronteira internacional.", ativo: true },
  { _id: NumberLong(6), cidade: "Brasília", estado: "DF", descricao: "Destino frequente para negócios e compromissos institucionais.", ativo: true },
  { _id: NumberLong(7), cidade: "Recife", estado: "PE", descricao: "Destino corporativo e turístico do Nordeste.", ativo: true },
  { _id: NumberLong(8), cidade: "Fortaleza", estado: "CE", descricao: "Destino de lazer com alta procura em temporada.", ativo: true },
  { _id: NumberLong(9), cidade: "Curitiba", estado: "PR", descricao: "Destino regional para negócios e conexões no Sul.", ativo: true },
  { _id: NumberLong(10), cidade: "Belo Horizonte", estado: "MG", descricao: "Destino empresarial e cultural do Sudeste.", ativo: true },
  { _id: NumberLong(11), cidade: "Porto Alegre", estado: "RS", descricao: "Destino estratégico no Sul do Brasil.", ativo: true },
  { _id: NumberLong(12), cidade: "Manaus", estado: "AM", descricao: "Destino da região Norte com procura turística e empresarial.", ativo: true },
  { _id: NumberLong(13), cidade: "Goiânia", estado: "GO", descricao: "Destino do Centro-Oeste com fluxo comercial constante.", ativo: true },
  { _id: NumberLong(14), cidade: "Natal", estado: "RN", descricao: "Destino de lazer do Nordeste com procura sazonal.", ativo: true }
];
destinos.forEach(function (d) { inserirSeNaoExiste("destinos", d); });

var companhias = [
  { _id: NumberLong(1), nome: "Azul Linhas Aéreas", codigoIata: "AD", site: "https://www.voeazul.com.br", telefone: "0800 887 1118", ativo: true },
  { _id: NumberLong(2), nome: "GOL Linhas Aéreas", codigoIata: "G3", site: "https://www.voegol.com.br", telefone: "0300 115 2121", ativo: true },
  { _id: NumberLong(3), nome: "LATAM Airlines Brasil", codigoIata: "LA", site: "https://www.latamairlines.com", telefone: "0300 570 5700", ativo: true },
  { _id: NumberLong(4), nome: "BrasilTravel Connect", codigoIata: "BT", site: "https://www.brasiltravel.com.br", telefone: "(47) 3433-0000", ativo: true }
];
companhias.forEach(function (c) { inserirSeNaoExiste("companhias_aereas", c); });

// Aeroportos: o destino (cidade) e EMBUTIDO em cada documento.
function destinoPorId(id) {
  return destinos[id - 1];   // ids de 1 a N, na mesma ordem do vetor
}
var aeroportos = [
  { _id: NumberLong(1), destino: destinoPorId(1), codigoIata: "JOI", nome: "Aeroporto de Joinville", endereco: "Joinville - SC", ativo: true },
  { _id: NumberLong(2), destino: destinoPorId(2), codigoIata: "GRU", nome: "Aeroporto Internacional de Guarulhos", endereco: "Guarulhos - SP", ativo: true },
  { _id: NumberLong(3), destino: destinoPorId(2), codigoIata: "CGH", nome: "Aeroporto de Congonhas", endereco: "São Paulo - SP", ativo: true },
  { _id: NumberLong(4), destino: destinoPorId(3), codigoIata: "GIG", nome: "Aeroporto Internacional do Galeão", endereco: "Rio de Janeiro - RJ", ativo: true },
  { _id: NumberLong(5), destino: destinoPorId(3), codigoIata: "SDU", nome: "Aeroporto Santos Dumont", endereco: "Rio de Janeiro - RJ", ativo: true },
  { _id: NumberLong(6), destino: destinoPorId(4), codigoIata: "SSA", nome: "Aeroporto Internacional de Salvador", endereco: "Salvador - BA", ativo: true },
  { _id: NumberLong(7), destino: destinoPorId(5), codigoIata: "IGU", nome: "Aeroporto Internacional de Foz do Iguaçu", endereco: "Foz do Iguaçu - PR", ativo: true },
  { _id: NumberLong(8), destino: destinoPorId(6), codigoIata: "BSB", nome: "Aeroporto Internacional de Brasília", endereco: "Brasília - DF", ativo: true },
  { _id: NumberLong(9), destino: destinoPorId(7), codigoIata: "REC", nome: "Aeroporto Internacional do Recife", endereco: "Recife - PE", ativo: true },
  { _id: NumberLong(10), destino: destinoPorId(8), codigoIata: "FOR", nome: "Aeroporto Internacional de Fortaleza", endereco: "Fortaleza - CE", ativo: true },
  { _id: NumberLong(11), destino: destinoPorId(9), codigoIata: "CWB", nome: "Aeroporto Internacional Afonso Pena", endereco: "Curitiba - PR", ativo: true },
  { _id: NumberLong(12), destino: destinoPorId(10), codigoIata: "CNF", nome: "Aeroporto Internacional de Confins", endereco: "Confins - MG", ativo: true },
  { _id: NumberLong(13), destino: destinoPorId(11), codigoIata: "POA", nome: "Aeroporto Internacional Salgado Filho", endereco: "Porto Alegre - RS", ativo: true },
  { _id: NumberLong(14), destino: destinoPorId(12), codigoIata: "MAO", nome: "Aeroporto Internacional Eduardo Gomes", endereco: "Manaus - AM", ativo: true },
  { _id: NumberLong(15), destino: destinoPorId(13), codigoIata: "GYN", nome: "Aeroporto de Goiânia", endereco: "Goiânia - GO", ativo: true },
  { _id: NumberLong(16), destino: destinoPorId(14), codigoIata: "NAT", nome: "Aeroporto Internacional de Natal", endereco: "São Gonçalo do Amarante - RN", ativo: true }
];
aeroportos.forEach(function (a) { inserirSeNaoExiste("aeroportos", a); });

// Contadores: proximo identificador = seq + 1. Nao regride se ja estiver mais adiante.
function garantirContador(nome, minimo) {
  bd.contadores.updateOne({ _id: nome }, { $max: { seq: NumberLong(minimo) } }, { upsert: true });
}
garantirContador("usuarios", 9);
garantirContador("destinos", 14);
garantirContador("companhias_aereas", 4);
garantirContador("aeroportos", 16);
garantirContador("voos", 0);
garantirContador("solicitacoes_viagem", 0);

print("Banco 'brasiltravel' pronto. Colecoes: " + bd.getCollectionNames().join(", "));
