/* Execute: docker compose exec -T mongo mongosh --quiet brasiltravel --file /scripts/consultas-exemplo.js
 * Mesmos pipelines JSON usados por RelatorioMongoService. Edite os filtros abaixo.
 */
var bd = db.getSiblingDB("brasiltravel");
var inicio = ISODate("2026-01-01T00:00:00Z");
var fimExclusivo = ISODate("2026-09-28T00:00:00Z");
var status = "FINALIZADA";
var separarMes = false;
var companhia = null; // NumberLong(1), por exemplo
var origens = [];     // [NumberLong(1)]
var destinos = [];
var fs = require("fs");
var arquivo = fs.existsSync("/scripts/relatorios.json") ? "/scripts/relatorios.json" : "scripts/mongodb/relatorios.json";
var pipelines = JSON.parse(fs.readFileSync(arquivo, "utf8"));
function relatorio(tipo) {
  var filtro = {};
  if (companhia !== null) filtro["voosSolicitados.voo.companhia._id"] = companhia;
  if (origens.length) filtro["voosSolicitados.voo.aeroportoOrigem._id"] = {$in: origens};
  if (destinos.length) filtro["voosSolicitados.voo.aeroportoDestino._id"] = {$in: destinos};
  var etapas = [{$match: {statusSolicitacao: status, dataCriacao: {$gte: inicio, $lt: fimExclusivo}}}, {$unwind: "$voosSolicitados"}];
  if (Object.keys(filtro).length) etapas.push({$match: filtro});
  etapas.push({$set: {periodo: separarMes ? {$dateToString: {format: "%Y-%m", date: "$dataCriacao", timezone: "UTC"}} : "Geral"}});
  return bd.solicitacoes_viagem.aggregate(etapas.concat(pipelines[tipo])).toArray();
}
for (var tipo of ["companhia", "ocupacao", "destino"]) {
  print("\n=== " + tipo + " ===");
  printjson(relatorio(tipo));
}

print("\n=== Consultas simples ===");
print("Voos ativos de GRU para GIG a partir de 27/09/2026 (usa o indice ix_voos_origem_partida):");
printjson(bd.voos.find(
  { "aeroportoOrigem._id": bd.aeroportos.findOne({codigoIata:"GRU"})._id, "aeroportoDestino.codigoIata": "GIG", ativo: true,
    dataHoraPartida: { $gte: ISODate("2026-09-27T00:00:00") } },
  { numeroVoo: 1, dataHoraPartida: 1, precoBase: 1, vagasDisponiveis: 1 }
).sort({ dataHoraPartida: 1 }).limit(5).toArray());

print("Solicitacoes do cliente 2 (indice ix_sol_usuario_data):");
printjson(bd.solicitacoes_viagem.find({ "usuario.idUsuario": NumberLong(2) },
  { statusSolicitacao: 1, valorTotal: 1, dataCriacao: 1 }).sort({ dataCriacao: -1 }).limit(5).toArray());

print("Reserva atomica de 2 vagas (so decrementa se ainda houver vagas) - exemplo, nao executado:");
print("  db.voos.updateOne({ _id: NumberLong(1), ativo: true, vagasDisponiveis: { $gte: 2 } }, { $inc: { vagasDisponiveis: -2 } })");
