// Cloud access layer: SDK init, auth, database, LLM. All calls go through the WorkBuddy Cloud SDK.
window.APP = window.APP || {};
(function (A) {
  const cfg = window.PUBLIC_CONFIG;
  let cloud = null;
  let modelId = null;
  const MODEL_PREF_KEY = 'bec_model_pref';

  function init() {
    if (!window.WorkBuddyCloud || typeof window.WorkBuddyCloud.createWorkBuddyCloud !== 'function') {
      throw new Error('SDK_NOT_LOADED');
    }
    cloud = window.WorkBuddyCloud.createWorkBuddyCloud({
      endpoint: cfg.endpoint,
      oauthRelayBaseUrl: cfg.oauthRelayBaseUrl,
      publishableKey: cfg.publishableKey,
    });
  }

  // ---------------- error mapping ----------------
  function dbError(err) {
    const e = err || {};
    const code = e.code || '';
    const status = e.status;
    if (status === 401 || /JWT|token|unauthenticated/i.test(e.message || '')) return { kind: 'auth', message: '登录已过期，请重新登录。' };
    if (code === '42P01') return { kind: 'schema', message: '数据表尚未创建，请稍后再试。' };
    if (code === '42501') return { kind: 'permission', message: '没有权限执行该操作。' };
    if (code === '23505') return { kind: 'duplicate', message: '数据已存在。' };
    return { kind: 'db', message: e.message || '数据操作失败，请稍后重试。', code };
  }

  function llmError(err) {
    const e = err || {};
    const code = (e.error && e.error.code) || e.code || '';
    const msg = (e.error && e.error.message) || e.message || '';
    const status = e.status;
    if (e.name === 'AbortError' || /abort/i.test(msg)) return { kind: 'abort', message: '', code };
    if (code === 'login_required' || status === 401) return { kind: 'auth', message: '请先登录后再使用 AI 对话。', code };
    if (code === 'capability_disabled') return { kind: 'disabled', message: 'AI 功能当前未开启，请在 WorkBuddy 云服务面板中开启大模型能力。', code };
    if (code === 'model_not_granted') return { kind: 'model', message: '当前模型未对应用开放，请换一个模型。', code };
    if (code === 'no_model') return { kind: 'model', message: '当前没有可用的模型，请在 WorkBuddy 控制台为应用开放模型。', code };
    if (code.indexOf('quota_') === 0) return { kind: 'quota', message: 'AI 额度已用完或请求过于频繁，请稍后再试。', code };
    if (/^(gateway_|model_)/.test(code)) return { kind: 'upstream', message: '模型服务暂时不稳定，请稍后重试。', code };
    if (code.indexOf('auth_') === 0) return { kind: 'origin', message: '访问来源未通过校验，请通过应用的正式发布链接打开。', code };
    if (code.indexOf('request_') === 0) return { kind: 'param', message: '请求参数有误，请刷新页面后重试。', code };
    if (code.indexOf('internal_') === 0) return { kind: 'internal', message: '服务出现内部错误，请稍后重试。' + (e.requestId ? `（请求 ID：${e.requestId}）` : ''), code };
    if (e instanceof TypeError || /fetch|network|Failed/i.test(msg)) return { kind: 'network', message: '网络连接失败，请检查网络后重试。', code };
    return { kind: 'unknown', message: msg ? `请求失败：${msg}` : '请求失败，请稍后重试。', code };
  }

  // ---------------- auth ----------------
  const auth = {
    async getSession() {
      const { data, error } = await cloud.auth.getSession();
      if (error) return { session: null, error };
      return { session: data || null, error: null };
    },
    async signInWorkBuddy() {
      const back = new URL(location.href);
      back.pathname = '/';
      back.hash = '';
      for (const key of ['code', 'state', 'provider']) back.searchParams.delete(key);
      const { data, error } = await cloud.auth.signInWithOAuth({ provider: 'workbuddy', redirectTo: back.toString() });
      if (error) throw { kind: 'oauth', message: error.message || '无法发起 WorkBuddy 登录。' };
      location.assign(data.url);
    },
    async handleCallback(provider) {
      const handler = provider === 'workbuddy' ? cloud.auth.handleWorkBuddyCallback : cloud.auth.handleWechatWebCallback;
      if (typeof handler !== 'function') throw { kind: 'oauth', message: '当前 SDK 不支持该登录方式，请联系应用管理员。' };
      return handler.call(cloud.auth);
    },
    async signOut() {
      const { error } = await cloud.auth.signOut();
      if (error) throw { kind: 'auth', message: error.message || '退出登录失败。' };
    },
    async sendEmailOtp(email) {
      const sent = await cloud.auth.sendOtp({ email });
      if (sent.error) throw { kind: 'otp', message: sent.error.message || '验证码发送失败。' };
      return { email, verificationId: sent.data.verificationId, isExistingUser: sent.data.isExistingUser };
    },
    async verifyEmailOtp(pending, token) {
      const done = await cloud.auth.verifyOtp({ email: pending.email, verificationId: pending.verificationId, isExistingUser: pending.isExistingUser, token });
      if (done.error) throw { kind: 'otp', message: done.error.message || '验证码不正确。' };
      return done.data;
    },
    onAuthStateChange(cb) {
      try { return cloud.auth.onAuthStateChange(cb); } catch (e) { return () => {}; }
    }
  };

  // ---------------- database ----------------
  async function run(q) {
    const { data, error } = await q;
    if (error) throw dbError(error);
    return data;
  }
  function pick(obj, keys) { const o = {}; keys.forEach(k => { if (obj[k] !== undefined) o[k] = obj[k]; }); return o; }

  const PROFILE_COLS = ['level', 'target_level', 'interests', 'daily_minutes', 'goal', 'onboarding_done', 'streak_days', 'last_study_date', 'total_points'];
  const LOG_COLS = ['study_date', 'article_key', 'article_title', 'level', 'read_done', 'words_new', 'words_reviewed', 'chat_turns', 'score', 'minutes'];

  const db = {
    async getProfile() {
      const d = await run(cloud.database.from('profiles').select('*').maybeSingle());
      return d || null;
    },
    async saveProfile(profile, patch) {
      const clean = pick(patch, PROFILE_COLS);
      clean.updated_at = new Date().toISOString();
      if (profile && profile.id) {
        const rows = await run(cloud.database.from('profiles').update(clean).eq('id', profile.id).select());
        if (!rows || !rows.length) throw { kind: 'permission', message: '无法更新个人资料：数据不属于当前账号。' };
        return rows[0];
      }
      const rows = await run(cloud.database.from('profiles').insert(clean).select());
      return rows[0];
    },
    async listArticles() {
      return (await run(cloud.database.from('articles').select('*').order('created_at', { ascending: false }))) || [];
    },
    async insertArticle(a) {
      const rows = await run(cloud.database.from('articles').insert(a).select());
      if (!rows || !rows.length) throw { kind: 'permission', message: '文章保存失败，请重新登录后再试。' };
      return rows[0];
    },
    async listWords() {
      return (await run(cloud.database.from('word_progress').select('*').order('created_at', { ascending: true }))) || [];
    },
    async saveWord(existing, row) {
      const clean = pick(row, ['word', 'ipa', 'pos', 'meaning', 'example', 'article_key', 'box', 'reps', 'lapses', 'status', 'due_date', 'last_reviewed_at']);
      if (existing && existing.id) {
        const rows = await run(cloud.database.from('word_progress').update(clean).eq('id', existing.id).select());
        return rows && rows[0] ? rows[0] : existing;
      }
      const rows = await run(cloud.database.from('word_progress').insert(clean).select());
      if (!rows || !rows.length) throw { kind: 'permission', message: '单词进度保存失败，请重新登录后再试。' };
      return rows[0];
    },
    async listStudyLogs(limit) {
      return (await run(cloud.database.from('study_logs').select('*').order('study_date', { ascending: false }).limit(limit || 90))) || [];
    },
    async getStudyLog(date) {
      const d = await run(cloud.database.from('study_logs').select('*').eq('study_date', date).maybeSingle());
      return d || null;
    },
    async saveStudyLog(existing, row) {
      const clean = pick(row, LOG_COLS);
      clean.updated_at = new Date().toISOString();
      if (existing && existing.id) {
        const res = await run(cloud.database.from('study_logs').update(clean).eq('id', existing.id).select());
        return res && res[0] ? res[0] : existing;
      }
      const rows = await run(cloud.database.from('study_logs').insert(clean).select());
      if (!rows || !rows.length) throw { kind: 'permission', message: '学习记录保存失败，请重新登录后再试。' };
      return rows[0];
    },
    async listChatSessions(limit) {
      return (await run(cloud.database.from('chat_sessions').select('*').order('created_at', { ascending: false }).limit(limit || 50))) || [];
    },
    async saveChatSession(existing, row) {
      const clean = pick(row, ['article_key', 'article_title', 'conversation_id', 'messages', 'report', 'score']);
      clean.updated_at = new Date().toISOString();
      if (existing && existing.id) {
        const res = await run(cloud.database.from('chat_sessions').update(clean).eq('id', existing.id).select());
        return res && res[0] ? res[0] : existing;
      }
      const rows = await run(cloud.database.from('chat_sessions').insert(clean).select());
      if (!rows || !rows.length) throw { kind: 'permission', message: '对话记录保存失败，请重新登录后再试。' };
      return rows[0];
    }
  };

  // ---------------- LLM ----------------
  async function pickModel(preferredId) {
    const models = await cloud.llm.models.list();
    const usable = (models || []).filter(m => m.disabled !== true && m.enabled !== false);
    if (!usable.length) throw { kind: 'model', code: 'no_model', message: '当前没有可用的模型，请在 WorkBuddy 控制台为应用开放模型。' };
    let chosen = null;
    if (preferredId) chosen = usable.find(m => m.id === preferredId);
    if (!chosen) {
      try { const saved = localStorage.getItem(MODEL_PREF_KEY); if (saved) chosen = usable.find(m => m.id === saved); } catch (e) { /* ignore */ }
    }
    if (!chosen) chosen = usable.find(m => /^(auto|default|fast-model|balanced-model)$/.test(m.id)) || usable.find(m => /flash|fast/i.test(m.id)) || usable[0];
    modelId = chosen.id;
    try { localStorage.setItem(MODEL_PREF_KEY, modelId); } catch (e) { /* ignore */ }
    return { list: usable, current: chosen };
  }

  function stripJson(text) {
    let t = String(text || '').trim();
    t = t.replace(/^```(?:json)?/i, '').replace(/```$/, '').trim();
    const s = t.indexOf('{'), e = t.lastIndexOf('}');
    if (s >= 0 && e > s) t = t.slice(s, e + 1);
    return t;
  }
  function parseJson(text) {
    try { return JSON.parse(stripJson(text)); }
    catch (e) { throw { kind: 'parse', message: 'AI 返回的内容无法解析，请再试一次。' }; }
  }

  async function stream(opts) {
    if (!modelId) await pickModel();
    const params = {
      model: modelId,
      messages: opts.messages,
      stream: true,
      stream_options: { include_usage: true },
      temperature: typeof opts.temperature === 'number' ? opts.temperature : 0.7,
    };
    if (opts.conversationId) params.conversationId = opts.conversationId;
    if (opts.signal) params.signal = opts.signal;
    if (opts.json && !opts._noFormat) params.response_format = { type: 'json_object' };
    let content = '';
    try {
      for await (const chunk of cloud.llm.chat.completions.create(params)) {
        const choice = chunk.choices && chunk.choices[0];
        const delta = choice && choice.delta;
        if (delta && delta.content) { content += delta.content; if (opts.onDelta) opts.onDelta(delta.content, content); }
      }
    } catch (err) {
      const info = llmError(err);
      if (opts.json && info.kind === 'param' && !opts._noFormat) {
        return stream(Object.assign({}, opts, { _noFormat: true }));
      }
      throw info;
    }
    if (!content.trim()) throw { kind: 'empty', message: 'AI 没有返回内容，请再试一次。' };
    return content;
  }

  function setModel(id) {
    modelId = id;
    try { localStorage.setItem(MODEL_PREF_KEY, id); } catch (e) { /* ignore */ }
  }

  const llm = { pickModel, setModel, stream, parseJson, stripJson, get modelId() { return modelId; } };

  A.cloud = { init, auth, db, llm };
})(window.APP);
