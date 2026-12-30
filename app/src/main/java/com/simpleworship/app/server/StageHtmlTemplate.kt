package com.simpleworship.app.server

object StageHtmlTemplate {
    val HTML: String = """
<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <title>SimpleWorship • Stage View</title>
  <style>
    :root {
      --bg: #0D0F0B;
      --surface: #171B14;
      --surface-high: #22271E;
      --outline: #2F3629;
      --accent: #B7E352;
      --on-accent: #13190B;
      --green: #B7E352;
      --red: #EF4444;
      --text: #F2F5EE;
      --muted: #A6B09E;
      --subtle: #788270;
      --divider: #262C22;
    }
    *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }
    html, body {
      width: 100%;
      height: 100%;
      background: #000;
      color: var(--text);
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Inter, sans-serif;
      overflow: hidden;
      -webkit-font-smoothing: antialiased;
    }

    /* Audience Background Layers (hidden in Stage mode) */
    .bg-layer {
      position: fixed;
      inset: 0;
      z-index: 0;
      pointer-events: none;
      opacity: 0;
      transition: opacity 0.25s ease;
    }
    body.mode-audience .bg-layer { opacity: 1; }
    .bg-media {
      position: absolute;
      inset: 0;
      width: 100%;
      height: 100%;
      object-fit: cover;
      display: none;
    }
    .bg-gradient {
      position: absolute;
      inset: 0;
      display: none;
    }
    .bg-dimmer {
      position: absolute;
      inset: 0;
      background: rgba(0, 0, 0, 0.35);
    }

    .container {
      position: relative;
      z-index: 1;
      display: flex;
      flex-direction: column;
      height: 100vh;
      width: 100vw;
      padding: 16px 24px 20px;
      background: var(--bg);
      transition: background 0.25s ease;
    }
    body.mode-audience .container {
      background: transparent;
    }

    .topbar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      padding-bottom: 12px;
      border-bottom: 1px solid var(--divider);
      flex-shrink: 0;
      transition: opacity 0.25s ease;
    }
    body.mode-audience .topbar {
      border-bottom-color: transparent;
      opacity: 0.22;
    }
    body.mode-audience .topbar:hover {
      opacity: 1;
    }

    .sync-group {
      display: flex;
      flex-direction: column;
      gap: 4px;
      min-width: 0;
    }
    .sync-badge {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 12px;
      font-weight: 700;
      letter-spacing: 0.08em;
      color: var(--green);
      text-transform: uppercase;
    }
    .sync-badge.offline { color: var(--red); }
    .dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: var(--green);
      box-shadow: 0 0 8px rgba(183, 227, 82, 0.55);
    }
    .sync-badge.offline .dot {
      background: var(--red);
      box-shadow: none;
    }
    .song-title {
      font-size: 16px;
      font-weight: 600;
      color: var(--text);
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
    .mode-toggle {
      display: inline-flex;
      background: var(--surface);
      border: 1px solid var(--outline);
      border-radius: 999px;
      padding: 3px;
      gap: 4px;
      flex-shrink: 0;
    }
    .mode-btn {
      border: none;
      background: transparent;
      color: var(--muted);
      font-size: 13px;
      font-weight: 600;
      padding: 6px 14px;
      border-radius: 999px;
      cursor: pointer;
      transition: all 0.2s ease;
    }
    .mode-btn.active {
      background: var(--accent);
      color: var(--on-accent);
      box-shadow: 0 0 12px rgba(183, 227, 82, 0.35);
    }

    .main {
      flex: 1;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      text-align: center;
      padding: 20px 12px;
      gap: 28px;
      overflow: hidden;
    }
    .current-lyrics {
      font-size: clamp(28px, 5.8vw, 68px);
      font-weight: 800;
      line-height: 1.32;
      color: #FFFFFF;
      white-space: pre-line;
      max-width: 1100px;
    }
    body.mode-audience .current-lyrics {
      text-shadow: 0 4px 18px rgba(0, 0, 0, 0.85);
    }
    .status-note {
      font-size: clamp(16px, 2.4vw, 24px);
      font-weight: 600;
      color: var(--subtle);
      letter-spacing: 0.08em;
      text-transform: uppercase;
    }

    .next-section {
      width: 100%;
      max-width: 860px;
      border-top: 1px solid var(--divider);
      padding-top: 20px;
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 10px;
    }
    .next-section.hidden { display: none; }
    .next-label {
      font-size: 12px;
      font-weight: 700;
      letter-spacing: 0.16em;
      color: var(--accent);
      text-transform: uppercase;
    }
    .next-lyrics {
      font-size: clamp(18px, 3vw, 32px);
      font-weight: 500;
      line-height: 1.38;
      color: var(--muted);
      white-space: pre-line;
    }

    .alert-bar {
      display: none;
      width: 100%;
      max-width: 900px;
      margin: 0 auto 10px;
      padding: 10px 16px;
      border-radius: 10px;
      background: var(--accent);
      border: 1px solid var(--outline);
      color: var(--on-accent);
      font-size: 16px;
      font-weight: 700;
      text-align: center;
    }
    .alert-bar.visible { display: block; }

    .footer {
      flex-shrink: 0;
      text-align: center;
      font-size: 14px;
      font-weight: 600;
      color: var(--subtle);
      padding-top: 8px;
    }

    /* Audience Motion Presets */
    @keyframes animCartoonBeatUp {
      0%   { opacity: 0; transform: translateY(42px) scaleX(0.82) scaleY(1.20); }
      42%  { opacity: 1; transform: translateY(-12px) scaleX(1.14) scaleY(0.88); }
      70%  { transform: translateY(0) scaleX(0.96) scaleY(1.05); }
      100% { transform: translateY(0) scaleX(1) scaleY(1); }
    }
    @keyframes animPunchPop {
      0%   { opacity: 0; transform: translateY(24px) scale(0.84); }
      100% { opacity: 1; transform: translateY(0) scale(1); }
    }
    @keyframes animSoftFade {
      0%   { opacity: 0; transform: translateY(18px) scale(0.97); }
      100% { opacity: 1; transform: translateY(0) scale(1); }
    }
    @keyframes animSlideLeft {
      0%   { opacity: 0; transform: translateX(48px); }
      100% { opacity: 1; transform: translateX(0); }
    }
    .motion-cartoon-beat-up   { animation: animCartoonBeatUp 360ms ease-out both; }
    .motion-punch-pop         { animation: animPunchPop 320ms cubic-bezier(0.16, 1, 0.3, 1) both; }
    .motion-soft-breath-fade  { animation: animSoftFade 800ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-kinetic-left      { animation: animSlideLeft 380ms cubic-bezier(0.22, 1, 0.36, 1) both; }
  </style>
</head>
<body class="mode-stage">
  <div id="bgLayer" class="bg-layer">
    <div id="bgGradient" class="bg-gradient"></div>
    <img id="bgImage" class="bg-media" alt="" />
    <video id="bgVideo" class="bg-media" autoplay loop muted playsinline></video>
    <div id="bgDimmer" class="bg-dimmer"></div>
  </div>

  <div class="container">
    <header class="topbar">
      <div class="sync-group">
        <div id="syncBadge" class="sync-badge">
          <span class="dot"></span>
          <span id="syncText">LIVE SYNC</span>
        </div>
        <div id="songTitle" class="song-title">SimpleWorship</div>
      </div>
      <div class="mode-toggle">
        <button id="btnAudience" class="mode-btn" onclick="setMode('audience')">Audience</button>
        <button id="btnStage" class="mode-btn active" onclick="setMode('stage')">Stage</button>
      </div>
    </header>

    <main class="main">
      <div id="currentLyrics" class="current-lyrics">Menunggu slide...</div>
      <div id="nextSection" class="next-section">
        <div class="next-label">NEXT SLIDE</div>
        <div id="nextLyrics" class="next-lyrics">—</div>
      </div>
    </main>

    <div id="alertBar" class="alert-bar"></div>

    <footer id="slideCounter" class="footer">Slide 0 / 0</footer>
  </div>

  <script>
    let currentMode = 'stage';
    let lastPayload = null;
    let lastMediaKey = '';
    let lastSlideKey = '';

    const BUILTIN_GRADIENTS = {
      'builtin://sunset_hands': 'radial-gradient(circle at 50% 45%, rgba(255,237,213,0.65), rgba(245,158,11,0.25) 45%, transparent 72%), linear-gradient(180deg, #1A0E2E 0%, #6B2737 40%, #D97706 75%, #1F1209 100%)',
      'builtin://blue_motion': 'radial-gradient(circle at 72% 35%, rgba(56,189,248,0.45), transparent 60%), linear-gradient(135deg, #020617 0%, #0F172A 35%, #0369A1 75%, #0C4A6E 100%)',
      'builtin://purple_ambient': 'radial-gradient(circle at 30% 40%, rgba(192,132,252,0.4), transparent 55%), linear-gradient(45deg, #0B0914 0%, #3B0764 40%, #7C3AED 75%, #1E103C 100%)',
      'default': 'radial-gradient(circle at 50% 28%, rgba(253,230,138,0.4), transparent 50%), linear-gradient(180deg, #064E3B 0%, #0F766E 38%, #1E293B 75%, #090D16 100%)'
    };

    function setMode(mode) {
      currentMode = mode;
      document.body.classList.toggle('mode-audience', mode === 'audience');
      document.body.classList.toggle('mode-stage', mode === 'stage');
      document.getElementById('btnAudience').classList.toggle('active', mode === 'audience');
      document.getElementById('btnStage').classList.toggle('active', mode === 'stage');
      lastSlideKey = '';
      if (lastPayload) render(lastPayload);
    }

    function updateBackground(data) {
      const bgGrad = document.getElementById('bgGradient');
      const bgImg = document.getElementById('bgImage');
      const bgVid = document.getElementById('bgVideo');
      const bgDim = document.getElementById('bgDimmer');

      if (currentMode !== 'audience' || data.isBlackScreen) {
        bgGrad.style.display = 'none';
        bgImg.style.display = 'none';
        bgVid.style.display = 'none';
        if (bgVid.src) bgVid.pause();
        lastMediaKey = '';
        return;
      }

      const alpha = typeof data.backgroundDimmer === 'number'
        ? Math.min(0.92, Math.max(0, data.backgroundDimmer))
        : 0.35;
      bgDim.style.background = 'rgba(0, 0, 0, ' + alpha + ')';

      const uri = data.activeMediaUri || 'builtin://sunset_hands';
      const type = data.activeMediaType || 'BUILT_IN_GRADIENT';
      const rev = data.mediaRevision || 0;
      const mediaKey = type + '|' + uri + '|' + rev;

      if (mediaKey === lastMediaKey) {
        if (type === 'VIDEO' && bgVid.paused) {
          bgVid.play().catch(() => {});
        }
        return;
      }
      lastMediaKey = mediaKey;

      bgGrad.style.display = 'none';
      bgImg.style.display = 'none';
      bgVid.style.display = 'none';

      if (uri.startsWith('builtin://') || type === 'BUILT_IN_GRADIENT') {
        bgGrad.style.background = BUILTIN_GRADIENTS[uri] || BUILTIN_GRADIENTS['default'];
        bgGrad.style.display = 'block';
        bgVid.pause();
        bgVid.removeAttribute('src');
        bgVid.load();
      }} else if (type === 'VIDEO') {
        bgVid.src = '/media?r=' + encodeURIComponent(mediaKey);
        bgVid.style.display = 'block';
        bgVid.play().catch(() => {});
      } else {
        bgImg.src = '/media?r=' + encodeURIComponent(mediaKey);
        bgImg.style.display = 'block';
        bgVid.pause();
        bgVid.removeAttribute('src');
        bgVid.load();
      }
    }

    function applyAudienceTypography(el, data, slideKey) {
      if (currentMode !== 'audience') {
        el.className = 'current-lyrics';
        el.style.fontFamily = '';
        el.style.fontWeight = '';
        el.style.color = '#FFFFFF';
        el.style.animationDuration = '';
        return;
      }

      const style = data.visualStyle || {};
      const fontId = (style.font && style.font.fontId) || 'jakarta-sans';
      const fontMap = {
        'jakarta-sans': '"Plus Jakarta Sans", -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif',
        'dm-sans': '"DM Sans", -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif',
        'serif-editorial': 'Georgia, "Times New Roman", serif',
        'classic-hymn': 'Georgia, "Times New Roman", serif',
        'mono-stage': '"JetBrains Mono", ui-monospace, monospace'
      };
      el.style.fontFamily = fontMap[fontId] || fontMap['jakarta-sans'];
      el.style.fontWeight = (style.font && style.font.weight) || 800;
      el.style.color = data.textColorHex || '#FFFFFF';

      const presetId = (style.motion && style.motion.presetId) || 'none';
      if (slideKey !== lastSlideKey) {
        lastSlideKey = slideKey;
        el.className = 'current-lyrics';
        el.style.animationDuration = '';
        if (presetId !== 'none' && data.currentText && !data.isClearText && !data.isBlackScreen) {
          void el.offsetWidth;
          const speed = Math.min(1.6, Math.max(0.6, (style.motion && style.motion.speed) || 1.0));
          let cls = 'motion-punch-pop';
          let baseMs = 340;
          if (presetId.includes('cartoon') || presetId.includes('beat') || presetId.includes('bounce')) {
            cls = 'motion-cartoon-beat-up';
            baseMs = 360;
          } else if (presetId.includes('soft') || presetId.includes('fade') || presetId.includes('breath') || style.motion?.category === 'WORSHIP') {
            cls = 'motion-soft-breath-fade';
            baseMs = 800;
          } else if (presetId.includes('slide') || presetId.includes('left')) {
            cls = 'motion-kinetic-left';
            baseMs = 380;
          }
          el.classList.add(cls);
          el.style.animationDuration = Math.round(baseMs / speed) + 'ms';
        }
      }
    }

    function render(data) {
      lastPayload = data;
      document.getElementById('songTitle').textContent = data.songTitle || 'SimpleWorship';

      const currentEl = document.getElementById('currentLyrics');
      const nextSection = document.getElementById('nextSection');
      const nextEl = document.getElementById('nextLyrics');
      const alertBar = document.getElementById('alertBar');
      const counterEl = document.getElementById('slideCounter');

      updateBackground(data);

      const slideKey = (data.songTitle || '') + '|' + (data.currentSlideIndex || 0) + '|' + (data.currentText || '') + '|' + data.isClearText + '|' + data.isBlackScreen;   

      if (data.isBlackScreen) {
        currentEl.innerHTML = currentMode === 'stage'
          ? '<span class="status-note">[ LAYAR HITAM ]</span>'
          : '';
      } else if (data.isClearText) {
        currentEl.innerHTML = currentMode === 'stage'
          ? '<span class="status-note">[ TEKS DISEMBUNYIKAN ]</span>'
          : '';
      } else {
        currentEl.textContent = data.currentText || '';
      }

      applyAudienceTypography(currentEl, data, slideKey);

      if (currentMode === 'audience') {
        nextSection.classList.add('hidden');
        counterEl.style.visibility = 'hidden';
      } else {
        nextSection.classList.remove('hidden');
        nextEl.textContent = data.nextText && data.nextText.trim().length > 0 ? data.nextText : '— Akhir Lagu —';
        counterEl.style.visibility = 'visible';
      }

      if (data.isAlertActive && data.alertText) {
        alertBar.textContent = data.alertText;
        alertBar.classList.add('visible');
      } else {
        alertBar.classList.remove('visible');
      }

      const total = data.totalSlides || 0;
      const idx = total > 0 ? (data.currentSlideIndex + 1) : 0;
      counterEl.textContent = 'Slide ' + idx + ' / ' + total;
    }

    function setSyncOnline(online) {
      const badge = document.getElementById('syncBadge');
      const txt = document.getElementById('syncText');
      if (online) {
        badge.classList.remove('offline');
        txt.textContent = 'LIVE SYNC';
      } else {
        badge.classList.add('offline');
        txt.textContent = 'RECONNECTING...';
      }
    }

    function connectWebSocket() {
      const proto = location.protocol === 'https:' ? 'wss://' : 'ws://';
      const ws = new WebSocket(proto + location.host + '/ws');
      ws.onopen = () => setSyncOnline(true);
      ws.onmessage = (event) => {
        try {
          render(JSON.parse(event.data));
        } catch (e) {}
      };
      ws.onclose = () => {
        setSyncOnline(false);
        setTimeout(connectWebSocket, 1500);
      };
      ws.onerror = () => ws.close();
    }

    fetch('/api/state')
      .then(r => r.json())
      .then(render)
      .catch(() => {});

    connectWebSocket();
  </script>
</body>
</html>
""".trimIndent()
}