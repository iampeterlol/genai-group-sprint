async function loadTransfers() {
  const rows = document.getElementById('history-rows');
  const status = document.getElementById('history-status');

  try {
    const res = await fetch('/api/transfers');
    if (!res.ok) throw new Error('HTTP ' + res.status);

    const transfers = await res.json();
    if (transfers.length === 0) {
      rows.innerHTML = '<tr><td colspan="7" class="status">No transfers found.</td></tr>';
      status.textContent = '0 transfers loaded.';
      status.classList.remove('err');
      return;
    }

    rows.innerHTML = transfers.map(t => `
      <tr>
        <td class="mono">${t.id}</td>
        <td class="mono">${t.fromAccount}</td>
        <td class="mono">${t.toAccount}</td>
        <td>${format2(t.amount)}</td>
        <td class="mono">${t.currencyCode}</td>
        <td class="mono">${formatDateTime(t.executedAt)}</td>
        <td class="mono">${t.status}</td>
      </tr>`).join('');

    status.textContent = `${transfers.length} transfers loaded (newest first).`;
    status.classList.remove('err');
  } catch (err) {
    rows.innerHTML = '<tr><td colspan="7" class="status err">Could not load transfer history.</td></tr>';
    status.textContent = err.message;
    status.classList.add('err');
  }
}

function format2(value) {
  const numericValue = Number(value);
  return Number.isFinite(numericValue) ? numericValue.toFixed(2) : value;
}

function formatDateTime(value) {
  if (!value) return '';
  return value.replace('T', ' ');
}

loadTransfers();

