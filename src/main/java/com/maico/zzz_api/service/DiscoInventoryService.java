package com.maico.zzz_api.service;

import com.maico.zzz_api.model.Agente;
import com.maico.zzz_api.model.Disco;
import com.maico.zzz_api.repository.AgenteRepository;
import com.maico.zzz_api.repository.DiscoRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Deriva quais Discos estão "disponíveis" para um Agente sem exigir nenhum campo de
 * dono em Disco: um Disco só é considerado indisponível se estiver atualmente
 * equipado (disco1..disco6) em OUTRO Agente.
 */
@Service
public class DiscoInventoryService {

    private final DiscoRepository discoRepo;
    private final AgenteRepository agenteRepo;

    public DiscoInventoryService(DiscoRepository discoRepo, AgenteRepository agenteRepo) {
        this.discoRepo = discoRepo;
        this.agenteRepo = agenteRepo;
    }

    public List<Disco> listarDisponiveisParaPosicao(Agente agenteAlvo, Integer posicao) {
        Map<Long, Long> discoIdParaAgenteId = mapearDiscosEquipados();

        return discoRepo.findByPosicao(posicao).stream()
                .filter(disco -> {
                    Long agenteIdDono = discoIdParaAgenteId.get(disco.getId());
                    return agenteIdDono == null || agenteIdDono.equals(agenteAlvo.getId());
                })
                .collect(Collectors.toList());
    }

    private Map<Long, Long> mapearDiscosEquipados() {
        Map<Long, Long> discoIdParaAgenteId = new HashMap<>();
        for (Agente agente : agenteRepo.findAll()) {
            registrarSeEquipado(discoIdParaAgenteId, agente.getDisco1(), agente.getId());
            registrarSeEquipado(discoIdParaAgenteId, agente.getDisco2(), agente.getId());
            registrarSeEquipado(discoIdParaAgenteId, agente.getDisco3(), agente.getId());
            registrarSeEquipado(discoIdParaAgenteId, agente.getDisco4(), agente.getId());
            registrarSeEquipado(discoIdParaAgenteId, agente.getDisco5(), agente.getId());
            registrarSeEquipado(discoIdParaAgenteId, agente.getDisco6(), agente.getId());
        }
        return discoIdParaAgenteId;
    }

    private void registrarSeEquipado(Map<Long, Long> mapa, Disco disco, Long agenteId) {
        if (disco != null) {
            mapa.put(disco.getId(), agenteId);
        }
    }
}
