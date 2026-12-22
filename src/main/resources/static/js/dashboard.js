'use strict';

const state = {
  clients: [],
  activeClient: null,
  selectedIban: null,
};

const el = {
  clientSelect: document.getElementById('clientSelect'),
  clientHeading: document.getElementById('clientHeading'),
  accountSummary: document.getElementById('accountSummary'),
  totalBalance: document.getElementById('totalBalance'),
  accountsGrid: document.getElementById('accountsGrid'),
  selectedIbanLabel: document.getElementById('selectedIbanLabel'),
  cashIbanLabel: document.getElementById('cashIbanLabel'),
  ibanSuggestions: document.getElementById('ibanSuggestions'),
  cashAmount: document.getElementById('cashAmount'),
  depositBtn: document.getElementById('depositBtn'),
  withdrawBtn: document.getElementById('withdrawBtn'),
  cashFeedback: document.getElementById('cashFeedback'),
  transferForm: document.getElementById('transferForm'),
  targetIban: document.getElementById('targetIban'),
  transferAmount: document.getElementById('transferAmount'),
  transferBtn: document.getElementById('transferBtn'),
  transferFeedback: document.getElementById('transferFeedback'),
  txCount: document.getElementById('txCount'),
  txTableBody: document.getElementById('txTableBody'),
  logoutBtn: document.getElementById('logoutBtn'),
};

function formatCurrency(amount) {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' }).format(Number(amount));
}

function formatDate(isoString) {
  return new Date(isoString).toLocaleString('fr-FR', {
    dateStyle: 'short',
    timeStyle: 'short',
  });
}

function setFeedback(target, type, message) {
  target.className = type ? `feedback ${type}` : 'feedback';
  target.textContent = message;
}

async function apiRequest(url, options = {}) {
  const response = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  const payload = await response.json();
  if (!response.ok) {
    throw new Error(payload.message || `HTTP ${response.status}`);
  }
  return payload;
}

async function loadClients() {
  state.clients = await apiRequest('/api/clients');

  el.clientSelect.innerHTML = state.clients
    .map(c => `<option value="${c.id}">#${c.id} - ${c.firstName} ${c.lastName}</option>`)
    .join('');

  el.ibanSuggestions.innerHTML = state.clients
    .flatMap(c => c.accounts.map(a => `<option value="${a.iban}">${c.firstName} ${c.lastName} (${a.accountType})</option>`))
    .join('');

  const storedId = Number(sessionStorage.getItem('statebank_client_id')) || state.clients[0]?.id;
  if (storedId) {
    el.clientSelect.value = String(storedId);
    await loadClient(storedId);
  }
}

async function loadClient(clientId) {
  state.activeClient = await apiRequest(`/api/clients/${clientId}`);
  const accounts = state.activeClient.accounts || [];

  el.clientHeading.textContent = `${state.activeClient.firstName} ${state.activeClient.lastName}`;
  el.accountSummary.textContent = `Client #${state.activeClient.id} - ${accounts.length} compte${accounts.length > 1 ? 's' : ''}`;

  const total = accounts.reduce((sum, acc) => sum + Number(acc.balance), 0);
  el.totalBalance.textContent = formatCurrency(total);

  if (!accounts.some(acc => acc.iban === state.selectedIban)) {
    state.selectedIban = accounts[0]?.iban || null;
  }

  renderAccounts(accounts);
  await loadTransactions();
}

function renderAccounts(accounts) {
  el.accountsGrid.innerHTML = '';

  accounts.forEach(acc => {
    const row = document.createElement('div');
    row.className = `account-row ${acc.iban === state.selectedIban ? 'active' : ''}`;

    const isSavings = acc.accountType === 'SAVINGS';
    const metaText = isSavings
      ? `Taux ${(Number(acc.interestRate) * 100).toFixed(2)}%`
      : `Découvert max ${formatCurrency(acc.overdraftLimit)}`;

    row.innerHTML = `
      <div>
        <div class="account-type">${isSavings ? 'Épargne' : 'Courant'}</div>
        <div class="account-iban">${acc.iban}</div>
        <div class="account-meta">${metaText} - ouvert le ${acc.createdAt}</div>
      </div>
      <div class="account-right">
        <div class="account-balance">${formatCurrency(acc.balance)}</div>
        ${isSavings ? '<button type="button" class="btn-inline">Appliquer intérêts</button>' : ''}
      </div>
    `;

    row.addEventListener('click', async e => {
      if (e.target.classList.contains('btn-inline')) {
        e.stopPropagation();
        await handleApplyInterest(acc.iban, e.target);
        return;
      }
      state.selectedIban = acc.iban;
      renderAccounts(accounts);
      await loadTransactions();
    });

    el.accountsGrid.appendChild(row);
  });

  const activeText = state.selectedIban || '-';
  el.selectedIbanLabel.textContent = activeText;
  el.cashIbanLabel.textContent = activeText;
}

async function loadTransactions() {
  if (!state.selectedIban) {
    el.txTableBody.innerHTML = '<tr><td colspan="5" class="empty">Aucune opération.</td></tr>';
    el.txCount.textContent = '0 opération';
    return;
  }

  const transactions = await apiRequest(`/api/accounts/${encodeURIComponent(state.selectedIban)}/transactions`);
  el.txCount.textContent = `${transactions.length} opération${transactions.length > 1 ? 's' : ''}`;

  if (transactions.length === 0) {
    el.txTableBody.innerHTML = '<tr><td colspan="5" class="empty">Aucune opération.</td></tr>';
    return;
  }

  el.txTableBody.innerHTML = transactions.map(tx => `
    <tr>
      <td>${formatDate(tx.timestamp)}</td>
      <td>${tx.type}</td>
      <td>${tx.sourceIban || '-'}</td>
      <td>${tx.targetIban || '-'}</td>
      <td class="num">${formatCurrency(tx.amount)}</td>
    </tr>
  `).join('');
}

async function handleCashOperation(kind) {
  const amount = Number(el.cashAmount.value);
  if (!state.selectedIban || !amount || amount <= 0) {
    setFeedback(el.cashFeedback, 'error', 'Montant invalide.');
    return;
  }

  el.depositBtn.disabled = true;
  el.withdrawBtn.disabled = true;
  setFeedback(el.cashFeedback, '', '');

  try {
    await apiRequest(`/api/accounts/${encodeURIComponent(state.selectedIban)}/${kind}`, {
      method: 'POST',
      body: JSON.stringify({ amount }),
    });
    el.cashAmount.value = '';
    setFeedback(el.cashFeedback, 'success', kind === 'deposit' ? 'Dépôt effectué.' : 'Retrait effectué.');
    await loadClient(state.activeClient.id);
  } catch (err) {
    setFeedback(el.cashFeedback, 'error', err.message);
  } finally {
    el.depositBtn.disabled = false;
    el.withdrawBtn.disabled = false;
  }
}

async function handleApplyInterest(iban, button) {
  button.disabled = true;
  try {
    await apiRequest(`/api/accounts/${encodeURIComponent(iban)}/apply-interest`, { method: 'POST' });
    setFeedback(el.cashFeedback, 'success', 'Intérêts appliqués.');
    await loadClient(state.activeClient.id);
  } catch (err) {
    setFeedback(el.cashFeedback, 'error', err.message);
  } finally {
    button.disabled = false;
  }
}

el.depositBtn.addEventListener('click', () => handleCashOperation('deposit'));
el.withdrawBtn.addEventListener('click', () => handleCashOperation('withdraw'));

el.transferForm.addEventListener('submit', async e => {
  e.preventDefault();
  const targetIban = el.targetIban.value.trim();
  const amount = Number(el.transferAmount.value);

  if (!state.selectedIban || !targetIban || !amount || amount <= 0) {
    setFeedback(el.transferFeedback, 'error', 'IBAN et montant requis.');
    return;
  }

  el.transferBtn.disabled = true;
  setFeedback(el.transferFeedback, '', '');

  try {
    await apiRequest('/api/transfers', {
      method: 'POST',
      body: JSON.stringify({
        sourceIban: state.selectedIban,
        targetIban,
        amount,
      }),
    });
    el.transferAmount.value = '';
    setFeedback(el.transferFeedback, 'success', 'Virement enregistré.');
    await loadClient(state.activeClient.id);
  } catch (err) {
    setFeedback(el.transferFeedback, 'error', err.message);
  } finally {
    el.transferBtn.disabled = false;
  }
});

el.clientSelect.addEventListener('change', async e => {
  const id = Number(e.target.value);
  sessionStorage.setItem('statebank_client_id', String(id));
  await loadClient(id);
});

el.logoutBtn.addEventListener('click', () => {
  sessionStorage.removeItem('statebank_client_id');
  sessionStorage.removeItem('statebank_client_name');
});

document.addEventListener('DOMContentLoaded', () => {
  loadClients().catch(err => {
    el.clientHeading.textContent = 'Erreur serveur';
    setFeedback(el.transferFeedback, 'error', err.message);
  });
});
