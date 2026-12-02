package br.com.brasiltravel.brasiltravel.controller;

import br.com.brasiltravel.brasiltravel.dto.RelatorioCompanhiaDTO;
import br.com.brasiltravel.brasiltravel.dto.RelatorioDestinoDTO;
import br.com.brasiltravel.brasiltravel.dto.RelatorioOcupacaoDTO;
import br.com.brasiltravel.brasiltravel.model.enums.StatusSolicitacao;
import br.com.brasiltravel.brasiltravel.repository.AeroportoRepository;
import br.com.brasiltravel.brasiltravel.repository.CompanhiaAereaRepository;
import br.com.brasiltravel.brasiltravel.service.RelatorioMongoService;
import br.com.brasiltravel.brasiltravel.service.SessaoService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminRelatorioController {

    private final SessaoService sessaoService;
    private final RelatorioMongoService relatorioMongoService;
    private final CompanhiaAereaRepository companhiaAereaRepository;
    private final AeroportoRepository aeroportoRepository;

    private static final DateTimeFormatter DATA_HORA_CSV = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final LocalDate INICIO_PADRAO = LocalDate.of(2026, 1, 1);
    private static final LocalDate FIM_PADRAO = LocalDate.of(2026, 9, 27);

    public AdminRelatorioController(SessaoService sessaoService,
                                    RelatorioMongoService relatorioMongoService,
                                    CompanhiaAereaRepository companhiaAereaRepository,
                                    AeroportoRepository aeroportoRepository) {
        this.sessaoService = sessaoService;
        this.relatorioMongoService = relatorioMongoService;
        this.companhiaAereaRepository = companhiaAereaRepository;
        this.aeroportoRepository = aeroportoRepository;
    }

    @GetMapping("/admin/relatorios")
    public String relatorios(HttpSession session,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             @RequestParam(required = false) String tipo,
                             @RequestParam(required = false) String gerar,
                             @RequestParam(required = false) Boolean agruparMes,
                             @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate inicio,
                             @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fim,
                             @RequestParam(required = false) Long idCompanhia,
                             @RequestParam(required = false) List<Long> idOrigens,
                             @RequestParam(required = false) List<Long> idDestinosAeroporto,
                             @RequestParam(required = false) StatusSolicitacao status) {
        String acesso = validarAdmin(session, redirectAttributes);
        if (acesso != null) {
            return acesso;
        }

        inicio = inicio == null ? INICIO_PADRAO : inicio;
        fim = fim == null ? FIM_PADRAO : fim;
        status = status == null ? StatusSolicitacao.FINALIZADA : status;
        idOrigens = normalizarLista(idOrigens);
        idDestinosAeroporto = normalizarLista(idDestinosAeroporto);

        boolean separarPorMes = Boolean.TRUE.equals(agruparMes);
        boolean gerado = tipo != null && !tipo.isBlank() && gerar != null;
        adicionarFiltros(model, tipo, inicio, fim, idCompanhia, idOrigens, idDestinosAeroporto, status, separarPorMes, gerado);

        if (gerado) {
            ResultadoRelatorio resultado = consultar(tipo, inicio, fim, idCompanhia, idOrigens, idDestinosAeroporto, status, separarPorMes);
            model.addAttribute("porCompanhia", resultado.porCompanhia());
            model.addAttribute("porOcupacao", resultado.porOcupacao());
            model.addAttribute("porDestino", resultado.porDestino());
        }

        return "admin/relatorios/index";
    }

    @GetMapping("/admin/relatorios/csv")
    public ResponseEntity<byte[]> csv(HttpSession session,
                                      RedirectAttributes redirectAttributes,
                                      @RequestParam String tipo,
                                      @RequestParam(required = false) Boolean agruparMes,
                                      @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate inicio,
                                      @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fim,
                                      @RequestParam(required = false) Long idCompanhia,
                                      @RequestParam(required = false) List<Long> idOrigens,
                                      @RequestParam(required = false) List<Long> idDestinosAeroporto,
                                      @RequestParam(required = false) StatusSolicitacao status) {
        String acesso = validarAdmin(session, redirectAttributes);
        if (acesso != null) {
            return ResponseEntity.status(302).build();
        }

        status = status == null ? StatusSolicitacao.FINALIZADA : status;
        ResultadoRelatorio resultado = consultar(tipo, inicio, fim, idCompanhia, normalizarLista(idOrigens), normalizarLista(idDestinosAeroporto), status, Boolean.TRUE.equals(agruparMes));
        String csv = gerarCsv(tipo, resultado, Boolean.TRUE.equals(agruparMes));
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment().filename(nomeArquivoCsv(tipo)).build());

        return ResponseEntity.ok().headers(headers).body(bytes);
    }

    private void adicionarFiltros(Model model,
                                  String tipo,
                                  LocalDate inicio,
                                  LocalDate fim,
                                  Long idCompanhia,
                                  List<Long> idOrigens,
                                  List<Long> idDestinosAeroporto,
                                  StatusSolicitacao status,
                                  boolean agruparMes,
                                  boolean gerado) {
        model.addAttribute("tipo", tipo);
        model.addAttribute("gerado", gerado);
        model.addAttribute("agruparMes", agruparMes);
        model.addAttribute("inicio", inicio);
        model.addAttribute("fim", fim);
        model.addAttribute("idCompanhia", idCompanhia);
        model.addAttribute("idOrigens", idOrigens);
        model.addAttribute("idDestinosAeroporto", idDestinosAeroporto);
        model.addAttribute("statusSelecionado", status);
        model.addAttribute("statusOpcoes", StatusSolicitacao.values());
        model.addAttribute("companhias", companhiaAereaRepository.findAllByOrderByNomeAsc());
        model.addAttribute("aeroportos", aeroportoRepository.findAllByOrderByCodigoIataAsc());
    }

    private ResultadoRelatorio consultar(String tipo,
                                         LocalDate inicio,
                                         LocalDate fim,
                                         Long idCompanhia,
                                         List<Long> idOrigens,
                                         List<Long> idDestinosAeroporto,
                                         StatusSolicitacao status,
                                         boolean agruparMes) {
        var linhas = relatorioMongoService.consultar(tipo, inicio, fim, idCompanhia, idOrigens, idDestinosAeroporto, status, agruparMes);
        return new ResultadoRelatorio(
                "companhia".equals(tipo) ? linhas.stream().map(relatorioMongoService::companhia).toList() : List.of(),
                "ocupacao".equals(tipo) ? linhas.stream().map(relatorioMongoService::ocupacao).toList() : List.of(),
                "destino".equals(tipo) ? linhas.stream().map(relatorioMongoService::destino).toList() : List.of());
    }

    private String gerarCsv(String tipo, ResultadoRelatorio resultado, boolean agruparMes) {
        StringBuilder sb = new StringBuilder();
        if ("companhia".equals(tipo)) {
            sb.append(colunaPeriodo(agruparMes)).append("Companhia;Solicitacoes;Passageiros;Receita total;Preco medio\n");
            for (RelatorioCompanhiaDTO r : resultado.porCompanhia()) {
                appendPeriodo(sb, agruparMes, r.getPeriodo());
                sb.append(csv(r.getCompanhia())).append(';')
                        .append(r.getQuantidadeSolicitacoes()).append(';')
                        .append(r.getQuantidadePassageiros()).append(';')
                        .append(moeda(r.getReceitaTotal())).append(';')
                        .append(moeda(r.getPrecoMedio())).append('\n');
            }
        } else if ("ocupacao".equals(tipo)) {
            sb.append(colunaPeriodo(agruparMes)).append("Voo;Companhia;Origem;Destino;Data do voo;Classe;Capacidade total;Passageiros reservados;Vagas disponiveis;Taxa ocupacao;Receita total\n");
            for (RelatorioOcupacaoDTO r : resultado.porOcupacao()) {
                appendPeriodo(sb, agruparMes, r.getPeriodo());
                sb.append(csv(r.getNumeroVoo())).append(';')
                        .append(csv(r.getCompanhia())).append(';')
                        .append(csv(r.getOrigem())).append(';')
                        .append(csv(r.getDestino())).append(';')
                        .append(csv(r.getDataHoraPartida() == null ? "" : r.getDataHoraPartida().format(DATA_HORA_CSV))).append(';')
                        .append(csv(r.getClasse())).append(';')
                        .append(r.getCapacidadeTotal()).append(';')
                        .append(r.getPassageirosReservados()).append(';')
                        .append(r.getVagasDisponiveis()).append(';')
                        .append(moeda(r.getTaxaOcupacao())).append("%;")
                        .append(moeda(r.getReceitaTotal())).append('\n');
            }
        } else if ("destino".equals(tipo)) {
            sb.append(colunaPeriodo(agruparMes)).append("Destino;Solicitacoes;Passageiros;Receita total;Ticket medio\n");
            for (RelatorioDestinoDTO r : resultado.porDestino()) {
                appendPeriodo(sb, agruparMes, r.getPeriodo());
                sb.append(csv(r.getDestino())).append(';')
                        .append(r.getQuantidadeSolicitacoes()).append(';')
                        .append(r.getQuantidadePassageiros()).append(';')
                        .append(moeda(r.getReceitaTotal())).append(';')
                        .append(moeda(r.getTicketMedio())).append('\n');
            }
        }
        return sb.toString();
    }

    private String nomeArquivoCsv(String tipo) {
        if ("companhia".equals(tipo)) {
            return "relatorio-viagens-por-companhia.csv";
        }
        if ("ocupacao".equals(tipo)) {
            return "relatorio-ocupacao-disponibilidade-voos.csv";
        }
        if ("destino".equals(tipo)) {
            return "relatorio-demanda-por-destino.csv";
        }
        return "relatorio-brasiltravel.csv";
    }

    private List<Long> normalizarLista(List<Long> valores) {
        if (valores == null) {
            return new ArrayList<>();
        }
        return valores.stream().filter(v -> v != null && v > 0).collect(Collectors.toList());
    }

    private boolean contem(List<Long> ids, Long id) {
        return ids == null || ids.isEmpty() || ids.contains(id);
    }

    private String colunaPeriodo(boolean agruparMes) {
        return agruparMes ? "Periodo;" : "";
    }

    private void appendPeriodo(StringBuilder sb, boolean agruparMes, String periodo) {
        if (agruparMes) {
            sb.append(csv(periodo)).append(';');
        }
    }

    private String csv(String valor) {
        if (valor == null) {
            return "";
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }

    private String moeda(BigDecimal valor) {
        return valor == null ? "0,00" : valor.setScale(2, RoundingMode.HALF_UP).toString().replace('.', ',');
    }

    private String validarAdmin(HttpSession session, RedirectAttributes redirectAttributes) {
        if (!sessaoService.estaLogado(session)) {
            redirectAttributes.addFlashAttribute("erro", "Faça login como administrador.");
            return "redirect:/login";
        }
        if (!sessaoService.ehAdmin(session)) {
            redirectAttributes.addFlashAttribute("erro", "Acesso permitido apenas para administradores.");
            return "redirect:/cliente/perfil";
        }
        return null;
    }

    private record ResultadoRelatorio(
            List<RelatorioCompanhiaDTO> porCompanhia,
            List<RelatorioOcupacaoDTO> porOcupacao,
            List<RelatorioDestinoDTO> porDestino
    ) {}

}
