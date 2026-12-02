package br.com.brasiltravel.brasiltravel.config;

import br.com.brasiltravel.brasiltravel.model.Aeroporto;
import br.com.brasiltravel.brasiltravel.model.CompanhiaAerea;
import br.com.brasiltravel.brasiltravel.model.Destino;
import br.com.brasiltravel.brasiltravel.model.SolicitacaoViagem;
import br.com.brasiltravel.brasiltravel.model.Usuario;
import br.com.brasiltravel.brasiltravel.model.Voo;
import br.com.brasiltravel.brasiltravel.service.SequenciaService;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertCallback;
import org.springframework.stereotype.Component;

/**
 * Executado pelo Spring Data antes de gravar qualquer documento raiz. Faz duas coisas que no
 * modelo relacional eram feitas pelo banco/JPA:
 *  1) atribui o identificador sequencial (antes: IDENTITY);
 *  2) aplica valores padrao (antes: @PrePersist).
 */
@Component
public class EntidadeCallback implements BeforeConvertCallback<Object> {

    private final SequenciaService sequenciaService;

    public EntidadeCallback(SequenciaService sequenciaService) {
        this.sequenciaService = sequenciaService;
    }

    @Override
    public Object onBeforeConvert(Object entidade, String colecao) {
        if (entidade instanceof Usuario usuario) {
            if (usuario.getIdUsuario() == null) {
                usuario.setIdUsuario(sequenciaService.proximo("usuarios"));
            }
            usuario.prePersist();
        } else if (entidade instanceof Destino destino) {
            if (destino.getIdDestino() == null) {
                destino.setIdDestino(sequenciaService.proximo("destinos"));
            }
        } else if (entidade instanceof Aeroporto aeroporto) {
            if (aeroporto.getIdAeroporto() == null) {
                aeroporto.setIdAeroporto(sequenciaService.proximo("aeroportos"));
            }
        } else if (entidade instanceof CompanhiaAerea companhia) {
            if (companhia.getIdCompanhia() == null) {
                companhia.setIdCompanhia(sequenciaService.proximo("companhias_aereas"));
            }
        } else if (entidade instanceof Voo voo) {
            if (voo.getIdVoo() == null) {
                voo.setIdVoo(sequenciaService.proximo("voos"));
            }
        } else if (entidade instanceof SolicitacaoViagem solicitacao) {
            if (solicitacao.getIdSolicitacao() == null) {
                solicitacao.setIdSolicitacao(sequenciaService.proximo("solicitacoes_viagem"));
            }
            solicitacao.prePersist();
        }
        return entidade;
    }
}
