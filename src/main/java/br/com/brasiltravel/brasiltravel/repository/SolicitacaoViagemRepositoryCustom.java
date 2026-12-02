package br.com.brasiltravel.brasiltravel.repository;

import br.com.brasiltravel.brasiltravel.model.SolicitacaoViagem;
import br.com.brasiltravel.brasiltravel.model.enums.StatusSolicitacao;
import java.time.LocalDateTime;
import java.util.List;

/** Consultas de solicitacoes com filtros opcionais ou que atravessam o array embutido de voos. */
public interface SolicitacaoViagemRepositoryCustom {

    /** Lista para o admin: filtros opcionais por status e por cliente, mais recentes primeiro. */
    List<SolicitacaoViagem> filtrarAdmin(StatusSolicitacao status, Long idCliente);

    /** Base dos relatorios: solicitacoes criadas no periodo com o status informado (ordem cronologica). */
    List<SolicitacaoViagem> buscarParaRelatorioPeriodoStatus(LocalDateTime inicio, LocalDateTime fim, StatusSolicitacao status);

    /** Quantas solicitacoes referenciam o voo (busca dentro do array voosSolicitados). */
    long contarPorVoo(Long idVoo);
}
