const $ = id => document.getElementById(id);
let editedId = null;
let retries = 0;
let retryTimer;

async function api(path, options = {}) {
  const response = await fetch(path, { headers: { 'Content-Type': 'application/json' }, ...options });
  if (response.status === 204) return null;
  const body = await response.json();
  if (!response.ok) {
    const fields = Object.entries(body.fields || {}).map(([name, text]) => `${name}: ${text}`);
    throw new Error(fields.length ? fields.join(', ') : body.message);
  }
  return body;
}

// textContent is used everywhere, so data from the partner can never run as HTML.
function element(tag, className, text) {
  const node = document.createElement(tag);
  node.className = className;
  node.textContent = text;
  return node;
}

function card(product) {
  const node = element('article', 'card', '');
  const attributes = Object.entries(product.attributes || {}).map(([name, value]) => `${name}: ${value}`).join(' · ');
  node.append(
    element('h3', '', product.name),
    element('p', 'meta', [product.sku, product.category].filter(Boolean).join(' · ')),
    element('p', '', product.description || ''));
  // The partner may leave out optional fields.
  if (attributes) node.append(element('p', 'meta', attributes));
  if (product.stock != null) node.append(element('p', 'meta', `In stock: ${product.stock}`));
  node.append(
    element('p', 'price', `${Number(product.price).toFixed(2)} ${product.currency ?? 'PLN'}`));
  return node;
}

function notice(text) {
  $('notice').textContent = text;
  $('notice').hidden = !text;
}

async function loadLocal() {
  try {
    const products = await api('/api/products');
    $('local').replaceChildren(...products.map(product => {
      const node = card(product);
      const edit = element('button', '', 'Edit');
      const remove = element('button', '', 'Delete');
      edit.onclick = () => openForm(product);
      remove.onclick = () => deleteProduct(product);
      const buttons = element('div', 'buttons', '');
      buttons.append(edit, remove);
      node.append(buttons);
      return node;
    }));
    if (!products.length) $('local').textContent = 'No products yet. Add the first one.';
  } catch {
    notice('Our products could not be loaded. Please reload the page.');
  }
}

async function loadExternal() {
  clearTimeout(retryTimer);
  const status = $('partner-status');
  let catalog;
  try {
    catalog = await api('/api/external/products');
  } catch {
    catalog = { status: 'UNAVAILABLE', message: 'Supplier products could not be loaded', products: [] };
  }
  const live = catalog.status === 'AVAILABLE';
  const time = catalog.fetchedAt ? ` (data from ${new Date(catalog.fetchedAt).toLocaleString()})` : '';
  status.className = live ? '' : 'problem';
  status.textContent = catalog.message + time;
  $('external').replaceChildren(...catalog.products.map(product => {
    const node = card(product);
    node.append(element('p', 'meta', `Supplied by ${product.source?.application ?? 'our partner'}`));
    return node;
  }));
  // A sleeping free server needs a minute or two to start, so try again for a while.
  if (live) {
    retries = 0;
  } else if (catalog.status !== 'NOT_CONFIGURED' && retries++ < 15) {
    retryTimer = setTimeout(loadExternal, 10000);
  }
}

function openForm(product) {
  editedId = product?.id ?? null;
  const form = $('form');
  form.reset();
  $('form-error').textContent = '';
  $('form-title').textContent = product ? 'Edit product' : 'Add product';
  if (product) {
    const values = { ...product, ...product.attributes };
    for (const input of form.elements) if (input.name) input.value = values[input.name] ?? '';
  }
  $('dialog').showModal();
}

async function deleteProduct(product) {
  if (!confirm(`Delete "${product.name}"?`)) return;
  try {
    await api(`/api/products/${product.id}`, { method: 'DELETE' });
    notice('');
  } catch (error) {
    notice(error.message);
  }
  loadLocal();
}

$('form').onsubmit = async event => {
  event.preventDefault();
  const body = JSON.stringify(Object.fromEntries(new FormData(event.target)));
  try {
    if (editedId) await api(`/api/products/${editedId}`, { method: 'PUT', body });
    else await api('/api/products', { method: 'POST', body });
    $('dialog').close();
    loadLocal();
  } catch (error) {
    $('form-error').textContent = error.message;
  }
};
$('add').onclick = () => openForm(null);
$('cancel').onclick = () => $('dialog').close();
$('refresh').onclick = () => { retries = 0; loadExternal(); };

loadLocal();
loadExternal();
