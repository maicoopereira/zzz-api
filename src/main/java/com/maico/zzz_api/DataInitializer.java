package com.maico.zzz_api;

import com.maico.zzz_api.model.*;
import com.maico.zzz_api.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AgenteRepository agenteRepo;
    private final DiscoRepository discoRepo;
    private final MotorWRepository motorRepo;
    private final AgenteBaseStatusRepository baseStatusRepo;
    private final HabilidadeMultiplicadorRepository habMultiRepo;
    private final ConjuntoDiscoRepository conjuntoDiscoRepo;

    public DataInitializer(AgenteRepository a, DiscoRepository d, MotorWRepository m, AgenteBaseStatusRepository bs,
                            HabilidadeMultiplicadorRepository hm, ConjuntoDiscoRepository cd) {
        this.agenteRepo = a;
        this.discoRepo = d;
        this.motorRepo = m;
        this.baseStatusRepo = bs;
        this.habMultiRepo = hm;
        this.conjuntoDiscoRepo = cd;
    }

    @Override
    public void run(String... args) {
        // --- DICIONÁRIOS DO JOGO (Valores Base da Ellen Joe) ---
        // Nível 1
        AgenteBaseStatus lvl1 = new AgenteBaseStatus();
        lvl1.setNomeAgente("Ellen Joe"); lvl1.setNivel(1); lvl1.setPvBase(611); lvl1.setAtqBase(113); lvl1.setDefBase(49);
        baseStatusRepo.save(lvl1);

        // Nível 60
        AgenteBaseStatus lvl60 = new AgenteBaseStatus();
        lvl60.setNomeAgente("Ellen Joe"); lvl60.setNivel(60); lvl60.setPvBase(7628); lvl60.setAtqBase(858); lvl60.setDefBase(616);
        baseStatusRepo.save(lvl60);

        // Multiplicador de Ataque Básico (Flash Freeze Trimming)
        HabilidadeMultiplicador atqBasicoLvl1 = new HabilidadeMultiplicador();
        atqBasicoLvl1.setNomeAgente("Ellen Joe"); atqBasicoLvl1.setTipoHabilidade("Ataque Basico"); atqBasicoLvl1.setNivel(1); atqBasicoLvl1.setMultiplicadorDanoPorcento(153.5);
        habMultiRepo.save(atqBasicoLvl1);

        HabilidadeMultiplicador atqBasicoLvl12 = new HabilidadeMultiplicador();
        atqBasicoLvl12.setNomeAgente("Ellen Joe"); atqBasicoLvl12.setTipoHabilidade("Ataque Basico"); atqBasicoLvl12.setNivel(12); atqBasicoLvl12.setMultiplicadorDanoPorcento(365.1);
        habMultiRepo.save(atqBasicoLvl12);

        // --- DICIONÁRIO DE BÔNUS DE CONJUNTO DE DISCOS ---
        // Simplificação: bônus condicionais/proc do jogo são aproximados a uma contribuição fixa.
        ConjuntoDisco woodpeckerElectro = new ConjuntoDisco();
        woodpeckerElectro.setNome("Woodpecker Electro");
        woodpeckerElectro.setTipoBonus2Peca("ATQ%"); woodpeckerElectro.setValorBonus2Peca(10.0); woodpeckerElectro.setDescricao2Peca("+10% ATQ");
        woodpeckerElectro.setTipoBonus4Peca("Dano Elemental"); woodpeckerElectro.setValorBonus4Peca(10.0); woodpeckerElectro.setDescricao4Peca("+10% Dano Elemental (simplificação de bônus condicional)");
        conjuntoDiscoRepo.save(woodpeckerElectro);

        ConjuntoDisco pufferElectro = new ConjuntoDisco();
        pufferElectro.setNome("Puffer Electro");
        pufferElectro.setTipoBonus2Peca("Taxa Crítica"); pufferElectro.setValorBonus2Peca(8.0); pufferElectro.setDescricao2Peca("+8% Taxa Crítica");
        pufferElectro.setTipoBonus4Peca("Dano Crítico"); pufferElectro.setValorBonus4Peca(15.0); pufferElectro.setDescricao4Peca("+15% Dano Crítico (simplificação de bônus condicional)");
        conjuntoDiscoRepo.save(pufferElectro);

        // --- DADOS DO JOGADOR ---
        MotorW motor = new MotorW();
        motor.setNome("Visitante das Profundezas"); motor.setRankMotor("S"); motor.setNivel(60);
        motor.setAtaqueBase(713); motor.setTipoStatusSecundario("Taxa Crítica"); motor.setValorStatusSecundario(24.0);
        motor = motorRepo.save(motor);

        // --- INVENTÁRIO DE DISCOS ---
        // Para cada posição (1-6): um Disco "mediano" (Woodpecker Electro, com stats
        // desperdiçados em PV%/DEF%/Impacto/Perfuração, que não entram na fórmula de dano)
        // e um Disco "melhor" (Puffer Electro, concentrado em ATQ/Crítico), deixado solto
        // no inventário para o otimizador encontrar.
        Disco medianoPos1 = criarDisco("Woodpecker Electro", 1, "PV", 2200.0,
                sub("ATQ%", 3.0, 1), sub("Taxa Crítica", 2.4, 0), sub("Dano Crítico", 4.8, 1), sub("Perfuração", 9.0, 0));
        Disco melhorPos1 = criarDisco("Puffer Electro", 1, "PV", 2200.0,
                sub("ATQ%", 6.0, 2), sub("Taxa Crítica", 4.8, 2), sub("Dano Crítico", 4.8, 1), sub("ATQ", 19.0, 0));

        Disco medianoPos2 = criarDisco("Woodpecker Electro", 2, "ATQ%", 30.0,
                sub("PV%", 3.0, 0), sub("DEF%", 3.0, 0), sub("Taxa Crítica", 2.4, 0), sub("Impacto", 6.0, 0));
        Disco melhorPos2 = criarDisco("Puffer Electro", 2, "ATQ%", 30.0,
                sub("Taxa Crítica", 7.2, 3), sub("Dano Crítico", 9.6, 2), sub("ATQ%", 3.0, 0), sub("Perfuração", 9.0, 0));

        Disco medianoPos3 = criarDisco("Woodpecker Electro", 3, "DEF%", 30.0,
                sub("ATQ", 19.0, 0), sub("Taxa Crítica", 2.4, 0), sub("Dano Crítico", 4.8, 1), sub("PV%", 3.0, 0));
        Disco melhorPos3 = criarDisco("Puffer Electro", 3, "DEF%", 30.0,
                sub("ATQ%", 6.0, 2), sub("Taxa Crítica", 4.8, 2), sub("Dano Crítico", 9.6, 2), sub("ATQ", 19.0, 0));

        Disco medianoPos4 = criarDisco("Woodpecker Electro", 4, "Taxa Crítica", 12.0,
                sub("ATQ%", 3.0, 0), sub("Dano Crítico", 4.8, 1), sub("PV%", 3.0, 0), sub("Impacto", 6.0, 0));
        Disco melhorPos4 = criarDisco("Puffer Electro", 4, "Dano Crítico", 24.0,
                sub("ATQ%", 6.0, 2), sub("Taxa Crítica", 4.8, 2), sub("ATQ", 19.0, 0), sub("Perfuração", 9.0, 0));

        Disco medianoPos5 = criarDisco("Woodpecker Electro", 5, "Dano Elemental", 18.0,
                sub("ATQ%", 3.0, 0), sub("Taxa Crítica", 2.4, 0), sub("PV%", 3.0, 0), sub("DEF%", 3.0, 0));
        Disco melhorPos5 = criarDisco("Puffer Electro", 5, "Dano Elemental", 18.0,
                sub("Taxa Crítica", 7.2, 3), sub("Dano Crítico", 9.6, 2), sub("ATQ%", 3.0, 0), sub("ATQ", 19.0, 0));

        Disco medianoPos6 = criarDisco("Woodpecker Electro", 6, "ATQ%", 30.0,
                sub("PV%", 3.0, 0), sub("DEF%", 3.0, 0), sub("Taxa Crítica", 2.4, 0), sub("Impacto", 6.0, 0));
        Disco melhorPos6 = criarDisco("Puffer Electro", 6, "ATQ%", 30.0,
                sub("Taxa Crítica", 4.8, 2), sub("Dano Crítico", 9.6, 2), sub("ATQ%", 3.0, 0), sub("Perfuração", 9.0, 0));

        for (Disco d : new Disco[]{medianoPos1, melhorPos1, medianoPos2, melhorPos2, medianoPos3, melhorPos3,
                medianoPos4, melhorPos4, medianoPos5, melhorPos5, medianoPos6, melhorPos6}) {
            discoRepo.save(d);
        }

        Agente ellen = new Agente();
        ellen.setNome("Ellen Joe");
        ellen.setFaccao("Victoria Housekeeping Co.");
        ellen.setElemento("Gelo");
        ellen.setClasse("Atacante");
        ellen.setRankAgente("S");
        ellen.setNivel(60); // O nível vai puxar os stats base de 7628 PV / 858 ATQ

        Habilidades habs = new Habilidades();
        habs.setHabilidadePrincipal(6);
        habs.setAtaqueBasico(12); // O nível 12 vai puxar o multiplicador de 365.1%
        habs.setEsquiva(9);
        habs.setAtaqueAssistencia(9);
        habs.setAtaqueEspecial(11);
        habs.setAtaqueCadeia(11);
        ellen.setHabilidades(habs);

        ellen.setMotorW(motor);

        // Build inicial deliberadamente mediana — o otimizador deve achar os discos
        // "melhor*" (Puffer Electro) que ficam soltos no inventário.
        ellen.setDisco1(medianoPos1);
        ellen.setDisco2(medianoPos2);
        ellen.setDisco3(medianoPos3);
        ellen.setDisco4(medianoPos4);
        ellen.setDisco5(medianoPos5);
        ellen.setDisco6(medianoPos6);

        agenteRepo.save(ellen);
    }

    private Disco criarDisco(String nomeConjunto, int posicao, String tipoPrincipal, double valorPrincipal,
                              SubStatus s1, SubStatus s2, SubStatus s3, SubStatus s4) {
        Disco disco = new Disco();
        disco.setNomeConjunto(nomeConjunto);
        disco.setPosicao(posicao);
        disco.setRankDisco("S");
        disco.setNivel(15);
        disco.setTipoStatusPrincipal(tipoPrincipal);
        disco.setValorStatusPrincipal(valorPrincipal);
        disco.setSubStatus1(s1);
        disco.setSubStatus2(s2);
        disco.setSubStatus3(s3);
        disco.setSubStatus4(s4);
        return disco;
    }

    private SubStatus sub(String tipo, double valor, int upgrades) {
        return new SubStatus(tipo, valor, upgrades);
    }
}
