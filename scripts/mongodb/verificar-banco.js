// Verificacao somente leitura da base de demonstracao.
var bd = db.getSiblingDB("brasiltravel");
var falhas = [];
for (var nome of ["usuarios", "destinos", "aeroportos", "companhias_aereas", "voos", "solicitacoes_viagem", "contadores"]) {
  print(nome + ": " + bd.getCollection(nome).countDocuments());
}
var invalidos = bd.voos.countDocuments({$expr: {$or: [{$lt: ["$vagasDisponiveis", 0]}, {$gt: ["$vagasDisponiveis", "$capacidadeTotal"]}]}});
if (invalidos) falhas.push("Voos com vagas fora dos limites: " + invalidos);
var divergencias = bd.voos.aggregate([
  {$lookup: {from: "solicitacoes_viagem", localField: "_id", foreignField: "voosSolicitados.voo._id", as: "reservas"}},
  {$set: {qtdReservada: {$sum: {$map: {input: {$filter: {input: "$reservas", as: "r", cond: {$ne: ["$$r.statusSolicitacao", "CANCELADA"]}}}, as: "r", in: {$sum: {$map: {input: {$filter: {input: "$$r.voosSolicitados", as: "s", cond: {$eq: ["$$s.voo._id", "$_id"]}}}, as: "s", in: "$$s.qtdPassageiros"}}}}}}}},
  {$match: {$expr: {$gt: ["$qtdReservada", {$subtract: ["$capacidadeTotal", "$vagasDisponiveis"]}]}}},
  {$project: {_id: 1, numeroVoo: 1, qtdReservada: 1, capacidadeTotal: 1, vagasDisponiveis: 1}}
]).toArray();
if (divergencias.length) { printjson(divergencias); falhas.push("Voos com reservas nao descontadas: " + divergencias.length); }
var futuros = bd.voos.aggregate([{$match: {ativo: true}}, {$group: {_id: {$dateToString: {format: "%Y-%m-%d", date: "$dataHoraPartida", timezone: "UTC"}}, rotas: {$addToSet: {origem: "$aeroportoOrigem._id", destino: "$aeroportoDestino._id"}}, total: {$sum: 1}}}, {$project: {total: 1, rotas: {$size: "$rotas"}}}, {$sort: {_id: 1}}]).toArray();
print("Malha ativa por data:"); printjson(futuros);
var decimal = bd.voos.countDocuments({precoBase: {$type: "decimal"}});
if (decimal !== bd.voos.countDocuments()) falhas.push("Precos de voos fora do tipo Decimal128.");
if (falhas.length) { printjson(falhas); quit(1); }
print("OK: limites de vagas, reservas e tipos monetarios conferidos.");
