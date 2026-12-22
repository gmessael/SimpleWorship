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
      background: var(--bg);
      color: var(--text);
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Inter, sans-serif;
      overflow: hidden;
      -webkit-font-smoothing: antialiased;
    }
    .container {
      display: flex;
      flex-direction: column;
      height: 100vh;
      width: 100vw;
      padding: 16px 24px 20px;
      background: var(--bg);
    }
    .topbar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      padding-bottom: 12px;
      border-bottom: 1px solid var(--divider);
      flex-shrink: 0;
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
      font-size: clamp(28px, 5.8vw, 64px);
      font-weight: 800;
      line-height: 1.32;
      color: var(--text);
      white-space: pre-line;
      max-width: 1000px;
      transition: opacity 0.22s ease;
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
    .next-section.hidden {
      display: none;
    }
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
  </style>
</head>
<body>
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

    function setMode(mode) {
      currentMode = mode;
      document.getElementById('btnAudience').classList.toggle('active', mode === 'audience');
      document.getElementById('btnStage').classList.toggle('active', mode === 'stage');
      if (lastPayload) render(lastPayload);
    }

    function render(data) {
      lastPayload = data;
      document.getElementById('songTitle').textContent = data.songTitle || 'SimpleWorship';

      const currentEl = document.getElementById('currentLyrics');
      const nextSection = document.getElementById('nextSection');
      const nextEl = document.getElementById('nextLyrics');
      const alertBar = document.getElementById('alertBar');
      const counterEl = document.getElementById('slideCounter');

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

    function connectSseFallback() {
      if (!window.EventSource) return;
      const es = new EventSource('/events');
      es.onopen = () => setSyncOnline(true);
      es.onmessage = (event) => {
        try {
          render(JSON.parse(event.data));
        } catch (e) {}
      };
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