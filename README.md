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

A API sobe em `http://localhost:9090`. Ao iniciar, o `DataInitializer` lê os arquivos em `src/main/resources/data/*.json` e popula o banco: dados de exemplo (Ellen Joe, Nina, Grace, Motor-W, Discos) e os 29 Conjuntos de Disco reais do jogo (efeitos 2/4 peças). Editar os dados do jogo é editar esses JSONs, sem tocar em código Java.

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
| `Equipe` | Uma equipe de 3 Agentes (slots fixos), usada pelo cálculo de sinergia |

## Endpoints

| Método | Rota | O que faz |
|---|---|---|
| `GET` | `/agentes` | Lista os Agentes cadastrados |
| `GET` | `/agentes/calcular` | Status final + dano esperado por habilidade de cada Agente, considerando o equipamento atual |
| `GET` | `/agentes/{id}/otimizar-discos?habilidade=Ataque Basico` | Busca, entre os Discos disponíveis no inventário, a combinação dos 6 slots que maximiza o dano esperado |
| `GET` | `/discos` / `/discos?posicao=N` | Lista os Discos cadastrados (inventário) |
| `GET` | `/equipes` | Lista as Equipes cadastradas |
| `POST` | `/equipes` | Cria uma Equipe a partir de 3 ids de Agente (`{ nome, agente1Id, agente2Id, agente3Id }`) |
| `GET` | `/equipes/{id}/calcular` | Dano de cada Agente da Equipe + ressonância elemental ativa + dano total (Ataque Básico) |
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

Uma Equipe soma o bônus de **ressonância elemental**: se 2+ Agentes da Equipe têm o mesmo `elemento`, cada um deles ganha um bônus extra de Dano Elemental (`zzz.equipe.bonus-ressonancia-elemental`) antes de entrar na fórmula acima.

## Frontend

Página estática em `src/main/resources/static/` (HTML/CSS/JS puro, sem build step), servida pelo próprio Spring Boot em `http://localhost:9090/`. Monta uma Equipe escolhendo 3 Agentes e mostra o dano calculado, com destaque para a ressonância elemental ativa.

## Status do projeto

- [x] **Fase 1** — motor de dano real + otimizador de build de Discos (por combinação, dado o inventário)
- [~] **Fase 2** — otimizador de equipes: montagem de Equipe (3 Agentes) + sinergia por ressonância elemental já funcionam (backend e frontend); falta analisar rotação/tempo de campo entre os Agentes

## Pendências

### Dados do jogo (conteúdo, não código)

O elenco de exemplo (Ellen Joe, Nina, Grace) ainda tem dados parciais/placeholder só pra provar que o cálculo funciona. Os 29 Conjuntos de Disco (`data/conjuntos-disco.json`) já têm os efeitos 2/4 peças reais do jogo, extraídos de um guia de build comunitário. Falta popular de verdade:

- [ ] **Validar a fórmula de dano** contra números conhecidos da comunidade (wiki/calculadora de referência de ZZZ), pra confirmar que o cálculo está certo antes de cadastrar tudo em cima dele
- [ ] **Tabelas de dano por golpe** — cada habilidade pode ter múltiplos golpes/hits, cada um com seu próprio multiplicador de dano (hoje o `HabilidadeMultiplicador` só guarda **um** multiplicador por habilidade/nível, não por golpe individual dentro da habilidade)
- [ ] **Elenco real de Agentes** — hoje só 3 personagens placeholder; falta levantar nome/elemento/papel de cada Agente real (o guia de build tem isso, organizado por aba de elemento)
- [ ] **Cadastro completo de Agentes** — status base (`AgenteBaseStatus`) em todos os níveis de todos os personagens, não só nível 1 (o guia de build não tem essa tabela numérica — precisa de outra fonte, tipo wiki/datamine)
- [ ] **Cadastro completo de multiplicadores de habilidade** — todas as 5 habilidades, em todos os níveis (1 a 15/hab. principal 0-6), de todos os personagens (mesma ressalva de fonte acima)
- [ ] **Cadastro completo de Motores-W** — todos os motores do jogo, com seus status secundários

### Arquitetura

- [x] ~~`DataInitializer` cadastrava tudo em Java hardcoded~~ — migrado para ler de `src/main/resources/data/*.json` no startup
- [ ] `DbAdminController` expõe um dump HTML do banco (`/banco`) sem autenticação — endpoint de debug que precisa ser removido ou protegido
