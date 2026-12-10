// Pure learning logic: CEFR levels, spaced repetition, daily recommendation, scoring.
window.SRS = (function () {
  const LEVELS = ['A2', 'B1', 'B1+', 'B2', 'B2+', 'C1'];
  const LEVEL_INFO = {
    'A2':  { label: 'A2 · 基础',     desc: '能进行简单日常对话，商务词汇较少' },
    'B1':  { label: 'B1 · 进阶',     desc: '能简单沟通工作事项，表达复杂想法时会有困难' },
    'B2':  { label: 'B2 · 熟练',     desc: '能参与会议讨论，偶尔需要组织语言' },
    'C1':  { label: 'C1 · 流利',     desc: '能流利、自如地进行商务沟通和谈判' }
  };
  // Leitner boxes: intervals in days. Box 1 = just learned / lapsed.
  const BOX_INTERVALS = [0, 1, 3, 7, 16, 35];
  const MASTER_BOX = 5;

  function levelIndex(l) { const i = LEVELS.indexOf(l); return i < 0 ? 2 : i; }

  // ---------- dates (local) ----------
  function ymd(d) {
    const x = d || new Date();
    const m = String(x.getMonth() + 1).padStart(2, '0');
    const day = String(x.getDate()).padStart(2, '0');
    return `${x.getFullYear()}-${m}-${day}`;
  }
  function addDays(dateStr, n) {
    const [y, m, d] = dateStr.split('-').map(Number);
    const x = new Date(y, m - 1, d + n);
    return ymd(x);
  }
  function daysBetween(a, b) { // b - a in days
    const pa = a.split('-').map(Number), pb = b.split('-').map(Number);
    const da = new Date(pa[0], pa[1] - 1, pa[2]), db = new Date(pb[0], pb[1] - 1, pb[2]);
    return Math.round((db - da) / 86400000);
  }

  // ---------- spaced repetition ----------
  function review(box, known) {
    if (!known) return { box: 1, lapsesDelta: 1, status: 'learning' };
    const nb = Math.min(box + 1, MASTER_BOX);
    return { box: nb, lapsesDelta: 0, status: nb >= MASTER_BOX ? 'mastered' : 'learning' };
  }
  function dueDateFor(box, today) { return addDays(today, BOX_INTERVALS[box] || 1); }

  function isDue(w, today) { return !w.due_date || w.due_date <= today; }

  // ---------- streak ----------
  function nextStreak(profile, today) {
    const last = profile && profile.last_study_date;
    const cur = (profile && profile.streak_days) || 0;
    if (!last) return 1;
    if (last === today) return cur;
    if (daysBetween(last, today) === 1) return cur + 1;
    return 1;
  }

  // ---------- points ----------
  const POINTS = { read: 10, newWord: 2, reviewWord: 1, chatTurn: 3, report: 15 };

  // ---------- recommendation ----------
  function seededRandom(seed) {
    let h = 2166136261;
    for (let i = 0; i < seed.length; i++) { h ^= seed.charCodeAt(i); h = Math.imul(h, 16777619); }
    return function () {
      h ^= h << 13; h ^= h >>> 17; h ^= h << 5;
      return ((h >>> 0) % 100000) / 100000;
    };
  }

  /**
   * Rank articles for today.
   * opts: { level, interests[], readMap {key: lastReadYmd}, recentTopics[], seed, offset }
   */
  function recommend(opts) {
    const { level, interests = [], readMap = {}, recentTopics = [], seed = 'seed' } = opts;
    const rnd = seededRandom(seed);
    const userLi = levelIndex(level);
    const scored = (opts.articles || []).map(a => {
      let score = 0;
      const d = levelIndex(a.level) - userLi;
      if (d === 0) score += 3;
      else if (d === 1) score += 2.6;
      else if (d === -1) score += 1.4;
      else if (d === 2) score += 0.8;
      else score += 0.2;
      const hits = (a.topics || []).filter(t => interests.includes(t)).length;
      score += Math.min(hits, 2) * 2;
      if ((a.topics || []).some(t => recentTopics.includes(t))) score -= 1.5;
      const last = readMap[a.key];
      if (last) {
        const age = daysBetween(last, ymd());
        if (age < 45) score -= 12;
        else if (age < 120) score -= 4;
      }
      if (a.source === 'ai') score += 1; // prefer the learner's own generated pieces slightly
      score += rnd() * 1.5;
      return { a, score };
    });
    scored.sort((x, y) => y.score - x.score);
    return scored.map(s => s.a);
  }

  function explainChoice(article, level, interests, readMap, recentTopics) {
    const reasons = [];
    const d = levelIndex(article.level) - levelIndex(level);
    if (d === 0) reasons.push(`匹配你当前的 ${level} 水平`);
    else if (d === 1) reasons.push(`略高于 ${level}，刚好在“跳一跳够得着”的难度`);
    else reasons.push(`${article.level} 难度，巩固基础`);
    const hit = (article.topics || []).find(t => interests.includes(t));
    if (hit) reasons.push('你感兴趣的主题');
    else if ((article.topics || []).some(t => recentTopics.includes(t))) reasons.push('延续最近在学的话题');
    else reasons.push('换一个新话题，扩展商务场景');
    if (!readMap[article.key]) reasons.push('还没读过');
    return reasons;
  }

  // Performance-based level advice from recent reports. The learner ladder is A2 → B1 → B2 → C1.
  function levelAdvice(level, reports, masteryRatio) {
    const LADDER = ['A2', 'B1', 'B2', 'C1'];
    const recent = (reports || []).filter(r => r && typeof r.overall === 'number').slice(0, 5);
    if (recent.length < 3) return null;
    const avg = recent.reduce((s, r) => s + r.overall, 0) / recent.length;
    const li = LADDER.indexOf(level);
    if (li >= 0 && li < LADDER.length - 1 && avg >= 85 && (masteryRatio || 0) >= 0.5) {
      const up = LADDER[li + 1];
      return { type: 'up', to: up, avg: Math.round(avg), text: `最近 ${recent.length} 次对话平均 ${Math.round(avg)} 分，词汇掌握良好，建议升级到 ${up}。` };
    }
    if (avg < 55) {
      return { type: 'down', avg: Math.round(avg), text: `最近 ${recent.length} 次对话平均 ${Math.round(avg)} 分，建议多复习已学单词，并把对话速度放慢。` };
    }
    return { type: 'keep', avg: Math.round(avg), text: `最近 ${recent.length} 次对话平均 ${Math.round(avg)} 分，保持当前节奏就很好。` };
  }

  function wordCount(article) {
    return (article.content || []).join(' ').split(/\s+/).filter(Boolean).length;
  }
  function articleText(article) { return (article.content || []).join('\n\n'); }
  function readingMinutes(article) {
    if (article.readMinutes) return article.readMinutes;
    return Math.max(2, Math.round(wordCount(article) / 180));
  }

  return {
    LEVELS, LEVEL_INFO, BOX_INTERVALS, MASTER_BOX, POINTS,
    levelIndex, ymd, addDays, daysBetween, review, dueDateFor, isDue,
    nextStreak, recommend, explainChoice, levelAdvice, wordCount, articleText, readingMinutes
  };
})();
