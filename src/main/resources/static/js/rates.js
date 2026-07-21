async function loadRates() {
  const rows = document.getElementById('rates-rows');
  const status = document.getElementById('rates-status');
  const baseSelect = document.getElementById('lookup-base');
  const quoteSelect = document.getElementById('lookup-quote');
  const lookupForm = document.getElementById('pair-lookup-form');

  try {
	const res = await fetch('/api/rates');
	if (!res.ok) throw new Error('HTTP ' + res.status);
	const rates = await res.json();
	setupLookup(lookupForm, baseSelect, quoteSelect, rates);

	if (rates.length === 0) {
	  rows.innerHTML = '<tr><td colspan="4" class="status">No rates found.</td></tr>';
	  status.textContent = '0 latest rates loaded.';
	  status.classList.remove('err');
	  return;
	}

	rows.innerHTML = rates.map(r => `
	  <tr>
		<td class="mono">${r.base}</td>
		<td class="mono">${r.quote}</td>
		<td>${formatRate(r.rate)}</td>
		<td class="mono">${r.rateDate}</td>
	  </tr>`).join('');

	status.textContent = `${rates.length} latest rates loaded from the database.`;
	status.classList.remove('err');
  } catch (err) {
	rows.innerHTML = '<tr><td colspan="4" class="status err">Could not load rates.</td></tr>';
	status.textContent = 'Is the app running and the database seeded? Try /api/health/db. (' + err.message + ')';
	status.classList.add('err');
  }
}

function setupLookup(form, baseSelect, quoteSelect, rates) {
	const status = document.getElementById('pair-lookup-status');
	const lookupRows = document.getElementById('pair-lookup-rows');

	if (!form || !baseSelect || !quoteSelect || !status || !lookupRows) {
		return;
	}

	if (rates.length === 0) {
		baseSelect.innerHTML = '';
		quoteSelect.innerHTML = '';
		baseSelect.disabled = true;
		quoteSelect.disabled = true;
		lookupRows.innerHTML = '<tr><td colspan="4" class="status">No rates found.</td></tr>';
		status.textContent = 'No pair available to look up.';
		return;
	}

	const baseCodes = [...new Set(rates.map(r => r.base))].sort();
	const quoteCodes = [...new Set(rates.map(r => r.quote))].sort();

	baseSelect.innerHTML = baseCodes.map(code => `<option value="${code}">${code}</option>`).join('');
	quoteSelect.innerHTML = quoteCodes.map(code => `<option value="${code}">${code}</option>`).join('');
	baseSelect.disabled = false;
	quoteSelect.disabled = false;

	const eurUsd = rates.find(r => r.base === 'EUR' && r.quote === 'USD');
	if (eurUsd) {
		baseSelect.value = 'EUR';
		quoteSelect.value = 'USD';
	}

	form.addEventListener('submit', async (event) => {
		event.preventDefault();
		const base = baseSelect.value;
		const quote = quoteSelect.value;
		status.textContent = `Loading ${base}/${quote}...`;
		status.classList.remove('err');
		try {
			const res = await fetch(`/api/rates/${base}/${quote}`);
			const payload = await res.json();
			if (!res.ok) {
				throw new Error(payload.error || 'Could not load pair');
			}
			lookupRows.innerHTML = `
			  <tr>
				<td class="mono">${payload.base}</td>
				<td class="mono">${payload.quote}</td>
				<td>${formatRate(payload.rate)}</td>
				<td class="mono">${payload.rateDate}</td>
			  </tr>`;
			status.textContent = `${payload.base}/${payload.quote} loaded.`;
		} catch (err) {
			lookupRows.innerHTML = '<tr><td colspan="4" class="status err">Pair lookup failed.</td></tr>';
			status.textContent = err.message;
			status.classList.add('err');
		}
	});
}

function formatRate(value) {
  const numericRate = Number(value);
  return Number.isFinite(numericRate) ? numericRate.toFixed(4) : value;
}

loadRates();

