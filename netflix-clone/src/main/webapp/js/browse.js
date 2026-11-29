const rowsEl = document.getElementById('rows');
const heroEl = document.getElementById('hero');
const searchEl = document.getElementById('search');
const genreEl = document.getElementById('genre');
const tabs = document.querySelectorAll('.tab');
let view = 'browse'; // 'browse' | 'list'
let allMovies = [];

function hue(id) { return (id * 47) % 360; }

function posterStyle(m) {
  if (m.posterUrl) return `background-image:url('${encodeURI(m.posterUrl)}')`;
  const h = hue(m.id);
  return `background:linear-gradient(160deg,hsl(${h},60%,35%),hsl(${(h + 50) % 360},70%,15%))`;
}

function el(tag, cls, text) {
  const n = document.createElement(tag);
  if (cls) n.className = cls;
  if (text !== undefined) n.textContent = text;
  return n;
}

function card(m) {
  const c = el('div', 'card');
  const p = el('div', 'poster', m.title);
  p.setAttribute('style', posterStyle(m));
  const meta = el('div', 'meta');
  meta.appendChild(el('span', '', `${m.releaseYear} · ★ ${m.rating.toFixed(1)}`));
  const b = el('button', m.inWatchlist ? 'on' : '', m.inWatchlist ? '✓' : '+');
  b.title = m.inWatchlist ? 'Remove from My List' : 'Add to My List';
  b.addEventListener('click', () => toggleList(m));
  meta.appendChild(b);
  c.append(p, meta);
  return c;
}

async function toggleList(m) {
  const res = await fetch(`api/watchlist?movieId=${m.id}`, { method: m.inWatchlist ? 'DELETE' : 'POST' });
  if (res.ok) load();
}

function renderHero(m) {
  heroEl.textContent = '';
  if (!m || view === 'list') { heroEl.style.display = 'none'; return; }
  heroEl.style.display = '';
  heroEl.style.setProperty('--hero-bg', `hsl(${hue(m.id)},55%,22%)`);
  heroEl.append(el('h2', '', m.title), el('p', '', m.description));
  const actions = el('div', 'actions');
  const add = el('button', 'btn btn-ghost', m.inWatchlist ? '✓ In My List' : '+ My List');
  add.addEventListener('click', () => toggleList(m));
  actions.append(el('button', 'btn', '▶ Play'), add);
  heroEl.appendChild(actions);
}

function render(movies) {
  rowsEl.textContent = '';
  if (!movies.length) {
    rowsEl.appendChild(el('p', 'empty', view === 'list' ? 'Your list is empty. Add something with +.' : 'No titles found.'));
    return;
  }
  if (view === 'list') {
    const row = el('section', 'row');
    row.appendChild(el('h3', '', 'My List'));
    const s = el('div', 'scroller');
    movies.forEach(m => s.appendChild(card(m)));
    row.appendChild(s);
    rowsEl.appendChild(row);
    return;
  }
  const byGenre = {};
  movies.forEach(m => (byGenre[m.genre] = byGenre[m.genre] || []).push(m));
  Object.keys(byGenre).forEach(g => {
    const row = el('section', 'row');
    row.appendChild(el('h3', '', g));
    const s = el('div', 'scroller');
    byGenre[g].forEach(m => s.appendChild(card(m)));
    row.appendChild(s);
    rowsEl.appendChild(row);
  });
}

async function load() {
  let url;
  if (view === 'list') {
    url = 'api/watchlist';
  } else {
    const params = new URLSearchParams();
    if (genreEl.value) params.set('genre', genreEl.value);
    if (searchEl.value.trim()) params.set('q', searchEl.value.trim());
    url = 'api/movies?' + params;
  }
  const res = await fetch(url);
  if (res.status === 401) { window.location.href = 'login.html'; return; }
  const movies = await res.json();
  if (view === 'browse' && !genreEl.value && !searchEl.value.trim()) allMovies = movies;
  render(movies);
  renderHero((allMovies.find(m => m.featured)) || allMovies[0]);
}

async function init() {
  const me = await fetch('api/me');
  if (!me.ok) { window.location.href = 'login.html'; return; }
  const user = await me.json();
  document.getElementById('who').textContent = `Hi, ${user.name}`;
  await load();
}

let timer;
searchEl.addEventListener('input', () => { clearTimeout(timer); timer = setTimeout(() => { view = 'browse'; setTab(); load(); }, 250); });
genreEl.addEventListener('change', () => { view = 'browse'; setTab(); load(); });
tabs.forEach(t => t.addEventListener('click', () => { view = t.dataset.view; setTab(); load(); }));
function setTab() { tabs.forEach(t => t.classList.toggle('active', t.dataset.view === view)); }

document.getElementById('logout').addEventListener('click', async () => {
  await fetch('api/logout', { method: 'POST' });
  window.location.href = 'index.html';
});

init();
