const Core = (() => {
  const uid = () => Math.random().toString(36).slice(2, 9);
  const R = (app, pkg, tab, kw) => ({ id: uid(), app, pkg, tab, kw, on: true });
  const def = () => ({ v: 1, key: '', log: [], weeks: {}, rules: [
    R('Instagram', 'com.instagram.android', 'Reels', 'Reels'),
    R('Instagram', 'com.instagram.android', 'Fil', 'Accueil,Home'),
    R('Instagram', 'com.instagram.android', 'Recherche', 'Recherche,Search'),
    R('Snapchat', 'com.snapchat.android', 'Spotlight', 'Spotlight')] });
  const addRule = (s, app, pkg, tab, kw) => { s.rules.push(R(app, pkg, tab || '', kw || '')); return s; };
  const editRule = (s, id, p) => { Object.assign(s.rules.find(r => r.id === id) || {}, p); return s; };
  const delRule = (s, id) => { s.rules = s.rules.filter(r => r.id !== id); return s; };
  const moveRule = (s, id, d) => {
    const i = s.rules.findIndex(r => r.id === id), j = i + d;
    if (i >= 0 && j >= 0 && j < s.rules.length) [s.rules[i], s.rules[j]] = [s.rules[j], s.rules[i]];
    return s;
  };
  const weekKey = t => {
    const d = new Date(t); d.setHours(0, 0, 0, 0); d.setDate(d.getDate() - ((d.getDay() + 6) % 7));
    return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
  };
  const log = (s, e) => { s.log.push({ t: e.t || Date.now(), app: e.app, tab: e.tab || '', cat: e.cat || 'autre', min: e.min || 0, ok: !!e.ok }); return s; };
  const review = (s, wk) => {
    const L = s.log.filter(e => weekKey(e.t) === wk), ok = L.filter(e => e.ok), cats = {};
    ok.forEach(e => cats[e.cat] = (cats[e.cat] || 0) + e.min);
    return { wk, asks: L.length, opens: ok.length, refused: L.length - ok.length, minutes: ok.reduce((a, e) => a + e.min, 0), saved: (L.length - ok.length) * 10, cats };
  };
  const archive = s => {
    const cur = weekKey(Date.now());
    [...new Set(s.log.map(e => weekKey(e.t)))].filter(w => w < cur).forEach(w => { s.weeks[w] = review(s, w); });
    s.log = s.log.filter(e => weekKey(e.t) >= cur);
    return s;
  };
  return { def, addRule, editRule, delRule, moveRule, weekKey, log, review, archive };
})();
if (typeof module !== 'undefined') module.exports = Core;
