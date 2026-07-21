async function loadPairs() {
  const pairSelect = document.getElementById('pair');
  const status = document.getElementById('convert-status');

  try {
    const res = await fetch('/api/rates');
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const rates = await res.json();
    if (rates.length === 0) {
      pairSelect.innerHTML = '';
      pairSelect.disabled = true;
      status.textContent = 'No pairs available to convert.';
      return;
    }

    const pairs = rates.map(r => `${r.base}/${r.quote}`);
    pairSelect.innerHTML = pairs.map(pair => `<option value="${pair}">${pair}</option>`).join('');

    const eurUsd = pairs.find(pair => pair === 'EUR/USD');
    if (eurUsd) {
      pairSelect.value = eurUsd;
    }

    status.textContent = `${pairs.length} pairs loaded.`;
    status.classList.remove('err');
  } catch (err) {
    status.textContent = 'Could not load pairs. (' + err.message + ')';
    status.classList.add('err');
  }
}

async function convert(event) {
  event.preventDefault();

  const form = event.target;
  const status = document.getElementById('convert-status');
  const rows = document.getElementById('convert-rows');

  const pair = form.pair.value;
  const amount = form.amount.value.trim();
  if (!pair) {
    status.textContent = 'Choose a pair first.';
    status.classList.add('err');
    return;
  }

  const [base, quote] = pair.split('/');
  const query = new URLSearchParams({ base, quote, amount });

  try {
    const res = await fetch('/api/convert?' + query.toString());
    const payload = await res.json();
    if (!res.ok) {
      throw new Error(payload.error || ('HTTP ' + res.status));
    }

    await recordTransfer(payload.converted, quote);

    rows.innerHTML = `
      <tr>
        <td>${format2(payload.amount)}</td>
        <td>${formatRate(payload.rate)}</td>
        <td>${format2(payload.converted)}</td>
        <td>${format2(payload.fee)}</td>
        <td>${format2(payload.total)}</td>
      </tr>`;
    status.textContent = `${base}/${quote} converted and recorded.`;
    status.classList.remove('err');
  } catch (err) {
    rows.innerHTML = '<tr><td colspan="5" class="status err">Conversion failed.</td></tr>';
    status.textContent = err.message;
    status.classList.add('err');
  }
}

async function recordTransfer(convertedAmount, quoteCurrency) {
  const body = {
    fromAccount: 1,
    toAccount: 4,
    amount: Number(convertedAmount),
    currencyCode: quoteCurrency
  };

  const res = await fetch('/api/transfers', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });

  if (!res.ok) {
    const payload = await res.json().catch(() => ({}));
    throw new Error(payload.error || ('Could not record transfer (HTTP ' + res.status + ')'));
  }
}

function formatRate(value) {
  const numericRate = Number(value);
  return Number.isFinite(numericRate) ? numericRate.toFixed(4) : value;
}

function format2(value) {
  const numericValue = Number(value);
  return Number.isFinite(numericValue) ? numericValue.toFixed(2) : value;
}

loadPairs();
document.getElementById('convert-form').addEventListener('submit', convert);

