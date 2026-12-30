package com.simpleworship.app.server

object StageHtmlTemplate {
    val HTML: String = """
<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <title>SimpleWorship • Stage View</title>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Archivo+Black&family=Barlow+Condensed:wght@700&family=Cinzel:wght@500;600&family=DM+Sans:wght@300;500;700&family=Fredoka:wght@700&family=Montserrat:ital,wght@0,800;1,900&family=Oswald:wght@700&family=Playfair+Display:wght@700&family=Plus+Jakarta+Sans:wght@600;800&family=Space+Mono:wght@700&display=swap">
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
    .sw-line-wrap {
      display: block;
      perspective: 900px;
    }
    .sw-line {
      display: inline-block;
      margin: 0.08em 0;
      will-change: transform, opacity, filter, clip-path, letter-spacing;
    }
    .sw-bible-ref-wrap {
      display: block;
      margin-top: 0.28em;
    }
    .current-lyrics .sw-bible-ref,
    .current-lyrics .sw-line.sw-bible-ref {
      display: inline-block;
      color: #FFD600 !important;
      -webkit-text-fill-color: #FFD600 !important;
      font-style: italic !important;
      font-size: 0.75em !important;
      font-weight: 600;
      background: transparent !important;
      border: none !important;
      box-shadow: none !important;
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

    /* === CAPCUT STYLE BUNDLES (AUDIENCE MODE) === */
    .style-pop-sticker .sw-line-wrap {
      display: flex;
      flex-wrap: wrap;
      justify-content: center;
      align-items: center;
      gap: 0.22em 0.24em;
      margin: 0.14em 0;
      perspective: 900px;
    }
    .style-pop-sticker .sw-sticker {
      display: inline-block;
      font-family: 'Oswald', 'Barlow Condensed', sans-serif;
      font-weight: 900;
      text-transform: uppercase;
      letter-spacing: 0.02em;
      line-height: 1.06;
      padding: 0.06em 0.26em;
      border-radius: 5px;
      border: 3.5px solid #111111;
      box-shadow: 4px 4px 0 #111111;
      will-change: transform, opacity;
      transform: rotate(var(--tilt, -2deg));
      animation: swStickerSlap 420ms cubic-bezier(0.22, 1.4, 0.36, 1) both;
    }
    .style-pop-sticker .sw-sticker-a {
      background: #FFFFFF;
      color: #E63946;
      border-color: #111111;
    }
    .style-pop-sticker .sw-sticker-b {
      background: #1D3557;
      color: #FFE047;
      border-color: #FFFFFF;
    }
    .style-pop-sticker .sw-sticker-c {
      background: #FFFFFF;
      color: #0077B6;
      border-color: #111111;
    }
    .style-pop-sticker .sw-line.sw-bible-ref {
      animation: swLiftFade 420ms ease-out both;
    }

    .style-street-italic .sw-line {
      font-family: 'Montserrat', sans-serif;
      font-weight: 900;
      font-style: italic;
      text-transform: uppercase;
      letter-spacing: -0.02em;
      color: #FFFFFF;
      text-shadow: 0 6px 18px rgba(0, 0, 0, 0.65);
      animation: swSkewSlide 500ms cubic-bezier(0.16, 1, 0.3, 1) both;
    }

    .style-modern-glow .sw-line {
      font-family: 'Plus Jakarta Sans', sans-serif;
      font-weight: 700;
      text-transform: uppercase;
      letter-spacing: 0.08em;
      color: #FFFFFF;
      text-shadow: 0 0 24px rgba(255, 232, 180, 0.45), 0 4px 16px rgba(0, 0, 0, 0.55);
      animation: swBlurRise 900ms cubic-bezier(0.22, 1, 0.36, 1) both;
    }

    .style-youth-playful .sw-line {
      font-family: 'Fredoka', sans-serif;
      font-weight: 700;
      text-transform: uppercase;
      color: #FFFFFF;
      -webkit-text-stroke: 2px #1A1A1A;
      text-shadow: 5px 5px 0 #1A1A1A;
      transform: rotate(-1.8deg);
      animation: swBouncePlayful 480ms cubic-bezier(0.34, 1.56, 0.64, 1) both;
    }

    .style-chunky-3d .sw-line {
      font-family: 'Archivo Black', sans-serif;
      text-transform: uppercase;
      color: #FFE047;
      text-shadow: 0 3px 0 #111, 0 6px 0 #000, 0 12px 24px rgba(0,0,0,0.55);
      animation: swPopUp3D 520ms cubic-bezier(0.2, 1.2, 0.4, 1) both, swChunkyBreathe 3200ms ease-in-out infinite;
    }

    .style-silk-serif .sw-line {
      font-family: 'Cinzel', serif;
      font-weight: 500;
      text-transform: uppercase;
      letter-spacing: 0.14em;
      color: #FFF9F2;
      text-shadow: 0 0 28px rgba(255, 220, 185, 0.5);
      animation: swSilkFade 1100ms ease-out both;
    }

    .style-bilingual-clean .sw-line {
      font-family: 'Barlow Condensed', sans-serif;
      font-weight: 700;
      text-transform: uppercase;
      letter-spacing: 0.06em;
      color: #FFFFFF;
      text-shadow: 0 4px 16px rgba(0,0,0,0.6);
      animation: swLiftFade 650ms ease-out both;
    }
    .style-bilingual-clean .sw-line-wrap:nth-child(2) .sw-line {
      font-size: 0.6em;
      color: #E6B86A;
      letter-spacing: 0.12em;
    }

    .style-neon-night .sw-line {
      font-family: 'Montserrat', sans-serif;
      font-weight: 800;
      text-transform: uppercase;
      color: #FFFFFF;
      text-shadow: 0 0 10px #00E5FF, 0 0 26px #00B8D4, 0 0 44px rgba(0,229,255,0.6);
      animation: swNeonFlicker 700ms ease-out both;
    }

    .style-typewriter-clip .sw-line {
      font-family: 'Space Mono', monospace;
      background: rgba(0, 0, 0, 0.62);
      padding: 0.1em 0.35em;
      border-radius: 4px;
      color: #FFFFFF;
      animation: swClipReveal 800ms steps(24, end) both;
    }

    .style-minimal-cinema .sw-line {
      font-family: 'DM Sans', sans-serif;
      font-weight: 300;
      text-transform: uppercase;
      color: #FFFFFF;
      animation: swTrackExpand 1200ms cubic-bezier(0.22, 1, 0.36, 1) both;
    }

    .style-gold-luxury .sw-line {
      font-family: 'Playfair Display', serif;
      font-weight: 700;
      text-transform: uppercase;
      background: linear-gradient(180deg, #FFF3B0 0%, #E0A82E 60%, #9E6B10 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      filter: drop-shadow(0 6px 14px rgba(0,0,0,0.6));
      animation: swBlurRise 950ms ease-out both;
    }

    /* === NEW CAPCUT / WORSHIP STYLE BUNDLES === */
    .style-retro-vhs .sw-line {
      font-family: 'Space Mono', monospace;
      font-weight: 700;
      text-transform: uppercase;
      letter-spacing: 0.06em;
      text-shadow: -3px 0 0 rgba(0, 229, 255, 0.85), 3px 0 0 rgba(255, 42, 133, 0.85), 0 4px 12px rgba(0,0,0,0.6);
      animation: swVhsGlitch 420ms steps(6, end) both;
    }
    .style-retro-vhs .sw-line-wrap:nth-child(odd) .sw-line { color: #80F5FF; }
    .style-retro-vhs .sw-line-wrap:nth-child(even) .sw-line { color: #FFFFFF; }

    .style-comic-boom .sw-line {
      font-family: 'Archivo Black', sans-serif;
      text-transform: uppercase;
      padding: 0.06em 0.36em;
      border-radius: 6px;
      border: 4px solid #FFE047;
      box-shadow: 6px 6px 0 #111111;
      text-shadow: 4px 4px 0 #111111;
      animation: swComicSmash 460ms cubic-bezier(0.34, 1.56, 0.64, 1) both;
    }
    .style-comic-boom .sw-line-wrap:nth-child(odd) .sw-line { background: #1F1B2E; color: #FFE047; transform: rotate(-2.2deg); }
    .style-comic-boom .sw-line-wrap:nth-child(even) .sw-line { background: #C62828; color: #FFFFFF; transform: rotate(1.8deg); }

    .style-banner-ribbon .sw-line {
      font-family: 'Oswald', sans-serif;
      font-weight: 700;
      font-style: italic;
      text-transform: uppercase;
      letter-spacing: 0.05em;
      color: #FFFFFF;
      padding: 0.08em 0.44em;
      border-radius: 3px;
      box-shadow: 0 8px 20px rgba(0,0,0,0.45);
      transform: rotate(-1.2deg);
      animation: swRibbonWipe 440ms cubic-bezier(0.16, 1, 0.3, 1) both;
    }
    .style-banner-ribbon .sw-line-wrap:nth-child(odd) .sw-line { background: #D32F2F; }
    .style-banner-ribbon .sw-line-wrap:nth-child(even) .sw-line { background: #1565C0; }

    .style-spotlight-strobe .sw-line {
      font-family: 'Montserrat', sans-serif;
      font-weight: 900;
      text-transform: uppercase;
      letter-spacing: 0.04em;
      color: #FFFFFF;
      text-shadow: 0 0 28px rgba(255,255,255,0.75), 0 4px 18px rgba(0,0,0,0.65);
      animation: swStrobePunch 380ms cubic-bezier(0.16, 1, 0.3, 1) both;
    }

    .style-glass-pill .sw-line {
      font-family: 'Plus Jakarta Sans', sans-serif;
      font-weight: 600;
      letter-spacing: 0.04em;
      color: #FFFFFF;
      padding: 0.12em 0.48em;
      border-radius: 999px;
      background: rgba(255, 255, 255, 0.14);
      border: 1px solid rgba(255, 255, 255, 0.30);
      backdrop-filter: blur(12px);
      -webkit-backdrop-filter: blur(12px);
      text-shadow: 0 2px 10px rgba(0,0,0,0.35);
      animation: swGlassDrift 880ms cubic-bezier(0.22, 1, 0.36, 1) both;
    }

    .style-amber-hymnal .sw-line {
      font-family: 'Playfair Display', serif;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 0.08em;
      color: #FFD59E;
      text-shadow: 0 0 24px rgba(255, 183, 77, 0.50), 0 4px 16px rgba(0,0,0,0.55);
      animation: swBlurRise 1050ms cubic-bezier(0.22, 1, 0.36, 1) both;
    }

    .style-editorial-quote .sw-line {
      font-family: 'Cinzel', serif;
      font-weight: 500;
      letter-spacing: 0.06em;
      color: #FFFFFF;
      padding-left: 0.38em;
      border-left: 4px solid #E6B86A;
      text-shadow: 0 4px 16px rgba(0,0,0,0.55);
      animation: swEditorialSlide 920ms cubic-bezier(0.22, 1, 0.36, 1) both;
    }

    .style-aurora-drift .sw-line {
      font-family: 'DM Sans', sans-serif;
      font-weight: 500;
      text-transform: uppercase;
      letter-spacing: 0.12em;
      color: #E8FBFF;
      text-shadow: 0 0 26px rgba(124, 232, 255, 0.65), 0 4px 16px rgba(0,0,0,0.5);
      animation: swAuroraDrift 1100ms cubic-bezier(0.22, 1, 0.36, 1) both;
    }

    /* === NEW & CLASSIC KINETIC MOTION PRESETS === */
    .motion-flip-3d-x .sw-line         { animation: animFlip3DX 460ms cubic-bezier(0.34, 1.56, 0.64, 1) both; }
    .motion-swing-pendulum .sw-line    { transform-origin: 50% 0%; animation: animSwingPendulum 520ms ease-out both; }
    .motion-whip-pan-right .sw-line    { animation: animWhipPanRight 320ms cubic-bezier(0.16, 1, 0.3, 1) both; }
    .motion-rubber-stretch .sw-line    { animation: animRubberStretch 400ms ease-out both; }
    .motion-spiral-pop .sw-line        { animation: animSpiralPop 440ms cubic-bezier(0.34, 1.56, 0.64, 1) both; }
    .motion-domino-drop .sw-line       { animation: animDominoDropL 420ms cubic-bezier(0.34, 1.56, 0.64, 1) both; }
    .motion-domino-drop .sw-line-wrap:nth-child(even) .sw-line { animation-name: animDominoDropR; }

    .motion-cartoon-beat-up .sw-line   { animation: animCartoonBeatUp 360ms ease-out both; }
    .motion-punch-pop .sw-line         { animation: animPunchPop 320ms cubic-bezier(0.16, 1, 0.3, 1) both; }
    .motion-kinetic-slide-up .sw-line  { animation: animSlideUp 300ms cubic-bezier(0.16, 1, 0.3, 1) both; }
    .motion-beat-pulse-glow .sw-line   { text-shadow: 0 0 22px rgba(255,232,180,0.55); animation: animBeatPulse 380ms ease-out both; }
    .motion-type-snap-line .sw-line    { animation: swClipReveal 260ms cubic-bezier(0.16, 1, 0.3, 1) both; }
    .motion-split-reveal .sw-line      { animation: animCenterWipe 340ms cubic-bezier(0.16, 1, 0.3, 1) both; }
    .motion-spring-slam .sw-line       { animation: animSpringSlam 360ms cubic-bezier(0.34, 1.56, 0.64, 1) both; }
    .motion-rubber-flip .sw-line       { animation: animRubberFlipY 350ms cubic-bezier(0.34, 1.56, 0.64, 1) both; }
    .motion-staircase-cascade .sw-line { animation: animStaircase 400ms cubic-bezier(0.16, 1, 0.3, 1) both; }
    .motion-flash-accent .sw-line      { animation: animFlashAccent 280ms ease-out both; }
    .motion-zoom-whip .sw-line         { animation: animZoomWhip 300ms cubic-bezier(0.16, 1, 0.3, 1) both; }
    .motion-eq-bounce .sw-line         { animation: animEqBounce 340ms ease-out both; }
    .motion-hop-in .sw-line            { animation: animHopIn 360ms cubic-bezier(0.34, 1.56, 0.64, 1) both; }
    .motion-drop-squash .sw-line       { animation: animDropSquash 380ms cubic-bezier(0.34, 1.56, 0.64, 1) both; }
    .motion-elastic-slide .sw-line     { animation: animElasticSlide 400ms cubic-bezier(0.34, 1.56, 0.64, 1) both; }
    .motion-stamp-hit .sw-line         { animation: animStampHit 250ms cubic-bezier(0.16, 1, 0.3, 1) both; }
    .motion-tilt-pop .sw-line          { animation: animTiltPop 320ms cubic-bezier(0.34, 1.56, 0.64, 1) both; }
    .motion-energetic-zoom .sw-line    { animation: animEnergeticZoom 300ms cubic-bezier(0.16, 1, 0.3, 1) both; }

    .motion-curtain-wipe-center .sw-line { animation: animCenterWipe 850ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-letter-breathe .sw-line      { animation: animLetterBreathe 1150ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-dusk-descent .sw-line        { animation: animDuskDescent 950ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-floating-horizon .sw-line    { animation: animFloatingHorizon 1050ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-soft-tilt-rise .sw-line      { animation: animSoftTiltRise 900ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-halo-reveal .sw-line         { text-shadow: 0 0 26px rgba(255,232,180,0.55); animation: animHaloReveal 1000ms cubic-bezier(0.22, 1, 0.36, 1) both; }

    .motion-soft-breath-fade .sw-line    { animation: animSoftFade 800ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-candlelight-blur .sw-line    { text-shadow: 0 0 20px rgba(255,171,102,0.48); animation: swBlurRise 850ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-horizon-glide .sw-line       { animation: animHorizonGlide 900ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-echo-verse-stack .sw-line    { animation: animSoftFade 750ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-ken-burns-lyric .sw-line     { animation: animKenBurns 1000ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-silk-curtain .sw-line        { animation: swClipReveal 850ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-morning-mist .sw-line        { animation: animCloudRise 950ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-warm-vignette-drift .sw-line { animation: animKenBurns 1000ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-page-turn-whisper .sw-line   { animation: animPageWhisper 750ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-hymn-float .sw-line          { animation: animHymnFloat 950ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-quiet-line-swap .sw-line     { animation: animVeilDissolve 650ms ease-out both; }
    .motion-sanctuary-hold .sw-line      { animation: animVeilDissolve 1100ms ease-out both; }
    .motion-cloud-rise .sw-line          { animation: animCloudRise 900ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-ember-glow .sw-line          { text-shadow: 0 0 22px rgba(255,171,102,0.48); animation: animEmberGlow 850ms ease-out both; }
    .motion-still-waters .sw-line        { animation: animVeilDissolve 1000ms ease-out both; }
    .motion-soft-zoom-out .sw-line       { animation: animSoftZoomOut 900ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-gentle-drop .sw-line         { animation: animGentleDrop 800ms cubic-bezier(0.22, 1, 0.36, 1) both; }
    .motion-veil-dissolve .sw-line       { animation: animVeilDissolve 850ms ease-out both; }

    /* Helper Box / Text modifiers for custom presets */
    .sw-box-pill .sw-line {
      padding: 0.06em 0.35em;
      border-radius: 8px;
      border: 2.5px solid #FFFFFF;
    }
    .sw-box-pill .sw-line-wrap:nth-child(odd) .sw-line { background: #0D47A1; }
    .sw-box-pill .sw-line-wrap:nth-child(even) .sw-line { background: #E53935; }
    .sw-box-tape .sw-line {
      background: rgba(0, 0, 0, 0.62);
      padding: 0.08em 0.35em;
      border-radius: 4px;
    }

    /* Keyframes */
    @keyframes swPopIn {
      0% { opacity: 0; transform: scale(0.45) rotate(-4deg); }
      100% { opacity: 1; }
    }
    @keyframes swStickerSlap {
      0% {
        opacity: 0;
        transform: translateX(var(--slap-x, -24px)) scale(0.6) rotate(calc(var(--tilt, -2deg) * 2.2));
      }
      100% {
        opacity: 1;
        transform: translateX(0) scale(1) rotate(var(--tilt, -2deg));
      }
    }
    @keyframes swSkewSlide {
      0% { opacity: 0; transform: translateX(-48px) skewX(-18deg); }
      100% { opacity: 1; transform: translateX(0) skewX(0); }
    }
    @keyframes swBlurRise {
      0% { opacity: 0; filter: blur(14px); transform: translateY(20px) scale(0.96); }
      100% { opacity: 1; filter: blur(0); transform: translateY(0) scale(1); }
    }
    @keyframes swBouncePlayful {
      0% { opacity: 0; transform: scale(0.5) translateY(30px) rotate(-6deg); }
      100% { opacity: 1; transform: scale(1) translateY(0) rotate(-1.8deg); }
    }
    @keyframes swPopUp3D {
      0% { opacity: 0; transform: translateY(38px) scale(0.8); }
      100% { opacity: 1; transform: translateY(0) scale(1); }
    }
    @keyframes swChunkyBreathe {
      0%, 100% {
        color: #FFE047;
        transform: scale(1);
        letter-spacing: 0.02em;
      }
      50% {
        color: #FFFFFF;
        transform: scale(1.05);
        letter-spacing: 0.055em;
      }
    }
    @keyframes swSilkFade {
      0% { opacity: 0; filter: blur(18px); transform: translateY(8px); }
      100% { opacity: 1; filter: blur(0); transform: translateY(0); }
    }
    @keyframes swLiftFade {
      0% { opacity: 0; transform: translateY(14px); }
      100% { opacity: 1; transform: translateY(0); }
    }
    @keyframes swNeonFlicker {
      0% { opacity: 0; }
      25% { opacity: 0.9; }
      40% { opacity: 0.25; }
      65% { opacity: 1; }
      100% { opacity: 1; }
    }
    @keyframes swClipReveal {
      0% { opacity: 1; clip-path: inset(0 100% 0 0); }
      100% { opacity: 1; clip-path: inset(0 0 0 0); }
    }
    @keyframes swTrackExpand {
      0% { opacity: 0; letter-spacing: 0.45em; }
      100% { opacity: 1; letter-spacing: 0.22em; }
    }
    @keyframes swVhsGlitch {
      0%   { opacity: 0; transform: translateX(-16px) scaleY(1.18); }
      25%  { opacity: 1; transform: translateX(12px) scaleY(0.92); }
      50%  { opacity: 0.85; transform: translateX(-8px) skewX(-6deg); }
      75%  { opacity: 1; transform: translateX(4px) skewX(3deg); }
      100% { opacity: 1; transform: translateX(0) scaleY(1) skewX(0); }
    }
    @keyframes swComicSmash {
      0%   { opacity: 0; transform: scale(1.55) rotate(8deg); }
      55%  { opacity: 1; transform: scale(0.90) rotate(-3deg); }
      100% { opacity: 1; }
    }
    @keyframes swRibbonWipe {
      0%   { opacity: 0.2; clip-path: inset(0 100% 0 0); transform: translateX(-24px) rotate(-1.2deg); }
      100% { opacity: 1; clip-path: inset(0 0 0 0); transform: translateX(0) rotate(-1.2deg); }
    }
    @keyframes swStrobePunch {
      0%   { opacity: 0; transform: scale(1.26); }
      22%  { opacity: 1; }
      40%  { opacity: 0.30; }
      62%  { opacity: 1; }
      80%  { opacity: 0.72; }
      100% { opacity: 1; transform: scale(1); }
    }
    @keyframes swGlassDrift {
      0%   { opacity: 0; transform: translateY(18px) scale(0.95); }
      100% { opacity: 1; transform: translateY(0) scale(1); }
    }
    @keyframes swEditorialSlide {
      0%   { opacity: 0; transform: translateX(-22px); }
      100% { opacity: 1; transform: translateX(0); }
    }
    @keyframes swAuroraDrift {
      0%   { opacity: 0; filter: blur(12px); letter-spacing: 0.28em; transform: translateY(14px); }
      100% { opacity: 1; filter: blur(0); letter-spacing: 0.12em; transform: translateY(0); }
    }
    @keyframes animFlip3DX {
      0%   { opacity: 0; transform: rotateX(-88deg) translateY(18px); }
      100% { opacity: 1; transform: rotateX(0deg) translateY(0); }
    }
    @keyframes animSwingPendulum {
      0%   { opacity: 0; transform: rotate(-22deg) translateY(-12px); }
      38%  { opacity: 1; transform: rotate(11deg) translateY(0); }
      68%  { transform: rotate(-5deg); }
      100% { opacity: 1; transform: rotate(0deg); }
    }
    @keyframes animWhipPanRight {
      0%   { opacity: 0; transform: translateX(92px) scaleX(1.18); }
      100% { opacity: 1; transform: translateX(0) scaleX(1); }
    }
    @keyframes animRubberStretch {
      0%   { opacity: 0; transform: scaleX(1.60) scaleY(0.68); }
      50%  { opacity: 1; transform: scaleX(0.88) scaleY(1.12); }
      100% { opacity: 1; transform: scaleX(1) scaleY(1); }
    }
    @keyframes animSpiralPop {
      0%   { opacity: 0; transform: scale(0.32) rotate(-18deg); }
      100% { opacity: 1; transform: scale(1) rotate(0deg); }
    }
    @keyframes animDominoDropL {
      0%   { opacity: 0; transform: translateY(-52px) rotate(-10deg); }
      100% { opacity: 1; transform: translateY(0) rotate(0deg); }
    }
    @keyframes animDominoDropR {
      0%   { opacity: 0; transform: translateY(-52px) rotate(10deg); }
      100% { opacity: 1; transform: translateY(0) rotate(0deg); }
    }
    @keyframes animCartoonBeatUp {
      0%   { opacity: 0; transform: translateY(42px) scaleX(0.82) scaleY(1.20); }
      42%  { opacity: 1; transform: translateY(-12px) scaleX(1.14) scaleY(0.88); }
      70%  { transform: translateY(0) scaleX(0.96) scaleY(1.05); }
      100% { opacity: 1; transform: translateY(0) scaleX(1) scaleY(1); }
    }
    @keyframes animPunchPop {
      0%   { opacity: 0; transform: translateY(22px) scale(0.78); }
      100% { opacity: 1; transform: translateY(0) scale(1); }
    }
    @keyframes animSlideUp {
      0%   { opacity: 0; transform: translateY(58px); }
      100% { opacity: 1; transform: translateY(0); }
    }
    @keyframes animBeatPulse {
      0%   { opacity: 0; transform: scale(0.88); }
      45%  { opacity: 1; transform: scale(1.10); }
      100% { opacity: 1; transform: scale(1); }
    }
    @keyframes animCenterWipe {
      0%   { opacity: 0.25; clip-path: inset(0 50% 0 50%); }
      100% { opacity: 1; clip-path: inset(0 0 0 0); }
    }
    @keyframes animSpringSlam {
      0%   { opacity: 0; transform: scale(1.25); }
      100% { opacity: 1; transform: scale(1); }
    }
    @keyframes animRubberFlipY {
      0%   { opacity: 0; transform: rotateY(68deg) scale(0.88); }
      100% { opacity: 1; transform: rotateY(0deg) scale(1); }
    }
    @keyframes animStaircase {
      0%   { opacity: 0; transform: translate(-44px, 30px); }
      100% { opacity: 1; transform: translate(0, 0); }
    }
    @keyframes animFlashAccent {
      0%   { opacity: 0; transform: scale(1.06); }
      32%  { opacity: 1; }
      56%  { opacity: 0.28; }
      100% { opacity: 1; transform: scale(1); }
    }
    @keyframes animZoomWhip {
      0%   { opacity: 0; transform: translateX(-46px) scale(1.42); }
      100% { opacity: 1; transform: translateX(0) scale(1); }
    }
    @keyframes animEqBounce {
      0%   { opacity: 0; transform: translateY(24px); }
      38%  { opacity: 1; transform: translateY(-12px); }
      68%  { transform: translateY(6px); }
      100% { opacity: 1; transform: translateY(0); }
    }
    @keyframes animHopIn {
      0%   { opacity: 0; transform: translateY(36px) scale(0.75); }
      100% { opacity: 1; transform: translateY(0) scale(1); }
    }
    @keyframes animDropSquash {
      0%   { opacity: 0; transform: translateY(-48px) scaleX(0.75) scaleY(1.18); }
      100% { opacity: 1; transform: translateY(0) scaleX(1) scaleY(1); }
    }
    @keyframes animElasticSlide {
      0%   { opacity: 0; transform: translateX(-68px); }
      100% { opacity: 1; transform: translateX(0); }
    }
    @keyframes animStampHit {
      0%   { opacity: 0; transform: scale(1.45); }
      100% { opacity: 1; transform: scale(1); }
    }
    @keyframes animTiltPop {
      0%   { opacity: 0; transform: translateY(20px) scale(0.84) rotate(-8deg); }
      100% { opacity: 1; transform: translateY(0) scale(1) rotate(0deg); }
    }
    @keyframes animEnergeticZoom {
      0%   { opacity: 0; transform: scale(0.58); }
      100% { opacity: 1; transform: scale(1); }
    }
    @keyframes animLetterBreathe {
      0%   { opacity: 0; letter-spacing: 0.36em; }
      100% { opacity: 1; letter-spacing: 0.04em; }
    }
    @keyframes animDuskDescent {
      0%   { opacity: 0; filter: blur(8px); transform: translateY(-22px); }
      100% { opacity: 1; filter: blur(0); transform: translateY(0); }
    }
    @keyframes animFloatingHorizon {
      0%   { opacity: 0; transform: translateX(34px); }
      100% { opacity: 1; transform: translateX(0); }
    }
    @keyframes animSoftTiltRise {
      0%   { opacity: 0; transform: translateY(18px) rotate(2.4deg); }
      100% { opacity: 1; transform: translateY(0) rotate(0deg); }
    }
    @keyframes animHaloReveal {
      0%   { opacity: 0; filter: blur(10px); transform: scale(1.09); }
      100% { opacity: 1; filter: blur(0); transform: scale(1); }
    }
    @keyframes animSoftFade {
      0%   { opacity: 0; transform: translateY(18px) scale(0.97); }
      100% { opacity: 1; transform: translateY(0) scale(1); }
    }
    @keyframes animHorizonGlide {
      0%   { opacity: 0; transform: translateX(-36px); }
      100% { opacity: 1; transform: translateX(0); }
    }
    @keyframes animPageWhisper {
      0%   { opacity: 0; transform: translateX(-18px); }
      100% { opacity: 1; transform: translateX(0); }
    }
    @keyframes animKenBurns {
      0%   { opacity: 0; transform: scale(0.93); }
      100% { opacity: 1; transform: scale(1); }
    }
    @keyframes animCloudRise {
      0%   { opacity: 0; transform: translateY(28px); }
      100% { opacity: 1; transform: translateY(0); }
    }
    @keyframes animHymnFloat {
      0%   { opacity: 0; transform: translateY(12px); }
      100% { opacity: 1; transform: translateY(0); }
    }
    @keyframes animEmberGlow {
      0%   { opacity: 0; transform: translateY(8px); }
      100% { opacity: 1; transform: translateY(0); }
    }
    @keyframes animSoftZoomOut {
      0%   { opacity: 0; transform: scale(1.08); }
      100% { opacity: 1; transform: scale(1); }
    }
    @keyframes animGentleDrop {
      0%   { opacity: 0; transform: translateY(-18px); }
      100% { opacity: 1; transform: translateY(0); }
    }
    @keyframes animVeilDissolve {
      0%   { opacity: 0; }
      100% { opacity: 1; }
    }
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

    const CAPCUT_STYLE_CLASSES = {
      'pop-sticker': 'style-pop-sticker',
      'street-italic': 'style-street-italic',
      'modern-glow': 'style-modern-glow',
      'youth-playful': 'style-youth-playful',
      'chunky-3d': 'style-chunky-3d',
      'silk-serif': 'style-silk-serif',
      'bilingual-clean': 'style-bilingual-clean',
      'neon-night': 'style-neon-night',
      'typewriter-clip': 'style-typewriter-clip',
      'minimal-cinema': 'style-minimal-cinema',
      'gold-luxury': 'style-gold-luxury',
      'retro-vhs': 'style-retro-vhs',
      'comic-boom': 'style-comic-boom',
      'banner-ribbon': 'style-banner-ribbon',
      'spotlight-strobe': 'style-spotlight-strobe',
      'glass-pill': 'style-glass-pill',
      'amber-hymnal': 'style-amber-hymnal',
      'editorial-quote': 'style-editorial-quote',
      'aurora-drift': 'style-aurora-drift'
    };

    const MOTION_CLASSES = {
      'flip-3d-x': 'motion-flip-3d-x',
      'swing-pendulum': 'motion-swing-pendulum',
      'whip-pan-right': 'motion-whip-pan-right',
      'rubber-stretch': 'motion-rubber-stretch',
      'spiral-pop': 'motion-spiral-pop',
      'domino-drop': 'motion-domino-drop',
      'cartoon-beat-up': 'motion-cartoon-beat-up',
      'punch-pop': 'motion-punch-pop',
      'kinetic-slide-up': 'motion-kinetic-slide-up',
      'beat-pulse-glow': 'motion-beat-pulse-glow',
      'type-snap-line': 'motion-type-snap-line',
      'split-reveal': 'motion-split-reveal',
      'spring-slam': 'motion-spring-slam',
      'rubber-flip': 'motion-rubber-flip',
      'staircase-cascade': 'motion-staircase-cascade',
      'flash-accent': 'motion-flash-accent',
      'zoom-whip': 'motion-zoom-whip',
      'eq-bounce': 'motion-eq-bounce',
      'hop-in': 'motion-hop-in',
      'drop-squash': 'motion-drop-squash',
      'elastic-slide': 'motion-elastic-slide',
      'stamp-hit': 'motion-stamp-hit',
      'tilt-pop': 'motion-tilt-pop',
      'energetic-zoom': 'motion-energetic-zoom',
      'curtain-wipe-center': 'motion-curtain-wipe-center',
      'letter-breathe': 'motion-letter-breathe',
      'dusk-descent': 'motion-dusk-descent',
      'floating-horizon': 'motion-floating-horizon',
      'soft-tilt-rise': 'motion-soft-tilt-rise',
      'halo-reveal': 'motion-halo-reveal',
      'soft-breath-fade': 'motion-soft-breath-fade',
      'candlelight-blur': 'motion-candlelight-blur',
      'horizon-glide': 'motion-horizon-glide',
      'echo-verse-stack': 'motion-echo-verse-stack',
      'ken-burns-lyric': 'motion-ken-burns-lyric',
      'silk-curtain': 'motion-silk-curtain',
      'morning-mist': 'motion-morning-mist',
      'warm-vignette-drift': 'motion-warm-vignette-drift',
      'page-turn-whisper': 'motion-page-turn-whisper',
      'hymn-float': 'motion-hymn-float',
      'quiet-line-swap': 'motion-quiet-line-swap',
      'sanctuary-hold': 'motion-sanctuary-hold',
      'cloud-rise': 'motion-cloud-rise',
      'ember-glow': 'motion-ember-glow',
      'still-waters': 'motion-still-waters',
      'soft-zoom-out': 'motion-soft-zoom-out',
      'gentle-drop': 'motion-gentle-drop',
      'veil-dissolve': 'motion-veil-dissolve'
    };

    const POP_STICKER_CLASSES = ['sw-sticker-a', 'sw-sticker-b', 'sw-sticker-c'];
    const POP_STICKER_TILTS = [-2.5, 1.5, -1.5, 2.0];

    const MOTION_DURATION_MS = {
      'pop-sticker': 420, 'street-italic': 500, 'youth-playful': 480, 'chunky-3d': 520,
      'neon-night': 700, 'retro-vhs': 420, 'comic-boom': 460, 'banner-ribbon': 440,
      'spotlight-strobe': 380, 'flip-3d-x': 460, 'swing-pendulum': 520, 'whip-pan-right': 320,
      'rubber-stretch': 400, 'spiral-pop': 440, 'domino-drop': 420, 'cartoon-beat-up': 360,
      'punch-pop': 320, 'kinetic-slide-up': 300, 'beat-pulse-glow': 380, 'type-snap-line': 260,
      'split-reveal': 340, 'spring-slam': 360, 'rubber-flip': 350, 'staircase-cascade': 400,
      'flash-accent': 280, 'zoom-whip': 300, 'eq-bounce': 340, 'hop-in': 360,
      'drop-squash': 380, 'elastic-slide': 400, 'stamp-hit': 250, 'tilt-pop': 320,
      'energetic-zoom': 300, 'modern-glow': 900, 'silk-serif': 1100, 'bilingual-clean': 650,
      'typewriter-clip': 800, 'minimal-cinema': 1200, 'gold-luxury': 950, 'glass-pill': 880,
      'amber-hymnal': 1050, 'editorial-quote': 920, 'aurora-drift': 1100, 'curtain-wipe-center': 850,
      'letter-breathe': 1150, 'dusk-descent': 950, 'floating-horizon': 1050, 'soft-tilt-rise': 900,
      'halo-reveal': 1000, 'soft-breath-fade': 800, 'candlelight-blur': 850, 'horizon-glide': 900,
      'echo-verse-stack': 750, 'ken-burns-lyric': 1000, 'silk-curtain': 850, 'morning-mist': 950,
      'warm-vignette-drift': 1000, 'page-turn-whisper': 750, 'hymn-float': 950, 'quiet-line-swap': 650,
      'sanctuary-hold': 1100, 'cloud-rise': 900, 'ember-glow': 850, 'still-waters': 1000,
      'soft-zoom-out': 900, 'gentle-drop': 800, 'veil-dissolve': 850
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
      } else if (type === 'VIDEO') {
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
        el.style.fontStyle = '';
        el.style.textTransform = '';
        el.style.letterSpacing = '';
        el.style.color = '#FFFFFF';
        return;
      }

      const style = data.visualStyle || {};
      const fontObj = style.font || {};
      const motionObj = style.motion || {};
      const presetId = motionObj.presetId || 'none';
      const speed = Math.min(1.6, Math.max(0.6, motionObj.speed || 1.0));
      const staggerMs = typeof motionObj.lineStaggerMs === 'number' ? motionObj.lineStaggerMs : 110;

      const fontId = fontObj.fontId || 'jakarta-sans';
      const fontMap = {
        'jakarta-sans': '"Plus Jakarta Sans", sans-serif',
        'dm-sans': '"DM Sans", sans-serif',
        'anton-display': '"Archivo Black", Impact, sans-serif',
        'condensed-impact': '"Oswald", "Barlow Condensed", sans-serif',
        'montserrat-italic': '"Montserrat", sans-serif',
        'fredoka-bold': '"Fredoka", sans-serif',
        'serif-editorial': '"Cinzel", Georgia, serif',
        'classic-hymn': '"Playfair Display", Georgia, serif',
        'mono-stage': '"Space Mono", ui-monospace, monospace'
      };
      el.style.fontFamily = fontMap[fontId] || fontMap['jakarta-sans'];
      el.style.fontWeight = fontObj.weight || 800;
      el.style.fontStyle = fontObj.isItalic ? 'italic' : '';
      el.style.textTransform = fontObj.isAllCaps ? 'uppercase' : '';
      el.style.letterSpacing = typeof fontObj.trackingEm === 'number' ? (fontObj.trackingEm + 'em') : '';
      el.style.color = fontObj.textColorHex || data.textColorHex || '#FFFFFF';

      if (slideKey !== lastSlideKey) {
        lastSlideKey = slideKey;
        el.className = 'current-lyrics';

        if (!CAPCUT_STYLE_CLASSES[presetId]) {
          if (fontObj.boxPreset === 'PILL_SOLID') el.classList.add('sw-box-pill');
          else if (fontObj.boxPreset === 'TAPE_DARK') el.classList.add('sw-box-tape');
        }

        if (presetId !== 'none' && data.currentText && !data.isClearText && !data.isBlackScreen) {
          void el.offsetWidth;
          let cls = CAPCUT_STYLE_CLASSES[presetId] || MOTION_CLASSES[presetId];
          if (!cls) {
            cls = motionObj.category === 'WORSHIP' ? 'motion-soft-breath-fade' : 'motion-punch-pop';
          }
          el.classList.add(cls);

          const baseDuration = MOTION_DURATION_MS[presetId];
          const targets = presetId === 'pop-sticker'
            ? el.querySelectorAll('.sw-sticker, .sw-bible-ref')
            : el.querySelectorAll('.sw-line');
          for (let i = 0; i < targets.length; i++) {
            const delayMs = Math.round((i * staggerMs) / speed);
            if (presetId === 'chunky-3d') {
              const entryMs = Math.round((baseDuration || 520) / speed);
              const breatheMs = Math.round(3200 / speed);
              targets[i].style.animationDuration = entryMs + 'ms, ' + breatheMs + 'ms';
              targets[i].style.animationDelay = delayMs + 'ms, ' + (delayMs + entryMs) + 'ms';
            } else {
              if (baseDuration) {
                targets[i].style.animationDuration = Math.round(baseDuration / speed) + 'ms';
              }
              targets[i].style.animationDelay = delayMs + 'ms';
            }
          }
        }
      }
    }

    function splitBibleReference(rawText) {
      const text = rawText || '';
      const lines = text.split('\n').map(l => l.trim()).filter(l => l.length > 0);
      if (lines.length < 2) {
        return { bodyLines: text.split('\n'), ref: null };
      }

      const refRegex = /^[\s—–\-\(]*([1-3]\s+)?[A-Za-zÀ-ÿ\s.\-]+\s+\d+:\d+(?:-\d+)?[\s\)\]]*$/;
      const trimRef = s => s.replace(/^[\s—–\-\(]+|[\s—–\-\)\]]+$/g, '');

      const firstLine = lines[0];
      const lastLine = lines[lines.length - 1];

      if (refRegex.test(firstLine)) {
        return { bodyLines: lines.slice(1), ref: trimRef(firstLine) };
      }
      if (refRegex.test(lastLine)) {
        return { bodyLines: lines.slice(0, -1), ref: trimRef(lastLine) };
      }
      return { bodyLines: text.split('\n'), ref: null };
    }

    function splitIntoStickerChunks(line) {
      const words = (line || '').trim().split(/\s+/).filter(w => w.length > 0);
      if (words.length === 0) return [];
      if (words.length <= 4) return words;

      const chunks = [];
      let i = 0;
      while (i < words.length) {
        const current = words[i];
        if (i + 1 < words.length && current.length <= 3) {
          chunks.push(current + ' ' + words[i + 1]);
          i += 2;
        } else {
          chunks.push(current);
          i += 1;
        }
      }
      return chunks;
    }

    function renderLinesInto(el, text, isPopSticker) {
      el.innerHTML = '';
      const parsed = splitBibleReference(text);
      const lines = parsed.bodyLines;
      let stickerIdx = 0;
      for (let i = 0; i < lines.length; i++) {
        const wrap = document.createElement('div');
        wrap.className = 'sw-line-wrap';
        if (isPopSticker) {
          const chunks = splitIntoStickerChunks(lines[i].toUpperCase());
          for (let j = 0; j < chunks.length; j++) {
            const span = document.createElement('span');
            const colorCls = POP_STICKER_CLASSES[stickerIdx % POP_STICKER_CLASSES.length];
            const tiltDeg = POP_STICKER_TILTS[stickerIdx % POP_STICKER_TILTS.length];
            const slapX = (stickerIdx % 2 === 0 ? -24 : 24) + 'px';
            span.className = 'sw-sticker ' + colorCls;
            span.style.setProperty('--tilt', tiltDeg + 'deg');
            span.style.setProperty('--slap-x', slapX);
            span.textContent = chunks[j];
            wrap.appendChild(span);
            stickerIdx++;
          }
        } else {
          const span = document.createElement('span');
          span.className = 'sw-line';
          span.textContent = lines[i];
          wrap.appendChild(span);
        }
        el.appendChild(wrap);
      }
      if (parsed.ref) {
        const refWrap = document.createElement('div');
        refWrap.className = 'sw-line-wrap sw-bible-ref-wrap';
        const refSpan = document.createElement('span');
        refSpan.className = 'sw-line sw-bible-ref';
        refSpan.textContent = parsed.ref;
        refWrap.appendChild(refSpan);
        el.appendChild(refWrap);
      }
    }

    function renderStageText(el, text) {
      const parsed = splitBibleReference(text);
      if (!parsed.ref) {
        el.textContent = text || '';
        return;
      }
      el.innerHTML = '';
      const bodyNode = document.createTextNode(parsed.bodyLines.join('\n'));
      el.appendChild(bodyNode);
      const refWrap = document.createElement('div');
      refWrap.className = 'sw-bible-ref-wrap';
      const refSpan = document.createElement('span');
      refSpan.className = 'sw-bible-ref';
      refSpan.textContent = parsed.ref;
      refWrap.appendChild(refSpan);
      el.appendChild(refWrap);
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

      const stylePreset = (data.visualStyle && data.visualStyle.motion && data.visualStyle.motion.presetId) || 'none';
      const slideKey = (data.songTitle || '') + '|' + (data.currentSlideIndex || 0) + '|' + (data.currentText || '') + '|' + data.isClearText + '|' + data.isBlackScreen + '|' + stylePreset;

      if (data.isBlackScreen) {
        currentEl.innerHTML = currentMode === 'stage'
          ? '<span class="status-note">[ LAYAR HITAM ]</span>'
          : '';
      } else if (data.isClearText) {
        currentEl.innerHTML = currentMode === 'stage'
          ? '<span class="status-note">[ TEKS DISEMBUNYIKAN ]</span>'
          : '';
      } else if (currentMode === 'audience') {
        if (slideKey !== lastSlideKey) {
          renderLinesInto(currentEl, data.currentText || '', stylePreset === 'pop-sticker');
        }
      } else {
        renderStageText(currentEl, data.currentText || '');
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