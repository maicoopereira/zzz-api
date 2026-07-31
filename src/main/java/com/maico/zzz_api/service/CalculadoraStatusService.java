package com.maico.zzz_api.service;

import com.maico.zzz_api.dto.CalculoAgenteDTO;
import com.maico.zzz_api.dto.DanoEsperadoDTO;
import com.maico.zzz_api.dto.StatusAgregadoDTO;
import com.maico.zzz_api.model.Agente;
import com.maico.zzz_api.model.AgenteBaseStatus;
import com.maico.zzz_api.model.ConjuntoDisco;
import com.maico.zzz_api.model.Disco;
import com.maico.zzz_api.model.HabilidadeMultiplicador;
import com.maico.zzz_api.repository.AgenteBaseStatusRepository;
import com.maico.zzz_api.repository.HabilidadeMultiplicadorRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CalculadoraStatusService {

    private final AgenteBaseStatusRepository baseStatusRepo;
    private final HabilidadeMultiplicadorRepository habMultiRepo;
    private final EquipamentoStatsService equipamentoStatsService;

    @Value("${zzz.combate.fator-mitigacao-defesa-padrao}")
    private double fatorMitigacaoDefesaPadrao;

    public CalculadoraStatusService(AgenteBaseStatusRepository b, HabilidadeMultiplicadorRepository h, EquipamentoStatsService e) {
        this.baseStatusRepo = b;
        this.habMultiRepo = h;
        this.equipamentoStatsService = e;
    }

    public CalculoAgenteDTO calcularStatusFinal(Agente agente) {
        return calcularStatusFinal(agente, 0.0);
    }

    /**
     * Igual a calcularStatusFinal(Agente), mas soma bonusDanoElementalExtra ao bônus
     * elemental do equipamento antes de calcular o dano — usado pela sinergia de
     * equipe (ressonância elemental) para entrar corretamente na fórmula em vez de
     * multiplicar o resultado final por fora.
     */
    public CalculoAgenteDTO calcularStatusFinal(Agente agente, double bonusDanoElementalExtra) {
        CalculoAgenteDTO dto = new CalculoAgenteDTO();
        dto.setNome(agente.getNome());
        dto.setNivelAtual(agente.getNivel());

        Map<String, Double> multiplicadores = buscarMultiplicadoresHabilidades(agente);
        dto.setMultiplicadoresDano(multiplicadores);

        // 1. Aplicando o PV, Base Attack e Base DEF com base no Nível
        Optional<AgenteBaseStatus> statusBaseOpt = baseStatusRepo.findByNomeAgenteAndNivel(agente.getNome(), agente.getNivel());

        if (statusBaseOpt.isPresent()) {
            AgenteBaseStatus base = statusBaseOpt.get();
            dto.setPvBase(base.getPvBase());
            dto.setAtqBase(base.getAtqBase());
            dto.setDefBase(base.getDefBase());

            // Lógica do Motor
            int atqMotor = (agente.getMotorW() != null) ? agente.getMotorW().getAtaqueBase() : 0;
            dto.setAtqMotor(atqMotor);
            dto.setAtqTotal(base.getAtqBase() + atqMotor);

            // 2. Dano esperado real, considerando os Discos/Motor-W atualmente equipados
            Map<String, ConjuntoDisco> dicionarioConjuntos = equipamentoStatsService.carregarDicionarioConjuntos();
            StatusAgregadoDTO statusAgregado = equipamentoStatsService.agregar(discosEquipadosDe(agente), agente.getMotorW(), dicionarioConjuntos);
            statusAgregado.setBonusDanoElemental(statusAgregado.getBonusDanoElemental() + bonusDanoElementalExtra);
            dto.setDanoEsperadoPorHabilidade(calcularDanoPorHabilidade(agente, base, statusAgregado, multiplicadores));
        }

        return dto;
    }

    /**
     * Calcula o pacote completo de dano esperado (ATQ final, fator crítico e dano por
     * habilidade) para um Agente dado um StatusAgregadoDTO de equipamento já calculado.
     * Usado tanto pelo cálculo do build atual quanto pelo otimizador de Discos, que passa
     * o StatusAgregadoDTO da combinação vencedora encontrada na busca.
     */
    public DanoEsperadoDTO calcularDanoEsperado(Agente agente, StatusAgregadoDTO statusAgregado) {
        AgenteBaseStatus base = baseStatusRepo.findByNomeAgenteAndNivel(agente.getNome(), agente.getNivel())
                .orElseThrow(() -> new IllegalStateException(
                        "Status base não cadastrado para " + agente.getNome() + " nível " + agente.getNivel()));

        Map<String, Double> multiplicadores = buscarMultiplicadoresHabilidades(agente);

        DanoEsperadoDTO dto = new DanoEsperadoDTO();
        dto.setNome(agente.getNome());
        dto.setNivelAtual(agente.getNivel());
        dto.setAtqFinal(calcularAtqFinal(base.getAtqBase(), statusAgregado));
        dto.setFatorCritico(calcularFatorCritico(agente, statusAgregado));
        dto.setDanoEsperadoPorHabilidade(calcularDanoPorHabilidade(agente, base, statusAgregado, multiplicadores));
        return dto;
    }

    /**
     * ATQ_final = (AtqBase + AtqFlatEquip) × (1 + AtqPercentEquip / 100)
     * Pura, sem acesso a banco — segura para ser chamada dentro de um loop de busca.
     */
    public double calcularAtqFinal(Integer atqBase, StatusAgregadoDTO statusAgregado) {
        return (atqBase + statusAgregado.getAtqFlat()) * (1 + statusAgregado.getAtqPercent() / 100.0);
    }

    /**
     * FatorCritico = 1 + (min(TaxaCriticaTotal, 100) / 100) × (DanoCriticoTotal / 100)
     * Pura, sem acesso a banco — segura para ser chamada dentro de um loop de busca.
     */
    public double calcularFatorCritico(Agente agente, StatusAgregadoDTO statusAgregado) {
        double taxaCriticaTotal = nullToZero(agente.getTaxaCritica()) + statusAgregado.getTaxaCritica();
        double danoCriticoTotal = nullToZero(agente.getDanoCritico()) + statusAgregado.getDanoCritico();
        return 1 + (Math.min(taxaCriticaTotal, 100) / 100.0) * (danoCriticoTotal / 100.0);
    }

    private Map<String, Double> calcularDanoPorHabilidade(Agente agente, AgenteBaseStatus base, StatusAgregadoDTO statusAgregado, Map<String, Double> multiplicadoresDano) {
        double atqFinal = calcularAtqFinal(base.getAtqBase(), statusAgregado);
        double fatorCritico = calcularFatorCritico(agente, statusAgregado);
        double bonusDanoElementalTotal = nullToZero(agente.getBonusDanoElemental()) + statusAgregado.getBonusDanoElemental();

        Map<String, Double> resultado = new HashMap<>();
        for (Map.Entry<String, Double> entry : multiplicadoresDano.entrySet()) {
            double dano = atqFinal
                    * (entry.getValue() / 100.0)
                    * fatorCritico
                    * (1 + bonusDanoElementalTotal / 100.0)
                    * fatorMitigacaoDefesaPadrao;
            resultado.put(entry.getKey(), dano);
        }
        return resultado;
    }

    private Map<String, Double> buscarMultiplicadoresHabilidades(Agente agente) {
        Map<String, Double> multiplicadores = new HashMap<>();
        if (agente.getHabilidades() == null) {
            return multiplicadores;
        }

        // Ataque Básico
        buscarMultiplicador(agente.getNome(), "Ataque Basico", agente.getHabilidades().getAtaqueBasico())
            .ifPresent(m -> multiplicadores.put("Ataque Basico", m));

        // Esquiva
        buscarMultiplicador(agente.getNome(), "Esquiva", agente.getHabilidades().getEsquiva())
            .ifPresent(m -> multiplicadores.put("Esquiva", m));

        // Ataque de Assistência
        buscarMultiplicador(agente.getNome(), "Ataque de Assistencia", agente.getHabilidades().getAtaqueAssistencia())
            .ifPresent(m -> multiplicadores.put("Ataque de Assistencia", m));

        // Especial
        buscarMultiplicador(agente.getNome(), "Ataque Especial", agente.getHabilidades().getAtaqueEspecial())
            .ifPresent(m -> multiplicadores.put("Ataque Especial", m));

        // Cadeia
        buscarMultiplicador(agente.getNome(), "Ataque em Cadeia", agente.getHabilidades().getAtaqueCadeia())
            .ifPresent(m -> multiplicadores.put("Ataque em Cadeia", m));

        return multiplicadores;
    }

    private Optional<Double> buscarMultiplicador(String agente, String tipo, Integer nivel) {
        if (nivel == null) return Optional.empty();
        return habMultiRepo.findByNomeAgenteAndTipoHabilidadeAndNivel(agente, tipo, nivel)
                .map(HabilidadeMultiplicador::getMultiplicadorDanoPorcento);
    }

    private List<Disco> discosEquipadosDe(Agente agente) {
        return Arrays.asList(agente.getDisco1(), agente.getDisco2(), agente.getDisco3(),
                agente.getDisco4(), agente.getDisco5(), agente.getDisco6());
    }

    private double nullToZero(Double valor) {
        return valor == null ? 0 : valor;
    }
}
