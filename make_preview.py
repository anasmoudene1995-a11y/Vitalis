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

AZURE = "#0088E8"


LOGO_VITALIS_ECG = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" fill="none" width="30" height="30">
  <path d="M4 26H12.5L17 15L22.5 36L28.5 11L33.5 26H44" stroke="#FFFFFF" stroke-width="3.6" stroke-linecap="round" stroke-linejoin="round"/>
  <circle cx="42" cy="26" r="2.2" fill="#FFFFFF"/>
</svg>"""

IC_URGENCES = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" fill="none">
  <path d="M13 33V25C13 18.925 17.925 14 24 14C30.075 14 35 18.925 35 25V33" stroke="#FFFFFF" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/>
  <rect x="9" y="33" width="30" height="5.5" rx="2.75" fill="#FFFFFF"/>
  <path d="M24 20V28M20 24H28" stroke="#FFFFFF" stroke-width="3.2" stroke-linecap="round"/>
  <path d="M24 6V9.5M10.5 11.5L13 14M37.5 11.5L35 14M5.5 24H8.5M39.5 24H42.5" stroke="#FFFFFF" stroke-width="3" stroke-linecap="round"/>
</svg>"""

IC_REANIMATION = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" fill="none">
  <rect x="6" y="9" width="36" height="25" rx="4.5" stroke="#FFFFFF" stroke-width="3.2"/>
  <path d="M11 22H17L20 15.5L24.5 28.5L28 19L30.5 22H37" stroke="#FFFFFF" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
  <path d="M19 34L17 40H31L29 34" stroke="#FFFFFF" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/>
</svg>"""

IC_ANESTHESIE = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" fill="none">
  <g stroke="#FFFFFF" stroke-width="3.1" stroke-linecap="round" stroke-linejoin="round">
    <path d="M31 7L41 17"/>
    <path d="M36 12L31.5 16.5"/>
    <path d="M26 11L37 22"/>
    <path d="M28.5 13.5L14 28L20 34L34.5 19.5"/>
    <path d="M14 28L11.5 34.5L13.5 36.5L20 34"/>
    <path d="M11.5 36.5L7 41"/>
    <path d="M24 18L26.5 20.5"/>
    <path d="M20 22L22.5 24.5"/>
  </g>
</svg>"""

IC_ALR = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" fill="none">
  <path d="M17 8H31L29 16.5C28.7 17.8 27.5 18.7 26.2 18.7H21.8C20.5 18.7 19.3 17.8 19 16.5L17 8Z" fill="#FFFFFF"/>
  <path d="M16.5 24.5C21 27.5 27 27.5 31.5 24.5" stroke="#FFFFFF" stroke-width="2.9" stroke-linecap="round"/>
  <path d="M12.5 30C19.5 34.5 28.5 34.5 35.5 30" stroke="#FFFFFF" stroke-width="2.9" stroke-linecap="round"/>
  <circle cx="24" cy="39" r="3.6" fill="#FFFFFF"/>
  <path d="M38 34L28.5 38" stroke="#FFFFFF" stroke-width="2.8" stroke-linecap="round"/>
</svg>"""

IC_OBSTETRIQUE = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" fill="none">
  <circle cx="22.5" cy="10.5" r="4.2" stroke="#FFFFFF" stroke-width="3.1"/>
  <path d="M18.5 41V20.5C18.5 18.6 20 17 21.9 17H24.2C26.1 17 27.6 18.3 28 20.1L28.8 23.8C32.2 25.1 34.5 28 34.5 31.5C34.5 35.6 31.2 38.8 27 39V41" stroke="#FFFFFF" stroke-width="3.1" stroke-linecap="round" stroke-linejoin="round"/>
  <path d="M24 29.8C24 28.5 25.6 27.9 26.4 28.9C27.2 27.9 28.8 28.5 28.8 29.8C28.8 31.3 26.4 32.8 26.4 32.8C26.4 32.8 24 31.3 24 29.8Z" fill="#FFFFFF"/>
</svg>"""

IC_PEDIATRIE = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" fill="none">
  <circle cx="24" cy="25" r="15" stroke="#FFFFFF" stroke-width="3.2"/>
  <path d="M24 10C21.5 10 20 12.2 21.5 14C22.8 15.5 26 15 26.5 12.8" stroke="#FFFFFF" stroke-width="2.8" stroke-linecap="round"/>
  <circle cx="18.5" cy="23.5" r="2.2" fill="#FFFFFF"/>
  <circle cx="29.5" cy="23.5" r="2.2" fill="#FFFFFF"/>
  <path d="M18.5 30.5C20 33 22 34 24 34C26 34 28 33 29.5 30.5" stroke="#FFFFFF" stroke-width="3" stroke-linecap="round"/>
  <path d="M9 24.5C7 24.5 6 26 6 27.5C6 29 7 30.5 9 30.5" stroke="#FFFFFF" stroke-width="2.8" stroke-linecap="round"/>
  <path d="M39 24.5C41 24.5 42 26 42 27.5C42 29 41 30.5 39 30.5" stroke="#FFFFFF" stroke-width="2.8" stroke-linecap="round"/>
</svg>"""

IC_DOULEUR = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" fill="none">
  <circle cx="24" cy="24" r="16.5" stroke="#FFFFFF" stroke-width="3" stroke-dasharray="6 4"/>
  <path d="M26.5 11.5L16.5 25.5H23.5L21.5 36.5L31.5 22.5H24.5L26.5 11.5Z" fill="#FFFFFF" stroke="#FFFFFF" stroke-width="1.5" stroke-linejoin="round"/>
</svg>"""

IC_ANTI_INFECTIEUX = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" fill="none">
  <g transform="rotate(-45 24 24)">
    <rect x="10" y="16.5" width="28" height="15" rx="7.5" stroke="#FFFFFF" stroke-width="3.2"/>
    <path d="M24 16.5H30.5C34.642 16.5 38 19.858 38 24C38 28.142 34.642 31.5 30.5 31.5H24V16.5Z" fill="#FFFFFF"/>
  </g>
  <path d="M37 9V15M34 12H40" stroke="#FFFFFF" stroke-width="2.8" stroke-linecap="round"/>
</svg>"""


def tile_spec(name: str) -> tuple[int, str, str]:
    n = norm(name)
    if "urgence" in n and "reanim" not in n:
        return (0, "#EF4468", IC_URGENCES)
    if "reanim" in n:
        return (1, "#1FD183", IC_REANIMATION)
    if "locoreg" in n or "alr" in n:
        return (3, "#B54596", IC_ALR)
    if "anest" in n:
        return (2, "#00A0D2", IC_ANESTHESIE)
    if "obst" in n or "matern" in n:
        return (4, "#DF8C1A", IC_OBSTETRIQUE)
    if "ped" in n:
        return (5, "#3B82F6", IC_PEDIATRIE)
    return (6, "#E5B80B", IC_DOULEUR)

SEARCH_ICO_SVG = (
    '<svg viewBox="0 0 24 24" width="21" height="21" fill="currentColor">'
    '<path d="M15.5 14h-.79l-.28-.27A6.471 6.471 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/></svg>'
)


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
  --bg: #ffffff;
  --surface: #ffffff;
  --surface-low: #f8fafc;
  --surface-container: #ffffff;
  --surface-high: #f1f5f9;
  --fg: #0f172a;
  --muted: #64748b;
  --primary: #0088e8;
  --primary-container: rgba(0, 136, 232, 0.12);
  --on-primary-container: #0088e8;
  --outline: #e5e7eb;
  --bezel: #111827;
}
html.dark {
  --bg-outer: #040814;
  --bg: #111827;
  --surface: #1f2937;
  --surface-low: #172033;
  --surface-container: #1f2937;
  --surface-high: #283548;
  --fg: #f8fafc;
  --muted: #94a3b8;
  --primary: #38bdf8;
  --primary-container: rgba(56, 189, 248, 0.15);
  --on-primary-container: #38bdf8;
  --outline: #374151;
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
.topbar {
  min-height: 58px;
  padding: 6px 8px 6px 14px;
  background: #0088E8;
  color: #ffffff;
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}
.topbar.accent { background: #0088E8; color: #ffffff; }
.topbar-ecg { display: inline-flex; align-items: center; color: #ffffff; flex-shrink: 0; }
.topbar-ecg svg { width: 30px; height: 30px; }
.topbar-titles { flex: 1; min-width: 0; }
.topbar-titles h1 {
  margin: 0; font-size: 19px; font-weight: 500; letter-spacing: 0.1px;
  color: #ffffff !important;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.topbar-titles small {
  display: block; font-size: 11px; opacity: 0.84;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.topbar-titles small.sig {
  font-size: 10.5px; font-style: italic; opacity: 0.88;
  letter-spacing: 0.2px; line-height: 1.15; margin-top: 1px;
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
  background: var(--surface-high);
  border: none;
  border-radius: 22px;
  flex-shrink: 0;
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
  gap: 10px;
  padding: 10px 12px 10px;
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
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 3px;
  padding: 6px 8px;
  border-radius: 10px;
  text-decoration: none;
  color: #ffffff;
  transition: transform 0.1s ease, filter 0.12s ease;
  min-height: 0;
}
.chap-tile:active { transform: scale(0.97); filter: brightness(1.08); }
.chap-tile::after {
  content: ""; position: absolute; inset: 0;
  background: radial-gradient(circle, rgba(255,255,255,0.34) 10%, transparent 10.01%);
  transform: scale(10); opacity: 0;
  transition: transform 0.35s ease, opacity 0.5s ease;
  pointer-events: none;
}
.chap-tile:active::after { transform: scale(0); opacity: 1; transition: 0s; }
.urg-sq {
  width: clamp(28px, 4.8vh, 42px); height: clamp(28px, 4.8vh, 42px); border-radius: 8px;
  background: #ffffff;
  display: inline-flex; align-items: center; justify-content: center;
}
.urg-sq svg { width: 76%; height: 76%; }
.chap-tile-ico {
  display: flex; align-items: center; justify-content: center;
  color: #ffffff; flex-shrink: 0;
}
.chap-tile-ico > svg {
  width: clamp(28px, 4.5vh, 40px);
  height: clamp(28px, 4.5vh, 40px);
}
.chap-tile-name {
  flex-shrink: 0;
  font-size: clamp(12px, 1.9vh, 15px); font-weight: 500; line-height: 1.15;
  text-align: center; color: #ffffff; margin-top: 2px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.chap-tile-cnt {
  flex-shrink: 0;
  font-size: clamp(10.5px, 1.5vh, 12px); font-weight: 400; color: rgba(255, 255, 255, 0.75);
  text-align: center; line-height: 1.1;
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
  height: 62px; background: var(--surface);
  border-top: 1px solid var(--outline);
  display: grid; grid-template-columns: repeat(4, 1fr);
  flex-shrink: 0;
}
.nav-tab {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  gap: 3px; text-decoration: none; color: var(--muted);
  font-size: 11px; font-weight: 500; white-space: nowrap;
  transition: color 0.16s ease;
}
.nav-tab .pill {
  width: 52px; height: 28px; border-radius: 14px;
  display: flex; align-items: center; justify-content: center;
  transition: background-color 0.18s ease, color 0.18s ease;
}
.nav-tab.active { color: var(--primary); font-weight: 600; }
.nav-tab.active .pill { background: var(--primary-container); color: var(--primary); }
.article-bar {
  height: 54px;
  background: var(--surface);
  border-top: 1px solid var(--outline);
  display: flex;
  align-items: center;
  justify-content: space-evenly;
  padding: 0 12px;
  flex-shrink: 0;
}
.art-tool-btn {
  display: inline-flex; align-items: center; justify-content: center; gap: 6px;
  height: 36px; padding: 0 14px; border-radius: 18px;
  border: 1px solid var(--outline); background: var(--surface-low);
  color: var(--fg); font-size: 13px; font-weight: 600; cursor: pointer;
}
.art-tool-btn:hover { background: var(--surface-high); }
.art-tool-btn.fav-on {
  background: rgba(245, 158, 11, 0.14);
  border-color: #f59e0b;
  color: #d97706;
}
html.dark .art-tool-btn.fav-on { color: #fbbf24; }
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
/* Anti-infectieux Hub & Spectres ATB */
.af-hub-grid {
  flex: 1; min-height: 0;
  display: grid; grid-template-columns: 1fr 1fr; grid-template-rows: repeat(3, 1fr); gap: 10px;
}
.af-hub-tile {
  position: relative; overflow: hidden;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  gap: 5px; padding: 10px 8px; border-radius: 12px;
  text-decoration: none; color: #ffffff; text-align: center; min-height: 0;
}
.af-hub-tile svg { width: 34px; height: 34px; flex-shrink: 0; }
.af-hub-tile .t { font-size: 14px; font-weight: 600; line-height: 1.18; }
.af-hub-tile .s { font-size: 11px; line-height: 1.25; opacity: 0.86; }
.seg-tabs {
  display: grid; grid-template-columns: repeat(3, 1fr);
  background: var(--surface); border-bottom: 1px solid var(--outline); flex-shrink: 0;
}
.seg-tab {
  border: none; background: transparent; padding: 11px 4px;
  font-size: 12px; font-weight: 600; color: var(--muted); cursor: pointer;
  border-bottom: 2.5px solid transparent; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.seg-tab.active { color: var(--primary); border-bottom-color: var(--primary); }
.spec-legend {
  display: flex; gap: 6px; overflow-x: auto; padding: 6px 12px;
  scrollbar-width: none; flex-shrink: 0;
}
.spec-legend::-webkit-scrollbar { display: none; }
.sp-pill {
  display: inline-flex; align-items: center; justify-content: center;
  padding: 3px 8px; border-radius: 8px; font-size: 11px; font-weight: 700; white-space: nowrap;
}
.lv-pp { background: #ddf6e4; color: #14532d; }
.lv-p  { background: #dbeafe; color: #1e40af; }
.lv-pm { background: #fef3c7; color: #854d0e; }
.lv-m  { background: #fee2e2; color: #991b1b; }
html.dark .lv-pp { background: #14532d; color: #dcfce7; }
html.dark .lv-p  { background: #1e3a8a; color: #dbeafe; }
html.dark .lv-pm { background: #713f12; color: #fef9c3; }
html.dark .lv-m  { background: #7f1d1d; color: #fee2e2; }
.notes-acc {
  margin: 2px 12px 6px; border-radius: 10px;
  background: var(--surface-low); border: 1px solid var(--outline);
}
.notes-acc summary {
  list-style: none; cursor: pointer; padding: 8px 10px;
  font-size: 12.5px; font-weight: 600; display: flex; align-items: center; justify-content: space-between;
}
.notes-acc summary::-webkit-details-marker { display: none; }
.notes-acc .nb { padding: 0 10px 10px; font-size: 11.5px; line-height: 1.4; display: flex; flex-direction: column; gap: 5px; }
.matrix-wrap {
  flex: 1; min-height: 0; overflow: auto; border-top: 1px solid var(--outline);
  position: relative; scrollbar-width: none;
}
.matrix-wrap::-webkit-scrollbar { display: none; }
.matrix-tbl { border-collapse: separate; border-spacing: 0; width: max-content; }
.matrix-tbl th, .matrix-tbl td {
  border-right: 1px solid var(--outline); border-bottom: 1px solid var(--outline);
  padding: 5px 4px; text-align: center; vertical-align: middle; font-size: 11px;
}
.matrix-tbl thead th {
  position: sticky; top: 0; z-index: 3; background: #0f172a; color: #ffffff;
  font-size: 10px; line-height: 1.15; min-width: 72px; max-width: 76px; height: 48px;
}
.matrix-tbl th.corner {
  position: sticky; left: 0; top: 0; z-index: 5; min-width: 142px; max-width: 142px; text-align: left; padding-left: 8px;
}
.matrix-tbl td.mol-col {
  position: sticky; left: 0; z-index: 2; background: var(--surface); color: var(--fg);
  min-width: 142px; max-width: 142px; text-align: left; padding: 6px 8px; font-weight: 600; font-size: 11px; line-height: 1.25;
}
.matrix-tbl td.cell-btn { cursor: pointer; min-width: 72px; max-width: 76px; height: 48px; }
.cell-note-mini { display: block; font-size: 8.5px; font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 68px; margin-top: 1px; }
.cell-modal-bg {
  position: absolute; inset: 0; z-index: 60; background: rgba(15, 23, 42, 0.55);
  display: none; align-items: center; justify-content: center; padding: 18px;
}
.cell-modal-bg.open { display: flex; }
.cell-modal-card {
  width: 100%; border-radius: 16px; background: var(--surface); color: var(--fg);
  padding: 16px; border: 1px solid var(--outline); box-shadow: 0 18px 40px rgba(0,0,0,0.3);
}
.mod-wait {
  margin: 24px 16px; padding: 20px; border-radius: 18px; background: var(--surface);
  border: 1px solid var(--outline); text-align: center;
}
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
    bottom_html: str = "",
) -> str:
    back_btn = (
        f'<a class="icon-btn" href="{back_href}" aria-label="Retour">'
        '<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor">'
        '<path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/></svg></a>'
        if back_href
        else f'<span class="topbar-ecg">{LOGO_VITALIS_ECG}</span>'
    )
    bar_style = f' style="background:{accent_color}"' if accent_color else ""
    bar_cls = "topbar accent"
    sub_cls = ' class="sig"' if (subtitle and not back_href) else ""
    sub_html = f"<small{sub_cls}>{esc(subtitle)}</small>" if subtitle else ""

    def nav_link(key: str, href: str, label: str) -> str:
        cls = "nav-tab active" if key == active_tab else "nav-tab"
        return f'<a class="{cls}" href="{href}"><span class="pill">{NAV_ICONS[key]}</span><span>{label}</span></a>'

    footer_html = (
        f"""<nav class="navbar">
  {nav_link('home', 'index.html', 'Accueil')}
  {nav_link('drugs', 'drugs.html', 'Médicaments')}
  {nav_link('keywords', 'keywords.html', 'Mots-clés')}
  {nav_link('antiinf', 'antiinfectieux.html', 'Anti-inf.')}
</nav>"""
        if show_nav
        else bottom_html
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
<link rel="icon" type="image/png" href="assets/vitalis_logo.png">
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
  {footer_html}
  {extra_overlay}
</div>
{extra_scripts}
</body>
</html>"""


def article_page(aid: int, root_cid: int, chap_name: str, titre: str, pages: str, texte: str, accent: str) -> str:
    extra_head = '<link href="assets/2022/css/mapar.min.css" rel="stylesheet">'
    bottom_bar = f"""<div class="article-bar">
  <button type="button" class="art-tool-btn" onclick="adjFont(-0.1)" title="Réduire A−">A−</button>
  <button type="button" class="art-tool-btn" onclick="adjFont(0.1)" title="Agrandir A+">A+</button>
  <button type="button" class="art-tool-btn" id="favBtn" onclick="toggleFav({aid})" title="Favori">☆ Favori</button>
</div>"""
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
    b.textContent=has?'★ Favori':'☆ Favori';
    b.classList.toggle('fav-on', has);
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
    back_js = f"javascript:if(history.length>1)history.back();else location.href='chap_{root_cid}.html';"
    return phone_page(
        titre,
        body,
        subtitle="",
        back_href=back_js,
        show_nav=False,
        accent_color=accent,
        extra_head=extra_head,
        extra_overlay=overlay,
        extra_scripts=scripts,
        bottom_html=bottom_bar,
    )


def main() -> None:
    if OUT.exists():
        shutil.rmtree(OUT)
    OUT.mkdir(parents=True)
    shutil.copytree(ASSETS / "assets", OUT / "assets")
    for jf in (
        "antibiotics_spectrum.json",
        "antibioprophylaxie_sfar.json",
        "atb_probabiliste_rea.json",
        "allergie_betalactamines.json",
        "stp_perfusions_atb.json",
    ):
        src_j = ROOT / "app" / "src" / "main" / "assets" / jf
        if src_j.exists():
            shutil.copy2(src_j, OUT / jf)
    logo_src = ROOT / "app" / "src" / "main" / "res" / "drawable" / "vitalis_logo.png"
    if logo_src.exists():
        shutil.copy2(logo_src, OUT / "assets" / "vitalis_logo.png")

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

    root_color: dict[int, str] = {c[0]: AZURE for c in roots}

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

    # ---------------- Accueil (eICU tuiles vives) ----------------
    tile_items = []
    for c in roots:
        order, col, ico = tile_spec(c[3])
        cnt = len(arts_of(c[0]))
        tile_items.append((order, f"chap_{c[0]}.html", col, ico, c[3], f"{cnt} fiches"))
    tile_items.append((7, "antiinfectieux.html", "#0D9488", IC_ANTI_INFECTIEUX, "Anti-infectieux", "6 modules"))
    tile_items.sort(key=lambda x: x[0])

    tiles = [
        f'<a class="chap-tile" href="{href}" style="background:{col}">'
        f'<span class="chap-tile-ico">{ico}</span>'
        f'<span class="chap-tile-name">{esc(label)}</span>'
        f'<span class="chap-tile-cnt">{esc(cnt_txt)}</span></a>'
        for _, href, col, ico, label, cnt_txt in tile_items
    ]
    home_actions = (
        f'<button type="button" class="icon-btn" onclick="var el=document.getElementById(\'homeQ\');el.focus();" title="Recherche rapide">'
        f'{SEARCH_ICO_SVG}</button>'
    )
    home_body = f"""
<div class="search-pill">
  <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor" style="color:var(--muted)"><path d="M15.5 14h-.79l-.28-.27A6.471 6.471 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/></svg>
  <input id="homeQ" type="search" placeholder="Rechercher protocole, médicament, mot-clé…" onkeydown="if(event.key==='Enter')location.href='search.html?q='+encodeURIComponent(this.value)">
  <button class="clr" id="homeClr" onclick="var i=document.getElementById('homeQ');i.value='';this.style.display='none';">✕</button>
</div>
<div class="chap-grid">{''.join(tiles)}</div>
<script>
document.getElementById('homeQ').addEventListener('input', function(){{
  document.getElementById('homeClr').style.display=this.value?'inline':'none';
}});
</script>
"""
    (OUT / "index.html").write_text(
        phone_page("Vitalis", home_body, subtitle="By Dr MOUDENE Anas", active_tab="home", accent_color=AZURE, topbar_actions=home_actions, main_class="home-fit"),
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
        if (own):
            rows = "".join(
                f'<li><a class="row-item" href="article_{a[0]}.html"><div class="meta"><span class="t">{esc(a[2])}</span></div><span>›</span></a></li>'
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
                f'<a class="row-item" href="article_{a[0]}.html"><div class="meta"><span class="t">{esc(a[2])}</span></div><span>›</span></a>'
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
        phone_page("Tous les articles", search_body, back_href="index.html", active_tab="home", accent_color=AZURE, flush=True),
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
        phone_page("Favoris", bm_body, back_href="index.html", active_tab="home", accent_color=AZURE, flush=True),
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
        phone_page("Médicaments", drugs_body, subtitle=f"{len(meds)} DCI", back_href="index.html", active_tab="drugs", accent_color=AZURE, flush=True),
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
        phone_page("Mots-clés", kw_body, subtitle=f"{linked_kw_count} entrées", back_href="index.html", active_tab="keywords", accent_color=AZURE, flush=True),
        encoding="utf-8",
    )

    # ---------------- Anti-infectieux Hub 2x3 + Modules ----------------
    af_hub_cards = [
        (
            "antiinfectieux_posologies.html",
            "#0D9488",
            '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M19.8 18.4L14 10.67V6.5l1.35-1.69c.26-.33.03-.81-.39-.81H9.04c-.42 0-.65.48-.39.81L10 6.5v4.17L4.2 18.4c-.49.66-.02 1.6.8 1.6h14c.82 0 1.29-.94.8-1.6z"/></svg>',
            "Posologies & Rein / EER",
            f"{len(antiinf)} mol. · adulte, enfant, DFG & dialyse",
        ),
        (
            "antiinfectieux_spectres.html",
            "#0284C7",
            '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M20 2H4c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM8 20H4v-4h4v4zm0-6H4v-4h4v4zm0-6H4V4h4v4zm6 12h-4v-4h4v4zm0-6h-4v-4h4v4zm0-6h-4V4h4v4zm6 12h-4v-4h4v4zm0-6h-4v-4h4v4zm0-6h-4V4h4v4z"/></svg>',
            "Spectres d’activité ATB",
            "36 molécules × 12 germes",
        ),
        (
            "antiinfectieux_antibioprophylaxie_sfar.html",
            "#00A0D2",
            '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M19 3H5c-1.1 0-1.99.9-1.99 2L3 19c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-1 11h-4v4h-4v-4H6v-4h4V6h4v4h4v4z"/></svg>',
            "Antibioprophylaxie (SFAR)",
            "Par chirurgie, réinjection & allergie",
        ),
        (
            "antiinfectieux_atb_probabiliste_rea.html",
            "#10B981",
            '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M13 10V3L4 14h7v7l9-11h-7z"/></svg>',
            "Probabiliste Réa",
            "Par foyer infectieux & BMR",
        ),
        (
            "antiinfectieux_allergie_betalactamines.html",
            "#DF8C1A",
            '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z"/></svg>',
            "Allergie Bêta-lactamines",
            "Chaînes R1 & réactions croisées",
        ),
        (
            "antiinfectieux_stp_perfusions_atb.html",
            "#6366F1",
            '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z"/></svg>',
            "STP & Perfusions",
            "PSE continu, pics/résiduelles & obésité",
        ),
    ]
    hub_tiles_html = "".join(
        f'<a class="af-hub-tile" href="{href}" style="background:{col}">{ico}<span class="t">{esc(title)}</span><span class="s">{esc(sub)}</span></a>'
        for href, col, ico, title, sub in af_hub_cards
    )
    (OUT / "antiinfectieux.html").write_text(
        phone_page(
            "Anti-infectieux",
            f'<div class="af-hub-grid">{hub_tiles_html}</div>',
            subtitle="Hub clinique · 6 sous-rubriques",
            back_href="index.html",
            active_tab="antiinf",
            accent_color=AZURE,
            main_class="home-fit",
        ),
        encoding="utf-8",
    )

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
    (OUT / "antiinfectieux_posologies.html").write_text(
        phone_page("Posologies & Rein / EER", af_body, subtitle=f"{len(antiinf)} molécules", back_href="antiinfectieux.html", show_nav=False, accent_color=AZURE, flush=True),
        encoding="utf-8",
    )

    spec_body = """
<div class="seg-tabs" id="specTabs">
  <button class="seg-tab active" onclick="setSpecTab(0)">Par germe</button>
  <button class="seg-tab" onclick="setSpecTab(1)">Par antibiotique</button>
  <button class="seg-tab" onclick="setSpecTab(2)">Tableau complet</button>
</div>
<div class="spec-legend">
  <span class="sp-pill lv-pp">++ Très actif</span>
  <span class="sp-pill lv-p">+ Actif</span>
  <span class="sp-pill lv-pm">± Variable</span>
  <span class="sp-pill lv-m">− Inactif</span>
</div>
<details class="notes-acc" id="notesAcc">
  <summary><span>Notes cliniques (<span id="notesCnt">0</span>)</span><span>▾</span></summary>
  <div class="nb" id="notesList"></div>
</details>
<div id="specView" style="flex:1;min-height:0;display:flex;flex-direction:column;overflow:hidden;"></div>
"""
    spec_overlay = """
<div class="cell-modal-bg" id="cellModal" onclick="if(event.target===this)this.classList.remove('open')">
  <div class="cell-modal-card">
    <div style="font-size:15px;font-weight:700;margin-bottom:2px" id="cmMol"></div>
    <div style="font-size:11.5px;color:var(--muted);margin-bottom:8px" id="cmFam"></div>
    <div style="font-size:13px;font-weight:600;margin-bottom:8px" id="cmGerm"></div>
    <div id="cmBadge" style="margin-bottom:8px"></div>
    <div id="cmNote" style="font-size:12.5px;margin-bottom:8px"></div>
    <div id="cmClin" style="font-size:12px;background:var(--surface-high);padding:8px 10px;border-radius:10px;margin-bottom:10px;display:none"></div>
    <div style="text-align:right"><button class="art-tool-btn" onclick="document.getElementById('cellModal').classList.remove('open')">Fermer</button></div>
  </div>
</div>
"""
    spec_scripts = """<script>
(function(){
  var DATA=null, TAB=0, GERM='strepto_pneumo', SHOW_INACTIVE=false, Q='';
  var LV_CLS={'++':'lv-pp','+':'lv-p','±':'lv-pm','-':'lv-m'};
  var LV_LBL={'++':'Très actif / référence','+':'Actif','±':'Activité variable','-':'Inactif / résistant'};
  function esc(s){return String(s||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');}
  function fold(s){return String(s||'').trim().toLowerCase().normalize('NFD').replace(/[\\u0300-\\u036f]/g,'');}
  window.openCell=function(mid, gid){
    if(!DATA)return;
    var mol=DATA.molecules.find(function(m){return m.id===mid;});
    var germ=DATA.germs.find(function(g){return g.id===gid;});
    if(!mol||!germ)return;
    var c=mol.spectra[gid]||{level:'-'};
    document.getElementById('cmMol').textContent=mol.name;
    document.getElementById('cmFam').textContent=mol.family;
    document.getElementById('cmGerm').textContent=germ.name;
    document.getElementById('cmBadge').innerHTML='<span class="sp-pill '+(LV_CLS[c.level]||'lv-m')+'">'+esc(c.label||c.level)+' — '+esc(LV_LBL[c.level]||'')+'</span>';
    document.getElementById('cmNote').textContent=c.note?('Précision : '+c.note):'';
    var cn=c.noteRef?DATA.clinicalNotes.find(function(n){return n.marker===c.noteRef;}):null;
    var el=document.getElementById('cmClin');
    if(cn){el.style.display='block';el.innerHTML='<b>Note '+esc(cn.marker)+' · '+esc(cn.title)+'</b><br>'+esc(cn.text);}
    else el.style.display='none';
    document.getElementById('cellModal').classList.add('open');
  };
  window.setSpecTab=function(t){
    TAB=t;
    document.querySelectorAll('#specTabs .seg-tab').forEach(function(b,i){b.classList.toggle('active',i===t);});
    render();
  };
  window.setGerm=function(g){GERM=g;render();};
  window.toggleInact=function(){SHOW_INACTIVE=!SHOW_INACTIVE;render();};
  window.setSpecQ=function(v){Q=v;render();};
  function render(){
    if(!DATA)return;
    var root=document.getElementById('specView');
    if(TAB===0){
      var chips=DATA.germs.map(function(g){
        return '<button class="m3-chip" style="'+(g.id===GERM?'background:var(--primary-container);color:var(--primary);border-color:var(--primary)':'')+'" onclick="setGerm(\\''+g.id+'\\')">'+esc(g.short||g.name)+'</button>';
      }).join('');
      var germObj=DATA.germs.find(function(g){return g.id===GERM;})||DATA.germs[0];
      var order=SHOW_INACTIVE?['++','+','±','-']:['++','+','±'];
      var blocks='';
      order.forEach(function(lv){
        var list=DATA.molecules.filter(function(m){return (m.spectra[germObj.id]||{}).level===lv;});
        if(!list.length)return;
        blocks+='<div style="margin:8px 12px 4px"><span class="sp-pill '+LV_CLS[lv]+'">'+esc(LV_LBL[lv])+' ('+list.length+')</span></div>';
        list.forEach(function(m){
          var c=m.spectra[germObj.id];
          blocks+='<div class="af-card" style="cursor:pointer;display:flex;gap:10px;align-items:center" onclick="openCell(\\''+m.id+'\\',\\''+germObj.id+'\\')">'
            +'<span class="sp-pill '+LV_CLS[c.level]+'" style="min-width:40px">'+esc(c.label||c.level)+'</span>'
            +'<div style="flex:1;min-width:0"><div style="font-size:13.5px;font-weight:600">'+esc(m.name)+'</div>'
            +'<div style="font-size:11.5px;color:var(--muted)">'+esc(m.family)+'</div>'
            +(c.note?'<div style="font-size:11.5px;color:var(--primary);margin-top:2px">'+esc(c.note)+'</div>':'')
            +'</div></div>';
        });
      });
      root.innerHTML='<div class="chips-row" style="padding:6px 12px;flex-shrink:0">'+chips+'</div>'
        +'<div style="display:flex;align-items:center;justify-content:space-between;padding:4px 14px;gap:8px;flex-shrink:0">'
        +'<b style="font-size:12px;color:var(--primary)">'+esc(germObj.name)+'</b>'
        +'<button class="m3-chip" style="height:28px;font-size:11px;'+(SHOW_INACTIVE?'background:var(--primary-container);color:var(--primary)':'')+'" onclick="toggleInact()">'+(SHOW_INACTIVE?'Tous (− inclus)':'Actifs seul.')+'</button>'
        +'</div><div style="flex:1;overflow-y:auto;padding-bottom:14px">'+blocks+'</div>';
    } else if(TAB===1){
      var f=fold(Q);
      var mols=DATA.molecules.filter(function(m){return !f||fold(m.name).indexOf(f)>=0||fold(m.family).indexOf(f)>=0;});
      var fams=[]; var byFam={};
      mols.forEach(function(m){if(!byFam[m.family]){byFam[m.family]=[];fams.push(m.family);}byFam[m.family].push(m);});
      var html='<div style="padding:8px 12px;flex-shrink:0"><div class="search-pill"><input type="search" value="'+esc(Q)+'" placeholder="Filtrer antibiotique ou famille…" oninput="setSpecQ(this.value)"></div></div><div style="flex:1;overflow-y:auto;padding-bottom:14px">';
      fams.forEach(function(fam){
        html+='<div style="padding:8px 14px 4px;font-size:11.5px;font-weight:700;color:var(--primary)">'+esc(fam)+'</div>';
        byFam[fam].forEach(function(m){
          var rows=DATA.germs.map(function(g){
            var c=m.spectra[g.id]||{level:'-'};
            return '<div style="display:flex;align-items:center;gap:8px;padding:4px 0;cursor:pointer" onclick="openCell(\\''+m.id+'\\',\\''+g.id+'\\')">'
              +'<span class="sp-pill '+LV_CLS[c.level]+'" style="min-width:38px">'+esc(c.label||c.level)+'</span>'
              +'<span style="font-size:12px;flex:1">'+esc(g.name)+(c.note?' <em style="color:var(--primary)">('+esc(c.note)+')</em>':'')+'</span></div>';
          }).join('');
          html+='<details class="sub-card"><summary><span style="flex:1">'+esc(m.name)+'</span></summary><div style="padding:6px 14px 12px;border-top:1px solid var(--outline)">'+rows+'</div></details>';
        });
      });
      root.innerHTML=html+'</div>';
      var inp=root.querySelector('input'); if(inp&&Q){inp.focus();inp.setSelectionRange(Q.length,Q.length);}
    } else {
      var th='<th class="corner">Molécule</th>'+DATA.germs.map(function(g){return '<th>'+esc(g.short||g.name)+'</th>';}).join('');
      var trs=DATA.molecules.map(function(m){
        var tds=DATA.germs.map(function(g){
          var c=m.spectra[g.id]||{level:'-'};
          return '<td class="cell-btn '+LV_CLS[c.level]+'" onclick="openCell(\\''+m.id+'\\',\\''+g.id+'\\')"><b>'+esc(c.label||c.level)+'</b>'+(c.note?'<span class="cell-note-mini">'+esc(c.note)+'</span>':'')+'</td>';
        }).join('');
        return '<tr><td class="mol-col">'+esc(m.name)+'</td>'+tds+'</tr>';
      }).join('');
      root.innerHTML='<div class="matrix-wrap"><table class="matrix-tbl"><thead><tr>'+th+'</tr></thead><tbody>'+trs+'</tbody></table></div>';
    }
  }
  fetch('antibiotics_spectrum.json').then(function(r){return r.json();}).then(function(d){
    DATA=d;
    document.getElementById('notesCnt').textContent=(d.clinicalNotes||[]).length;
    document.getElementById('notesList').innerHTML=(d.clinicalNotes||[]).map(function(n){
      return '<div><b>'+esc(n.marker)+' '+esc(n.title)+' :</b> '+esc(n.text)+'</div>';
    }).join('');
    render();
  });
})();
</script>"""
    (OUT / "antiinfectieux_spectres.html").write_text(
        phone_page(
            "Spectres d’activité ATB",
            spec_body,
            subtitle="36 molécules × 12 germes",
            back_href="antiinfectieux.html",
            show_nav=False,
            accent_color=AZURE,
            main_class="home-fit",
            extra_overlay=spec_overlay,
            extra_scripts=spec_scripts,
        ),
        encoding="utf-8",
    )

    upcoming_specs = [
        ("antibioprophylaxie_sfar", "Antibioprophylaxie (SFAR)", "Par chirurgie, réinjection & allergie", "#00A0D2", [
            "Recherche & filtres par spécialité chirurgicale",
            "Posologies d'induction, délais & réinjections peropératoires",
            "Alternatives dédiées en cas d'allergie aux bêta-lactamines",
        ]),
        ("atb_probabiliste_rea", "Probabiliste Réa", "Par foyer infectieux & BMR", "#10B981", [
            "Filtres par foyer infectieux",
            "Badges d'alerte BMR / BHRe / Pseudomonas / SARM",
            "Schémas de 1re intention, désescalade & alternatives",
        ]),
        ("allergie_betalactamines", "Allergie Bêta-lactamines", "Chaînes R1 & réactions croisées", "#DF8C1A", [
            "Comparaison des chaînes latérales R1 et réactivités croisées",
            "Badges d'alerte contre-indication vs alternative sûre",
            "Conduite pratique selon la gravité de la réaction",
        ]),
        ("stp_perfusions_atb", "STP & Perfusions", "PSE continu, pics/résiduelles & obésité", "#6366F1", [
            "Modalités de perfusion continue (PSE) & stabilité",
            "Cibles PK/PD, pics, résiduelles & adaptation DFG / obésité",
            "Tableaux comparatifs lisibles en garde",
        ]),
    ]
    for mid, mtitle, msub, mcol, _ in upcoming_specs:
        jfile = f"{mid}.json"
        mod_body = '<div id="modRoot" style="flex:1;min-height:0;display:flex;flex-direction:column;overflow:hidden"></div>'
        mod_scripts = f"""<script>
(function(){{
  var MID='{mid}', MCOL='{mcol}';
  var root=document.getElementById('modRoot');
  var DATA=null, Q='', FILTER='Tous';
  function esc(s){{return String(s||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');}}
  function fold(s){{return String(s||'').trim().toLowerCase().normalize('NFD').replace(/[\\u0300-\\u036f]/g,'');}}
  function box(lbl,txt,cls){{
    return '<div class="sp-pill '+cls+'" style="display:block;text-align:left;padding:7px 9px;margin:5px 0;white-space:normal;font-weight:400;line-height:1.38"><b>'+esc(lbl)+' :</b> '+esc(txt)+'</div>';
  }}
  window.setModQ=function(v){{Q=v;render();}};
  window.setModF=function(v){{FILTER=v;render();}};
  function render(){{
    if(!DATA)return;
    var f=fold(Q), chips='', body='';
    if(MID==='antibioprophylaxie_sfar'){{
      var specs=['Tous'].concat(DATA.specialties.map(function(s){{return s.specialty;}}));
      chips=specs.map(function(s){{return '<button class="m3-chip" style="'+(FILTER===s?'background:var(--primary-container);color:var(--primary);border-color:var(--primary)':'')+'" onclick="setModF(\\''+esc(s).replace(/'/g,"\\\\'")+'\\')">'+esc(s)+'</button>';}}).join('');
      var rules='<details class="notes-acc" style="margin:6px 0 8px"><summary><span>Règles générales SFAR 2024 ('+(DATA.generalRules||[]).length+')</span><span>▾</span></summary><div class="nb">'+(DATA.generalRules||[]).map(function(r){{return '<div>• <b>'+esc(r.label)+' :</b> '+esc(r.detail)+'</div>';}}).join('')+'</div></details>';
      var groups='';
      DATA.specialties.forEach(function(g){{
        if(FILTER!=='Tous'&&g.specialty!==FILTER)return;
        var ps=g.procedures.filter(function(p){{return !f||fold(g.specialty+' '+p.act+' '+p.firstLine+' '+p.allergy+' '+p.notes).indexOf(f)>=0;}});
        if(!ps.length)return;
        groups+='<div style="padding:8px 2px 4px;font-size:12px;font-weight:700;color:'+MCOL+'">'+esc(g.specialty)+'</div>';
        ps.forEach(function(p){{
          groups+='<div class="af-card" style="margin:6px 0"><h3>'+esc(p.act)+'</h3>'
            +box('1re intention',p.firstLine,'lv-p')
            +(p.reinjection&&p.reinjection!=='—'?'<div class="af-row"><b>Réinjection</b><span>'+esc(p.reinjection)+'</span></div>':'')
            +(p.duration&&p.duration!=='—'?'<div class="af-row"><b>Durée</b><span>'+esc(p.duration)+'</span></div>':'')
            +(p.allergy&&p.allergy!=='—'?box('Allergie',p.allergy,'lv-pm'):'')
            +(p.notes?'<div style="font-size:11.5px;color:var(--muted);margin-top:4px">'+esc(p.notes)+'</div>':'')
            +'</div>';
        }});
      }});
      body=rules+groups;
    }} else if(MID==='atb_probabiliste_rea'){{
      var cats=['Tous']; DATA.foci.forEach(function(x){{if(x.category&&cats.indexOf(x.category)<0)cats.push(x.category);}});
      chips=cats.map(function(s){{return '<button class="m3-chip" style="'+(FILTER===s?'background:var(--primary-container);color:var(--primary);border-color:var(--primary)':'')+'" onclick="setModF(\\''+esc(s).replace(/'/g,"\\\\'")+'\\')">'+esc(s)+'</button>';}}).join('');
      var rules='<details class="notes-acc" style="margin:6px 0 8px"><summary><span>Règles universelles ('+(DATA.universalRules||[]).length+')</span><span>▾</span></summary><div class="nb">'+(DATA.universalRules||[]).map(function(r){{return '<div>• '+esc(r)+'</div>';}}).join('')+'</div></details>';
      var cards=DATA.foci.filter(function(x){{
        return (FILTER==='Tous'||x.category===FILTER)&&(!f||fold(x.name+' '+x.category+' '+x.firstLine+' '+x.bmrOrShock+' '+x.allergy).indexOf(f)>=0);
      }}).map(function(x){{
        return '<div class="af-card" style="margin:6px 0"><div style="display:flex;justify-content:space-between;gap:6px;align-items:center"><h3>'+esc(x.name)+'</h3><span class="sp-pill" style="background:rgba(16,185,129,0.14);color:'+MCOL+'">'+esc(x.category)+'</span></div>'
          +box('1re intention',x.firstLine,'lv-pp')
          +(x.bmrOrShock?box('Choc / BMR / Risque',x.bmrOrShock,'lv-m'):'')
          +(x.allergy?box('Allergie',x.allergy,'lv-pm'):'')
          +'<div class="af-row"><b>Durée</b><span>'+esc(x.duration)+'</span></div>'
          +(x.keyPoints||[]).map(function(k){{return '<div style="font-size:11.5px;color:var(--muted);margin-top:3px">• '+esc(k)+'</div>';}}).join('')
          +'</div>';
      }}).join('');
      body=rules+cards;
    }} else if(MID==='allergie_betalactamines'){{
      var facts='<details class="notes-acc" open style="margin:4px 0 8px"><summary><span>Points essentiels R1 ('+(DATA.keyFacts||[]).length+')</span><span>▾</span></summary><div class="nb">'+(DATA.keyFacts||[]).map(function(k){{return '<div>• '+esc(k)+'</div>';}}).join('')+'</div></details>';
      var risks=!f?'<div style="padding:6px 2px 4px;font-size:12px;font-weight:700;color:'+MCOL+'">Stratification du risque</div>'+(DATA.riskStratification||[]).map(function(r){{
        return '<div class="af-card" style="margin:6px 0;border-color:'+esc(r.color)+'"><b style="font-size:13px;color:'+esc(r.color)+'">'+esc(r.level)+'</b><div style="font-size:12px;margin-top:4px">'+esc(r.action)+'</div></div>';
      }}).join(''):'';
      var r1=!f?'<div style="padding:8px 2px 4px;font-size:12px;font-weight:700;color:'+MCOL+'">Groupes R1</div>'+(DATA.r1Groups||[]).map(function(g){{
        return '<div class="af-card" style="margin:6px 0"><h3>'+esc(g.group)+'</h3><div style="display:flex;flex-wrap:wrap;gap:4px;margin:4px 0">'+g.molecules.map(function(m){{return '<span class="sp-pill lv-pm">'+esc(m)+'</span>';}}).join('')+'</div><div style="font-size:12px;color:var(--muted)">'+esc(g.warning)+'</div></div>';
      }}).join(''):'';
      var mat='<div style="padding:8px 2px 4px;font-size:12px;font-weight:700;color:'+MCOL+'">Matrice rapide</div>'+(DATA.quickMatrix||[]).filter(function(r){{
        return !f||fold(r.culprit+' '+r.safe+' '+r.caution+' '+r.avoid).indexOf(f)>=0;
      }}).map(function(r){{
        return '<div class="af-card" style="margin:6px 0"><h3>Allergie : '+esc(r.culprit)+'</h3>'+box('Utilisables',r.safe,'lv-pp')+(r.caution&&r.caution!=='—'?box('Prudence',r.caution,'lv-pm'):'')+box('À éviter',r.avoid,'lv-m')+'</div>';
      }}).join('');
      body=facts+risks+r1+mat;
    }} else {{
      var clss=['Tous']; DATA.molecules.forEach(function(m){{if(m['class']&&clss.indexOf(m['class'])<0)clss.push(m['class']);}});
      chips=clss.map(function(s){{return '<button class="m3-chip" style="'+(FILTER===s?'background:var(--primary-container);color:var(--primary);border-color:var(--primary)':'')+'" onclick="setModF(\\''+esc(s).replace(/'/g,"\\\\'")+'\\')">'+esc(s)+'</button>';}}).join('');
      var pr='<details class="notes-acc" style="margin:6px 0 8px"><summary><span>Principes PK/PD & STP ('+(DATA.pkpdPrinciples||[]).length+')</span><span>▾</span></summary><div class="nb">'+(DATA.pkpdPrinciples||[]).map(function(p){{return '<div>• <b>'+esc(p.title)+' :</b> '+esc(p.detail)+'</div>';}}).join('')+'</div></details>';
      var mols=DATA.molecules.filter(function(m){{
        return (FILTER==='Tous'||m['class']===FILTER)&&(!f||fold(m.name+' '+m['class']+' '+m.loadingDose+' '+m.maintenance+' '+m.target+' '+m.specialNotes).indexOf(f)>=0);
      }}).map(function(m){{
        return '<div class="af-card" style="margin:6px 0"><div style="display:flex;justify-content:space-between;gap:6px;align-items:center"><h3>'+esc(m.name)+'</h3><span class="sp-pill lv-p">'+esc(m['class'])+'</span></div>'
          +box('Dose de charge',m.loadingDose,'lv-p')
          +'<div class="af-row"><b>Entretien</b><span>'+esc(m.maintenance)+'</span></div>'
          +'<div class="af-row"><b>Stabilité</b><span>'+esc(m.stability)+'</span></div>'
          +box('Cibles & toxicité',m.target,'lv-pm')
          +(m.specialNotes?'<div style="font-size:11.5px;color:var(--primary);margin-top:4px">'+esc(m.specialNotes)+'</div>':'')
          +'</div>';
      }}).join('');
      var ob='<div style="padding:8px 2px 4px;font-size:12px;font-weight:700;color:'+MCOL+'">Obésité, EER & ARC</div>'+(DATA.obesityAndCrrt||[]).map(function(o){{
        return '<div class="af-card" style="margin:6px 0"><h3>'+esc(o.situation)+'</h3><div style="font-size:12px">'+esc(o.rule)+'</div></div>';
      }}).join('');
      body=pr+mols+ob;
    }}
    root.innerHTML='<div style="padding:8px 12px;flex-shrink:0"><div class="search-pill"><input type="search" value="'+esc(Q)+'" placeholder="Filtrer…" oninput="setModQ(this.value)"></div>'+(chips?'<div class="chips-row">'+chips+'</div>':'')+'</div>'
      +'<div style="flex:1;overflow-y:auto;padding:0 12px 16px">'+body+'</div>';
    var inp=root.querySelector('input'); if(inp&&Q){{inp.focus();inp.setSelectionRange(Q.length,Q.length);}}
  }}
  fetch('{jfile}').then(function(r){{if(!r.ok)throw 0;return r.json();}}).then(function(d){{DATA=d;render();}}).catch(function(){{
    root.innerHTML='<div class="mod-wait"><div style="font-size:16px;font-weight:700;color:{mcol}">Module prêt — en attente du fichier {jfile}</div></div>';
  }});
}})();
</script>"""
        (OUT / f"antiinfectieux_{mid}.html").write_text(
            phone_page(
                mtitle,
                mod_body,
                subtitle=msub,
                back_href="antiinfectieux.html",
                show_nav=False,
                accent_color=mcol,
                main_class="home-fit",
                extra_scripts=mod_scripts,
            ),
            encoding="utf-8",
        )

    print(f"Aperçu mobile M3 régénéré dans {OUT} : {len(articles)} articles, {n_fallback} tableaux secours HTML")


if __name__ == "__main__":
    main()
