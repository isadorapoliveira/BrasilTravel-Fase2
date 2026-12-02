package br.com.brasiltravel.brasiltravel.service;

import br.com.brasiltravel.brasiltravel.dto.*;
import br.com.brasiltravel.brasiltravel.model.enums.StatusSolicitacao;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.stereotype.Service;

/** Executa os pipelines no servidor MongoDB; Java apenas converte os resultados em DTOs. */
@Service
public class RelatorioMongoService {
    private final MongoTemplate mongo;
    private final Document pipelines;

    public RelatorioMongoService(MongoTemplate mongo) throws IOException {
        this.mongo = mongo;
        try (var in = new ClassPathResource("mongodb/relatorios.json").getInputStream()) {
            this.pipelines = Document.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    public List<Document> consultar(String tipo, LocalDate inicio, LocalDate fim, Long companhia,
            List<Long> origens, List<Long> destinos, StatusSolicitacao status, boolean mes) {
        if (tipo == null || !pipelines.containsKey(tipo) || fim.isBefore(inicio)) return List.of();
        List<AggregationOperation> ops = new ArrayList<>();
        Document datas = new Document("$gte", Date.from(inicio.atStartOfDay().toInstant(ZoneOffset.UTC)))
                .append("$lt", Date.from(fim.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)));
        adicionar(ops, new Document("$match", new Document("statusSolicitacao", status.name()).append("dataCriacao", datas)));
        adicionar(ops, new Document("$unwind", "$voosSolicitados"));
        Document filtros = new Document();
        if (companhia != null) filtros.append("voosSolicitados.voo.companhia._id", companhia);
        if (origens != null && !origens.isEmpty()) filtros.append("voosSolicitados.voo.aeroportoOrigem._id", new Document("$in", origens));
        if (destinos != null && !destinos.isEmpty()) filtros.append("voosSolicitados.voo.aeroportoDestino._id", new Document("$in", destinos));
        if (!filtros.isEmpty()) adicionar(ops, new Document("$match", filtros));
        Object periodo = mes ? new Document("$dateToString", new Document("format", "%Y-%m").append("date", "$dataCriacao").append("timezone", "UTC")) : "Geral";
        adicionar(ops, new Document("$set", new Document("periodo", periodo)));
        for (Document etapa : pipelines.getList(tipo, Document.class)) adicionar(ops, etapa);
        return mongo.aggregate(Aggregation.newAggregation(ops), "solicitacoes_viagem", Document.class).getMappedResults();
    }

    private static void adicionar(List<AggregationOperation> ops, Document etapa) {
        // Campos BSON explicitos (inclusive _id embutido), sem remapeamento de propriedades Java.
        ops.add(context -> etapa);
    }

    private static String periodo(Document d) {
        String p = d.getString("periodo");
        return "Geral".equals(p) ? p : p.substring(5) + "/" + p.substring(0, 4);
    }
    private static long inteiro(Document d, String campo) { return ((Number)d.get(campo)).longValue(); }
    private static BigDecimal dinheiro(Document d, String campo) {
        Object valor = d.get(campo);
        BigDecimal n = valor instanceof Decimal128 dec ? dec.bigDecimalValue() : valor == null ? BigDecimal.ZERO : new BigDecimal(valor.toString());
        return n.setScale(2, RoundingMode.HALF_UP);
    }
    public RelatorioCompanhiaDTO companhia(Document d) {
        return new RelatorioCompanhiaDTO(periodo(d), d.getString("companhia"), inteiro(d,"solicitacoes"), inteiro(d,"passageiros"), dinheiro(d,"receitaTotal"), dinheiro(d,"precoMedio"));
    }
    public RelatorioDestinoDTO destino(Document d) {
        return new RelatorioDestinoDTO(periodo(d), d.getString("destino"), inteiro(d,"solicitacoes"), inteiro(d,"passageiros"), dinheiro(d,"receitaTotal"), dinheiro(d,"ticketMedio"));
    }
    public RelatorioOcupacaoDTO ocupacao(Document d) {
        return new RelatorioOcupacaoDTO(periodo(d), d.getString("numeroVoo"), d.getString("companhia"), d.getString("origem"), d.getString("destino"),
                LocalDateTime.ofInstant(d.getDate("partida").toInstant(), ZoneOffset.UTC), d.getString("classe"),
                Math.toIntExact(inteiro(d,"capacidadeTotal")), inteiro(d,"passageirosReservados"), Math.toIntExact(inteiro(d,"vagasDisponiveis")), dinheiro(d,"taxaOcupacao"), dinheiro(d,"receitaTotal"));
    }
}
