#!/usr/bin/env python3
"""Aperçu PC mobile Material Design 3 de Vitalis (MAPAR 2022) dans un cadre Android."""

from __future__ import annotations

import html as htmllib
import json
from pathlib import Path
import re
import shutil
import sqlite3
import unicodedata

ROOT = Path(__file__).parent
ASSETS = ROOT / "app" / "src" / "main" / "assets" / "html"
DB = ROOT / "app" / "src" / "main" / "assets" / "databases" / "protoc2022.db"
OUT = ROOT / "preview" / "app"

EDITION = "MAPAR 2022"

def chapter_gradient(name: str) -> tuple[str, str]:
    n = norm(name)
    if "urgence" in n and "reanim" not in n:
        return ("#DC2626", "#991B1B")
    if "reanim" in n:
        return ("#10B981", "#059669")
    if "locoreg" in n or "alr" in n:
        return ("#818CF8", "#6366F1")
    if "anest" in n:
        return ("#0EA5E9", "#0284C7")
    if "obst" in n or "matern" in n:
        return ("#F59E0B", "#D97706")
    if "douleur" in n:
        return ("#FB923C", "#EA580C")
    return ("#F472B6", "#DB2777")


def chapter_icon(name: str) -> str:
    n = norm(name)
    if "urgence" in n and "reanim" not in n:
        # Material emergency
        p = "M20.79 9.23l-2-3.46L14 8.54V3h-4v5.54L5.21 5.77l-2 3.46L8 12l-4.79 2.77 2 3.46L10 15.46V21h4v-5.54l4.79 2.77 2-3.46L16 12l4.79-2.77z"
    elif "locoreg" in n or "alr" in n:
        # Material hub / plexus
        p = "M18 16.08c-.76 0-1.44.3-1.96.77L8.91 12.7c.05-.23.09-.46.09-.7s-.04-.47-.09-.7l7.05-4.11c.54.5 1.25.81 2.04.81 1.66 0 3-1.34 3-3s-1.34-3-3-3-3 1.34-3 3c0 .24.04.47.09.7L8.04 9.81C7.5 9.31 6.79 9 6 9c-1.66 0-3 1.34-3 3s1.34 3 3 3c.79 0 1.5-.31 2.04-.81l7.12 4.16c-.05.21-.08.43-.08.65 0 1.61 1.31 2.92 2.92 2.92s2.92-1.31 2.92-2.92-1.31-2.92-2.92-2.92z"
    elif "anest" in n:
        # Material air / airway
        p = "M14.5 17c0 1.65-1.35 3-3 3s-3-1.35-3-3h2c0 .55.45 1 1 1s1-.45 1-1-.45-1-1-1H2v-2h9.5c1.65 0 3 1.35 3 3zM19 6.5C19 4.57 17.43 3 15.5 3S12 4.57 12 6.5h2c0-.83.67-1.5 1.5-1.5s1.5.67 1.5 1.5S16.33 8 15.5 8H2v2h13.5c1.93 0 3.5-1.57 3.5-3.5zm-.5 4.5H2v2h16.5c.83 0 1.5.67 1.5 1.5s-.67 1.5-1.5 1.5v2c1.93 0 3.5-1.57 3.5-3.5S20.43 11 18.5 11z"
    elif "reanim" in n:
        # Material monitor_heart
        p = "M20 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 14H4V6h16v12zM6 12.5h2.5l1.7-3.5 2.6 6 1.7-2.5H18v-1.5h-4.2l-1 1.5-2.6-6-2.2 4.5H6z"
    elif "obst" in n or "matern" in n:
        # Material pregnant_woman
        p = "M9 4c0-1.11.89-2 2-2s2 .89 2 2-.89 2-2 2-2-.89-2-2zm7 9c-.01-1.34-.83-2.51-2-3 0-1.66-1.34-3-3-3s-3 1.34-3 3v7h2v5h3v-5h3v-4z"
    elif "douleur" in n:
        # Material sentiment_dissatisfied
        p = "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm3.5-9c.83 0 1.5-.67 1.5-1.5S16.33 8 15.5 8 14 8.67 14 9.5s.67 1.5 1.5 1.5zm-7 0c.83 0 1.5-.67 1.5-1.5S9.33 8 8.5 8 7 8.67 7 9.5 7.67 11 8.5 11zm3.5 3c-2.33 0-4.31 1.46-5.11 3.5h1.67c.69-1.19 1.97-2 3.45-2s2.75.81 3.45 2h1.67c-.8-2.04-2.79-3.5-5.12-3.5z"
    else:
        # Material child_care / face
        p = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8 0-.29.02-.58.05-.86 2.36-1.05 4.23-2.98 5.21-5.37C11.07 8.33 14.05 10 17.42 10c.78 0 1.53-.09 2.25-.26.21.71.33 1.47.33 2.26 0 4.41-3.59 8-8 8zm-3-9a1.25 1.25 0 1 0 0 2.5A1.25 1.25 0 0 0 9 11zm6 0a1.25 1.25 0 1 0 0 2.5A1.25 1.25 0 0 0 15 11z"
    return f'<svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor"><path d="{p}"/></svg>'


NAV_ICONS = {
    "home": '<svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor"><path d="M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z"/></svg>',
    "drugs": '<svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor"><path d="M6 3h12v2H6V3zm11 3H7c-1.1 0-2 .9-2 2v11c0 1.1.9 2 2 2h10c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm-1 9h-2.5v2.5h-3V15H8v-3h2.5V9.5h3V12H16v3z"/></svg>',
    "keywords": '<svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor"><path d="M4 10.5c-.83 0-1.5.67-1.5 1.5s.67 1.5 1.5 1.5 1.5-.67 1.5-1.5-.67-1.5-1.5-1.5zm0-6c-.83 0-1.5.67-1.5 1.5S3.17 7.5 4 7.5 5.5 6.83 5.5 6 4.83 4.5 4 4.5zm0 12c-.83 0-1.5.68-1.5 1.5s.68 1.5 1.5 1.5 1.5-.68 1.5-1.5-.67-1.5-1.5-1.5zM7 19h14v-2H7v2zm0-6h14v-2H7v2zm0-8v2h14V5H7z"/></svg>',
    "antiinf": '<svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor"><path d="M19.8 18.4L14 10.67V6.5l1.35-1.69c.26-.33.03-.81-.39-.81H9.04c-.42 0-.65.48-.39.81L10 6.5v4.17L4.2 18.4c-.49.66-.02 1.6.8 1.6h14c.82 0 1.29-.94.8-1.6z"/></svg>',
}

STAR_ICO = '<svg viewBox="0 0 24 24" width="15" height="15" fill="currentColor"><path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/></svg>'
HISTORY_ICO = '<svg viewBox="0 0 24 24" width="15" height="15" fill="currentColor"><path d="M13 3a9 9 0 0 0-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06l-1.42 1.42A8.954 8.954 0 0 0 13 21a9 9 0 0 0 0-18zm-1 5v5l4.28 2.54.72-1.21-3.5-2.08V8H12z"/></svg>'


def esc(s: object) -> str:
    return htmllib.escape(str(s or ""))


def norm(s: str | None) -> str:
    s = unicodedata.normalize("NFD", (s or "").lower())
    return "".join(ch for ch in s if unicodedata.category(ch) != "Mn")


def initial_letter(s: str | None) -> str:
    for ch in norm(s).upper():
        if ch.isalpha():
            return ch
        if ch.isdigit():
            return "#"
    return "#"


def hex_to_rgb(hex_color: str) -> tuple[int, int, int]:
    h = hex_color.lstrip("#")
    return int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16)


def body_inner(html_full: str | None) -> str:
    m = re.search(r"<body[^>]*>(.*)</body>", html_full or "", re.S | re.I)
    return m.group(1) if m else (html_full or "")


SHARED_CSS = """
:root {
  --bg-outer: #e4eaf2;
  --bg: #f5f7fa;
  --surface: #ffffff;
  --surface-low: #f8fafc;
  --surface-container: #ffffff;
  --surface-high: #f1f5f9;
  --fg: #0f172a;
  --muted: #64748b;
  --primary: #0f766e;
  --primary-container: #ccfbf1;
  --on-primary-container: #115e59;
  --urg-bg: #fef2f2;
  --urg-border: #fecaca;
  --urg-fg: #dc2626;
  --outline: #e2e8f0;
  --bezel: #111827;
}
html.dark {
  --bg-outer: #040814;
  --bg: #0f172a;
  --surface: #1e293b;
  --surface-low: #172033;
  --surface-container: #1e293b;
  --surface-high: #283548;
  --fg: #f1f5f9;
  --muted: #94a3b8;
  --primary: #2dd4bf;
  --primary-container: #134e4a;
  --on-primary-container: #99f6e4;
  --urg-bg: #2a1418;
  --urg-border: #7f1d1d;
  --urg-fg: #f87171;
  --outline: #334155;
  --bezel: #1e293b;
}
* { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
html, body { margin: 0; padding: 0; height: 100%; font-family: 'Segoe UI', Roboto, system-ui, sans-serif; }
body {
  background: var(--bg-outer);
  color: var(--fg);
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
}
.phone-shell {
  width: 100%;
  max-width: 404px;
  height: min(852px, 95vh);
  background: var(--bg);
  border-radius: 36px;
  border: 7px solid var(--bezel);
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.28);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  position: relative;
}
@media (max-width: 460px) {
  body { background: var(--bg); align-items: stretch; }
  .phone-shell { max-width: 100%; height: 100vh; border-radius: 0; border: none; box-shadow: none; }
}
.hero-wrap {
  position: relative;
  flex-shrink: 0;
  background: var(--bg);
}
.hero-hdr {
  background: linear-gradient(135deg, #0A3647 0%, #0F766E 100%);
  color: #ffffff;
  border-radius: 0 0 24px 24px;
  padding: 14px 10px 36px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}
.hero-logo {
  width: 36px; height: 36px; border-radius: 10px;
  background: rgba(255, 255, 255, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.28);
  color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-weight: 800; font-size: 16px; flex-shrink: 0;
}
.hero-titles { flex: 1; min-width: 0; }
.hero-titles h1 { margin: 0; font-size: 20px; font-weight: 700; letter-spacing: -0.2px; }
.hero-titles p { margin: 1px 0 0; font-size: 12px; color: rgba(255, 255, 255, 0.82); }
.hero-search {
  margin: -24px 14px 4px;
  position: relative;
  z-index: 3;
}
.hero-search .search-pill {
  height: 46px;
  border: none;
  box-shadow: 0 8px 22px rgba(10, 54, 71, 0.14);
}
html.dark .hero-search .search-pill {
  border: 1px solid var(--outline);
  box-shadow: 0 8px 22px rgba(0, 0, 0, 0.42);
}
.topbar {
  min-height: 54px;
  padding: 6px 8px 6px 14px;
  background: var(--surface);
  color: var(--fg);
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid var(--outline);
  flex-shrink: 0;
}
.topbar.accent { color: #ffffff; border-bottom-color: transparent; }
.topbar-logo {
  width: 28px; height: 28px; border-radius: 8px;
  background: var(--primary); color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-weight: 800; font-size: 14px; flex-shrink: 0;
}
.topbar-titles { flex: 1; min-width: 0; }
.topbar-titles h1 {
  margin: 0; font-size: 17px; font-weight: 600;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.topbar-titles small {
  display: block; font-size: 11px; opacity: 0.82;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.icon-btn {
  width: 36px; height: 36px; border-radius: 50%; border: none;
  background: transparent; color: inherit; cursor: pointer;
  display: inline-flex; align-items: center; justify-content: center;
  text-decoration: none; font-size: 14px; font-weight: 700; flex-shrink: 0;
}
.icon-btn:hover { background: rgba(128, 128, 128, 0.14); }
.phone-main {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 12px 14px 16px;
  scrollbar-width: none;
  -ms-overflow-style: none;
}
.phone-main::-webkit-scrollbar,
.zoom-body::-webkit-scrollbar { display: none; }
.phone-main.flush { padding: 0 0 18px; }
.search-pill {
  display: flex; align-items: center; gap: 10px;
  height: 44px; padding: 0 14px;
  background: var(--surface);
  border: 1px solid var(--outline);
  border-radius: 26px;
}
.search-pill input {
  flex: 1; border: none; background: transparent; outline: none;
  color: var(--fg); font-size: 13.5px; min-width: 0;
}
.search-pill button.clr {
  border: none; background: transparent; color: var(--muted);
  cursor: pointer; font-size: 15px; padding: 4px; display: none;
}
.chips-row {
  display: flex; gap: 8px; overflow-x: auto; padding: 10px 0 2px;
  scrollbar-width: none;
}
.chips-row::-webkit-scrollbar { display: none; }
.m3-chip {
  display: inline-flex; align-items: center; gap: 6px;
  height: 32px; padding: 0 12px; border-radius: 10px;
  border: 1px solid var(--outline); background: var(--surface);
  color: var(--fg); font-size: 12.5px; font-weight: 500;
  text-decoration: none; white-space: nowrap; flex-shrink: 0;
}
.m3-chip svg { color: var(--primary); }
.phone-main.home-fit {
  display: flex;
  flex-direction: column;
  padding: 10px 14px 12px;
  overflow: hidden;
}
.chap-grid {
  flex: 1;
  min-height: 0;
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-template-rows: repeat(4, 1fr);
  gap: 10px;
}
.chap-tile {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 7px;
  padding: 8px 10px;
  border-radius: 18px;
  text-decoration: none;
  color: #ffffff;
  box-shadow: 0 5px 14px rgba(15, 23, 42, 0.14);
  transition: transform 0.14s ease, box-shadow 0.14s ease;
  min-height: 0;
}
.chap-tile:hover { transform: translateY(-1px); box-shadow: 0 7px 18px rgba(15, 23, 42, 0.20); }
.chap-tile-ico {
  width: 36px; height: 36px; border-radius: 50%;
  background: rgba(255, 255, 255, 0.22);
  color: #ffffff;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.chap-tile-ico svg { width: 20px; height: 20px; }
.chap-tile-name {
  font-size: 13px; font-weight: 700; line-height: 1.18;
  text-align: center; color: #ffffff;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.sub-card {
  margin: 8px 14px; border-radius: 16px;
  background: var(--surface); border: 1px solid var(--outline); overflow: hidden;
}
.sub-card summary {
  list-style: none; cursor: pointer;
  min-height: 54px; padding: 12px 14px;
  display: flex; align-items: center; gap: 10px;
  font-size: 14px; font-weight: 600; color: var(--fg);
}
.sub-card summary::-webkit-details-marker { display: none; }
.sub-bar { width: 4px; height: 20px; border-radius: 2px; flex-shrink: 0; }
.sub-badge {
  margin-left: auto; padding: 2px 8px; border-radius: 999px;
  font-size: 11.5px; font-weight: 700;
}
.row-list { list-style: none; margin: 0; padding: 0; }
.row-item {
  display: flex; align-items: center; gap: 10px;
  min-height: 56px; padding: 10px 16px;
  background: var(--surface); border-top: 1px solid var(--outline);
  text-decoration: none; color: var(--fg);
}
.row-item:first-child { border-top: none; }
.row-item .meta { flex: 1; min-width: 0; }
.row-item .t { display: block; font-size: 14px; font-weight: 500; line-height: 1.3; }
.row-item .s { display: block; font-size: 12px; color: var(--muted); margin-top: 2px; }
.alpha-bar {
  display: flex; gap: 4px; overflow-x: auto; padding: 8px 14px;
  background: var(--surface-low); border-bottom: 1px solid var(--outline);
  position: sticky; top: 0; z-index: 4; scrollbar-width: none;
}
.alpha-bar::-webkit-scrollbar { display: none; }
.alpha-btn {
  min-width: 26px; height: 26px; border-radius: 8px;
  display: inline-flex; align-items: center; justify-content: center;
  text-decoration: none; font-size: 11.5px; font-weight: 700;
  color: var(--primary); background: var(--surface); border: 1px solid var(--outline);
}
.letter-strip {
  padding: 5px 16px; font-size: 12px; font-weight: 700;
  color: var(--primary); background: var(--surface-low);
  border-top: 1px solid var(--outline); border-bottom: 1px solid var(--outline);
}
.kw-details { background: var(--surface); border-bottom: 1px solid var(--outline); }
.kw-details summary {
  list-style: none; cursor: pointer; min-height: 54px; padding: 10px 16px;
  display: flex; align-items: center; gap: 10px; font-size: 14px; font-weight: 500;
}
.kw-details summary::-webkit-details-marker { display: none; }
.af-card {
  margin: 10px 14px; padding: 12px 14px; border-radius: 16px;
  background: var(--surface); border: 1px solid var(--outline);
}
.af-card h3 { margin: 0 0 6px; font-size: 14.5px; color: var(--fg); }
.af-row { display: flex; gap: 8px; font-size: 12.5px; padding: 3px 0; border-top: 1px solid var(--outline); }
.af-row b { min-width: 106px; color: var(--muted); font-weight: 600; }
.navbar {
  height: 64px; background: var(--surface);
  border-top: 1px solid rgba(226, 232, 240, 0.65);
  box-shadow: 0 -4px 16px rgba(15, 23, 42, 0.06);
  display: grid; grid-template-columns: repeat(4, 1fr);
  flex-shrink: 0;
  position: relative;
  z-index: 4;
}
html.dark .navbar { border-top-color: var(--outline); box-shadow: 0 -4px 16px rgba(0, 0, 0, 0.28); }
.nav-tab {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  gap: 3px; text-decoration: none; color: var(--muted);
  font-size: 11px; font-weight: 600; white-space: nowrap;
  transition: color 0.16s ease;
}
.nav-tab .pill {
  width: 54px; height: 28px; border-radius: 14px;
  display: flex; align-items: center; justify-content: center;
  transition: background-color 0.18s ease, color 0.18s ease, transform 0.14s ease;
}
.nav-tab:active .pill { transform: scale(0.95); }
.nav-tab.active { color: var(--primary); font-weight: 700; }
.nav-tab.active .pill { background: var(--primary); color: #ffffff; }
html.dark .nav-tab.active .pill { color: #042f2e; }
/* Article WebView overrides */
.article-wrap { font-size: calc(14.5px * var(--font-scale, 1)); line-height: 1.48; }
.article-wrap img, .article-wrap svg { max-width: 100% !important; height: auto !important; display: block; margin: 8px auto; cursor: zoom-in; }
.article-wrap .container, .article-wrap .container-figure, .article-wrap .container-table, .article-wrap .row-fluid, .article-wrap [class*="col-sm-"] {
  width: 100% !important; max-width: 100% !important; margin: 0 !important; padding: 0 !important; float: none !important;
}
.article-wrap .table-responsive { overflow-x: auto; cursor: zoom-in; margin: 8px 0; }
html.dark .article-wrap, html.dark .article-wrap * { color: var(--fg); }
html.dark .article-wrap .text-danger, html.dark .article-wrap .warning-icon { color: #fca5a5 !important; }
html.dark .article-wrap .block.light-yellow { background-color: #3d3112 !important; border: 1px solid #85681e !important; }
html.dark .article-wrap .block.light-blue { background-color: #163056 !important; border: 1px solid #2a528f !important; }
html.dark .article-wrap svg, html.dark .article-wrap .container-table img, html.dark .article-wrap .table-responsive {
  background: #ffffff; color: #0f172a; border-radius: 10px; padding: 6px;
}
html.dark .article-wrap .table-responsive * { color: #0f172a !important; }
.zoom-modal {
  position: absolute; inset: 0; z-index: 50;
  background: var(--bg); display: none; flex-direction: column;
}
.zoom-modal.open { display: flex; }
.zoom-body { flex: 1; overflow: auto; padding: 12px; background: #fff; }
.zoom-inner { transform-origin: top left; transition: transform 0.12s ease; }
"""

THEME_HEAD_JS = """<script>
(function(){
  if(localStorage.getItem('vitalis_theme')==='dark') document.documentElement.classList.add('dark');
  var fs=parseFloat(localStorage.getItem('vitalis_font')||'1');
  if(!isNaN(fs)) document.documentElement.style.setProperty('--font-scale', fs);
})();
function toggleTheme(){
  var isDark=document.documentElement.classList.toggle('dark');
  localStorage.setItem('vitalis_theme', isDark?'dark':'light');
}
</script>"""


def phone_page(
    title: str,
    body: str,
    *,
    subtitle: str = "",
    back_href: str | None = None,
    active_tab: str = "home",
    show_nav: bool = True,
    accent_color: str | None = None,
    flush: bool = False,
    extra_head: str = "",
    topbar_actions: str = "",
    extra_overlay: str = "",
    extra_scripts: str = "",
    custom_header: str | None = None,
    main_class: str = "",
) -> str:
    back_btn = (
        f'<a class="icon-btn" href="{back_href}" aria-label="Retour">'
        '<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor">'
        '<path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/></svg></a>'
        if back_href
        else '<div class="topbar-logo">V</div>'
    )
    bar_style = f' style="background:{accent_color}"' if accent_color else ""
    bar_cls = "topbar accent" if accent_color else "topbar"
    sub_html = f"<small>{esc(subtitle)}</small>" if subtitle else ""

    def nav_link(key: str, href: str, label: str) -> str:
        cls = "nav-tab active" if key == active_tab else "nav-tab"
        return f'<a class="{cls}" href="{href}"><span class="pill">{NAV_ICONS[key]}</span><span>{label}</span></a>'

    navbar_html = (
        f"""<nav class="navbar">
  {nav_link('home', 'index.html', 'Accueil')}
  {nav_link('drugs', 'drugs.html', 'Médicaments')}
  {nav_link('keywords', 'keywords.html', 'Index')}
  {nav_link('antiinf', 'antiinfectieux.html', 'Anti-inf.')}
</nav>"""
        if show_nav
        else ""
    )

    main_cls = f"phone-main {main_class}".strip() if not flush else "phone-main flush"
    theme_btn = (
        '<button type="button" class="icon-btn" onclick="toggleTheme()" title="Clair / Sombre">'
        '<svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">'
        '<path d="M12 3a9 9 0 1 0 9 9c0-.46-.04-.92-.1-1.36a5.389 5.389 0 0 1-4.4 2.26 5.403 5.403 0 0 1-3.14-9.8c-.44-.06-.9-.1-1.36-.1z"/>'
        '</svg></button>'
    )
    header_html = (
        custom_header.replace("__THEME_BTN__", theme_btn)
        if custom_header is not None
        else f"""  <header class="{bar_cls}"{bar_style}>
    {back_btn}
    <div class="topbar-titles"><h1>{esc(title)}</h1>{sub_html}</div>
    {topbar_actions}
    {theme_btn}
  </header>"""
    )

    return f"""<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{esc(title)} — Vitalis {EDITION}</title>
{THEME_HEAD_JS}
{extra_head}
<style>{SHARED_CSS}</style>
</head>
<body>
<div class="phone-shell">
{header_html}
  <main class="{main_cls}">
    {body}
  </main>
  {navbar_html}
  {extra_overlay}
</div>
{extra_scripts}
</body>
</html>"""


def article_page(aid: int, root_cid: int, chap_name: str, titre: str, pages: str, texte: str, accent: str) -> str:
    extra_head = '<link href="assets/2022/css/mapar.min.css" rel="stylesheet">'
    actions = (
        '<button type="button" class="icon-btn" onclick="adjFont(-0.1)" title="Réduire A−">A−</button>'
        '<button type="button" class="icon-btn" onclick="adjFont(0.1)" title="Agrandir A+">A+</button>'
        f'<button type="button" class="icon-btn" id="favBtn" onclick="toggleFav({aid})" title="Favori">☆</button>'
    )
    body = f"""<div class="article-wrap">{texte or ''}</div>
<script src="assets/common/js/rangy-core.js"></script>
<script src="assets/common/js/rangy-serializer.js"></script>"""
    overlay = """<div class="zoom-modal" id="zoomModal">
  <div class="topbar">
    <button type="button" class="icon-btn" onclick="closeZoom()">✕</button>
    <div class="topbar-titles"><h1 id="zoomTitle">Vue plein écran</h1></div>
    <button type="button" class="icon-btn" onclick="setZoom(-0.25)">−</button>
    <button type="button" class="icon-btn" onclick="setZoom(0.25)">+</button>
  </div>
  <div class="zoom-body"><div class="zoom-inner" id="zoomContent"></div></div>
</div>"""
    scripts = f"""<script>
(function(){{
  var aid={aid};
  var rec=JSON.parse(localStorage.getItem('vitalis_recents')||'[]').filter(function(x){{return x!==aid;}});
  rec.unshift(aid);
  localStorage.setItem('vitalis_recents', JSON.stringify(rec.slice(0,25)));
  function syncFav(){{
    var favs=JSON.parse(localStorage.getItem('vitalis_favs')||'[]');
    var b=document.getElementById('favBtn');
    var has=favs.indexOf(aid)>=0;
    b.textContent=has?'★':'☆';
    b.style.color=has?'#fde047':'#fff';
  }}
  window.toggleFav=function(id){{
    var favs=JSON.parse(localStorage.getItem('vitalis_favs')||'[]');
    var i=favs.indexOf(id);
    if(i>=0) favs.splice(i,1); else favs.unshift(id);
    localStorage.setItem('vitalis_favs', JSON.stringify(favs));
    syncFav();
  }};
  window.adjFont=function(delta){{
    var cur=parseFloat(localStorage.getItem('vitalis_font')||'1')||1;
    var next=Math.max(0.8, Math.min(1.5, Math.round((cur+delta)*10)/10));
    localStorage.setItem('vitalis_font', String(next));
    document.documentElement.style.setProperty('--font-scale', next);
  }};
  var z=1;
  window.openZoom=function(title, html){{
    z=1;
    document.getElementById('zoomTitle').textContent=title||'Zoom';
    document.getElementById('zoomContent').innerHTML=html;
    document.getElementById('zoomContent').style.transform='scale(1)';
    document.getElementById('zoomModal').classList.add('open');
  }};
  window.closeZoom=function(){{ document.getElementById('zoomModal').classList.remove('open'); }};
  window.setZoom=function(d){{
    z=Math.max(0.6, Math.min(3.5, z+d));
    document.getElementById('zoomContent').style.transform='scale('+z+')';
  }};
  var artWrap=document.querySelector('.article-wrap');
  if(artWrap){{
    artWrap.addEventListener('click', function(e){{
      var fig=e.target.closest('a[href^="#/figure/"], svg');
      if(fig){{
        e.preventDefault();
        var svg=fig.tagName.toLowerCase()==='svg'?fig:fig.querySelector('svg');
        openZoom('Figure', svg?svg.outerHTML:fig.innerHTML);
        return;
      }}
      var tbl=e.target.closest('.table-responsive, a[href^="#/table/"]');
      if(tbl){{
        e.preventDefault();
        openZoom('Tableau', tbl.outerHTML);
      }}
    }});
  }}
  syncFav();
}})();
</script>"""
    sub = f"{chap_name} · {pages}" if pages else chap_name
    back_js = f"javascript:if(history.length>1)history.back();else location.href='chap_{root_cid}.html';"
    return phone_page(
        titre,
        body,
        subtitle=sub,
        back_href=back_js,
        show_nav=False,
        accent_color=accent,
        extra_head=extra_head,
        topbar_actions=actions,
        extra_overlay=overlay,
        extra_scripts=scripts,
    )


def main() -> None:
    if OUT.exists():
        shutil.rmtree(OUT)
    OUT.mkdir(parents=True)
    shutil.copytree(ASSETS / "assets", OUT / "assets")

    con = sqlite3.connect(f"file:{DB}?mode=ro", uri=True)
    cur = con.cursor()

    chapters = cur.execute(
        "SELECT id_chapitre, parent_chapitre, ordre_chapitre, nom_chapitre FROM art_chapitre ORDER BY ordre_chapitre, id_chapitre"
    ).fetchall()
    articles = cur.execute(
        "SELECT id_article, id_chapitre, titre_article, texte_article, prempage_article, derpage_article, brut_article FROM art_article ORDER BY id_chapitre, ordre_article, id_article"
    ).fetchall()
    table_html = dict(cur.execute("SELECT nom_tableau, contenu_tableau FROM art_tableau").fetchall())
    meds = cur.execute("SELECT id_med, dci_med FROM idx_med ORDER BY dci_med").fetchall()
    medcoms = cur.execute("SELECT id_medcom, id_med, nom_medcom, labo_medcom, forme_medcom FROM idx_medcom ORDER BY nom_medcom").fetchall()
    articlemeds = cur.execute("SELECT id_article, id_med, precision_med FROM idx_articlemed").fetchall()
    mots = cur.execute("SELECT id_mot, mot_mot, designe_mot FROM idx_mot ORDER BY mot_mot").fetchall()
    articlemots = cur.execute("SELECT id_article, id_mot, precision_mot FROM idx_articlemot").fetchall()
    antiinf = cur.execute(
        "SELECT id_af, id_medcom, adulte_af, enfant_af, ir_30_15_af, ir_inf15_hd_af, ir_cvvhd_af, renvois_af FROM antiinfectieux ORDER BY id_af"
    ).fetchall()
    con.close()

    arts_by_chap: dict[int, list] = {}
    for a in articles:
        arts_by_chap.setdefault(a[1], []).append(a)
    medcoms_by_med: dict[int, list] = {}
    for mc in medcoms:
        medcoms_by_med.setdefault(mc[1], []).append(mc)
    artmed_by_med: dict[int, list] = {}
    for am in articlemeds:
        artmed_by_med.setdefault(am[1], []).append(am[0])
    artmot_by_mot: dict[int, list] = {}
    for am in articlemots:
        artmot_by_mot.setdefault(am[1], []).append(am[0])
    art_by_id = {a[0]: a for a in articles}
    chap_by_id = {c[0]: c for c in chapters}

    roots = [c for c in chapters if c[1] in (0, None, -1)]
    children: dict[int, list] = {}
    for c in chapters:
        children.setdefault(c[1], []).append(c)
    for lst in children.values():
        lst.sort(key=lambda x: (x[2], x[0]))

    def descendants(cid: int) -> list[int]:
        out = [cid]
        for child in children.get(cid, []):
            out.extend(descendants(child[0]))
        return out

    def arts_of(cid: int) -> list:
        ids = set(descendants(cid))
        return [a for a in articles if a[1] in ids]

    def clinical_chapter_color(name: str) -> str:
        n = norm(name)
        return "#DC2626" if ("urgence" in n and "reanim" not in n) else "#0F766E"

    root_color: dict[int, str] = {c[0]: clinical_chapter_color(c[3]) for c in roots}

    def find_root_id(cid: int) -> int:
        cur_id = cid
        for _ in range(10):
            ch = chap_by_id.get(cur_id)
            if not ch or ch[1] in (0, None, -1):
                return cur_id
            cur_id = ch[1]
        return cid

    # ---------------- Articles ----------------
    n_fallback = 0
    for aid, cid, titre, texte, p1, p2, _ in articles:
        html = texte or ""

        def repl(m: re.Match[str]) -> str:
            nonlocal n_fallback
            src = m.group(1)
            nom = Path(src).stem
            if (OUT / "assets" / "2022" / "table" / Path(src).name).exists():
                return m.group(0)
            cont = table_html.get(nom)
            if cont:
                n_fallback += 1
                return body_inner(cont)
            return m.group(0)

        html = re.sub(r'<img[^>]*src="(assets/2022/table/[^"]+\.png)"[^>]*>', repl, html)
        chap = chap_by_id.get(cid)
        chap_name = chap[3] if chap else ""
        pages = f"p. {p1}" if (p1 and (not p2 or p1 == p2)) else (f"p. {p1}–{p2}" if p1 and p2 else "")
        rid = find_root_id(cid)
        accent = root_color.get(rid, "#0F766E")
        (OUT / f"article_{aid}.html").write_text(
            article_page(aid, rid, chap_name, titre or f"Article {aid}", pages, html, accent),
            encoding="utf-8",
        )

    # ---------------- Accueil (M3 Mobile) ----------------
    tiles = []
    for c in roots:
        is_urg = "urgence" in norm(c[3]) and "reanim" not in norm(c[3])
        label = "Urgences au bloc" if is_urg else c[3]
        ico = chapter_icon(c[3])
        c1, c2 = chapter_gradient(c[3])
        tiles.append(
            f'<a class="chap-tile" href="chap_{c[0]}.html" style="background:linear-gradient(135deg,{c1},{c2})">'
            f'<span class="chap-tile-ico">{ico}</span>'
            f'<span class="chap-tile-name">{esc(label)}</span></a>'
        )
    tiles.append(
        f'<a class="chap-tile" href="bookmarks.html" style="background:linear-gradient(135deg,#14B8A6,#0F766E)">'
        f'<span class="chap-tile-ico">{STAR_ICO}</span>'
        f'<span class="chap-tile-name">Favoris &amp; Récents</span></a>'
    )
    home_header = """  <div class="hero-wrap">
    <header class="hero-hdr">
      <div class="hero-logo">V</div>
      <div class="hero-titles">
        <h1>Vitalis</h1>
        <p>Anesthésie &amp; Réanimation</p>
      </div>
      __THEME_BTN__
    </header>
    <div class="hero-search">
      <div class="search-pill">
        <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor" style="color:var(--muted)"><path d="M15.5 14h-.79l-.28-.27A6.471 6.471 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/></svg>
        <input id="homeQ" type="search" placeholder="Rechercher protocole, molécule…" onkeydown="if(event.key==='Enter')location.href='search.html?q='+encodeURIComponent(this.value)">
        <button class="clr" id="homeClr" onclick="var i=document.getElementById('homeQ');i.value='';this.style.display='none';">✕</button>
      </div>
    </div>
  </div>"""
    home_body = f"""
<div class="chap-grid">{''.join(tiles)}</div>
<script>
document.getElementById('homeQ').addEventListener('input', function(){{
  document.getElementById('homeClr').style.display=this.value?'inline':'none';
}});
</script>
"""
    (OUT / "index.html").write_text(
        phone_page("Vitalis", home_body, active_tab="home", custom_header=home_header, main_class="home-fit"),
        encoding="utf-8",
    )

    # ---------------- Chapitres ----------------
    def render_chapter_node(c: tuple, accent: str) -> str:
        cid, _, _, nom = c
        own = arts_by_chap.get(cid, [])
        kids = children.get(cid, [])
        total = len(arts_of(cid))
        r, g, b = hex_to_rgb(accent)
        inner_parts = []
        if own:
            rows = "".join(
                f'<li><a class="row-item" href="article_{a[0]}.html"><div class="meta"><span class="t">{esc(a[2])}</span><span class="s">p. {a[4]}–{a[5]}</span></div><span>›</span></a></li>'
                for a in own
            )
            inner_parts.append(f'<ul class="row-list">{rows}</ul>')
        for k in kids:
            inner_parts.append(render_chapter_node(k, accent))
        return f"""<details class="sub-card">
  <summary><span class="sub-bar" style="background:{accent}"></span><span style="flex:1">{esc(nom)}</span><span class="sub-badge" style="background:rgba({r},{g},{b},0.14);color:{accent}">{total}</span></summary>
  {''.join(inner_parts)}
</details>"""

    for c in roots:
        cid, _, _, nom = c
        accent = root_color[cid]
        parts = [render_chapter_node(s, accent) for s in children.get(cid, [])]
        if not parts:
            parts = [
                f'<a class="row-item" href="article_{a[0]}.html"><div class="meta"><span class="t">{esc(a[2])}</span><span class="s">p. {a[4]}–{a[5]}</span></div><span>›</span></a>'
                for a in arts_by_chap.get(cid, [])
            ]
        (OUT / f"chap_{cid}.html").write_text(
            phone_page(
                nom,
                "\n".join(parts),
                subtitle=f"{len(arts_of(cid))} articles",
                back_href="index.html",
                active_tab="home",
                accent_color=accent,
                flush=True,
            ),
            encoding="utf-8",
        )

    # ---------------- Recherche & Index global + Favoris/Récents ----------------
    sidx = []
    for aid, cid, titre, _, p1, p2, brut in articles:
        chap = chap_by_id.get(cid)
        sidx.append(
            {
                "id": aid,
                "titre": titre or f"Article {aid}",
                "chap": chap[3] if chap else "",
                "pages": f"p. {p1}" if p1 else "",
                "t": norm(titre),
                "b": norm((brut or "")[:4000]),
            }
        )
    (OUT / "search_index.json").write_text(json.dumps(sidx, ensure_ascii=False), encoding="utf-8")

    search_body = """
<div style="padding:10px 14px;background:var(--surface);border-bottom:1px solid var(--outline);">
  <div class="search-pill">
    <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor" style="color:var(--muted)"><path d="M15.5 14h-.79l-.28-.27A6.471 6.471 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/></svg>
    <input id="q" type="search" autofocus placeholder="Titre, texte brut, mot-clé…" oninput="run()">
    <button class="clr" id="clrBtn" onclick="document.getElementById('q').value='';run()">✕</button>
  </div>
</div>
<div class="alpha-bar" id="alphaBar"></div>
<div id="res"></div>
<script>
var DATA=[];
var params=new URLSearchParams(location.search);
if(params.get('q')) document.getElementById('q').value=params.get('q');
fetch('search_index.json').then(function(r){return r.json();}).then(function(d){
  DATA=d.sort(function(a,b){return a.titre.localeCompare(b.titre,'fr');});
  run();
});
function run(){
  var qEl=document.getElementById('q');
  var raw=qEl.value.trim().toLowerCase();
  document.getElementById('clrBtn').style.display=raw?'inline':'none';
  var res=DATA.filter(function(a){return !raw||a.t.indexOf(raw)>=0||a.b.indexOf(raw)>=0;});
  var letters=[];
  var html=[];
  var curL='';
  res.slice(0,250).forEach(function(a){
    var l=(a.t[0]||'#').toUpperCase();
    if(l!==curL){ curL=l; letters.push(l); html.push('<div class="letter-strip" id="L_'+l+'">'+l+'</div>'); }
    html.push('<a class="row-item" href="article_'+a.id+'.html"><div class="meta"><span class="t">'+a.titre+'</span><span class="s">'+a.chap+(a.pages?' · '+a.pages:'')+'</span></div><span>›</span></a>');
  });
  document.getElementById('alphaBar').innerHTML=letters.map(function(l){return '<a class="alpha-btn" href="#L_'+l+'">'+l+'</a>';}).join('');
  document.getElementById('res').innerHTML=html.join('')||'<div style="padding:28px;text-align:center;color:var(--muted)">Aucun article trouvé.</div>';
}
</script>
"""
    (OUT / "search.html").write_text(
        phone_page("Tous les articles", search_body, back_href="index.html", active_tab="home", flush=True),
        encoding="utf-8",
    )

    bm_body = """
<div id="bmContent" style="padding:10px 0;"></div>
<script>
fetch('search_index.json').then(function(r){return r.json();}).then(function(data){
  var byId={}; data.forEach(function(a){byId[a.id]=a;});
  var showRecents=location.hash==='#recents';
  var ids=JSON.parse(localStorage.getItem(showRecents?'vitalis_recents':'vitalis_favs')||'[]');
  var list=ids.map(function(id){return byId[id];}).filter(Boolean);
  var title=showRecents?'Consultés récemment':'Favoris';
  document.querySelector('.topbar-titles h1').textContent=title;
  document.getElementById('bmContent').innerHTML=list.length?list.map(function(a){
    return '<a class="row-item" href="article_'+a.id+'.html"><div class="meta"><span class="t">'+a.titre+'</span><span class="s">'+a.chap+'</span></div><span>›</span></a>';
  }).join(''):'<div style="padding:36px 20px;text-align:center;color:var(--muted)">Aucun article enregistré ici pour le moment.</div>';
});
</script>
"""
    (OUT / "bookmarks.html").write_text(
        phone_page("Favoris", bm_body, back_href="index.html", active_tab="home", flush=True),
        encoding="utf-8",
    )

    # ---------------- Index Médicaments ----------------
    drug_letters = []
    seen_dl = set()
    drug_blocks = []
    for mid, dci in meds:
        ltr = initial_letter(dci)
        if ltr not in seen_dl:
            seen_dl.add(ltr)
            drug_letters.append(ltr)
            drug_blocks.append(f'<div class="letter-strip" id="D_{ltr}">{ltr}</div>')
        brands = medcoms_by_med.get(mid, [])
        brand_txt = ", ".join(esc(b[2]) for b in brands[:6]) + ("…" if len(brands) > 6 else "")
        arts = artmed_by_med.get(mid, [])
        links = "".join(
            f'<a class="row-item" href="article_{x}.html"><div class="meta"><span class="t">{esc(art_by_id[x][2])}</span></div><span>›</span></a>'
            for x in arts[:20]
            if x in art_by_id
        )
        drug_blocks.append(
            f"""<details class="kw-details" data-q="{esc(norm(dci + ' ' + brand_txt))}">
  <summary><div class="meta" style="flex:1;min-width:0"><div class="t">{esc(dci)}</div><div class="s">{brand_txt or '—'}</div></div><span class="sub-badge" style="background:var(--surface-high);color:var(--primary)">{len(arts)}</span></summary>
  <div style="background:var(--surface-low)">{links or '<div style="padding:10px 16px;font-size:12px;color:var(--muted)">Aucun article lié</div>'}</div>
</details>"""
        )
    alpha_drugs = "".join(f'<a class="alpha-btn" href="#D_{l}">{l}</a>' for l in drug_letters)
    drugs_body = f"""
<div style="padding:10px 14px;background:var(--surface);border-bottom:1px solid var(--outline);">
  <div class="search-pill">
    <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor" style="color:var(--muted)"><path d="M15.5 14h-.79l-.28-.27A6.471 6.471 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/></svg>
    <input type="search" placeholder="Filtrer DCI ou marque…" oninput="filterList(this.value)">
  </div>
</div>
<div class="alpha-bar">{alpha_drugs}</div>
<div id="listRoot">{''.join(drug_blocks)}</div>
<script>
function filterList(v){{
  var q=v.trim().toLowerCase().normalize('NFD').replace(/[\\u0300-\\u036f]/g,'');
  document.querySelectorAll('#listRoot details').forEach(function(el){{
    el.style.display=!q||(el.getAttribute('data-q')||'').indexOf(q)>=0?'block':'none';
  }});
}}
</script>
"""
    (OUT / "drugs.html").write_text(
        phone_page("Médicaments", drugs_body, subtitle=f"{len(meds)} DCI", back_href="index.html", active_tab="drugs", flush=True),
        encoding="utf-8",
    )

    # ---------------- Index Mots-clés ----------------
    kw_letters = []
    seen_kl = set()
    kw_blocks = []
    linked_kw_count = 0
    for mid_, mot, designe in mots:
        arts = artmot_by_mot.get(mid_, [])
        if not arts:
            continue
        linked_kw_count += 1
        label = designe or mot or ""
        ltr = initial_letter(label)
        if ltr not in seen_kl:
            seen_kl.add(ltr)
            kw_letters.append(ltr)
            kw_blocks.append(f'<div class="letter-strip" id="K_{ltr}">{ltr}</div>')
        links = "".join(
            f'<a class="row-item" href="article_{x}.html"><div class="meta"><span class="t">{esc(art_by_id[x][2])}</span></div><span>›</span></a>'
            for x in arts[:20]
            if x in art_by_id
        )
        kw_blocks.append(
            f"""<details class="kw-details" data-q="{esc(norm(label))}">
  <summary><span style="flex:1">{esc(label)}</span><span class="sub-badge" style="background:var(--surface-high);color:var(--primary)">{len(arts)}</span></summary>
  <div style="background:var(--surface-low)">{links}</div>
</details>"""
        )
    alpha_kws = "".join(f'<a class="alpha-btn" href="#K_{l}">{l}</a>' for l in kw_letters)
    kw_body = f"""
<div style="padding:10px 14px;background:var(--surface);border-bottom:1px solid var(--outline);">
  <div class="search-pill">
    <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor" style="color:var(--muted)"><path d="M15.5 14h-.79l-.28-.27A6.471 6.471 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/></svg>
    <input type="search" placeholder="Filtrer les mots-clés…" oninput="filterList(this.value)">
  </div>
</div>
<div class="alpha-bar">{alpha_kws}</div>
<div id="listRoot">{''.join(kw_blocks)}</div>
<script>
function filterList(v){{
  var q=v.trim().toLowerCase().normalize('NFD').replace(/[\\u0300-\\u036f]/g,'');
  document.querySelectorAll('#listRoot details').forEach(function(el){{
    el.style.display=!q||(el.getAttribute('data-q')||'').indexOf(q)>=0?'block':'none';
  }});
}}
</script>
"""
    (OUT / "keywords.html").write_text(
        phone_page("Index", kw_body, subtitle=f"{linked_kw_count} entrées", back_href="index.html", active_tab="keywords", flush=True),
        encoding="utf-8",
    )

    # ---------------- Anti-infectieux (cartes mobiles M3) ----------------
    medcom_by_id = {mc[0]: mc for mc in medcoms}
    med_by_id = {m[0]: m[1] for m in meds}
    af_cards = []
    for af in antiinf:
        aid, idmc, adulte, enfant, ir3015, irinf15, cvvhd, renvois = af
        mol = ""
        if idmc and idmc in medcom_by_id:
            mc = medcom_by_id[idmc]
            brand = mc[2] or ""
            dci = med_by_id.get(mc[1], "") if mc[1] else ""
            mol = f"{dci} ({brand})" if (dci and brand and dci.lower() != brand.lower()) else (dci or brand)
        title = mol or f"Molécule {aid}"
        af_cards.append(
            f"""<div class="af-card" data-q="{esc(norm(title + ' ' + (adulte or '')))}">
  <h3>{esc(title)}</h3>
  <div class="af-row"><b>Adulte</b><span>{esc(adulte or '—')}</span></div>
  <div class="af-row"><b>Enfant</b><span>{esc(enfant or '—')}</span></div>
  <div class="af-row"><b>IR 30–15</b><span>{esc(ir3015 or '—')}</span></div>
  <div class="af-row"><b>IR &lt; 15 / HD</b><span>{esc(irinf15 or '—')}</span></div>
  <div class="af-row"><b>CVVHD</b><span>{esc(cvvhd or '—')}</span></div>
  {f'<div class="af-row"><b>Renvois</b><span>{esc(renvois)}</span></div>' if renvois else ''}
</div>"""
        )
    af_body = f"""
<div style="padding:10px 14px;background:var(--surface);border-bottom:1px solid var(--outline);">
  <div class="search-pill">
    <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor" style="color:var(--muted)"><path d="M15.5 14h-.79l-.28-.27A6.471 6.471 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/></svg>
    <input type="search" placeholder="Filtrer un anti-infectieux…" oninput="filterAf(this.value)">
  </div>
</div>
<div id="afRoot">{''.join(af_cards)}</div>
<script>
function filterAf(v){{
  var q=v.trim().toLowerCase().normalize('NFD').replace(/[\\u0300-\\u036f]/g,'');
  document.querySelectorAll('#afRoot .af-card').forEach(function(el){{
    el.style.display=!q||(el.getAttribute('data-q')||'').indexOf(q)>=0?'block':'none';
  }});
}}
</script>
"""
    (OUT / "antiinfectieux.html").write_text(
        phone_page("Anti-infectieux", af_body, subtitle=f"{len(antiinf)} molécules", back_href="index.html", active_tab="antiinf", flush=True),
        encoding="utf-8",
    )

    print(f"Aperçu mobile M3 régénéré dans {OUT} : {len(articles)} articles, {n_fallback} tableaux secours HTML")


if __name__ == "__main__":
    main()
