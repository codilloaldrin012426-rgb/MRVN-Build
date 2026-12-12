package com.example.data.templates

object TemplateContentFactory {

    fun buildInteractiveHtml(
        title: String,
        subtitle: String,
        primaryHex: String,
        accentHex: String,
        navTabs: List<String>,
        cards: List<Triple<String, String, String>>,
        interactiveActionLabel: String,
        widgetHtml: String = ""
    ): String {
        val tabsHtml = navTabs.mapIndexed { idx, tab ->
            """<button class="tab ${if (idx == 0) "active" else ""}" onclick="selectTab($idx, '$tab')">$tab</button>"""
        }.joinToString("")

        val cardsHtml = cards.mapIndexed { idx, (head, meta, badge) ->
            """
            <article class="item-card" onclick="openItem('$head', '$meta')">
              <div class="item-badge">$badge</div>
              <h3>$head</h3>
              <p>$meta</p>
              <div class="card-footer">
                <span>#$idx</span>
                <span class="action-pill">$interactiveActionLabel</span>
              </div>
            </article>
            """.trimIndent()
        }.joinToString("\n")

        return """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>$title</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body style="--primary:$primaryHex;--accent:$accentHex;">
  <header class="app-header">
    <div>
      <span class="brand-chip">MRVN STUDIO TEMPLATE</span>
      <h1>$title</h1>
      <p class="sub">$subtitle</p>
    </div>
  </header>
  <nav class="tab-bar">$tabsHtml</nav>
  $widgetHtml
  <main class="feed" id="feedList">$cardsHtml</main>
  <div id="toast" class="toast">Ready</div>
  <script src="app.js"></script>
</body>
</html>
"""
    }

    fun sharedTemplateCss(): String = """* { box-sizing: border-box; margin: 0; padding: 0; }
body {
  font-family: 'Plus Jakarta Sans', system-ui, -apple-system, sans-serif;
  background: #0B0818;
  color: #F5F3FF;
  padding: 16px 16px 76px;
}
.app-header {
  background: linear-gradient(135deg, var(--primary, #8B5CF6), var(--accent, #3B82F6));
  border-radius: 20px;
  padding: 18px;
  margin-bottom: 14px;
  box-shadow: 0 10px 28px rgba(0,0,0,0.35);
}
.brand-chip {
  display: inline-block;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.8px;
  background: rgba(255,255,255,0.2);
  padding: 3px 9px;
  border-radius: 999px;
  margin-bottom: 6px;
}
.app-header h1 { font-size: 21px; margin-bottom: 3px; }
.sub { font-size: 12.5px; opacity: 0.9; }
.tab-bar {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 10px;
  margin-bottom: 10px;
}
.tab {
  background: #17122E;
  color: #C4B5FD;
  border: 1px solid #2E2559;
  padding: 8px 14px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
}
.tab.active {
  background: var(--primary, #8B5CF6);
  color: #fff;
  border-color: transparent;
}
.widget-box {
  background: #16112C;
  border: 1px solid #2E2559;
  border-radius: 16px;
  padding: 14px;
  margin-bottom: 14px;
}
.feed { display: grid; gap: 12px; }
.item-card {
  background: #15102B;
  border: 1px solid #2B2252;
  border-radius: 16px;
  padding: 14px;
  transition: transform 0.15s ease;
}
.item-card:active { transform: scale(0.98); }
.item-badge {
  display: inline-block;
  font-size: 10px;
  font-weight: 700;
  color: #38BDF8;
  background: rgba(56,189,248,0.14);
  padding: 3px 8px;
  border-radius: 8px;
  margin-bottom: 6px;
}
.item-card h3 { font-size: 15px; margin-bottom: 4px; }
.item-card p { font-size: 12.5px; color: #B8B0D8; line-height: 1.4; }
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  font-size: 11px;
  color: #8E84B8;
}
.action-pill {
  background: rgba(139,92,246,0.22);
  color: #DDD6FE;
  padding: 4px 10px;
  border-radius: 999px;
  font-weight: 600;
}
.toast {
  position: fixed;
  bottom: 16px;
  left: 16px;
  right: 16px;
  background: #1F1842;
  border: 1px solid var(--primary, #8B5CF6);
  color: #fff;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 12px;
  text-align: center;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.2s ease;
}
.toast.show { opacity: 1; }
canvas { width: 100%; border-radius: 12px; background: #090614; display: block; }
"""

    fun sharedTemplateJs(): String = """function showToast(msg) {
  const el = document.getElementById('toast');
  if (!el) return;
  el.textContent = msg;
  el.classList.add('show');
  clearTimeout(window.__t);
  window.__t = setTimeout(() => el.classList.remove('show'), 2200);
}
function selectTab(index, label) {
  document.querySelectorAll('.tab').forEach((t, i) => {
    t.classList.toggle('active', i === index);
  });
  showToast('Switched view: ' + label);
}
function openItem(title, detail) {
  showToast(title + ' — ' + detail);
}
"""

    fun arcadeGameHtml(): String = """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>PixelQuest Neon Runner</title>
  <link rel="stylesheet" href="styles.css" />
</head>
<body style="--primary:#A855F7;--accent:#06B6D4;">
  <header class="app-header">
    <span class="brand-chip">HTML5 CANVAS GAME</span>
    <h1>PixelQuest Neon Orbit</h1>
    <p class="sub">Tap the canvas to boost & collect energy orbs</p>
  </header>
  <div class="widget-box">
    <div style="display:flex;justify-content:space-between;margin-bottom:8px;font-size:13px;">
      <span>Score: <strong id="score">0</strong></span>
      <span>Speed: <strong>1.2x</strong></span>
    </div>
    <canvas id="gameCanvas" width="320" height="240"></canvas>
  </div>
  <script>
    const c = document.getElementById('gameCanvas');
    const ctx = c.getContext('2d');
    let y = 120, vy = 0, score = 0;
    let orb = { x: 260, y: 120 };
    c.addEventListener('pointerdown', () => { vy = -5.2; });
    function loop() {
      vy += 0.24; y += vy;
      if (y > 220) { y = 220; vy = -4; }
      if (y < 16) { y = 16; vy = 1; }
      orb.x -= 2.4;
      if (orb.x < -12) { orb.x = 330; orb.y = 30 + Math.random() * 180; }
      if (Math.hypot(60 - orb.x, y - orb.y) < 22) {
        score += 10;
        document.getElementById('score').textContent = score;
        orb.x = 330; orb.y = 30 + Math.random() * 180;
      }
      ctx.fillStyle = '#090614'; ctx.fillRect(0, 0, c.width, c.height);
      ctx.fillStyle = '#22D3EE'; ctx.beginPath(); ctx.arc(orb.x, orb.y, 9, 0, Math.PI * 2); ctx.fill();
      ctx.fillStyle = '#A855F7'; ctx.beginPath(); ctx.arc(60, y, 13, 0, Math.PI * 2); ctx.fill();
      requestAnimationFrame(loop);
    }
    loop();
  </script>
</body>
</html>
"""
}
