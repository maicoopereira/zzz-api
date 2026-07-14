package com.maico.zzz_api.service;

import com.maico.zzz_api.dto.StatusAgregadoDTO;
import com.maico.zzz_api.model.ConjuntoDisco;
import com.maico.zzz_api.model.Disco;
import com.maico.zzz_api.model.MotorW;
import com.maico.zzz_api.model.SubStatus;
import com.maico.zzz_api.model.TipoStatus;
import com.maico.zzz_api.repository.ConjuntoDiscoRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Agrega as contribuições de Motor-W + Discos (principal, sub-status e bônus de
 * conjunto 2/4 peças) num único StatusAgregadoDTO. Puro (sem acesso a banco) além
 * do carregamento do dicionário de conjuntos, para poder ser chamado em loop de busca.
 */
@Service
public class EquipamentoStatsService {

    private final ConjuntoDiscoRepository conjuntoDiscoRepo;

    public EquipamentoStatsService(ConjuntoDiscoRepository conjuntoDiscoRepo) {
        this.conjuntoDiscoRepo = conjuntoDiscoRepo;
    }

    public Map<String, ConjuntoDisco> carregarDicionarioConjuntos() {
        Map<String, ConjuntoDisco> dicionario = new HashMap<>();
        for (ConjuntoDisco c : conjuntoDiscoRepo.findAll()) {
            dicionario.put(c.getNome(), c);
        }
        return dicionario;
    }

    public StatusAgregadoDTO agregar(List<Disco> discosEquipados, MotorW motorW, Map<String, ConjuntoDisco> dicionarioConjuntos) {
        StatusAgregadoDTO acc = new StatusAgregadoDTO();

        if (motorW != null) {
            acc.setAtqFlat(acc.getAtqFlat() + motorW.getAtaqueBase());
            aplicarContribuicao(acc, motorW.getTipoStatusSecundario(), motorW.getValorStatusSecundario());
        }

        if (discosEquipados != null) {
            for (Disco disco : discosEquipados) {
                if (disco == null) continue;
                aplicarContribuicao(acc, disco.getTipoStatusPrincipal(), disco.getValorStatusPrincipal());
                aplicarSubStatus(acc, disco.getSubStatus1());
                aplicarSubStatus(acc, disco.getSubStatus2());
                aplicarSubStatus(acc, disco.getSubStatus3());
                aplicarSubStatus(acc, disco.getSubStatus4());
            }

            Map<String, Long> pecasPorConjunto = new HashMap<>();
            for (Disco disco : discosEquipados) {
                if (disco == null || disco.getNomeConjunto() == null) continue;
                pecasPorConjunto.merge(disco.getNomeConjunto(), 1L, Long::sum);
            }

            for (Map.Entry<String, Long> entry : pecasPorConjunto.entrySet()) {
                ConjuntoDisco conjunto = dicionarioConjuntos.get(entry.getKey());
                if (conjunto == null) continue;
                long pecas = entry.getValue();
                if (pecas >= 2) {
                    aplicarContribuicao(acc, conjunto.getTipoBonus2Peca(), conjunto.getValorBonus2Peca());
                }
                if (pecas >= 4) {
                    aplicarContribuicao(acc, conjunto.getTipoBonus4Peca(), conjunto.getValorBonus4Peca());
                }
            }
        }

        return acc;
    }

    private void aplicarSubStatus(StatusAgregadoDTO acc, SubStatus subStatus) {
        if (subStatus == null) return;
        aplicarContribuicao(acc, subStatus.getTipo(), subStatus.getValor());
    }

    private void aplicarContribuicao(StatusAgregadoDTO acc, String tipoLabel, Double valor) {
        if (tipoLabel == null || valor == null) return;
        TipoStatus.fromLabel(tipoLabel).ifPresent(tipo -> {
            switch (tipo) {
                case ATQ -> acc.setAtqFlat(acc.getAtqFlat() + valor);
                case ATQ_PERCENTUAL -> acc.setAtqPercent(acc.getAtqPercent() + valor);
                case PV -> acc.setPvFlat(acc.getPvFlat() + valor);
                case PV_PERCENTUAL -> acc.setPvPercent(acc.getPvPercent() + valor);
                case DEF -> acc.setDefFlat(acc.getDefFlat() + valor);
                case DEF_PERCENTUAL -> acc.setDefPercent(acc.getDefPercent() + valor);
                case TAXA_CRITICA -> acc.setTaxaCritica(acc.getTaxaCritica() + valor);
                case DANO_CRITICO -> acc.setDanoCritico(acc.getDanoCritico() + valor);
                case DANO_ELEMENTAL -> acc.setBonusDanoElemental(acc.getBonusDanoElemental() + valor);
                case IMPACTO -> acc.setImpacto(acc.getImpacto() + valor);
                case MAESTRIA_ANOMALIA -> acc.setMaestriaAnomalia(acc.getMaestriaAnomalia() + valor);
                case PROFICIENCIA_ANOMALIA -> acc.setProficienciaAnomalia(acc.getProficienciaAnomalia() + valor);
                case TAXA_PERFURACAO -> acc.setTaxaPerfuracao(acc.getTaxaPerfuracao() + valor);
                case PERFURACAO -> acc.setPerfuracao(acc.getPerfuracao() + valor);
                case RECUPERACAO_ENERGIA -> acc.setRecuperacaoEnergia(acc.getRecuperacaoEnergia() + valor);
            }
        });
    }
}
