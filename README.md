# zzz-api

API em Spring Boot para calcular status, dano e otimizar builds de personagens do jogo **Zenless Zone Zero (ZZZ)** — parecido com as calculadoras de build que a comunidade de Genshin Impact / Honkai: Star Rail costuma usar.

Projeto de estudo: além da linguagem, o objetivo é aprender arquitetura de software (camadas, injeção de dependência, ORM) usando Spring Boot pela primeira vez.

## Stack

- Java 21
- Spring Boot 4.1.0 (Web + Data JPA)
- H2 (banco em memória, reiniciado a cada execução)
- Maven
- Lombok

## Como rodar

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:9090`. Ao iniciar, o `DataInitializer` popula o banco com dados de exemplo (a personagem Ellen Joe, com Motor-W, Discos e dicionários de status/multiplicadores).

Console do H2 (visualizar as tabelas): `http://localhost:9090/h2-console` — JDBC URL `jdbc:h2:mem:zzzdb`, usuário `sa`, senha vazia.

## Modelo de domínio

| Entidade | O que representa |
|---|---|
| `Agente` | Um personagem: identidade, nível, status base, habilidades, Motor-W e até 6 Discos equipados |
| `Disco` | Peça de equipamento ("drive disc"): status principal + 4 sub-status, pertence a um conjunto (`nomeConjunto`) |
| `MotorW` | Arma equipável (W-Engine): ATQ base + um status secundário |
| `Habilidades` | Níveis das 5 habilidades do personagem (básico, esquiva, assistência, especial, cadeia) |
| `ConjuntoDisco` | Dicionário dos bônus de 2/4 peças de cada conjunto de Discos |
| `AgenteBaseStatus` / `HabilidadeMultiplicador` | Dicionários de PV/ATQ/DEF base por nível e multiplicador de dano (%) por nível de habilidade |

## Endpoints

| Método | Rota | O que faz |
|---|---|---|
| `GET` | `/agentes` | Lista os Agentes cadastrados |
| `GET` | `/agentes/calcular` | Status final + dano esperado por habilidade de cada Agente, considerando o equipamento atual |
| `GET` | `/agentes/{id}/otimizar-discos?habilidade=Ataque Basico` | Busca, entre os Discos disponíveis no inventário, a combinação dos 6 slots que maximiza o dano esperado |
| `GET` | `/discos` / `/discos?posicao=N` | Lista os Discos cadastrados (inventário) |
| `GET` | `/ping` | Health check |

## Fórmula de dano

```
ATQ_final     = (ATQ_base + ATQ_flat_do_equipamento) × (1 + ATQ_%_do_equipamento / 100)
FatorCritico  = 1 + (Taxa_Critica_total / 100) × (Dano_Critico_total / 100)
Dano(hab)     = ATQ_final × (multiplicador_da_habilidade% / 100) × FatorCritico
                          × (1 + Dano_Elemental_total% / 100) × FatorMitigacaoDefesaPadrao
```

`ATQ_flat/%`, `Taxa_Critica`, `Dano_Critico` e `Dano_Elemental` somam o status base do Agente com as contribuições do Motor-W, dos 6 Discos equipados (principal + 4 sub-status) e dos bônus de conjunto (2/4 peças). `FatorMitigacaoDefesaPadrao` é uma constante (`zzz.combate.fator-mitigacao-defesa-padrao` no `application.properties`) que simula a defesa de um inimigo genérico, já que ainda não existe uma entidade de Inimigo no projeto.

O otimizador de Discos testa por força bruta todas as combinações possíveis dos Discos disponíveis em cada uma das 6 posições e devolve a de maior dano — sem heurística de poda, então há um limite de segurança configurável (`zzz.otimizador.max-discos-por-slot`) para evitar buscas grandes demais.

## Status do projeto

- [x] **Fase 1** — motor de dano real + otimizador de build de Discos (por combinação, dado o inventário)
- [ ] **Fase 2** — otimizador de equipes: analisar sinergia entre personagens e montar comps focadas em dano e rotação

## Pendências

### Dados do jogo (conteúdo, não código)

Hoje só existe uma personagem de exemplo (Ellen Joe), com dados parciais só pra provar que o cálculo funciona. Falta popular de verdade:

- [ ] **Validar a fórmula de dano** contra números conhecidos da comunidade (wiki/calculadora de referência de ZZZ), pra confirmar que o cálculo está certo antes de cadastrar tudo em cima dele
- [ ] **Tabelas de dano por golpe** — cada habilidade pode ter múltiplos golpes/hits, cada um com seu próprio multiplicador de dano (hoje o `HabilidadeMultiplicador` só guarda **um** multiplicador por habilidade/nível, não por golpe individual dentro da habilidade)
- [ ] **Cadastro completo de Agentes** — status base (`AgenteBaseStatus`) em todos os níveis de todos os personagens, não só nível 1 e 60
- [ ] **Cadastro completo de multiplicadores de habilidade** — todas as 5 habilidades, em todos os níveis (1 a 15/hab. principal 0-6), de todos os personagens
- [ ] **Cadastro completo de Motores-W** — todos os motores do jogo, com seus status secundários
- [ ] **Cadastro completo de Discos/Conjuntos** — todos os conjuntos de Discos e seus bônus reais de 2/4 peças (`ConjuntoDisco`)

### Arquitetura

- [ ] O `DataInitializer` cadastra tudo em Java hardcoded (`new Agente()`, `.set...()`) — não escala pra dezenas de personagens. Antes de digitar o volume de dados acima, trocar por alguma forma de carga mais leve (ex.: arquivo CSV/JSON lido no startup) em vez de código Java por personagem
- [ ] `DbAdminController` expõe um dump HTML do banco (`/banco`) sem autenticação — endpoint de debug que precisa ser removido ou protegido
