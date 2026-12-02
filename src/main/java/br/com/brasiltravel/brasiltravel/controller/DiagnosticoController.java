package br.com.brasiltravel.brasiltravel.controller;

import br.com.brasiltravel.brasiltravel.repository.AeroportoRepository;
import br.com.brasiltravel.brasiltravel.repository.CompanhiaAereaRepository;
import br.com.brasiltravel.brasiltravel.repository.DestinoRepository;
import br.com.brasiltravel.brasiltravel.repository.SolicitacaoViagemRepository;
import br.com.brasiltravel.brasiltravel.repository.UsuarioRepository;
import br.com.brasiltravel.brasiltravel.repository.VooRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DiagnosticoController {

    private final UsuarioRepository usuarioRepository;
    private final DestinoRepository destinoRepository;
    private final AeroportoRepository aeroportoRepository;
    private final CompanhiaAereaRepository companhiaAereaRepository;
    private final VooRepository vooRepository;
    private final SolicitacaoViagemRepository solicitacaoViagemRepository;

    public DiagnosticoController(UsuarioRepository usuarioRepository,
                                 DestinoRepository destinoRepository,
                                 AeroportoRepository aeroportoRepository,
                                 CompanhiaAereaRepository companhiaAereaRepository,
                                 VooRepository vooRepository,
                                 SolicitacaoViagemRepository solicitacaoViagemRepository) {
        this.usuarioRepository = usuarioRepository;
        this.destinoRepository = destinoRepository;
        this.aeroportoRepository = aeroportoRepository;
        this.companhiaAereaRepository = companhiaAereaRepository;
        this.vooRepository = vooRepository;
        this.solicitacaoViagemRepository = solicitacaoViagemRepository;
    }

    @GetMapping("/diagnostico")
    public String diagnostico(Model model) {
        model.addAttribute("qtdUsuarios", usuarioRepository.count());
        model.addAttribute("qtdDestinos", destinoRepository.count());
        model.addAttribute("qtdAeroportos", aeroportoRepository.count());
        model.addAttribute("qtdCompanhias", companhiaAereaRepository.count());
        model.addAttribute("qtdVoos", vooRepository.count());
        model.addAttribute("qtdSolicitacoes", solicitacaoViagemRepository.count());
        // Os voos solicitados agora ficam embutidos em cada solicitacao (nao ha mais colecao propria).
        int qtdSolicitacoesVoos = solicitacaoViagemRepository.findAll().stream()
                .mapToInt(s -> s.getVoosSolicitados().size())
                .sum();
        model.addAttribute("qtdSolicitacoesVoos", qtdSolicitacoesVoos);
        model.addAttribute("voos", vooRepository.findByAtivoTrueOrderByDataHoraPartidaAsc());
        return "diagnostico";
    }
}
