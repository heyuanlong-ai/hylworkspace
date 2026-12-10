// BizEnglish Coach - application shell, views and state.
(function () {
  const A = window.APP, C = A.cloud, SRS = window.SRS, Coach = A.coach;
  const S = { session: null, profile: null, articles: [], words: [], logs: [], chats: [], plan: null, chat: null, models: null, bootErr: null };
  const START_TOKEN = '[REQUEST:START]';
  const LEVEL_CLASS = { 'A2': 'lv-a2', 'B1': 'lv-b1', 'B1+': 'lv-b1p', 'B2': 'lv-b2', 'B2+': 'lv-b2p', 'C1': 'lv-c1' };
  const TABS = [['today', '今日'], ['discuss', '对话'], ['words', '单词'], ['library', '课程库'], ['progress', '进度']];

  const $ = (sel, root) => (root || document).querySelector(sel);
  const $$ = (sel, root) => Array.from((root || document).querySelectorAll(sel));
  const esc = (s) => String(s == null ? '' : s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const topicLabel = (id) => ((window.TOPICS || []).find(t => t.id === id) || {}).label || id;
  const today = () => SRS.ymd();
  const articleByKey = (k) => S.articles.find(a => a.key === k);
  const lvBadge = (lv) => `<span class="lv ${LEVEL_CLASS[lv] || ''}">${esc(lv)}</span>`;
  const uid = () => (crypto.randomUUID ? crypto.randomUUID() : 'c-' + Date.now() + '-' + Math.random().toString(36).slice(2));

  function toast(msg, type) {
    let el = $('#toast');
    if (!el) { el = document.createElement('div'); el.id = 'toast'; document.body.appendChild(el); }
    el.className = 'toast show ' + (type || '');
    el.textContent = msg;
    clearTimeout(el._t);
    el._t = setTimeout(() => { el.className = 'toast ' + (type || ''); }, 2800);
  }

  function fmtDate(ymd) {
    const [y, m, d] = ymd.split('-').map(Number);
    const x = new Date(y, m - 1, d);
    return `${m}月${d}日 · 周${'日一二三四五六'[x.getDay()]}`;
  }
  function greeting() {
    const h = new Date().getHours();
    if (h < 6) return '夜深了';
    if (h < 12) return '早上好';
    if (h < 14) return '中午好';
    if (h < 18) return '下午好';
    return '晚上好';
  }
  const userName = () => (S.session && S.session.user && S.session.user.name) || 'Learner';

  // ================= boot & auth =================
  function bootScreen(text) { $('#app').innerHTML = `<div class="boot"><div class="spinner"></div><p>${esc(text)}</p></div>`; }
  function bootError(text) { $('#app').innerHTML = `<div class="boot"><div class="err-box"><h2>无法启动应用</h2><p>${esc(text)}</p></div></div>`; }

  async function boot() {
    try { C.init(); } catch (e) { bootError('云服务 SDK 加载失败，请检查网络后刷新页面。'); return; }
    Coach.speech.load();
    Coach.speech.onError = m => toast(m, 'err');
    C.auth.onAuthStateChange((ev) => { if (ev === 'SIGNED_OUT') { S.session = null; S.profile = null; renderLogin(); } });
    const url = new URL(location.href);
    let cbError = '';
    if (url.searchParams.has('code') || url.searchParams.has('error')) {
      bootScreen('正在完成登录…');
      const provider = url.searchParams.get('provider');
      try {
        if (provider !== 'workbuddy' && provider !== 'wechat') throw new Error('授权回调缺少有效的登录方式，请重新登录。');
        const res = await C.auth.handleCallback(provider);
        if (res.error) throw res.error;
        if (res.data) {
          for (const k of ['code', 'state', 'provider']) url.searchParams.delete(k);
          history.replaceState(null, '', `${url.pathname}${url.search}${url.hash}`);
        }
      } catch (e) { cbError = (e && e.message) || '登录失败，请重试。'; }
    }
    const { session } = await C.auth.getSession();
    S.session = session;
    if (!session) { renderLogin(cbError); return; }
    await enterApp();
  }

  async function enterApp() {
    bootScreen('正在加载你的学习数据…');
    try { await loadAll(); }
    catch (e) {
      if (e && e.kind === 'auth') { S.session = null; renderLogin(); return; }
      bootError((e && e.message) || '加载失败'); return;
    }
    if (!S.profile || !S.profile.onboarding_done) { if (!/^#\/onboarding/.test(location.hash)) location.hash = '#/onboarding'; }
    else if (!location.hash || location.hash === '#/' || /^#\/login/.test(location.hash)) location.hash = '#/today';
    route();
  }

  async function loadAll() {
    const [profile, aiRows, words, logs, chats] = await Promise.all([
      C.db.getProfile(), C.db.listArticles(), C.db.listWords(), C.db.listStudyLogs(120), C.db.listChatSessions(60)
    ]);
    S.profile = profile; S.words = words; S.logs = logs; S.chats = chats;
    const norm = (r) => ({
      key: 'ai-' + r.id, id: r.id, title: r.title, level: r.level, topics: r.topics || [], readMinutes: r.read_minutes,
      summaryZh: r.summary_zh, content: r.content || [], vocabulary: r.vocabulary || [], keyPhrases: r.key_phrases || [],
      questions: r.questions || [], source: 'ai', createdAt: r.created_at
    });
    S.articles = window.BUILT_IN_ARTICLES.concat(aiRows.map(norm));
    buildPlan();
  }

  // ================= plan =================
  function buildPlan() {
    if (!S.profile) return;
    const t = today();
    const log = S.logs.find(l => l.study_date === t) || null;
    const readMap = {};
    S.logs.forEach(l => { if (l.read_done) readMap[l.article_key] = l.study_date; });
    const recentTopics = S.logs.filter(l => l.study_date !== t && l.read_done).slice(0, 5).flatMap(l => (articleByKey(l.article_key) || {}).topics || []);
    const interests = S.profile.interests || [];
    const ranked = SRS.recommend({ articles: S.articles, level: S.profile.level, interests, readMap, recentTopics, seed: S.profile.id + t });
    let article = log ? articleByKey(log.article_key) : null;
    if (!article) article = ranked[0];
    const known = new Map(S.words.map(w => [w.word.toLowerCase(), w]));
    const newWords = (article.vocabulary || []).filter(v => !known.has(v.word.toLowerCase()));
    const newKeys = new Set(newWords.map(v => v.word.toLowerCase()));
    const dueWords = S.words.filter(w => SRS.isDue(w, t) && !newKeys.has(w.word.toLowerCase()));
    S.plan = { date: t, article, log, newWords, dueWords: dueWords.slice(0, 12), ranked, rankedIdx: Math.max(0, ranked.indexOf(article)), readMap, recentTopics, interests };
  }

  async function ensureLog() {
    const p = S.plan;
    if (p.log) return p.log;
    p.log = await C.db.saveStudyLog(null, { study_date: p.date, article_key: p.article.key, article_title: p.article.title, level: p.article.level });
    S.logs.unshift(p.log);
    const streak = SRS.nextStreak(S.profile, p.date);
    if (streak !== S.profile.streak_days || S.profile.last_study_date !== p.date) {
      S.profile = await C.db.saveProfile(S.profile, { streak_days: streak, last_study_date: p.date });
    }
    return p.log;
  }
  async function patchLog(patch) {
    await ensureLog();
    const log = await C.db.saveStudyLog(S.plan.log, patch);
    Object.assign(S.plan.log, log);
  }
  async function addPoints(n) {
    if (!n) return;
    S.profile = await C.db.saveProfile(S.profile, { total_points: (S.profile.total_points || 0) + n });
  }

  // ================= shell & router =================
  function renderShell(active) {
    if (!$('#shell')) {
      const p = S.profile || {};
      const initial = (userName() || 'L').trim().charAt(0).toUpperCase();
      $('#app').innerHTML = `
        <div id="shell">
          <header class="topbar">
            <a class="brand" href="#/today"><span class="logo">B</span><span class="brand-name">BizEnglish Coach</span></a>
            <nav class="tabs">${TABS.map(([id, l]) => `<a href="#/${id}" data-tab="${id}">${l}</a>`).join('')}</nav>
            <div class="userbox">
              <span class="chip" id="chip-streak" title="连续学习天数">🔥 ${p.streak_days || 0}</span>
              <span class="chip" id="chip-points" title="积分">⭐ ${p.total_points || 0}</span>
              <span class="chip lv-chip" id="chip-level">${esc(p.level)}</span>
              <div class="avatar" title="${esc(userName())}">${esc(initial)}</div>
              <button class="icon-btn" id="btn-logout" title="退出登录">⎋</button>
            </div>
          </header>
          <main id="view" class="container"></main>
          <nav class="bottomnav">${TABS.map(([id, l]) => `<a href="#/${id}" data-tab="${id}">${l}</a>`).join('')}</nav>
        </div>`;
      $('#btn-logout').addEventListener('click', async () => {
        if (!await confirmBox('确定退出登录吗？学习记录已保存在云端。')) return;
        try { await C.auth.signOut(); } catch (e) { toast(e.message || '退出失败', 'err'); }
        S.session = null; renderLogin();
      });
    }
    $$('#shell [data-tab]').forEach(a => a.classList.toggle('active', a.dataset.tab === active));
    const pr = S.profile || {};
    $('#chip-streak').textContent = `🔥 ${pr.streak_days || 0}`;
    $('#chip-points').textContent = `⭐ ${pr.total_points || 0}`;
    $('#chip-level').textContent = pr.level || '–';
    window.scrollTo(0, 0);
  }

  function route() {
    Coach.speech.stop();
    if (!S.session) { renderLogin(); return; }
    const h = (location.hash || '#/today').replace(/^#\/?/, '');
    const [name, arg] = h.split('/');
    if (name === 'onboarding') { renderShell(''); viewOnboarding(); return; }
    if (!S.profile || !S.profile.onboarding_done) { location.hash = '#/onboarding'; return; }
    buildPlan();
    const views = { today: viewToday, read: () => viewRead(arg), words: viewWords, discuss: viewDiscuss, progress: viewProgress, library: viewLibrary };
    const fn = views[name] || viewToday;
    renderShell(views[name] ? name : 'today');
    try { fn(arg); } catch (e) { $('#view').innerHTML = `<div class="err-box"><p>${esc((e && e.message) || '页面加载失败')}</p></div>`; }
  }

  function confirmBox(text) {
    return new Promise(resolve => {
      const el = document.createElement('div');
      el.className = 'modal-mask';
      el.innerHTML = `<div class="modal"><p>${esc(text)}</p><div class="modal-actions"><button class="btn ghost" data-x="0">取消</button><button class="btn primary" data-x="1">确定</button></div></div>`;
      document.body.appendChild(el);
      el.addEventListener('click', e => {
        const b = e.target.closest('[data-x]');
        if (b) { el.remove(); resolve(b.dataset.x === '1'); }
        else if (e.target === el) { el.remove(); resolve(false); }
      });
    });
  }

  // ================= login =================
  function renderLogin(err) {
    $('#app').innerHTML = `
      <div class="auth-wrap">
        <div class="auth-card">
          <div class="logo-lg">B</div>
          <h1>BizEnglish Coach</h1>
          <p class="tagline">每天一篇商务英语文章 · AI 教练陪你讨论 · 单词智能复习</p>
          <button class="btn primary big" id="btn-wb">使用 WorkBuddy 登录</button>
          <div class="divider"><span>或使用邮箱验证码</span></div>
          <form id="otp-form" autocomplete="off">
            <input class="input" type="email" id="otp-email" placeholder="邮箱地址" required>
            <div class="row">
              <input class="input" id="otp-code" placeholder="验证码" inputmode="numeric">
              <button type="button" class="btn ghost" id="btn-send">获取验证码</button>
            </div>
            <button class="btn big" type="submit">登录 / 注册</button>
          </form>
          <p class="msg ${err ? 'err' : ''}" id="auth-msg">${esc(err || '')}</p>
          <p class="fine">学习记录保存在你的账号下，仅自己可见。</p>
        </div>
      </div>`;
    let pending = null;
    const msg = (t, isErr) => { const m = $('#auth-msg'); m.textContent = t || ''; m.className = 'msg ' + (isErr ? 'err' : 'ok'); };
    $('#btn-wb').addEventListener('click', async () => {
      const b = $('#btn-wb'); b.disabled = true; msg('正在跳转到 WorkBuddy 授权…');
      try { await C.auth.signInWorkBuddy(); } catch (e) { b.disabled = false; msg(e.message || '无法发起登录', true); }
    });
    $('#btn-send').addEventListener('click', async () => {
      const email = $('#otp-email').value.trim();
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) { msg('请输入正确的邮箱地址', true); return; }
      const b = $('#btn-send'); b.disabled = true; msg('');
      try {
        pending = await C.auth.sendEmailOtp(email);
        msg('验证码已发送，请查收邮件（也可能在垃圾邮件里）');
        let left = 60; const tick = () => { if (left <= 0) { b.disabled = false; b.textContent = '获取验证码'; return; } b.textContent = `${left--} 秒后重发`; setTimeout(tick, 1000); }; tick();
      } catch (e) { b.disabled = false; msg(e.message || '发送失败', true); }
    });
    $('#otp-form').addEventListener('submit', async e => {
      e.preventDefault();
      const email = $('#otp-email').value.trim(), code = $('#otp-code').value.trim();
      if (!pending || pending.email !== email) { msg('请先为当前邮箱获取验证码', true); return; }
      if (!code) { msg('请输入验证码', true); return; }
      msg('正在登录…');
      try {
        await C.auth.verifyEmailOtp(pending, code);
        const { session } = await C.auth.getSession();
        S.session = session;
        if (session) await enterApp(); else msg('登录未完成，请重试', true);
      } catch (err) { msg(err.message || '验证失败', true); }
    });
  }

  // ================= onboarding =================
  function viewOnboarding() {
    const p = S.profile || {};
    const sel = {
      level: p.level || 'B1',
      interests: (p.interests && p.interests.length) ? p.interests : ['meetings', 'customers', 'emails', 'presentations', 'smalltalk'],
      minutes: p.daily_minutes || 20
    };
    const levels = ['A2', 'B1', 'B2', 'C1'];
    $('#view').innerHTML = `
      <section class="onboard">
        <p class="eyebrow">欢迎，${esc(userName())}</p>
        <h1>三步设置你的学习计划</h1>
        <p class="sub">我们会根据你的水平和兴趣，每天推荐合适的文章和单词。</p>
        <div class="card">
          <h3><span class="num">1</span> 你现在的英语水平？</h3>
          <div class="level-grid">${levels.map(l => `<button class="level-opt ${sel.level === l ? 'on' : ''}" data-level="${l}"><b>${l}</b><span>${esc(SRS.LEVEL_INFO[l].desc)}</span></button>`).join('')}</div>
        </div>
        <div class="card">
          <h3><span class="num">2</span> 你最想练哪些商务场景？<small>可多选</small></h3>
          <div class="chips">${window.TOPICS.map(t => `<button class="chip-btn ${sel.interests.includes(t.id) ? 'on' : ''}" data-topic="${t.id}">${esc(t.label)}</button>`).join('')}</div>
        </div>
        <div class="card">
          <h3><span class="num">3</span> 每天打算学多久？</h3>
          <div class="chips">${[10, 20, 30, 45].map(m => `<button class="chip-btn ${sel.minutes === m ? 'on' : ''}" data-min="${m}">${m} 分钟</button>`).join('')}</div>
          <p class="fine">目标已设为：<b>流利的商务英语沟通（C1）</b>。之后可在“进度”页调整。</p>
        </div>
        <button class="btn primary big" id="btn-start">开始学习</button>
      </section>`;
    $('.onboard').addEventListener('click', e => {
      const lv = e.target.closest('[data-level]');
      if (lv) { sel.level = lv.dataset.level; $$('.level-opt').forEach(b => b.classList.toggle('on', b === lv)); }
      const tp = e.target.closest('[data-topic]');
      if (tp) { const id = tp.dataset.topic; const i = sel.interests.indexOf(id); if (i >= 0) sel.interests.splice(i, 1); else sel.interests.push(id); tp.classList.toggle('on'); }
      const mn = e.target.closest('[data-min]');
      if (mn) { sel.minutes = Number(mn.dataset.min); $$('[data-min]').forEach(b => b.classList.toggle('on', b === mn)); }
    });
    $('#btn-start').addEventListener('click', async () => {
      if (!sel.interests.length) { toast('请至少选择一个商务场景', 'err'); return; }
      const b = $('#btn-start'); b.disabled = true; b.textContent = '保存中…';
      try {
        S.profile = await C.db.saveProfile(S.profile, { level: sel.level, target_level: 'C1', interests: sel.interests, daily_minutes: sel.minutes, goal: 'Fluent business communication', onboarding_done: true });
        buildPlan(); location.hash = '#/today';
      } catch (err) { toast(err.message || '保存失败', 'err'); b.disabled = false; b.textContent = '开始学习'; }
    });
  }

  // ================= today =================
  function viewToday() {
    const p = S.plan, log = p.log || {};
    const readDone = !!log.read_done;
    const nNew = p.newWords.length, nDue = p.dueWords.length;
    const wordsDone = (log.words_new || 0) + (log.words_reviewed || 0);
    const wordsTotal = nNew + nDue;
    const chatDone = (log.chat_turns || 0) >= 3;
    const readCount = S.logs.filter(l => l.read_done).length;
    const minutes = SRS.readingMinutes(p.article);
    const reasons = SRS.explainChoice(p.article, S.profile.level, p.interests, p.readMap, p.recentTopics);
    const stepState = (done) => done ? '<span class="done">✓</span>' : '<span class="todo">○</span>';
    $('#view').innerHTML = `
      <section class="hero">
        <div>
          <p class="eyebrow">${greeting()}，${esc(userName())} · ${fmtDate(p.date)}</p>
          <h1>Today's Plan</h1>
          <p class="sub">目标：流利商务沟通 · 当前 ${esc(S.profile.level)} → ${esc(S.profile.target_level)} · 每天 ${S.profile.daily_minutes} 分钟</p>
        </div>
        <div class="stat-row">
          <div class="stat"><b>${S.profile.streak_days || 0}</b><span>连续天数</span></div>
          <div class="stat"><b>${readCount}</b><span>已读文章</span></div>
          <div class="stat"><b>${S.words.filter(w => w.status === 'mastered').length}</b><span>已掌握单词</span></div>
          <div class="stat"><b>${S.profile.total_points || 0}</b><span>积分</span></div>
        </div>
      </section>
      <section class="steps">
        <a class="step ${readDone ? 'ok' : ''}" href="#/read">${stepState(readDone)}<div><b>Read</b><span>${esc(p.article.title)} · ${minutes} 分钟</span></div></a>
        <a class="step ${wordsDone >= wordsTotal && wordsTotal ? 'ok' : ''}" href="#/words">${stepState(wordsDone >= wordsTotal && wordsTotal)}<div><b>Words</b><span>${nNew} 个新词 · ${nDue} 个复习${wordsTotal ? ` · ${wordsDone}/${wordsTotal}` : ''}</span></div></a>
        <a class="step ${chatDone ? 'ok' : ''}" href="#/discuss">${stepState(chatDone)}<div><b>Discuss</b><span>和 AI 教练用英语讨论 · ${log.chat_turns || 0} 轮</span></div></a>
      </section>
      <section class="card article-card">
        <div class="card-head">
          <div class="meta">${lvBadge(p.article.level)} ${p.article.topics.map(t => `<span class="topic">${esc(topicLabel(t))}</span>`).join('')}${p.article.source === 'ai' ? '<span class="topic ai">AI 生成</span>' : ''}</div>
          <h2>${esc(p.article.title)}</h2>
          <p class="summary">${esc(p.article.summaryZh || '')}</p>
          <p class="excerpt">“${esc((p.article.content[0] || '').slice(0, 140))}…”</p>
          <div class="why"><b>为什么推荐</b>${reasons.map(r => `<span>${esc(r)}</span>`).join('')}</div>
        </div>
        <div class="card-actions">
          <a class="btn primary" href="#/read">${readDone ? '再读一遍' : '开始阅读'}</a>
          <button class="btn ghost" id="btn-swap">换一篇</button>
          <a class="btn ghost" href="#/library">✨ AI 生成文章</a>
        </div>
        <p class="fine" id="swap-info">第 ${p.rankedIdx + 1} / ${p.ranked.length} 篇候选</p>
      </section>
      ${nDue ? `<section class="banner"><span>🔔</span> 今天有 <b>${nDue}</b> 个单词到了复习时间，学完今天的文章后去“单词”页复习一下。</section>` : ''}
      <section class="card">
        <h3>今天可以这样开始</h3>
        <ol class="howto">
          <li><b>读文章</b>：点击高亮单词看释义，留意 Key phrases。</li>
          <li><b>学单词</b>：用“认识 / 不认识”给单词打分，系统会安排下次复习时间。</li>
          <li><b>聊一聊</b>：和教练 Alex 用英语讨论文章里发生了什么，他会顺便纠正你的表达。</li>
        </ol>
      </section>`;
    $('#btn-swap').addEventListener('click', async () => {
      const next = p.ranked[(p.rankedIdx + 1) % p.ranked.length];
      const b = $('#btn-swap'); b.disabled = true;
      try {
        await ensureLog();
        const log = await C.db.saveStudyLog(p.log, { article_key: next.key, article_title: next.title, level: next.level, read_done: false });
        Object.assign(p.log, log);
        buildPlan(); viewToday();
      } catch (e) { toast(e.message || '切换失败', 'err'); b.disabled = false; }
    });
  }

  // ================= read =================
  function highlight(html, vocab) {
    const words = vocab.map(v => v.word).filter(Boolean).sort((a, b) => b.length - a.length).map(w => w.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'));
    if (!words.length) return html;
    // protect HTML entities so vocabulary never matches inside &amp; / &quot; etc.
    const ents = [];
    const protectedHtml = html.replace(/&(?:amp|lt|gt|quot|#39);/g, m => { ents.push(m); return `\uE000${ents.length - 1}\uE001`; });
    const re = new RegExp(`\\b(${words.join('|')})\\b`, 'gi');
    return protectedHtml.replace(re, m => `<span class="w">${m}</span>`).replace(/\uE000(\d+)\uE001/g, (m, i) => ents[Number(i)]);
  }
  function viewRead(key) {
    const a = key ? articleByKey(decodeURIComponent(key)) : (S.plan && S.plan.article);
    if (!a) { location.hash = '#/today'; return; }
    const vocabMap = new Map((a.vocabulary || []).map(v => [v.word.toLowerCase(), v]));
    const done = S.logs.some(l => l.read_done && l.article_key === a.key && l.study_date === today());
    $('#view').innerHTML = `
      <article class="paper">
        <a class="back" href="#/today">← 返回今日</a>
        <div class="meta">${lvBadge(a.level)} ${a.topics.map(t => `<span class="topic">${esc(topicLabel(t))}</span>`).join('')}<span class="topic">${SRS.wordCount(a)} 词 · ${SRS.readingMinutes(a)} 分钟</span>${a.source === 'ai' ? '<span class="topic ai">AI 生成</span>' : ''}</div>
        <h1>${esc(a.title)}</h1>
        ${a.summaryZh ? `<p class="summary">${esc(a.summaryZh)}</p>` : ''}
        <p class="fine">点击高亮单词查看释义</p>
        <div class="paragraphs" id="paragraphs">${a.content.map(p => `<p>${highlight(esc(p), a.vocabulary || [])}</p>`).join('')}</div>
        ${(a.keyPhrases || []).length ? `<div class="card inner"><h3>Key phrases · 实用表达</h3><ul class="phrases">${a.keyPhrases.map(k => `<li><b>${esc(k.phrase)}</b><span>${esc(k.meaning)}</span></li>`).join('')}</ul></div>` : ''}
        <div class="card-actions sticky">
          <button class="btn primary" id="btn-read-done">${done ? '✓ 已读完，去学单词' : '读完，开始学单词'}</button>
          <a class="btn" href="#/discuss">💬 和 AI 教练讨论</a>
        </div>
      </article>
      <div class="popover" id="pop"></div>`;
    $('#paragraphs').addEventListener('click', e => {
      const w = e.target.closest('.w');
      if (!w) return;
      const v = vocabMap.get(w.textContent.toLowerCase());
      const pop = $('#pop');
      if (!v) return;
      const known = S.words.some(x => x.word.toLowerCase() === v.word.toLowerCase());
      pop.innerHTML = `<div class="pop-head"><b>${esc(v.word)}</b>${v.ipa ? `<span class="ipa">${esc(v.ipa)}</span>` : ''}${v.pos ? `<span class="pos">${esc(v.pos)}</span>` : ''}<button class="icon-btn" id="pop-tts" title="朗读">🔊</button></div>
        <div class="meaning">${esc(v.meaning)}</div>
        ${v.example ? `<div class="example">“${esc(v.example)}”</div>` : ''}
        <div class="pop-foot">${known ? '<span class="ok-text">已在我的单词本</span>' : '<button class="btn small" id="pop-add">+ 加入单词本</button>'}<button class="btn small ghost" id="pop-close">关闭</button></div>`;
      const r = w.getBoundingClientRect();
      pop.classList.add('show');
      const top = Math.min(window.innerHeight - pop.offsetHeight - 12, r.bottom + 8);
      pop.style.top = `${Math.max(8, top)}px`;
      pop.style.left = `${Math.max(8, Math.min(window.innerWidth - pop.offsetWidth - 8, r.left))}px`;
      $('#pop-close').addEventListener('click', () => pop.classList.remove('show'));
      $('#pop-tts').addEventListener('click', e => Coach.speech.toggle(v.word, e.currentTarget));
      const add = $('#pop-add');
      if (add) add.addEventListener('click', async () => {
        add.disabled = true;
        try {
          await C.db.saveWord(null, { word: v.word, ipa: v.ipa || '', pos: v.pos || '', meaning: v.meaning, example: v.example || '', article_key: a.key, box: 1, reps: 0, lapses: 0, status: 'new', due_date: today(), last_reviewed_at: null });
          S.words.push({ word: v.word, ipa: v.ipa, pos: v.pos, meaning: v.meaning, example: v.example, article_key: a.key, box: 1, reps: 0, lapses: 0, status: 'new', due_date: today() });
          buildPlan(); toast('已加入单词本');
          pop.querySelector('.pop-foot').innerHTML = '<span class="ok-text">已在我的单词本</span><button class="btn small ghost" id="pop-close">关闭</button>';
          $('#pop-close').addEventListener('click', () => pop.classList.remove('show'));
        } catch (err) { toast(err.message || '保存失败', 'err'); add.disabled = false; }
      });
    });
    document.addEventListener('click', (e) => { const pop = $('#pop'); if (pop && pop.classList.contains('show') && !e.target.closest('.popover') && !e.target.closest('.w')) pop.classList.remove('show'); });
    $('#btn-read-done').addEventListener('click', async () => {
      const b = $('#btn-read-done'); b.disabled = true; b.textContent = '保存中…';
      try {
        if (!done) {
          await ensureLog();
          if (S.plan.log.article_key !== a.key) {
            const log = await C.db.saveStudyLog(S.plan.log, { article_key: a.key, article_title: a.title, level: a.level });
            Object.assign(S.plan.log, log);
          }
          await patchLog({ read_done: true });
          await addPoints(SRS.POINTS.read);
        }
        buildPlan(); location.hash = '#/words';
      } catch (e) { toast(e.message || '保存失败', 'err'); b.disabled = false; }
    });
  }

  // ================= words =================
  function viewWords() {
    const p = S.plan;
    const queue = [
      ...p.newWords.map(v => ({ type: 'new', v })),
      ...p.dueWords.map(w => ({ type: 'due', w }))
    ];
    const state = { idx: 0, flipped: false, results: { new: 0, review: 0 } };
    if (!queue.length) {
      $('#view').innerHTML = `<section class="card center"><h2>今天的单词任务完成了 🎉</h2><p>没有需要学习的生词或到期复习。<br>可以去<a href="#/discuss">和教练聊聊</a>，或在<a href="#/library">课程库</a>找一篇新文章。</p></section>${wordBankHtml()}`;
      bindWordBank();
      return;
    }
    $('#view').innerHTML = `
      <section class="words-view">
        <div class="words-head">
          <div><p class="eyebrow">Words · ${fmtDate(p.date)}</p><h1>今日单词</h1></div>
          <div class="progress-pill"><b id="w-idx">1</b> / ${queue.length} · <span id="w-kind"></span></div>
        </div>
        <div class="flashcard" id="flashcard"></div>
        <div class="fc-actions" id="fc-actions"></div>
        <p class="fine">评分决定下次复习时间：1 → 3 → 7 → 16 → 35 天。</p>
      </section>
      ${wordBankHtml()}`;
    bindWordBank();
    const card = $('#flashcard'), actions = $('#fc-actions');

    function render() {
      if (state.idx >= queue.length) return finish();
      const item = queue[state.idx];
      const isNew = item.type === 'new';
      const v = isNew ? item.v : item.w;
      $('#w-idx').textContent = state.idx + 1;
      $('#w-kind').textContent = isNew ? '新词' : '复习';
      card.className = 'flashcard' + (state.flipped ? ' flipped' : '');
      const ipa = v.ipa || '';
      card.innerHTML = `
        <div class="fc-inner">
          <div class="fc-front">
            <span class="fc-tag">${isNew ? 'NEW' : 'REVIEW'}</span>
            <div class="fc-word">${esc(v.word)}</div>
            ${ipa ? `<div class="ipa">${esc(ipa)}</div>` : ''}
            <div class="fc-hint">${state.flipped ? '' : (isNew ? '点击卡片查看释义' : '先回忆一下意思，再翻开')}</div>
            <button class="icon-btn fc-tts" title="朗读">🔊</button>
          </div>
          <div class="fc-back">
            <div class="fc-word sm">${esc(v.word)} ${v.pos ? `<span class="pos">${esc(v.pos)}</span>` : ''}</div>
            <div class="fc-meaning">${esc(v.meaning)}</div>
            ${v.example ? `<div class="example">“${esc(v.example)}”</div>` : ''}
            <button class="icon-btn fc-tts" title="朗读例句">🔊</button>
          </div>
        </div>`;
      const ttsBtns = card.querySelectorAll('.fc-tts');
      ttsBtns.forEach((b, bi) => b.addEventListener('click', (e) => { e.stopPropagation(); Coach.speech.toggle(bi === 0 ? v.word : (v.example ? `${v.word}. ${v.example}` : v.word), e.currentTarget); }));
      if (!state.flipped) {
        actions.innerHTML = `<button class="btn big" id="fc-flip">翻开看释义</button>`;
        $('#fc-flip').addEventListener('click', () => { state.flipped = true; render(); });
      } else if (isNew) {
        actions.innerHTML = `<button class="btn ghost big" id="fc-no">😅 有点难</button><button class="btn primary big" id="fc-yes">🙂 我记住了</button>`;
        $('#fc-yes').addEventListener('click', () => grade(item, true));
        $('#fc-no').addEventListener('click', () => grade(item, false));
      } else {
        actions.innerHTML = `<button class="btn ghost big" id="fc-no">😩 不认识</button><button class="btn primary big" id="fc-yes">😀 认识</button>`;
        $('#fc-yes').addEventListener('click', () => grade(item, true));
        $('#fc-no').addEventListener('click', () => grade(item, false));
      }
    }
    card.addEventListener('click', () => { if (!state.flipped) { state.flipped = true; render(); } });

    async function grade(item, known) {
      const v = item.type === 'new' ? item.v : item.w;
      const prevBox = item.type === 'new' ? 1 : item.w.box;
      const r = SRS.review(prevBox, known);
      const t = today();
      const row = {
        word: v.word, ipa: v.ipa || '', pos: v.pos || '', meaning: v.meaning, example: v.example || '', article_key: v.article_key || p.article.key,
        box: r.box, reps: (item.type === 'new' ? 0 : item.w.reps || 0) + 1, lapses: (item.type === 'new' ? 0 : item.w.lapses || 0) + r.lapsesDelta,
        status: r.status, due_date: SRS.dueDateFor(r.box, t), last_reviewed_at: new Date().toISOString()
      };
      actions.innerHTML = '<div class="spinner sm"></div>';
      try {
        const saved = await C.db.saveWord(item.type === 'new' ? null : item.w, row);
        if (item.type === 'new') { S.words.push(saved); state.results.new++; await patchLog({ words_new: (S.plan.log.words_new || 0) + 1 }); await addPoints(SRS.POINTS.newWord); }
        else { const i = S.words.findIndex(x => x.id === saved.id); if (i >= 0) S.words[i] = saved; state.results.review++; await patchLog({ words_reviewed: (S.plan.log.words_reviewed || 0) + 1 }); await addPoints(SRS.POINTS.reviewWord); }
        state.idx++; state.flipped = false; render();
      } catch (e) { toast(e.message || '保存失败', 'err'); render(); }
    }
    function finish() {
      buildPlan();
      $('#view').innerHTML = `
        <section class="card center done-card">
          <div class="big-emoji">🎉</div>
          <h2>今日单词完成！</h2>
          <p>学了 <b>${state.results.new}</b> 个新词，复习了 <b>${state.results.review}</b> 个单词。<br>明天记得回来复习哦。</p>
          <div class="card-actions center"><a class="btn primary" href="#/discuss">💬 去和 AI 教练讨论</a><a class="btn ghost" href="#/today">返回今日</a></div>
        </section>${wordBankHtml()}`;
      bindWordBank();
    }
    render();
  }

  function wordBankHtml() {
    return `<section class="card"><h3>我的单词本 <small>${S.words.length} 个</small></h3>
      ${S.words.length ? `<div class="table-wrap"><table class="table"><thead><tr><th>单词</th><th>释义</th><th>状态</th><th>下次复习</th><th></th></tr></thead><tbody>
      ${S.words.slice().sort((a, b) => (a.due_date > b.due_date ? 1 : -1)).map(w => `<tr><td><b>${esc(w.word)}</b>${w.ipa ? `<span class="ipa">${esc(w.ipa)}</span>` : ''}</td><td>${esc(w.meaning)}</td><td><span class="pill ${w.status}">${w.status === 'mastered' ? '已掌握' : w.status === 'new' ? '未学习' : '学习中'}</span></td><td>${esc(w.due_date)}</td><td><button class="icon-btn bank-tts" data-tts="${esc(w.word)}" title="朗读">🔊</button></td></tr>`).join('')}
      </tbody></table></div>` : '<p class="fine">还没有单词。读完今天的文章并学习生词后，这里会出现你的单词本。</p>'}</section>`;
  }
  function bindWordBank() { $$('.bank-tts').forEach(b => b.addEventListener('click', () => Coach.speech.toggle(b.dataset.tts, b))); }

  // ================= discuss (AI coach) =================
  function viewDiscuss() {
    const a = S.plan.article;
    const t = today();
    let row = S.chats.find(r => r.article_key === a.key && String(r.created_at).slice(0, 10) === t);
    const conversationId = row ? row.conversation_id : uid();
    const chat = S.chat = { article: a, row, conversationId, messages: row ? (row.messages || []) : [], busy: false, controller: null, autoTts: false, report: row ? row.report : null, calls: [] };
    $('#view').innerHTML = `
      <section class="discuss">
        <aside class="side">
          <div class="card">
            <div class="meta">${lvBadge(a.level)} ${a.topics.map(x => `<span class="topic">${esc(topicLabel(x))}</span>`).join('')}</div>
            <h3>${esc(a.title)}</h3>
            <p class="fine">${esc(a.summaryZh || '')}</p>
            <a class="link" href="#/read/${encodeURIComponent(a.key)}">打开全文 ↗</a>
          </div>
          <div class="card">
            <h4>可以这样回答</h4>
            <div class="suggest" id="suggest">${(a.questions || []).map(q => `<button class="suggest-btn" data-q="${esc(q)}">${esc(q)}</button>`).join('')}</div>
          </div>
          ${(a.keyPhrases || []).length ? `<div class="card"><h4>实用表达</h4><ul class="phrases sm">${a.keyPhrases.map(k => `<li><b>${esc(k.phrase)}</b><span>${esc(k.meaning)}</span></li>`).join('')}</ul></div>` : ''}
        </aside>
        <section class="chatcard">
          <header class="chat-head">
            <div><div class="avatar coach-av">A</div><div><b>Alex</b><span class="fine">商务英语教练 · 用英语和你讨论文章，并给出中文小提示</span></div></div>
            <div class="chat-tools">
              <label class="switch" title="自动朗读教练的回复"><input type="checkbox" id="auto-tts"> 🔊 自动朗读</label>
              <select id="model-sel" class="input sm" title="模型"></select>
              <button class="btn small" id="btn-report" ${chat.report ? 'disabled' : ''}>${chat.report ? '已生成报告' : '结束并生成报告'}</button>
            </div>
          </header>
          <div class="chat-log" id="chat-log"></div>
          ${chat.report ? `<div id="report-slot"></div>` : ''}
          <footer class="composer">
            <button class="icon-btn" id="btn-hint" title="给我一些回答提示">💡</button>
            <textarea id="chat-input" class="input" rows="1" placeholder="Type your answer in English… (Enter 发送，Shift+Enter 换行)"></textarea>
            <button class="icon-btn mic" id="btn-mic" title="语音输入" style="${Coach.stt.supported ? '' : 'display:none'}">🎤</button>
            <button class="btn primary" id="btn-send">发送</button>
            <button class="btn danger-ghost" id="btn-stop" style="display:none">停止</button>
          </footer>
          <p class="fine" id="chat-status"></p>
        </section>
      </section>`;

    const log = $('#chat-log'), input = $('#chat-input'), status = $('#chat-status');

    function displayOf(m) {
      if (m.display !== undefined) return m.display;
      if (m.content.indexOf(Coach.HINT_TOKEN) === 0) return '💡 请给我一些回答提示';
      if (m.content.indexOf(START_TOKEN) === 0) return '';
      return m.content;
    }
    function msgHtml(m, i, id) {
      if (m.role === 'user') {
        const d = displayOf(m);
        if (!d) return '';
        return `<div class="msg user" ${id ? `id="${id}"` : ''}><div class="bubble">${esc(d)}</div></div>`;
      }
      const p = Coach.parseCoach(m.content);
      return `<div class="msg coach" ${i != null ? `data-i="${i}"` : ''} ${id ? `id="${id}"` : ''}><div class="avatar-sm">A</div><div class="body"><div class="bubble"><span class="btext">${esc(p.reply)}</span><button class="icon-btn tts" title="朗读">🔊</button></div>${p.tip ? `<div class="tip">💡 <span class="ttext">${esc(p.tip)}</span></div>` : ''}</div></div>`;
    }
    function renderAll() {
      log.innerHTML = chat.messages.map((m, i) => msgHtml(m, i)).join('') || '<div class="empty-chat">正在请教练开场…</div>';
      scrollBottom();
    }
    function scrollBottom() { log.scrollTop = log.scrollHeight; }
    function setBusy(b) {
      chat.busy = b;
      $('#btn-send').disabled = b; $('#btn-hint').disabled = b;
      $('#btn-stop').style.display = b ? '' : 'none';
      status.textContent = b ? 'Alex 正在输入…' : '';
    }

    log.addEventListener('click', e => {
      const t = e.target.closest('.tts');
      if (t) { const m = chat.messages[Number(t.closest('.msg').dataset.i)]; if (m) Coach.speech.toggle(Coach.parseCoach(m.content).reply, t); }
    });

    // suggestions
    $('#suggest').addEventListener('click', e => { const b = e.target.closest('.suggest-btn'); if (b) send(b.dataset.q); });
    $('#btn-hint').addEventListener('click', () => send(null, true));
    $('#auto-tts').addEventListener('change', e => { chat.autoTts = e.target.checked; if (chat.autoTts) { Coach.speech.unlock(); toast('已开启自动朗读，Alex 的回复会自动读出来'); } else Coach.speech.stop(); });
    input.addEventListener('keydown', e => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); send(input.value); } });
    input.addEventListener('input', () => { input.style.height = 'auto'; input.style.height = Math.min(120, input.scrollHeight) + 'px'; });
    $('#btn-send').addEventListener('click', () => send(input.value));
    $('#btn-stop').addEventListener('click', () => { if (chat.controller) chat.controller.abort(); });

    // model list
    C.llm.pickModel().then(res => { S.models = res; $('#model-sel').innerHTML = res.list.map(m => `<option value="${esc(m.id)}" ${m.id === res.current.id ? 'selected' : ''}>${esc(m.name || m.id)}</option>`).join(''); }).catch(() => { $('#model-sel').innerHTML = '<option>默认模型</option>'; });
    $('#model-sel').addEventListener('change', e => { C.llm.setModel(e.target.value); toast('已切换模型，下一条消息生效'); });

    // speech input
    let rec = null;
    $('#btn-mic').addEventListener('click', () => {
      if (rec) { try { rec.stop(); } catch (e) { /* ignore */ } rec = null; return; }
      rec = Coach.stt.listen({
        onResult: (fin, inter) => { input.value = (fin + ' ' + inter).trim(); $('#btn-mic').classList.add('on'); status.textContent = '正在聆听…说完后点击麦克风结束'; },
        onEnd: () => { $('#btn-mic').classList.remove('on'); rec = null; status.textContent = ''; input.focus(); },
        onError: (m) => { $('#btn-mic').classList.remove('on'); rec = null; toast(m, 'err'); }
      });
    });

    function rateOk() {
      const now = Date.now();
      chat.calls = chat.calls.filter(x => now - x < 600000);
      if (chat.calls.length >= 40) return '今天聊得够多啦，休息十分钟再来。';
      chat.calls.push(now);
      return null;
    }

    async function runTurn(userContent, display) {
      const limited = rateOk();
      if (limited) { toast(limited, 'err'); return; }
      const userMsg = { role: 'user', content: userContent, display };
      chat.messages.push(userMsg);
      const html = msgHtml(userMsg);
      if (html) { if ($('.empty-chat')) log.innerHTML = ''; log.insertAdjacentHTML('beforeend', html); }
      scrollBottom();
      setBusy(true);
      const asst = { role: 'assistant', content: '' };
      const id = 'm-' + Date.now();
      log.insertAdjacentHTML('beforeend', `<div class="msg coach" id="${id}"><div class="avatar-sm">A</div><div class="body"><div class="bubble"><span class="btext"><span class="dots">●●●</span></span></div><div class="tip" style="display:none">💡 <span class="ttext"></span></div></div></div>`);
      scrollBottom();
      chat.controller = new AbortController();
      const history = chat.messages.filter(m => m !== asst).slice(-24);
      const messages = [{ role: 'system', content: Coach.chatSystemPrompt(a, S.profile.level) }, ...history.map(m => ({ role: m.role, content: m.content }))];
      let text = '';
      let pushed = false;
      try {
        await C.llm.stream({
          messages, conversationId: chat.conversationId, signal: chat.controller.signal,
          onDelta: (d, full) => {
            text = full;
            const p = Coach.parseCoach(full);
            const el = $('#' + id);
            if (!el) return;
            el.querySelector('.btext').textContent = p.reply || '…';
            const tip = el.querySelector('.tip');
            if (p.tip) { tip.style.display = ''; tip.querySelector('.ttext').textContent = p.tip; }
            scrollBottom();
          }
        });
        asst.content = text;
        chat.messages.push(asst);
        pushed = true;
        const elDone = $('#' + id);
        if (elDone) elDone.dataset.i = String(chat.messages.length - 1);
        const p = Coach.parseCoach(text);
        if (chat.autoTts && p.reply) Coach.speech.speak(p.reply, elDone ? elDone.querySelector('.tts') : null);
        if (!p.reply && !p.tip) throw { kind: 'empty', message: 'AI 没有返回内容，请再试一次。' };
        // persist
        await persist();
        if (display !== '') {
          await patchLog({ chat_turns: (S.plan.log.chat_turns || 0) + 1 });
          await addPoints(SRS.POINTS.chatTurn);
        }
      } catch (e) {
        const el = $('#' + id);
        if (e && e.kind === 'abort') {
          if (text.trim()) { asst.content = text; chat.messages.push(asst); if (el) el.dataset.i = String(chat.messages.length - 1); await persist(); }
          else if (el) el.remove();
          status.textContent = '已停止生成。';
        } else {
          if (el) el.remove();
          if (pushed) chat.messages.pop();
          chat.messages.pop(); // remove the user message that failed
            log.insertAdjacentHTML('beforeend', `<div class="sysmsg err">${esc((e && e.message) || '请求失败，请稍后重试。')} <a href="#" id="retry">重试</a></div>`);
            const r = $('#retry');
            if (r) r.addEventListener('click', (ev) => { ev.preventDefault(); const s = r.closest('.sysmsg'); if (s) s.remove(); runTurn(userContent, display); });
            if (e && e.kind === 'auth') toast(e.message, 'err');
          }
          scrollBottom();
        } finally {
          chat.controller = null; setBusy(false);
        }
      }

    async function persist() {
      const msgs = chat.messages;
      const row = await C.db.saveChatSession(chat.row, { article_key: a.key, article_title: a.title, conversation_id: chat.conversationId, messages: msgs, report: chat.report || null, score: chat.report ? chat.report.overall : null });
      chat.row = row;
      const i = S.chats.findIndex(r => r.id === row.id);
      if (i >= 0) S.chats[i] = row; else S.chats.unshift(row);
    }

    async function send(text, isHint) {
      if (chat.busy) return;
      if (isHint) { await runTurn(Coach.hintUserMessage(), '💡 请给我一些回答提示'); return; }
      text = (text || '').trim();
      if (!text) return;
      if (text.length > 1200) { toast('消息太长了，请精简一下', 'err'); return; }
      input.value = ''; input.style.height = 'auto';
      await runTurn(text, text);
    }

    $('#btn-report').addEventListener('click', async () => {
      const userTurns = chat.messages.filter(m => m.role === 'user' && m.display !== '' && m.content.indexOf('[REQUEST:') !== 0).length;
      if (userTurns < 3) { toast('至少对话 3 轮后才能生成学习报告', 'err'); return; }
      if (!await confirmBox('结束本次对话并生成学习报告？之后还可以继续聊。')) return;
      const b = $('#btn-report'); b.disabled = true; b.textContent = 'AI 正在评估…';
      try {
        const report = await Coach.generateReport({ article: a, messages: chat.messages, level: S.profile.level });
        chat.report = report;
        await persist();
        await patchLog({ score: report.overall });
        await addPoints(SRS.POINTS.report);
        b.textContent = '已生成报告';
        renderReport(report);
        toast('学习报告已生成');
      } catch (e) { toast(e.message || '报告生成失败', 'err'); b.disabled = false; b.textContent = '结束并生成报告'; }
    });

    function renderReport(r) {
      let slot = $('#report-slot');
      if (!slot) { $('.chatcard').insertAdjacentHTML('beforeend', '<div id="report-slot"></div>'); slot = $('#report-slot'); }
      const bar = (label, v) => `<div class="score"><span>${label}</span><div class="bar"><i style="width:${v || 0}%"></i></div><b>${v == null ? '–' : v}</b></div>`;
      slot.innerHTML = `<div class="card report">
        <div class="rep-head"><div><p class="eyebrow">Session Report · ${esc(a.title)}</p><h3>本次对话学习报告</h3></div><div class="overall"><b>${r.overall == null ? '–' : r.overall}</b><span>综合分</span></div></div>
        <div class="scores">${bar('流利度', r.fluency)}${bar('词汇', r.vocabulary)}${bar('语法', r.grammar)}${bar('商务得体度', r.businessTone)}</div>
        ${r.strengths.length ? `<h4>✅ 做得好的地方</h4><ul class="list">${r.strengths.map(s => `<li>${esc(s)}</li>`).join('')}</ul>` : ''}
        ${r.improvements.length ? `<h4>🛠 可以这样表达得更好</h4><table class="table"><thead><tr><th>你的说法</th><th>更地道的说法</th><th>说明</th></tr></thead><tbody>${r.improvements.map(i => `<tr><td>${esc(i.original || '')}</td><td><b>${esc(i.better || '')}</b></td><td>${esc(i.note || '')}</td></tr>`).join('')}</tbody></table></div>` : ''}
        ${r.usefulPhrases.length ? `<h4>📌 值得记住的表达</h4><ul class="phrases sm">${r.usefulPhrases.map(p => `<li><b>${esc(p.phrase)}</b><span>${esc(p.meaning)}</span></li>`).join('')}</ul>` : ''}
        ${r.nextSteps.length ? `<h4>🎯 下一步</h4><ul class="list">${r.nextSteps.map(s => `<li>${esc(s)}</li>`).join('')}</ul>` : ''}
        ${r.recommendedLevel && r.recommendedLevel !== S.profile.level ? `<p class="banner small">AI 建议你的水平等级为 <b>${esc(r.recommendedLevel)}</b>。<button class="btn small" id="apply-level">应用</button></p>` : ''}
      </div>`;
      const apply = $('#apply-level');
      if (apply) apply.addEventListener('click', async () => {
        try { S.profile = await C.db.saveProfile(S.profile, { level: r.recommendedLevel }); buildPlan(); toast('等级已更新为 ' + r.recommendedLevel); location.hash = '#/today'; }
        catch (e) { toast(e.message || '保存失败', 'err'); }
      });
      slot.scrollIntoView({ behavior: 'smooth' });
    }

    renderAll();
    if (chat.report) renderReport(chat.report);
    if (!chat.messages.length) {
      runTurn(START_TOKEN + ' Please open the discussion: greet me in one short English sentence, then ask your first question about what happened in the article.', '');
    }
  }

  // ================= progress =================
  function viewProgress() {
    const p = S.profile;
    const learned = S.words.filter(w => w.status !== 'new').length, mastered = S.words.filter(w => w.status === 'mastered').length, due = S.words.filter(w => SRS.isDue(w, today())).length;
    const reports = S.chats.filter(c => c.report).map(c => Object.assign({ when: String(c.created_at).slice(0, 10), title: c.article_title }, { report: c.report }));
    const avg = reports.length ? Math.round(reports.reduce((s, r) => s + (r.report.overall || 0), 0) / reports.length) : null;
    const advice = SRS.levelAdvice(p.level, reports.map(r => r.report), learned ? mastered / learned : 0);
    const days = []; for (let i = 6; i >= 0; i--) days.push(SRS.addDays(today(), -i));
    const recentLogs = S.logs.filter(l => l.read_done).slice(0, 10);
    $('#view').innerHTML = `
      <section class="hero"><div><p class="eyebrow">Progress</p><h1>学习进度</h1><p class="sub">${esc(p.level)} → ${esc(p.target_level)} · 连续 ${p.streak_days || 0} 天 · ${p.total_points || 0} 积分</p></div></section>
      ${advice ? `<section class="banner ${advice.type}"><span>${advice.type === 'up' ? '🚀' : advice.type === 'down' ? '💡' : '👍'}</span><span>${esc(advice.text)}</span>${advice.type === 'up' ? `<button class="btn small" id="btn-levelup">升级到 ${advice.to}</button>` : ''}</section>` : ''}
      <section class="stat-row big">
        <div class="stat"><b>${recentLogs.length}</b><span>已读文章</span></div>
        <div class="stat"><b>${learned}</b><span>已学单词</span></div>
        <div class="stat"><b>${mastered}</b><span>已掌握</span></div>
        <div class="stat"><b>${due}</b><span>待复习</span></div>
        <div class="stat"><b>${avg == null ? '–' : avg}</b><span>对话平均分</span></div>
      </section>
      <section class="card"><h3>最近 7 天</h3><div class="week">${days.map(d => { const l = S.logs.find(x => x.study_date === d && (x.read_done || x.chat_turns || x.words_new || x.words_reviewed)); return `<div class="day ${l ? 'on' : ''}"><i></i><span>${Number(d.slice(5, 7))}/${Number(d.slice(8, 10))}</span></div>`; }).join('')}</div></section>
      <section class="card"><h3>AI 对话报告 <small>${reports.length} 次</small></h3>
        ${reports.length ? reports.map((r, i) => `<details class="rep" ${i === 0 ? 'open' : ''}><summary><b>${r.report.overall == null ? '–' : r.report.overall} 分</b> · ${esc(r.title)} <span class="fine">${r.when}</span></summary>${reportBody(r.report)}</details>`).join('') : '<p class="fine">还没有对话报告。在“对话”页和 Alex 聊至少 3 轮，然后点“结束并生成报告”。</p>'}</section>
      <section class="card"><h3>最近读过的文章</h3>${recentLogs.length ? `<ul class="list">${recentLogs.map(l => `<li><a href="#/read/${encodeURIComponent(l.article_key)}">${esc(l.article_title)}</a> ${lvBadge(l.level || '')} <span class="fine">${l.study_date}</span></li>`).join('')}</ul>` : '<p class="fine">还没有阅读记录。</p>'}</section>
      <section class="card"><h3>学习设置</h3>
        <div class="form-row"><label>当前水平</label><select id="set-level" class="input">${['A2', 'B1', 'B2', 'C1'].map(l => `<option ${p.level === l ? 'selected' : ''}>${l}</option>`).join('')}</select></div>
        <div class="form-row"><label>目标水平</label><select id="set-target" class="input">${['B1', 'B2', 'C1'].map(l => `<option ${p.target_level === l ? 'selected' : ''}>${l}</option>`).join('')}</select></div>
        <div class="form-row"><label>每天学习</label><select id="set-min" class="input">${[10, 20, 30, 45].map(m => `<option value="${m}" ${p.daily_minutes === m ? 'selected' : ''}>${m} 分钟</option>`).join('')}</select></div>
        <div class="form-row"><label>商务场景</label><div class="chips" id="set-topics">${window.TOPICS.map(t => `<button class="chip-btn ${(p.interests || []).includes(t.id) ? 'on' : ''}" data-topic="${t.id}">${esc(t.label)}</button>`).join('')}</div></div>
        <button class="btn primary" id="btn-save-settings">保存设置</button>
      </section>`;
    function reportBody(r) {
      const bar = (label, v) => `<div class="score"><span>${label}</span><div class="bar"><i style="width:${v || 0}%"></i></div><b>${v == null ? '–' : v}</b></div>`;
      return `<div class="scores">${bar('流利度', r.fluency)}${bar('词汇', r.vocabulary)}${bar('语法', r.grammar)}${bar('商务得体度', r.businessTone)}</div>
        ${r.strengths && r.strengths.length ? `<h4>✅ 做得好的地方</h4><ul class="list">${r.strengths.map(s => `<li>${esc(s)}</li>`).join('')}</ul>` : ''}
        ${r.improvements && r.improvements.length ? `<h4>🛠 可以更好</h4><table class="table"><thead><tr><th>你的说法</th><th>更地道的说法</th><th>说明</th></tr></thead><tbody>${r.improvements.map(i => `<tr><td>${esc(i.original || '')}</td><td><b>${esc(i.better || '')}</b></td><td>${esc(i.note || '')}</td></tr>`).join('')}</tbody></table></div>` : ''}
        ${r.usefulPhrases && r.usefulPhrases.length ? `<h4>📌 值得记住</h4><ul class="phrases sm">${r.usefulPhrases.map(q => `<li><b>${esc(q.phrase)}</b><span>${esc(q.meaning)}</span></li>`).join('')}</ul>` : ''}
        ${r.nextSteps && r.nextSteps.length ? `<h4>🎯 下一步</h4><ul class="list">${r.nextSteps.map(s => `<li>${esc(s)}</li>`).join('')}</ul>` : ''}`;
    }
    $('#set-topics').addEventListener('click', e => { const t = e.target.closest('[data-topic]'); if (t) t.classList.toggle('on'); });
    const up = $('#btn-levelup');
    if (up) up.addEventListener('click', async () => { try { S.profile = await C.db.saveProfile(S.profile, { level: advice.to }); toast('已升级到 ' + advice.to); viewProgress(); } catch (e) { toast(e.message || '保存失败', 'err'); } });
    $('#btn-save-settings').addEventListener('click', async () => {
      const b = $('#btn-save-settings'); b.disabled = true;
      try {
        S.profile = await C.db.saveProfile(S.profile, { level: $('#set-level').value, target_level: $('#set-target').value, daily_minutes: Number($('#set-min').value), interests: $$('#set-topics .on').map(x => x.dataset.topic) });
        buildPlan(); toast('设置已保存'); renderShell('progress');
      } catch (e) { toast(e.message || '保存失败', 'err'); } finally { b.disabled = false; }
    });
  }

  // ================= library =================
  function viewLibrary() {
    const st = { level: 'all', topic: 'all', q: '' };
    const readSet = new Set(S.logs.filter(l => l.read_done).map(l => l.article_key));
    function list() {
      const items = S.articles.filter(a => (st.level === 'all' || a.level === st.level || (st.level === 'B1' && a.level === 'B1+') || (st.level === 'B2' && a.level === 'B2+')) && (st.topic === 'all' || a.topics.includes(st.topic)) && (!st.q || a.title.toLowerCase().includes(st.q)));
      return items.length ? `<div class="lib-grid">${items.map(a => `<a class="lib-card ${readSet.has(a.key) ? 'read' : ''}" href="#/read/${encodeURIComponent(a.key)}"><div class="meta">${lvBadge(a.level)} ${a.source === 'ai' ? '<span class="topic ai">AI</span>' : ''}</div><h4>${esc(a.title)}</h4><p class="fine">${a.topics.map(topicLabel).join(' · ')} · ${SRS.wordCount(a)} 词</p>${readSet.has(a.key) ? '<span class="readmark">✓ 已读</span>' : ''}</a>`).join('')}</div>` : '<p class="fine">没有符合条件的文章。</p>';
    }
    const p = S.profile;
    const wantLevel = p.level === 'B1' ? 'B1+' : p.level === 'B2' ? 'B2+' : (p.level === 'A2' ? 'B1' : p.level);
    $('#view').innerHTML = `
      <section class="hero"><div><p class="eyebrow">Library</p><h1>课程库</h1><p class="sub">内置 ${window.BUILT_IN_ARTICLES.length} 篇商务英语短文，也可以让 AI 按你感兴趣的话题生成新文章。</p></div></section>
      <section class="card gen">
        <h3>✨ AI 生成一篇新文章</h3>
        <div class="gen-grid">
          <select id="gen-topic" class="input">${window.TOPICS.map(t => `<option value="${t.id}">${esc(t.label)}</option>`).join('')}</select>
          <select id="gen-level" class="input">${['B1', 'B1+', 'B2', 'B2+', 'C1'].map(l => `<option ${l === wantLevel ? 'selected' : ''}>${l}</option>`).join('')}</select>
          <input id="gen-custom" class="input" placeholder="可选：更具体的话题，比如“和客户谈涨价”">
          <button class="btn primary" id="btn-gen">生成</button>
        </div>
        <div class="gen-out" id="gen-out" style="display:none"><div class="spinner sm"></div><pre id="gen-pre"></pre></div>
      </section>
      <div class="filters">
        <select id="f-level" class="input sm"><option value="all">全部难度</option>${['B1', 'B2', 'C1'].map(l => `<option value="${l}">${l}${l === 'B1' ? ' / B1+' : l === 'B2' ? ' / B2+' : ''}</option>`).join('')}</select>
        <select id="f-topic" class="input sm"><option value="all">全部话题</option>${window.TOPICS.map(t => `<option value="${t.id}">${esc(t.label)}</option>`).join('')}</select>
        <input id="f-q" class="input sm" placeholder="搜索标题">
      </div>
      <div id="lib-list">${list()}</div>`;
    const refresh = () => { $('#lib-list').innerHTML = list(); };
    $('#f-level').addEventListener('change', e => { st.level = e.target.value; refresh(); });
    $('#f-topic').addEventListener('change', e => { st.topic = e.target.value; refresh(); });
    $('#f-q').addEventListener('input', e => { st.q = e.target.value.trim().toLowerCase(); refresh(); });
    $('#btn-gen').addEventListener('click', async () => {
      const b = $('#btn-gen'); b.disabled = true; b.textContent = '生成中…';
      const out = $('#gen-out'), pre = $('#gen-pre'); out.style.display = ''; pre.textContent = '';
      try {
        const topic = $('#gen-topic').value;
        const data = await Coach.generateArticle({ topicLabel: topicLabel(topic), customTopic: $('#gen-custom').value.trim(), level: $('#gen-level').value, onDelta: (d, full) => { pre.textContent = full; } });
        pre.textContent = '正在保存…';
        const row = await C.db.insertArticle({ title: data.title, level: $('#gen-level').value, topics: [topic], content: data.content, vocabulary: data.vocabulary, questions: data.questions, key_phrases: data.keyPhrases, summary_zh: data.summaryZh, read_minutes: SRS.readingMinutes(data), source: 'ai' });
        S.articles.push({ key: 'ai-' + row.id, id: row.id, title: row.title, level: row.level, topics: row.topics || [], readMinutes: row.read_minutes, summaryZh: row.summary_zh, content: row.content, vocabulary: row.vocabulary, keyPhrases: row.key_phrases, questions: row.questions, source: 'ai', createdAt: row.created_at });
        buildPlan(); toast('文章已生成');
        out.style.display = 'none';
        location.hash = '#/read/' + encodeURIComponent('ai-' + row.id);
      } catch (e) { out.innerHTML = `<div class="err-inline">${esc(e.message || '生成失败')}</div>`; }
      finally { b.disabled = false; b.textContent = '生成'; }
    });
  }

  window.addEventListener('hashchange', route);
  document.addEventListener('click', (e) => { const pop = $('#pop'); if (pop && pop.classList.contains('show') && !e.target.closest('.popover') && !e.target.closest('.w')) pop.classList.remove('show'); });
  window.addEventListener('scroll', () => { const pop = $('#pop'); if (pop && pop.classList.contains('show')) pop.classList.remove('show'); }, { passive: true });
  boot();
})();
