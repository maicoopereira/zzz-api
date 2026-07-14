package com.maico.zzz_api.service;

import com.maico.zzz_api.dto.ComboDiscosDTO;
import com.maico.zzz_api.dto.DanoEsperadoDTO;
import com.maico.zzz_api.dto.StatusAgregadoDTO;
import com.maico.zzz_api.model.Agente;
import com.maico.zzz_api.model.AgenteBaseStatus;
import com.maico.zzz_api.model.ConjuntoDisco;
import com.maico.zzz_api.model.Disco;
import com.maico.zzz_api.repository.AgenteBaseStatusRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Busca, por força bruta, a combinação de 6 Discos (um por posição 1-6, dentre os
 * disponíveis no inventário do jogador) que maximiza o dano esperado de uma habilidade
 * alvo. Sem heurística de poda: garante achar o ótimo real, viável para o tamanho de
 * inventário de um único jogador (ver zzz.otimizador.max-discos-por-slot).
 */
@Service
public class OtimizadorDiscoService {

    private static final String HABILIDADE_ALVO_PADRAO = "Ataque Basico";

    private final DiscoInventoryService discoInventoryService;
    private final EquipamentoStatsService equipamentoStatsService;
    private final AgenteBaseStatusRepository baseStatusRepo;
    private final CalculadoraStatusService calculadoraStatusService;

    @Value("${zzz.otimizador.max-discos-por-slot}")
    private int maxDiscosPorSlot;

    public OtimizadorDiscoService(DiscoInventoryService discoInventoryService,
                                   EquipamentoStatsService equipamentoStatsService,
                                   AgenteBaseStatusRepository baseStatusRepo,
                                   CalculadoraStatusService calculadoraStatusService) {
        this.discoInventoryService = discoInventoryService;
        this.equipamentoStatsService = equipamentoStatsService;
        this.baseStatusRepo = baseStatusRepo;
        this.calculadoraStatusService = calculadoraStatusService;
    }

    public ComboDiscosDTO otimizar(Agente agente, String habilidadeAlvoParam) {
        String habilidadeAlvo = (habilidadeAlvoParam == null || habilidadeAlvoParam.isBlank())
                ? HABILIDADE_ALVO_PADRAO : habilidadeAlvoParam;

        AgenteBaseStatus base = baseStatusRepo.findByNomeAgenteAndNivel(agente.getNome(), agente.getNivel())
                .orElseThrow(() -> new IllegalStateException(
                        "Status base não cadastrado para " + agente.getNome() + " nível " + agente.getNivel()));

        List<List<Disco>> discosPorSlot = new ArrayList<>();
        for (int posicao = 1; posicao <= 6; posicao++) {
            List<Disco> disponiveis = discoInventoryService.listarDisponiveisParaPosicao(agente, posicao);
            if (disponiveis.isEmpty()) {
                throw new IllegalStateException("Nenhum Disco disponível na posição " + posicao + " para otimizar.");
            }
            if (disponiveis.size() > maxDiscosPorSlot) {
                throw new IllegalStateException("Posição " + posicao + " tem " + disponiveis.size()
                        + " Discos disponíveis, acima do limite de " + maxDiscosPorSlot + " (zzz.otimizador.max-discos-por-slot).");
            }
            discosPorSlot.add(disponiveis);
        }

        Map<String, ConjuntoDisco> dicionarioConjuntos = equipamentoStatsService.carregarDicionarioConjuntos();

        Disco[] melhorCombo = null;
        double melhorScore = -1;

        for (Disco d1 : discosPorSlot.get(0)) {
            for (Disco d2 : discosPorSlot.get(1)) {
                for (Disco d3 : discosPorSlot.get(2)) {
                    for (Disco d4 : discosPorSlot.get(3)) {
                        for (Disco d5 : discosPorSlot.get(4)) {
                            for (Disco d6 : discosPorSlot.get(5)) {
                                List<Disco> combo = List.of(d1, d2, d3, d4, d5, d6);
                                StatusAgregadoDTO statusAgregado = equipamentoStatsService.agregar(combo, agente.getMotorW(), dicionarioConjuntos);
                                double score = calcularScoreRanking(agente, base, statusAgregado);
                                if (score > melhorScore) {
                                    melhorScore = score;
                                    melhorCombo = combo.toArray(new Disco[0]);
                                }
                            }
                        }
                    }
                }
            }
        }

        StatusAgregadoDTO statusAgregadoVencedor = equipamentoStatsService.agregar(List.of(melhorCombo), agente.getMotorW(), dicionarioConjuntos);
        DanoEsperadoDTO danoEsperado = calculadoraStatusService.calcularDanoEsperado(agente, statusAgregadoVencedor);

        return montarComboDTO(melhorCombo, danoEsperado, melhorScore, habilidadeAlvo);
    }

    // Nota: a combinação vencedora é a mesma independente da habilidadeAlvo, já que o
    // modelo atual aplica ATQ final/crítico/bônus elemental igualmente a todas as
    // habilidades (só o multiplicador % varia, e é constante por combo). O parâmetro
    // é mantido no contrato da API para deixar explícito o que foi pedido e para
    // permitir que uma fórmula futura habilidade-específica o utilize na busca.

    /**
     * Score proporcional ao dano esperado, sem consultar o dicionário de multiplicadores
     * de habilidade (que é constante para um Agente+habilidade fixos, não muda por combo) —
     * evita acesso a banco dentro do loop de busca.
     */
    private double calcularScoreRanking(Agente agente, AgenteBaseStatus base, StatusAgregadoDTO statusAgregado) {
        double atqFinal = calculadoraStatusService.calcularAtqFinal(base.getAtqBase(), statusAgregado);
        double fatorCritico = calculadoraStatusService.calcularFatorCritico(agente, statusAgregado);
        double bonusDanoElementalTotal = (agente.getBonusDanoElemental() == null ? 0 : agente.getBonusDanoElemental())
                + statusAgregado.getBonusDanoElemental();
        return atqFinal * fatorCritico * (1 + bonusDanoElementalTotal / 100.0);
    }

    private ComboDiscosDTO montarComboDTO(Disco[] combo, DanoEsperadoDTO danoEsperado, double score, String habilidadeAlvo) {
        Map<String, Integer> conjuntosAtivos = new HashMap<>();
        for (Disco disco : combo) {
            if (disco.getNomeConjunto() != null) {
                conjuntosAtivos.merge(disco.getNomeConjunto(), 1, Integer::sum);
            }
        }

        ComboDiscosDTO dto = new ComboDiscosDTO();
        dto.setHabilidadeAlvo(habilidadeAlvo);
        dto.setDiscosEscolhidos(List.of(combo));
        dto.setConjuntosAtivos(conjuntosAtivos);
        dto.setScoreOtimizacao(score);
        dto.setDanoEsperado(danoEsperado);
        return dto;
    }
}
