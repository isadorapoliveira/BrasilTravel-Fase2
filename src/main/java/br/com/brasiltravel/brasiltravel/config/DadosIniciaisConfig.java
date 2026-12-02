package br.com.brasiltravel.brasiltravel.config;

import br.com.brasiltravel.brasiltravel.model.Aeroporto;
import br.com.brasiltravel.brasiltravel.model.CompanhiaAerea;
import br.com.brasiltravel.brasiltravel.model.Destino;
import br.com.brasiltravel.brasiltravel.model.SolicitacaoViagem;
import br.com.brasiltravel.brasiltravel.model.SolicitacaoVoo;
import br.com.brasiltravel.brasiltravel.model.Usuario;
import br.com.brasiltravel.brasiltravel.model.UsuarioResumo;
import br.com.brasiltravel.brasiltravel.model.Voo;
import br.com.brasiltravel.brasiltravel.model.enums.ClasseVoo;
import br.com.brasiltravel.brasiltravel.model.enums.StatusSolicitacao;
import br.com.brasiltravel.brasiltravel.model.enums.TipoUsuario;
import br.com.brasiltravel.brasiltravel.repository.AeroportoRepository;
import br.com.brasiltravel.brasiltravel.repository.CompanhiaAereaRepository;
import br.com.brasiltravel.brasiltravel.repository.DestinoRepository;
import br.com.brasiltravel.brasiltravel.repository.SolicitacaoViagemRepository;
import br.com.brasiltravel.brasiltravel.repository.UsuarioRepository;
import br.com.brasiltravel.brasiltravel.repository.VooRepository;
import br.com.brasiltravel.brasiltravel.service.SenhaService;
import br.com.brasiltravel.brasiltravel.service.SequenciaService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class DadosIniciaisConfig implements CommandLineRunner {

    private static final LocalDate DATA_REFERENCIA = LocalDate.of(2026, 9, 27);
    private static final LocalDate INICIO_HISTORICO = LocalDate.of(2026, 1, 1);
    private static final LocalDate FIM_HISTORICO = DATA_REFERENCIA;

    private final UsuarioRepository usuarioRepository;
    private final DestinoRepository destinoRepository;
    private final AeroportoRepository aeroportoRepository;
    private final CompanhiaAereaRepository companhiaAereaRepository;
    private final VooRepository vooRepository;
    private final SolicitacaoViagemRepository solicitacaoViagemRepository;
    private final SenhaService senhaService;
    private final SequenciaService sequenciaService;

    private int sequencialVoo = 1;

    @Value("${app.dados-exemplo.recriar:false}")
    private boolean recriarDadosExemplo;

    public DadosIniciaisConfig(UsuarioRepository usuarioRepository,
                               DestinoRepository destinoRepository,
                               AeroportoRepository aeroportoRepository,
                               CompanhiaAereaRepository companhiaAereaRepository,
                               VooRepository vooRepository,
                               SolicitacaoViagemRepository solicitacaoViagemRepository,
                               SenhaService senhaService,
                               SequenciaService sequenciaService) {
        this.usuarioRepository = usuarioRepository;
        this.destinoRepository = destinoRepository;
        this.aeroportoRepository = aeroportoRepository;
        this.companhiaAereaRepository = companhiaAereaRepository;
        this.vooRepository = vooRepository;
        this.solicitacaoViagemRepository = solicitacaoViagemRepository;
        this.senhaService = senhaService;
        this.sequenciaService = sequenciaService;
    }

    @Override
    public void run(String... args) {
        Usuario admin = buscarOuCriarUsuario("Administrador BrasilTravel", "admin@brasiltravel.com", "Admin123", "000.000.000-00", "(47) 3433-0000", TipoUsuario.ADMIN);

        Usuario[] clientes = new Usuario[] {
                buscarOuCriarUsuario("Cliente Demonstração", "cliente@brasiltravel.com", "Cliente123", "111.111.111-11", "(47) 99999-1111", TipoUsuario.CLIENTE),
                buscarOuCriarUsuario("Mariana Oliveira", "mariana@brasiltravel.com", "Cliente123", "222.222.222-22", "(11) 98888-2222", TipoUsuario.CLIENTE),
                buscarOuCriarUsuario("Rafael Souza", "rafael@brasiltravel.com", "Cliente123", "333.333.333-33", "(21) 97777-3333", TipoUsuario.CLIENTE),
                buscarOuCriarUsuario("Camila Ferreira", "camila@brasiltravel.com", "Cliente123", "444.444.444-44", "(41) 96666-4444", TipoUsuario.CLIENTE),
                buscarOuCriarUsuario("Bruno Almeida", "bruno@brasiltravel.com", "Cliente123", "555.555.555-55", "(31) 95555-5555", TipoUsuario.CLIENTE),
                buscarOuCriarUsuario("Fernanda Costa", "fernanda@brasiltravel.com", "Cliente123", "666.666.666-66", "(81) 94444-6666", TipoUsuario.CLIENTE),
                buscarOuCriarUsuario("Lucas Martins", "lucas@brasiltravel.com", "Cliente123", "777.777.777-77", "(85) 93333-7777", TipoUsuario.CLIENTE),
                buscarOuCriarUsuario("Patrícia Lima", "patricia@brasiltravel.com", "Cliente123", "888.888.888-88", "(62) 92222-8888", TipoUsuario.CLIENTE)
        };

        if (!recriarDadosExemplo && vooRepository.count() > 0) {
            return;
        }

        limparDadosComerciais();
        sequencialVoo = 1;

        Destino joinville = destino("Joinville", "SC", "Origem regional para conexões nacionais pelo Sul e Sudeste.");
        Destino saoPaulo = destino("São Paulo", "SP", "Principal centro de conexões aéreas do país.");
        Destino rio = destino("Rio de Janeiro", "RJ", "Destino nacional de lazer, eventos e negócios.");
        Destino salvador = destino("Salvador", "BA", "Destino do Nordeste com forte demanda turística.");
        Destino foz = destino("Foz do Iguaçu", "PR", "Destino de natureza, lazer e fronteira internacional.");
        Destino brasilia = destino("Brasília", "DF", "Destino frequente para negócios e compromissos institucionais.");
        Destino recife = destino("Recife", "PE", "Destino corporativo e turístico do Nordeste.");
        Destino fortaleza = destino("Fortaleza", "CE", "Destino de lazer com alta procura em temporada.");
        Destino curitiba = destino("Curitiba", "PR", "Destino regional para negócios e conexões no Sul.");
        Destino beloHorizonte = destino("Belo Horizonte", "MG", "Destino empresarial e cultural do Sudeste.");
        Destino portoAlegre = destino("Porto Alegre", "RS", "Destino estratégico no Sul do Brasil.");
        Destino manaus = destino("Manaus", "AM", "Destino da região Norte com procura turística e empresarial.");
        Destino goiania = destino("Goiânia", "GO", "Destino do Centro-Oeste com fluxo comercial constante.");
        Destino natal = destino("Natal", "RN", "Destino de lazer do Nordeste com procura sazonal.");

        Aeroporto[] aeroportos = new Aeroporto[] {
                aeroporto(joinville, "JOI", "Aeroporto de Joinville", "Joinville - SC"),
                aeroporto(saoPaulo, "GRU", "Aeroporto Internacional de Guarulhos", "Guarulhos - SP"),
                aeroporto(saoPaulo, "CGH", "Aeroporto de Congonhas", "São Paulo - SP"),
                aeroporto(rio, "GIG", "Aeroporto Internacional do Galeão", "Rio de Janeiro - RJ"),
                aeroporto(rio, "SDU", "Aeroporto Santos Dumont", "Rio de Janeiro - RJ"),
                aeroporto(salvador, "SSA", "Aeroporto Internacional de Salvador", "Salvador - BA"),
                aeroporto(foz, "IGU", "Aeroporto Internacional de Foz do Iguaçu", "Foz do Iguaçu - PR"),
                aeroporto(brasilia, "BSB", "Aeroporto Internacional de Brasília", "Brasília - DF"),
                aeroporto(recife, "REC", "Aeroporto Internacional do Recife", "Recife - PE"),
                aeroporto(fortaleza, "FOR", "Aeroporto Internacional de Fortaleza", "Fortaleza - CE"),
                aeroporto(curitiba, "CWB", "Aeroporto Internacional Afonso Pena", "Curitiba - PR"),
                aeroporto(beloHorizonte, "CNF", "Aeroporto Internacional de Confins", "Confins - MG"),
                aeroporto(portoAlegre, "POA", "Aeroporto Internacional Salgado Filho", "Porto Alegre - RS"),
                aeroporto(manaus, "MAO", "Aeroporto Internacional Eduardo Gomes", "Manaus - AM"),
                aeroporto(goiania, "GYN", "Aeroporto de Goiânia", "Goiânia - GO"),
                aeroporto(natal, "NAT", "Aeroporto Internacional de Natal", "São Gonçalo do Amarante - RN")
        };

        CompanhiaAerea[] companhias = new CompanhiaAerea[] {
                companhia("Azul Linhas Aéreas", "AD", "https://www.voeazul.com.br", "0800 887 1118"),
                companhia("GOL Linhas Aéreas", "G3", "https://www.voegol.com.br", "0300 115 2121"),
                companhia("LATAM Airlines Brasil", "LA", "https://www.latamairlines.com", "0300 570 5700"),
                companhia("BrasilTravel Connect", "BT", "https://www.brasiltravel.com.br", "(47) 3433-0000")
        };

        List<Voo> voosHistoricos = gerarMalhaAerea(aeroportos, companhias, INICIO_HISTORICO, FIM_HISTORICO, 7, false);
        List<Voo> voosFuturos = gerarMalhaAereaFuturaCompleta(aeroportos, companhias);
        gerarSolicitacoesDemonstracao(clientes, voosHistoricos);

        System.out.println("Dados comerciais BrasilTravel carregados. Admin: " + admin.getEmail()
                + " | Voos históricos: " + voosHistoricos.size()
                + " | Voos futuros: " + voosFuturos.size());
    }

    private List<Voo> gerarMalhaAerea(Aeroporto[] aeroportos, CompanhiaAerea[] companhias, LocalDate inicio, LocalDate fim, int intervaloDias, boolean ativo) {
        List<Voo> voos = new ArrayList<>();
        for (LocalDate data = inicio; !data.isAfter(fim); data = data.plusDays(intervaloDias)) {
            for (int[] rota : rotasComerciais()) {
                voos.add(criarVooDaRota(aeroportos, companhias, data, rota[0], rota[1], ativo));
            }
        }
        // Insercao em lote (insertAll): evita milhares de idas e voltas ao banco.
        return vooRepository.saveAll(voos);
    }

    private List<Voo> gerarMalhaAereaFuturaCompleta(Aeroporto[] aeroportos, CompanhiaAerea[] companhias) {
        // Malha futura de demonstração:
        // - mantém a janela previamente combinada: 27/09/2026 a 27/10/2026;
        // - cria todas as combinações aeroporto origem -> aeroporto destino;
        // - usa quatro datas dentro da janela para manter volume controlado e garantir ida + volta posterior.
        List<Voo> voos = new ArrayList<>();
        LocalDate[] datasFuturas = new LocalDate[] {
                DATA_REFERENCIA,
                DATA_REFERENCIA.plusDays(10),
                DATA_REFERENCIA.plusDays(20),
                DATA_REFERENCIA.plusDays(30)
        };

        for (LocalDate data : datasFuturas) {
            for (int origem = 0; origem < aeroportos.length; origem++) {
                for (int destino = 0; destino < aeroportos.length; destino++) {
                    if (origem == destino) {
                        continue;
                    }
                    voos.add(criarVooDaRota(aeroportos, companhias, data, origem, destino, true));
                }
            }
        }
        return vooRepository.saveAll(voos);
    }

    private Voo criarVooDaRota(Aeroporto[] aeroportos, CompanhiaAerea[] companhias, LocalDate data, int i, int j, boolean ativo) {
        CompanhiaAerea companhia = companhias[Math.floorMod(i * 31 + j * 7 + data.getDayOfYear(), companhias.length)];
        int hora = 6 + Math.floorMod(i * 2 + j + data.getDayOfMonth(), 13);
        int minuto = Math.floorMod(i + j + data.getDayOfMonth(), 2) * 30;
        int duracaoHoras = 1 + Math.abs(i - j) % 4;
        int duracaoMinutos = Math.floorMod(i + j, 3) * 15;
        BigDecimal preco = BigDecimal.valueOf(260 + (Math.abs(i - j) * 52L) + (data.getMonthValue() * 14L) + (ativo ? 45L : 0L));
        ClasseVoo classe = (sequencialVoo % 8 == 0) ? ClasseVoo.EXECUTIVA : ClasseVoo.ECONOMICA;
        // Capacidade operacional exibida pelo site: representa a cota comercial
        // disponível para a agência, não a capacidade física total da aeronave.
        int capacidadeTotal = (classe == ClasseVoo.EXECUTIVA)
                ? 6 + Math.floorMod(i + j + data.getDayOfYear(), 3)
                : 8 + Math.floorMod(i * 3 + j * 5 + data.getDayOfYear(), 7);
        int vagas = capacidadeTotal;
        String numero = companhia.getCodigoIata() + String.format("%05d", sequencialVoo);

        Voo vooCriado = voo(companhia, aeroportos[i], aeroportos[j], numero,
                data.atTime(hora, minuto),
                data.atTime(hora, minuto).plusHours(duracaoHoras).plusMinutes(duracaoMinutos),
                preco.toString(), capacidadeTotal, vagas, classe, ativo);
        sequencialVoo++;
        return vooCriado;
    }

    private int[][] rotasComerciais() {
        // Malha demonstrativa controlada: mantém muitos voos para filtros e relatórios,
        // mas evita milhares de inserts no deploy gratuito. Os índices seguem o vetor de aeroportos.
        return new int[][] {
                {0, 1}, {1, 0},     // JOI <-> GRU
                {0, 10}, {10, 0},   // JOI <-> CWB
                {1, 3}, {3, 1},     // GRU <-> GIG
                {1, 5}, {5, 1},     // GRU <-> SSA
                {1, 7}, {7, 1},     // GRU <-> BSB
                {2, 4}, {4, 2},     // CGH <-> SDU
                {3, 11}, {11, 3},   // GIG <-> CNF
                {5, 8}, {8, 5},     // SSA <-> REC
                {6, 10}, {10, 6},   // IGU <-> CWB
                {7, 13}, {13, 7},   // BSB <-> MAO
                {7, 14}, {14, 7},   // BSB <-> GYN
                {8, 9}, {9, 8},     // REC <-> FOR
                {9, 15}, {15, 9},   // FOR <-> NAT
                {12, 10}, {10, 12}  // POA <-> CWB
        };
    }

    private void gerarSolicitacoesDemonstracao(Usuario[] clientes, List<Voo> voosHistoricos) {
        int criadas = 0;
        for (LocalDate data = INICIO_HISTORICO; !data.isAfter(FIM_HISTORICO.minusDays(6)); data = data.plusDays(7)) {
            final LocalDate dataAtual = data;
            List<Voo> voosDoDia = voosHistoricos.stream()
                    .filter(v -> v.getDataHoraPartida().toLocalDate().equals(dataAtual))
                    .toList();
            if (voosDoDia.isEmpty()) {
                continue;
            }

            for (int n = 0; n < 4; n++) {
                Voo ida = voosDoDia.get(Math.floorMod(data.getDayOfYear() * 13 + n * 29 + criadas * 7, voosDoDia.size()));
                Voo volta = encontrarVolta(voosHistoricos, ida);
                if (volta == null) {
                    continue;
                }

                Usuario cliente = clientes[criadas % clientes.length];
                int passageiros = 2 + Math.floorMod(criadas, 4);
                StatusSolicitacao st = statusDemonstracao(criadas);
                LocalDateTime criacao = data.minusDays(1).atTime(8 + Math.floorMod(n, 9), Math.floorMod(n * 10, 60));
                if (criacao.toLocalDate().isBefore(INICIO_HISTORICO)) {
                    criacao = INICIO_HISTORICO.atTime(9 + n, 0);
                }
                if (criacao.toLocalDate().isAfter(FIM_HISTORICO)) {
                    continue;
                }

                if (st != StatusSolicitacao.CANCELADA) {
                    passageiros = Math.min(passageiros, Math.min(ida.getVagasDisponiveis(), volta.getVagasDisponiveis()));
                    if (passageiros < 1) continue;
                }
                String observacoes = "Solicitação comercial de demonstração " + (criadas + 1) + ".";
                solicitacao(cliente, ida.getAeroportoDestino().getDestino(), ida.getDataHoraPartida().toLocalDate(), volta.getDataHoraPartida().toLocalDate(), st, observacoes, ida, volta, passageiros, criacao);
                criadas++;
            }
        }
    }

    private StatusSolicitacao statusDemonstracao(int indice) {
        int faixa = Math.floorMod(indice, 10);
        if (faixa <= 4) {
            return StatusSolicitacao.FINALIZADA;
        }
        if (faixa == 5) {
            return StatusSolicitacao.CONFIRMADA;
        }
        if (faixa == 6) {
            return StatusSolicitacao.CANCELADA;
        }
        if (faixa == 7) {
            return StatusSolicitacao.EM_ATENDIMENTO;
        }
        if (faixa == 8) {
            return StatusSolicitacao.PENDENTE_CLIENTE;
        }
        return StatusSolicitacao.AGUARDANDO_ATENDIMENTO;
    }

    private Voo encontrarVolta(List<Voo> voos, Voo ida) {
        return voos.stream()
                .filter(v -> v.getAeroportoOrigem().getIdAeroporto().equals(ida.getAeroportoDestino().getIdAeroporto()))
                .filter(v -> v.getAeroportoDestino().getIdAeroporto().equals(ida.getAeroportoOrigem().getIdAeroporto()))
                .filter(v -> v.getDataHoraPartida().isAfter(ida.getDataHoraPartida().plusDays(2)))
                .findFirst()
                .orElse(null);
    }

    private Usuario buscarOuCriarUsuario(String nome, String email, String senha, String cpf, String telefone, TipoUsuario tipo) {
        return usuarioRepository.findByEmailIgnoreCase(email).orElseGet(() -> usuarioRepository.save(new Usuario(
                nome,
                email,
                senhaService.gerarHash(senha),
                cpf,
                telefone,
                tipo
        )));
    }

    private void limparDadosComerciais() {
        // Os voos solicitados ficam embutidos em solicitacoes_viagem, entao ha uma colecao a menos para limpar.
        solicitacaoViagemRepository.deleteAll();
        vooRepository.deleteAll();
        aeroportoRepository.deleteAll();
        companhiaAereaRepository.deleteAll();
        destinoRepository.deleteAll();
        // Zera os contadores para que os ids de demonstracao recomecem em 1 (os usuarios sao preservados).
        sequenciaService.reiniciar("solicitacoes_viagem", "voos", "aeroportos", "companhias_aereas", "destinos");
    }

    private Destino destino(String cidade, String estado, String descricao) {
        return destinoRepository.save(new Destino(cidade, estado, descricao, true));
    }

    private Aeroporto aeroporto(Destino destino, String codigo, String nome, String endereco) {
        return aeroportoRepository.save(new Aeroporto(destino, codigo, nome, endereco, true));
    }

    private CompanhiaAerea companhia(String nome, String codigo, String site, String telefone) {
        return companhiaAereaRepository.save(new CompanhiaAerea(nome, codigo, site, telefone, true));
    }

    private Voo voo(CompanhiaAerea companhia, Aeroporto origem, Aeroporto destino, String numero, LocalDateTime partida, LocalDateTime chegada, String preco, int capacidadeTotal, int vagas, ClasseVoo classe, boolean ativo) {
        return new Voo(
                companhia,
                origem,
                destino,
                numero,
                partida,
                chegada,
                new BigDecimal(preco),
                capacidadeTotal,
                vagas,
                classe,
                ativo
        );
    }

    private void solicitacao(Usuario usuario, Destino destino, LocalDate dataIda, LocalDate dataVolta, StatusSolicitacao status, String observacoes, Voo ida, Voo volta, int passageiros, LocalDateTime dataCriacao) {
        if (status != StatusSolicitacao.CANCELADA) {
            ida.setVagasDisponiveis(ida.getVagasDisponiveis() - passageiros);
            vooRepository.save(ida);
            if (volta != null) {
                volta.setVagasDisponiveis(volta.getVagasDisponiveis() - passageiros);
                vooRepository.save(volta);
            }
        }
        BigDecimal totalIda = ida.getPrecoBase().multiply(BigDecimal.valueOf(passageiros));
        BigDecimal total = totalIda;
        SolicitacaoViagem solicitacao = new SolicitacaoViagem(UsuarioResumo.de(usuario), destino, dataIda, dataVolta, status, BigDecimal.ZERO, observacoes);
        solicitacao.setDataCriacao(dataCriacao);
        solicitacao.adicionarVoo(new SolicitacaoVoo(ida, passageiros, 1, ida.getPrecoBase(), totalIda));
        if (volta != null) {
            BigDecimal totalVolta = volta.getPrecoBase().multiply(BigDecimal.valueOf(passageiros));
            total = total.add(totalVolta);
            solicitacao.adicionarVoo(new SolicitacaoVoo(volta, passageiros, 2, volta.getPrecoBase(), totalVolta));
        }
        solicitacao.setValorTotal(total);
        solicitacaoViagemRepository.save(solicitacao);
    }
}
