package br.com.brasiltravel.brasiltravel;

import br.com.brasiltravel.brasiltravel.dto.NovaSolicitacaoForm;
import br.com.brasiltravel.brasiltravel.model.Voo;
import br.com.brasiltravel.brasiltravel.model.enums.StatusSolicitacao;
import br.com.brasiltravel.brasiltravel.repository.*;
import br.com.brasiltravel.brasiltravel.service.*;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

// Banco exclusivo de testes; nao altera a base usada pelo site.
@SpringBootTest(properties = {
        "spring.data.mongodb.uri=mongodb://localhost:27017/brasiltravel_teste?replicaSet=rs0&directConnection=true",
        "app.dados-exemplo.recriar=true"
})
class BrasiltravelApplicationTests {
    @Autowired VooRepository voos;
    @Autowired UsuarioRepository usuarios;
    @Autowired SolicitacaoViagemService solicitacoes;
    @Autowired RelatorioMongoService relatorios;
    @Autowired SenhaService senhas;

    @Test
    void reservaCancelamentoEReativacao() {
        var cliente = usuarios.findByEmailIgnoreCase("cliente@brasiltravel.com").orElseThrow();
        List<Voo> malha = voos.findByAtivoTrueOrderByDataHoraPartidaAsc();
        Voo ida = malha.stream().filter(v -> !v.getAeroportoOrigem().getDestino().getIdDestino().equals(v.getAeroportoDestino().getDestino().getIdDestino())).findFirst().orElseThrow();
        Voo volta = malha.stream().filter(v -> v.getAeroportoOrigem().getIdAeroporto().equals(ida.getAeroportoDestino().getIdAeroporto())
                && v.getAeroportoDestino().getIdAeroporto().equals(ida.getAeroportoOrigem().getIdAeroporto())
                && v.getDataHoraPartida().toLocalDate().isAfter(ida.getDataHoraPartida().toLocalDate())).findFirst().orElseThrow();
        var form = new NovaSolicitacaoForm();
        form.setIdAeroportoPartida(ida.getAeroportoOrigem().getIdAeroporto());
        form.setIdDestinoPrincipal(ida.getAeroportoDestino().getDestino().getIdDestino());
        form.setIdVooIda(ida.getIdVoo());
        form.setDataIda(ida.getDataHoraPartida().toLocalDate());
        form.setDataVolta(volta.getDataHoraPartida().toLocalDate());
        form.setQtdPassageiros(2);
        assertThrows(IllegalArgumentException.class, () -> solicitacoes.criarSolicitacao(cliente, form));
        form.setIdVooVolta(volta.getIdVoo());
        int vagasIda = ida.getVagasDisponiveis(), vagasVolta = volta.getVagasDisponiveis();
        var criada = solicitacoes.criarSolicitacao(cliente, form);
        assertEquals(2, criada.getVoosSolicitados().size());
        assertEquals(vagasIda - 2, vagas(ida));
        assertEquals(vagasVolta - 2, vagas(volta));
        solicitacoes.cancelarPeloCliente(criada.getIdSolicitacao(), cliente);
        assertEquals(vagasIda, vagas(ida));
        assertEquals(vagasVolta, vagas(volta));
        assertThrows(IllegalArgumentException.class, () -> solicitacoes.cancelarPeloCliente(criada.getIdSolicitacao(), cliente));
        assertThrows(IllegalArgumentException.class, () -> solicitacoes.alterarStatusAdmin(criada.getIdSolicitacao(), StatusSolicitacao.CONFIRMADA));
        assertEquals(vagasIda, vagas(ida));
        assertEquals(vagasVolta, vagas(volta));
    }
    private int vagas(Voo v) { return voos.findById(v.getIdVoo()).orElseThrow().getVagasDisponiveis(); }

    @Test
    void agregacoesNativasEHash() {
        LocalDate inicio = LocalDate.of(2026,1,1), fim = LocalDate.of(2026,9,27);
        var c = relatorios.consultar("companhia", inicio, fim, null, List.of(), List.of(), StatusSolicitacao.FINALIZADA, false);
        var o = relatorios.consultar("ocupacao", inicio, fim, null, List.of(), List.of(), StatusSolicitacao.FINALIZADA, false);
        var d = relatorios.consultar("destino", inicio, fim, null, List.of(), List.of(), StatusSolicitacao.FINALIZADA, true);
        assertFalse(c.isEmpty()); assertFalse(o.isEmpty()); assertFalse(d.isEmpty());
        c.forEach(x -> assertTrue(relatorios.companhia(x).getQuantidadePassageiros() > 0));
        o.forEach(x -> assertTrue(relatorios.ocupacao(x).getTaxaOcupacao().doubleValue() <= 100));
        d.forEach(x -> assertTrue(relatorios.destino(x).getQuantidadeSolicitacoes() > 0));
        assertEquals(960, voos.findByAtivoTrueOrderByDataHoraPartidaAsc().size());
        String hash = senhas.gerarHash("Teste123");
        assertTrue(senhas.conferirSenha("Teste123", hash));
        assertFalse(senhas.conferirSenha("Teste123", "Teste123"));
    }
}
