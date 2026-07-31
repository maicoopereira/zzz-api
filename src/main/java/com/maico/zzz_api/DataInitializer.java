package com.maico.zzz_api;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.maico.zzz_api.model.*;
import com.maico.zzz_api.repository.*;
import com.maico.zzz_api.seed.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Popula o H2 no boot lendo os dicionários e o elenco de exemplo de
 * src/main/resources/data/*.json, em vez de montar as entidades hardcoded em Java.
 * Isso permite editar/ampliar os dados do jogo sem tocar em código.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AgenteRepository agenteRepo;
    private final DiscoRepository discoRepo;
    private final MotorWRepository motorRepo;
    private final AgenteBaseStatusRepository baseStatusRepo;
    private final HabilidadeMultiplicadorRepository habMultiRepo;
    private final ConjuntoDiscoRepository conjuntoDiscoRepo;
    private final ObjectMapper objectMapper;

    public DataInitializer(AgenteRepository a, DiscoRepository d, MotorWRepository m, AgenteBaseStatusRepository bs,
                            HabilidadeMultiplicadorRepository hm, ConjuntoDiscoRepository cd, ObjectMapper objectMapper) {
        this.agenteRepo = a;
        this.discoRepo = d;
        this.motorRepo = m;
        this.baseStatusRepo = bs;
        this.habMultiRepo = hm;
        this.conjuntoDiscoRepo = cd;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws IOException {
        for (SeedAgenteBaseStatus seed : ler("data/agente-base-status.json", new TypeReference<List<SeedAgenteBaseStatus>>() {})) {
            AgenteBaseStatus status = new AgenteBaseStatus();
            status.setNomeAgente(seed.getNomeAgente());
            status.setNivel(seed.getNivel());
            status.setPvBase(seed.getPvBase());
            status.setAtqBase(seed.getAtqBase());
            status.setDefBase(seed.getDefBase());
            baseStatusRepo.save(status);
        }

        for (SeedHabilidadeMultiplicador seed : ler("data/habilidade-multiplicador.json", new TypeReference<List<SeedHabilidadeMultiplicador>>() {})) {
            HabilidadeMultiplicador multiplicador = new HabilidadeMultiplicador();
            multiplicador.setNomeAgente(seed.getNomeAgente());
            multiplicador.setTipoHabilidade(seed.getTipoHabilidade());
            multiplicador.setNivel(seed.getNivel());
            multiplicador.setMultiplicadorDanoPorcento(seed.getMultiplicadorDanoPorcento());
            habMultiRepo.save(multiplicador);
        }

        for (SeedConjuntoDisco seed : ler("data/conjuntos-disco.json", new TypeReference<List<SeedConjuntoDisco>>() {})) {
            ConjuntoDisco conjunto = new ConjuntoDisco();
            conjunto.setNome(seed.getNome());
            conjunto.setTipoBonus2Peca(seed.getTipoBonus2Peca());
            conjunto.setValorBonus2Peca(seed.getValorBonus2Peca());
            conjunto.setDescricao2Peca(seed.getDescricao2Peca());
            conjunto.setTipoBonus4Peca(seed.getTipoBonus4Peca());
            conjunto.setValorBonus4Peca(seed.getValorBonus4Peca());
            conjunto.setDescricao4Peca(seed.getDescricao4Peca());
            conjuntoDiscoRepo.save(conjunto);
        }

        Map<String, MotorW> motoresPorChave = new HashMap<>();
        for (SeedMotorW seed : ler("data/motores-w.json", new TypeReference<List<SeedMotorW>>() {})) {
            MotorW motor = new MotorW();
            motor.setNome(seed.getNome());
            motor.setRankMotor(seed.getRankMotor());
            motor.setNivel(seed.getNivel());
            motor.setAtaqueBase(seed.getAtaqueBase());
            motor.setTipoStatusSecundario(seed.getTipoStatusSecundario());
            motor.setValorStatusSecundario(seed.getValorStatusSecundario());
            motoresPorChave.put(seed.getChave(), motorRepo.save(motor));
        }

        Map<String, Disco> discosPorChave = new HashMap<>();
        for (SeedDisco seed : ler("data/discos.json", new TypeReference<List<SeedDisco>>() {})) {
            Disco disco = new Disco();
            disco.setNomeConjunto(seed.getNomeConjunto());
            disco.setPosicao(seed.getPosicao());
            disco.setRankDisco(seed.getRankDisco());
            disco.setNivel(seed.getNivel());
            disco.setTipoStatusPrincipal(seed.getTipoStatusPrincipal());
            disco.setValorStatusPrincipal(seed.getValorStatusPrincipal());
            disco.setSubStatus1(paraSubStatus(seed.getSubStatus1()));
            disco.setSubStatus2(paraSubStatus(seed.getSubStatus2()));
            disco.setSubStatus3(paraSubStatus(seed.getSubStatus3()));
            disco.setSubStatus4(paraSubStatus(seed.getSubStatus4()));
            discosPorChave.put(seed.getChave(), discoRepo.save(disco));
        }

        for (SeedAgente seed : ler("data/agentes.json", new TypeReference<List<SeedAgente>>() {})) {
            Agente agente = new Agente();
            agente.setNome(seed.getNome());
            agente.setFaccao(seed.getFaccao());
            agente.setElemento(seed.getElemento());
            agente.setClasse(seed.getClasse());
            agente.setRankAgente(seed.getRankAgente());
            agente.setNivel(seed.getNivel());

            Habilidades habilidades = new Habilidades();
            habilidades.setHabilidadePrincipal(seed.getHabilidadePrincipal());
            habilidades.setAtaqueBasico(seed.getAtaqueBasico());
            habilidades.setEsquiva(seed.getEsquiva());
            habilidades.setAtaqueAssistencia(seed.getAtaqueAssistencia());
            habilidades.setAtaqueEspecial(seed.getAtaqueEspecial());
            habilidades.setAtaqueCadeia(seed.getAtaqueCadeia());
            agente.setHabilidades(habilidades);

            if (seed.getMotorWChave() != null) {
                agente.setMotorW(motoresPorChave.get(seed.getMotorWChave()));
            }

            List<String> discoChaves = seed.getDiscoChaves();
            if (discoChaves != null) {
                Disco[] discos = new Disco[6];
                for (int i = 0; i < discoChaves.size() && i < 6; i++) {
                    discos[i] = discosPorChave.get(discoChaves.get(i));
                }
                agente.setDisco1(discos[0]);
                agente.setDisco2(discos[1]);
                agente.setDisco3(discos[2]);
                agente.setDisco4(discos[3]);
                agente.setDisco5(discos[4]);
                agente.setDisco6(discos[5]);
            }

            agenteRepo.save(agente);
        }
    }

    private SubStatus paraSubStatus(SeedSubStatus seed) {
        if (seed == null) return null;
        return new SubStatus(seed.getTipo(), seed.getValor(), seed.getUpgrades());
    }

    private <T> List<T> ler(String caminhoClasspath, TypeReference<List<T>> tipo) throws IOException {
        try (var entrada = new ClassPathResource(caminhoClasspath).getInputStream()) {
            return objectMapper.readValue(entrada, tipo);
        }
    }
}
