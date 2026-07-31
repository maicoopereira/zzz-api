const ELEMENTO_VAR = {
    'Gelo': '--gelo',
    'Eletrico': '--eletrico',
    'Fogo': '--fogo',
    'Fisico': '--fisico',
    'Eter': '--eter',
};

function tagStyleFor(elemento) {
    const varName = ELEMENTO_VAR[elemento] || '--default-elemento';
    return `--tag: var(${varName})`;
}

function formatarNumero(valor) {
    if (valor === undefined || valor === null) return '—';
    return valor.toLocaleString('pt-BR', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
}

const roster = document.getElementById('roster');
const pickCountEl = document.getElementById('pickCount');
const nomeEquipeInput = document.getElementById('nomeEquipe');
const btnCriarEquipe = document.getElementById('btnCriarEquipe');
const mensagemCriar = document.getElementById('mensagemCriar');
const equipesContainer = document.getElementById('equipes');

let agentesDisponiveis = [];
let selecionados = []; // array de ids, na ordem em que foram escolhidos (slot 1, 2, 3)

function atualizarEstadoSelecao() {
    pickCountEl.textContent = `${selecionados.length}/3`;

    roster.querySelectorAll('.chip').forEach(chip => {
        const id = Number(chip.dataset.id);
        const ordem = selecionados.indexOf(id);
        const existingBadge = chip.querySelector('.chip-order');

        if (ordem >= 0) {
            chip.classList.add('is-selected');
            chip.classList.remove('is-disabled');
            if (existingBadge) {
                existingBadge.textContent = String(ordem + 1);
            } else {
                const badge = document.createElement('span');
                badge.className = 'chip-order';
                badge.textContent = String(ordem + 1);
                chip.prepend(badge);
            }
        } else {
            chip.classList.remove('is-selected');
            chip.classList.toggle('is-disabled', selecionados.length >= 3);
            if (existingBadge) existingBadge.remove();
        }
    });

    btnCriarEquipe.disabled = selecionados.length !== 3 || nomeEquipeInput.value.trim() === '';
}

function renderRoster() {
    roster.innerHTML = '';

    if (agentesDisponiveis.length === 0) {
        roster.innerHTML = '<p class="empty-state">Nenhum agente cadastrado ainda.</p>';
        return;
    }

    agentesDisponiveis.forEach(agente => {
        const chip = document.createElement('button');
        chip.type = 'button';
        chip.className = 'chip';
        chip.dataset.id = agente.id;
        chip.setAttribute('style', tagStyleFor(agente.elemento));
        chip.innerHTML = `
            <span class="chip-tag"></span>
            <span class="chip-body">
                <span class="chip-name">${agente.nome}</span>
                <span class="chip-meta">${agente.elemento} &middot; ${agente.classe} &middot; Nv. ${agente.nivel}</span>
            </span>
        `;
        chip.addEventListener('click', () => alternarSelecao(agente.id));
        roster.appendChild(chip);
    });

    atualizarEstadoSelecao();
}

function alternarSelecao(id) {
    const posicao = selecionados.indexOf(id);
    if (posicao >= 0) {
        selecionados.splice(posicao, 1);
    } else if (selecionados.length < 3) {
        selecionados.push(id);
    }
    atualizarEstadoSelecao();
}

async function carregarAgentes() {
    const resposta = await fetch('/agentes');
    agentesDisponiveis = await resposta.json();
    renderRoster();
}

function agenteNaEquipe(agente) {
    if (!agente) return '<span class="squad-member">—</span>';
    return `<span class="squad-member" style="${tagStyleFor(agente.elemento)}">${agente.nome}</span>`;
}

async function carregarEquipes() {
    const resposta = await fetch('/equipes');
    const equipes = await resposta.json();

    equipesContainer.innerHTML = '';

    if (equipes.length === 0) {
        equipesContainer.innerHTML = '<p class="empty-state">Nenhum esquadrão registrado ainda. Monte o primeiro ao lado.</p>';
        return;
    }

    equipes.forEach(equipe => {
        const card = document.createElement('article');
        card.className = 'squad-card';
        card.innerHTML = `
            <div class="squad-card-head">
                <div>
                    <h3 class="squad-name">${equipe.nome || '(sem nome)'}</h3>
                    <div class="squad-members">
                        ${agenteNaEquipe(equipe.agente1)}
                        ${agenteNaEquipe(equipe.agente2)}
                        ${agenteNaEquipe(equipe.agente3)}
                    </div>
                </div>
                <div class="squad-card-actions">
                    <button type="button" class="btn btn-ghost btn-calcular" data-id="${equipe.id}">Calcular dano</button>
                </div>
            </div>
            <div class="squad-result" id="resultado-${equipe.id}" hidden></div>
        `;
        equipesContainer.appendChild(card);
    });

    equipesContainer.querySelectorAll('.btn-calcular').forEach(botao => {
        botao.addEventListener('click', () => calcularEquipe(botao.dataset.id));
    });
}

async function calcularEquipe(id) {
    const resultadoDiv = document.getElementById(`resultado-${id}`);
    resultadoDiv.hidden = false;
    resultadoDiv.innerHTML = '<p class="empty-state">Calculando…</p>';

    const resposta = await fetch(`/equipes/${id}/calcular`);
    if (!resposta.ok) {
        const erro = await resposta.text();
        resultadoDiv.innerHTML = `<p class="feedback is-error">${erro}</p>`;
        return;
    }

    const calculo = await resposta.json();

    const ressonanciaHtml = calculo.elementosComRessonancia.length > 0
        ? calculo.elementosComRessonancia.map(elemento =>
            `<span class="badge" style="${tagStyleFor(elemento)}">Ressonância ${elemento}</span>`
        ).join('')
        : '<span class="badge badge-neutral">Sem ressonância elemental</span>';

    const valores = calculo.agentes.map(a => a.danoEsperadoPorHabilidade?.['Ataque Basico'] ?? 0);
    const maiorValor = Math.max(...valores, 1);

    const statsHtml = calculo.agentes.map(agente => {
        const dano = agente.danoEsperadoPorHabilidade?.['Ataque Basico'];
        const largura = dano ? Math.max((dano / maiorValor) * 100, 3) : 0;
        const original = agentesDisponiveis.find(a => a.nome === agente.nome);
        const estilo = tagStyleFor(original ? original.elemento : null);
        return `
            <div class="stat-row" style="${estilo}">
                <div class="stat-row-head">
                    <span class="stat-name">${agente.nome}</span>
                    <span class="stat-level">Nv. ${agente.nivelAtual}</span>
                    <span class="stat-value">${formatarNumero(dano)}</span>
                </div>
                <div class="stat-bar"><div class="stat-bar-fill" style="width: ${largura}%"></div></div>
            </div>
        `;
    }).join('');

    resultadoDiv.innerHTML = `
        <div class="resonance-row">${ressonanciaHtml}</div>
        ${statsHtml}
        <div class="squad-total">
            <span class="squad-total-label">Dano total &middot; Ataque Básico</span>
            <span class="squad-total-value">${formatarNumero(calculo.danoTotalEquipeAtaqueBasico)}</span>
        </div>
    `;
}

btnCriarEquipe.addEventListener('click', async () => {
    mensagemCriar.textContent = '';
    mensagemCriar.classList.remove('is-error');

    const corpo = {
        nome: nomeEquipeInput.value.trim(),
        agente1Id: selecionados[0],
        agente2Id: selecionados[1],
        agente3Id: selecionados[2],
    };

    const resposta = await fetch('/equipes', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(corpo),
    });

    if (!resposta.ok) {
        mensagemCriar.textContent = await resposta.text();
        mensagemCriar.classList.add('is-error');
        return;
    }

    mensagemCriar.textContent = 'Esquadrão registrado.';
    nomeEquipeInput.value = '';
    selecionados = [];
    atualizarEstadoSelecao();
    await carregarEquipes();
});

nomeEquipeInput.addEventListener('input', atualizarEstadoSelecao);

carregarAgentes();
carregarEquipes();
