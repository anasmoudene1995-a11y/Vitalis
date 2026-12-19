#!/usr/bin/env python3
"""Convertisseur Markdown (+ SVG) -> app/src/main/assets/vitalis_content.json.

Lit un ou plusieurs dossiers sources (du plus ancien au plus récent, le dernier
étant prioritaire en cas de doublon) et produit un catalog JSON strictement
conforme au schéma Kotlin ``com.vitalis.protocols.data`` :

    VitalisCatalog { edition, disclaimer, specialties[], protocols[], drugs[],
                     techniques[], antiInfectieux[], news[], helpTopics[] }
    Protocol { id, specialtyId, subchapter, title, subtitle, updatedTag,
               sources[], keywords[], alerts[], sections[], diagrams[],
               dosageTable[], linkedDrugIds[] }
    ProtocolSection { id, heading, blocks[] }
    ProtocolBlock { id, text }
    ProtocolDiagram { id, title, asset }
    DosageRow { drug, dose, route, notes }

Tout le corps clinique du Markdown (titres, paragraphes, listes, tableaux,
images SVG) est transformé en ``sections[].blocks[].text`` en texte brut :
l'application Compose affiche en effet ces champs tels quels (aucun rendu
Markdown à l'exécution).
"""

from __future__ import annotations

import argparse
from datetime import datetime
import json
from pathlib import Path
import re
import shutil
import sys
import unicodedata
import urllib.parse


DEFAULT_SPECIALTIES = [
    {
        "id": "urgences",
        "name": "Urgences au bloc",
        "shortName": "Urgences au bloc",
        "colorHex": "#F34A6B",
        "icon": "emergency",
        "description": "Situations critiques immédiates et algorithmes d’urgence vitale",
        "subchapters": [],
    },
    {
        "id": "anesthesie",
        "name": "Anesthésie",
        "shortName": "Anesthésie",
        "colorHex": "#129FCA",
        "icon": "airway",
        "description": "Induction, gestion des voies aériennes et entretien péri-opératoire",
        "subchapters": [],
    },
    {
        "id": "alr",
        "name": "Anesthésie locorégionale",
        "shortName": "ALR",
        "colorHex": "#B15594",
        "icon": "nerve",
        "description": "Blocs périphériques, rachianesthésie et sécurité des anesthésiques locaux",
        "subchapters": [],
    },
    {
        "id": "obstetrique",
        "name": "Obstétrique",
        "shortName": "Obstétrique",
        "colorHex": "#E28921",
        "icon": "obstetrics",
        "description": "Analgésie obstétricale, hémorragie du post-partum et pré-éclampsie",
        "subchapters": [],
    },
    {
        "id": "reanimation",
        "name": "Réanimation urgences",
        "shortName": "Réanimation",
        "colorHex": "#22B87A",
        "icon": "icu",
        "description": "Sepsis, ventilation protectrice et support hémodynamique",
        "subchapters": [],
    },
    {
        "id": "douleur",
        "name": "Douleur",
        "shortName": "Douleur",
        "colorHex": "#6C63D9",
        "icon": "pain",
        "description": "Analgésie multimodale, PCA et titration morphinique",
        "subchapters": [],
    },
    {
        "id": "pediatrie",
        "name": "Pédiatrie",
        "shortName": "Pédiatrie",
        "colorHex": "#EC6B56",
        "icon": "pediatrics",
        "description": "Repères pondéraux, induction et urgences respiratoires de l’enfant",
        "subchapters": [],
    },
]

EXTRA_COLORS = ["#0EA5E9", "#14B8A6", "#8B5CF6", "#F59E0B", "#EC4899", "#64748B"]

SPECIALTY_ALIASES = {
    "urgences": "urgences",
    "fiches urgences": "urgences",
    "urgences au bloc": "urgences",
    "anesthesie": "anesthesie",
    "anesthesie locoregionale": "alr",
    "alr": "alr",
    "obstetrique": "obstetrique",
    "reanimation urgences": "reanimation",
    "reanimation": "reanimation",
    "douleur": "douleur",
    "pediatrie": "pediatrie",
}

IGNORED_FILENAMES = {"index.md", "readme.md"}
ALERT_HEADING_KEYS = ("alerte", "alertes", "points critiques", "danger", "attention", "mise en garde")
TABLE_HEADING_KEYS = ("tableaux associes", "tableau associe", "tableaux", "tableau")
FIGURE_HEADING_KEYS = ("figures associees", "figure associee", "figures", "schemas", "schémas")
IMAGE_RE = re.compile(r"!\[([^\]]*)\]\(([^)]+)\)")


# ---------------------------------------------------------------------------
# Utilitaires texte
# ---------------------------------------------------------------------------


def norm_key(text: str) -> str:
    """Normalise une chaîne pour comparaison souple (sans accents, minuscules)."""
    s = unicodedata.normalize("NFKD", text or "").encode("ascii", "ignore").decode("ascii")
    s = re.sub(r"^\d+[\s._-]+", "", s.strip())
    return re.sub(r"[^a-zA-Z0-9]+", " ", s).strip().lower()


def slugify(text: str, max_len: int = 64, fallback: str = "item") -> str:
    """Construit un identifiant ou nom de fichier ASCII sûr."""
    s = unicodedata.normalize("NFKD", text or "").encode("ascii", "ignore").decode("ascii")
    s = re.sub(r"[^a-zA-Z0-9]+", "_", s).strip("_").lower()
    return s[:max_len].strip("_") or fallback


def humanize_folder(name: str) -> str:
    """Transforme '01_Evaluation_preoperatoire' en 'Evaluation preoperatoire'."""
    cleaned = re.sub(r"^\d+[\s._-]+", "", name.strip())
    cleaned = cleaned.replace("_", " ").strip()
    return cleaned or name


def clean_inline(text: str) -> str:
    """Rend du texte BRUT pour ProtocolBlock.text (Compose n'interprète pas Markdown)."""
    s = text.strip()
    s = IMAGE_RE.sub(r"\1", s)
    s = re.sub(r"\[([^\]]+)\]\([^)]+\)", r"\1", s)
    s = s.replace("**", "").replace("__", "").replace("~~", "")
    s = re.sub(r"\*([^*]+)\*", r"\1", s)
    s = re.sub(r"`([^`]+)`", r"\1", s)
    s = re.sub(r"\s+", " ", s)
    return s.strip()


def parse_yaml_scalar(raw: str) -> str:
    val = raw.strip()
    if val in ("[]", "~", "null", ""):
        return ""
    if val.startswith('"') and val.endswith('"'):
        try:
            return str(json.loads(val))
        except json.JSONDecodeError:
            return val[1:-1]
    if val.startswith("'") and val.endswith("'"):
        return val[1:-1].replace("''", "'")
    return val


def parse_frontmatter(text: str) -> tuple[dict[str, object], str]:
    """Extrait le frontmatter YAML simple (scalaires et listes) -> (meta, body)."""
    lines = text.splitlines()
    if not lines or lines[0].strip() != "---":
        return {}, text
    end_idx = None
    for idx in range(1, len(lines)):
        if lines[idx].strip() == "---":
            end_idx = idx
            break
    if end_idx is None:
        return {}, text

    meta: dict[str, object] = {}
    current_list_key: str | None = None
    for line in lines[1:end_idx]:
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        list_m = re.match(r"^\s*-\s+(.*)$", line)
        if list_m and current_list_key is not None:
            item = parse_yaml_scalar(list_m.group(1))
            lst = meta.setdefault(current_list_key, [])
            if isinstance(lst, list) and item:
                lst.append(item)
            continue
        kv_m = re.match(r"^([A-Za-z0-9_-]+)\s*:\s*(.*)$", line)
        if not kv_m:
            current_list_key = None
            continue
        key, rest = kv_m.group(1), kv_m.group(2).strip()
        if rest == "":
            meta[key] = []
            current_list_key = key
        elif rest == "[]":
            meta[key] = []
            current_list_key = None
        else:
            meta[key] = parse_yaml_scalar(rest)
            current_list_key = None

    return meta, "\n".join(lines[end_idx + 1 :])


# ---------------------------------------------------------------------------
# Tableaux GFM
# ---------------------------------------------------------------------------


def is_gfm_separator(line: str) -> bool:
    stripped = line.strip()
    if "|" not in stripped:
        return False
    cells = [c.strip() for c in stripped.strip("|").split("|")]
    return bool(cells) and all(re.match(r"^:?-{2,}:?$", c) for c in cells)


def split_gfm_row(line: str) -> list[str]:
    stripped = line.strip()
    stripped = stripped[1:] if stripped.startswith("|") else stripped
    stripped = stripped[:-1] if stripped.endswith("|") else stripped
    parts = re.split(r"(?<!\\)\|", stripped)
    return [p.replace("\\|", "|").strip() for p in parts]


def parse_gfm_table(lines: list[str], start: int) -> tuple[list[str], list[list[str]], int]:
    """Parse un tableau GFM, en fusionnant les en-têtes groupés sur 2 lignes."""
    headers = [clean_inline(c) for c in split_gfm_row(lines[start])]
    idx = start + 2
    raw_rows: list[list[str]] = []
    while idx < len(lines) and "|" in lines[idx] and lines[idx].strip():
        raw_rows.append(split_gfm_row(lines[idx]))
        idx += 1

    # En-têtes groupés : certaines fiches ont une 2e ligne d'en-tête courte
    # (ex. "Risque" sur 2 colonnes -> "Si arrêt" / "Si poursuite"). On ne la
    # traite comme sous-en-tête que si elle est clairement descriptive : sinon
    # c'est une vraie ligne de données qu'il ne faut pas fondre dans les colonnes.
    sub_header: list[str] | None = None
    if len(headers) >= 2 and headers[0] and any(not h for h in headers) and raw_rows:
        candidate = [clean_inline(c) for c in raw_rows[0]]
        non_empty = [v for v in candidate if v]
        next_long = any(
            len(clean_inline(v)) > 30 for v in (raw_rows[1] if len(raw_rows) > 1 else [])
        )
        if 2 <= len(non_empty) <= len(headers) and all(len(v) <= 14 for v in non_empty) and next_long:
            sub_header = candidate
            raw_rows.pop(0)
            # L'export décale parfois la ligne de sous-en-tête d'une colonne.
            if candidate[0] and len(candidate) == len(headers):
                sub_header = [""] + candidate[:-1]

    # Remplit les cellules d'en-tête vides (colonnes groupées) avec le dernier libellé.
    filled: list[str] = []
    last = ""
    for h in headers:
        if h:
            last = h
        filled.append(last)

    if sub_header is not None:
        merged: list[str] = []
        for i, h in enumerate(filled):
            s = sub_header[i] if i < len(sub_header) else ""
            merged.append(f"{h} — {s}" if h and s and s != h else (h or s))
        headers = merged
    else:
        headers = filled

    rows: list[list[str]] = []
    for raw in raw_rows:
        row = [clean_inline(c) for c in raw]
        if len(row) < len(headers):
            row.extend([""] * (len(headers) - len(row)))
        row = row[: len(headers)]
        if any(row):
            rows.append(row)
    return headers, rows, idx


def table_to_blocks(headers: list[str], rows: list[list[str]]) -> list[str]:
    """Convertit un tableau en blocks texte (schéma Vitalis : pas de champ tables)."""
    blocks: list[str] = []
    for row in rows:
        parts = [f"{h} : {v}" for h, v in zip(headers, row) if h and v]
        if not parts:
            parts = [v for v in row if v]
        if parts:
            blocks.append(" · ".join(parts))
    return blocks


def looks_like_dosage_table(headers: list[str]) -> bool:
    joined = " ".join(norm_key(h) for h in headers)
    return (
        len(headers) >= 2
        and any(k in joined for k in ("medicament", "molecule", "dci", "produit", "traitement", "agent", "dose"))
        and any(k in joined for k in ("dose", "posologie", "debit", "bolus", "adulte", "enfant"))
    )


def table_to_dosage_rows(headers: list[str], rows: list[list[str]]) -> list[dict[str, str]]:
    norm_hdrs = [norm_key(h) for h in headers]

    def find_col(candidates: tuple[str, ...], fallback: int | None) -> int | None:
        for i, nh in enumerate(norm_hdrs):
            if any(c in nh for c in candidates):
                return i
        return fallback

    i_drug = find_col(("medicament", "molecule", "dci", "produit", "traitement", "agent"), 0)
    i_dose = find_col(("dose", "posologie", "debit", "bolus", "adulte", "enfant"), 1 if len(headers) > 1 else None)
    i_route = find_col(("voie", "route", "admin", "forme"), None)
    i_notes = find_col(("note", "commentaire", "remarque", "indication", "precaution", "renvoi"), None)

    out: list[dict[str, str]] = []
    for row in rows:
        drug = row[i_drug] if i_drug is not None and i_drug < len(row) else ""
        dose = row[i_dose] if i_dose is not None and i_dose < len(row) else ""
        route = row[i_route] if i_route is not None and i_route < len(row) else ""
        used = {x for x in (i_drug, i_dose, i_route, i_notes) if x is not None}
        notes_parts: list[str] = []
        if i_notes is not None and i_notes < len(row) and row[i_notes]:
            notes_parts.append(row[i_notes])
        for idx, val in enumerate(row):
            if idx not in used and val:
                notes_parts.append(f"{headers[idx]} : {val}" if headers[idx] else val)
        if drug or dose:
            out.append(
                {
                    "drug": drug or "—",
                    "dose": dose or "—",
                    "route": route or "—",
                    "notes": " · ".join(notes_parts),
                }
            )
    return out


# ---------------------------------------------------------------------------
# SVG
# ---------------------------------------------------------------------------


def collect_dir_svgs(source_dir: Path) -> dict[Path, Path]:
    """Recense tous les .svg d'un dossier source (chemin résolu -> Path)."""
    return {p.resolve(): p for p in sorted(source_dir.rglob("*.svg"))}


def resolve_svg_target(
    md_path: Path, source_dir: Path, raw_target: str, svg_paths: dict[Path, Path]
) -> Path | None:
    target = urllib.parse.unquote(raw_target.strip()).split("?")[0].split("#")[0]
    if not target.lower().endswith(".svg"):
        return None
    for cand in ((md_path.parent / target).resolve(), (source_dir / target).resolve()):
        if cand in svg_paths:
            return cand
    target_name = Path(target).name.lower()
    for resolved_path in svg_paths:
        if resolved_path.name.lower() == target_name:
            return resolved_path
    return None


def extract_images(
    line: str,
    md_path: Path,
    source_dir: Path,
    svg_paths: dict[Path, Path],
    seen: set[Path],
    svg_refs: list[tuple[Path, str]],
) -> str:
    """Remplace les ![...](...svg) par du texte brut et enregistre les SVG."""

    def _repl(match: re.Match[str]) -> str:
        alt, raw_target = match.group(1).strip(), match.group(2).strip()
        resolved = resolve_svg_target(md_path, source_dir, raw_target, svg_paths)
        if resolved:
            if resolved not in seen:
                seen.add(resolved)
                svg_refs.append((resolved, clean_inline(alt) or resolved.stem))
            return ""
        return clean_inline(alt)

    return IMAGE_RE.sub(_repl, line)


# ---------------------------------------------------------------------------
# Protocoles Markdown
# ---------------------------------------------------------------------------


def explicit_text_id(raw_id: object) -> str:
    """Identifiant textuel explicite, en ignorant les ID numériques auto-incrémentés."""
    val = str(raw_id or "").strip()
    return val if re.search(r"[A-Za-z]", val) else ""


def is_metadata_line(text: str) -> bool:
    """Ligne italique du type « Anesthésie · Terrains · p. 62-63 »."""
    m = re.match(r"^\*([^*]+)\*$", text.strip())
    if not m:
        return False
    inner = m.group(1)
    return "·" in inner or bool(re.search(r"\bp\.\s*\d", inner, re.I))


def parse_markdown_protocol(
    md_path: Path,
    source_dir: Path,
    svg_paths: dict[Path, Path],
    default_tag: str,
) -> tuple[dict, str, str, list[tuple[Path, str]]]:
    """Convertit un .md en dictionnaire Protocol au schéma exact (IDs finalisés plus tard)."""
    raw = md_path.read_text(encoding="utf-8", errors="replace")
    meta, body = parse_frontmatter(raw)

    rel_parts = md_path.relative_to(source_dir).parts
    folder_cat = humanize_folder(rel_parts[0]) if len(rel_parts) >= 2 else "Général"
    folder_sub = humanize_folder(rel_parts[1]) if len(rel_parts) >= 3 else ""

    cat_name = str(meta.get("category") or "").strip() or folder_cat
    sub_name = str(meta.get("subcategory") or "").strip() or folder_sub

    lines = body.splitlines()

    # 1) Titre = frontmatter, sinon premier H1, sinon nom de fichier.
    h1_idx: int | None = None
    h1_title = ""
    for idx, line in enumerate(lines):
        if line.startswith("# "):
            h1_title = clean_inline(line[2:])
            h1_idx = idx
            break
    title = str(meta.get("title") or "").strip() or h1_title or humanize_folder(md_path.stem)

    # 2) Ligne de métadonnées après le H1 : on l'ignore (lignes vides comprises),
    #    elle ne doit JAMAIS devenir un bloc clinique.
    i = (h1_idx + 1) if h1_idx is not None else 0
    subtitle = str(meta.get("subtitle") or "").strip()
    while i < len(lines) and not lines[i].strip():
        i += 1
    if i < len(lines) and is_metadata_line(lines[i]):
        if not subtitle:
            subtitle = clean_inline(lines[i].strip().strip("*"))
        i += 1

    pages = str(meta.get("pages") or "").strip()
    updated_tag = str(meta.get("updatedTag") or meta.get("edition") or "").strip() or default_tag
    if pages and f"p. {pages}" not in updated_tag:
        updated_tag = f"{updated_tag} · p. {pages}" if updated_tag else f"p. {pages}"

    exp_id = explicit_text_id(meta.get("id"))
    proto_id = slugify(exp_id or f"{cat_name}_{title}", 60, "proto")

    # 3) Extraction des images sur TOUTES les lignes (y compris dans les tableaux).
    seen_svg: set[Path] = set()
    svg_refs: list[tuple[Path, str]] = []
    lines = [
        extract_images(line, md_path, source_dir, svg_paths, seen_svg, svg_refs)
        for line in lines
    ]

    alerts: list[str] = []
    sections: list[dict] = []
    dosage_table: list[dict[str, str]] = []
    current_heading = "Points clés"
    current_blocks: list[str] = []
    para_buf: list[str] = []

    def flush_para() -> None:
        if para_buf:
            joined = clean_inline(" ".join(para_buf))
            if joined:
                current_blocks.append(joined)
            para_buf.clear()

    def flush_section() -> None:
        flush_para()
        if not current_blocks:
            return
        h_norm = norm_key(current_heading)
        if any(k in h_norm for k in ALERT_HEADING_KEYS):
            alerts.extend(current_blocks)
        else:
            sections.append(
                {
                    "id": "",
                    "heading": current_heading,
                    "blocks": [{"id": "", "text": b} for b in current_blocks],
                }
            )
        current_blocks.clear()

    while i < len(lines):
        line = lines[i]
        stripped = line.strip()

        if not stripped or stripped in ("---", "***", "___"):
            flush_para()
            i += 1
            continue

        h_m = re.match(r"^(#{2,6})\s+(.*)$", stripped)
        if h_m:
            level = len(h_m.group(1))
            heading_txt = clean_inline(h_m.group(2))
            h_norm = norm_key(current_heading)
            if level == 2:
                flush_section()
                current_heading = heading_txt or "Section"
            elif h_norm in TABLE_HEADING_KEYS or h_norm in FIGURE_HEADING_KEYS:
                flush_section()
                prefix = "Figure" if h_norm in FIGURE_HEADING_KEYS else "Tableau"
                current_heading = f"{prefix} : {heading_txt}" if heading_txt else prefix
            else:
                flush_para()
                if heading_txt:
                    current_blocks.append(heading_txt)
            i += 1
            continue

        if "|" in line and i + 1 < len(lines) and is_gfm_separator(lines[i + 1]):
            flush_para()
            headers, rows, next_i = parse_gfm_table(lines, i)
            current_blocks.extend(table_to_blocks(headers, rows))
            if looks_like_dosage_table(headers):
                dosage_table.extend(table_to_dosage_rows(headers, rows))
            i = next_i
            continue

        if stripped.startswith(">"):
            flush_para()
            quote_txt = clean_inline(stripped.lstrip("> "))
            if quote_txt:
                alerts.append(quote_txt)
            i += 1
            continue

        list_m = re.match(r"^(\s*)([-*+]|\d+[.)])\s+(.*)$", line)
        if list_m:
            flush_para()
            indent = len(list_m.group(1))
            marker = list_m.group(2)
            item_txt = clean_inline(list_m.group(3))
            if item_txt:
                if re.match(r"\d+", marker):
                    prefix = f"{marker} "
                else:
                    prefix = "  ◦ " if indent >= 2 else "• "
                current_blocks.append(prefix + item_txt)
            i += 1
            continue

        para_buf.append(stripped)
        i += 1

    flush_section()

    if not subtitle:
        subtitle = sub_name or cat_name or title[:140]

    keywords = [str(k) for k in meta.get("keywords", []) if str(k).strip()] if isinstance(meta.get("keywords"), list) else []
    sources = [str(s) for s in meta.get("sources", []) if str(s).strip()] if isinstance(meta.get("sources"), list) else []
    if not sources and updated_tag:
        sources = [updated_tag]

    raw_drugs = meta.get("drugs", []) if isinstance(meta.get("drugs"), list) else []
    meta_drug_names = [str(d) for d in raw_drugs if str(d).strip()]

    proto = {
        "id": proto_id,
        "specialtyId": "",
        "subchapter": sub_name,
        "title": title,
        "subtitle": subtitle,
        "updatedTag": updated_tag,
        "sources": sources,
        "keywords": keywords,
        "alerts": alerts,
        "sections": sections,
        "diagrams": [],
        "dosageTable": dosage_table,
        "linkedDrugIds": meta_drug_names,
    }
    return proto, cat_name, exp_id, svg_refs


# ---------------------------------------------------------------------------
# Anti-infectieux
# ---------------------------------------------------------------------------


def parse_antiinfectieux_md(md_path: Path, default_tag: str) -> tuple[list[dict], dict | None]:
    """Parse antiinfectieux.md (tableau GFM) -> DrugMonograph[] + fiche récap."""
    raw = md_path.read_text(encoding="utf-8", errors="replace")
    _, body = parse_frontmatter(raw)
    lines = [extract_images(l, md_path, md_path.parent, {}, set(), []) for l in body.splitlines()]

    headers: list[str] = []
    rows: list[list[str]] = []
    for idx in range(len(lines) - 1):
        if "|" in lines[idx] and is_gfm_separator(lines[idx + 1]):
            headers, rows, _ = parse_gfm_table(lines, idx)
            break
    if not rows:
        return [], None

    norm_hdrs = [norm_key(h) for h in headers]

    def col_idx(*keys: str) -> int | None:
        for i, nh in enumerate(norm_hdrs):
            if any(k in nh for k in keys):
                return i
        return None

    c_dci = col_idx("dci")
    c_brand = col_idx("specialite", "commercial", "nom")
    c_form = col_idx("forme")
    c_adult = col_idx("adulte")
    c_ped = col_idx("enfant", "pediatr")
    c_ir30 = col_idx("30 15", "insuffisance renale")
    c_ir15 = col_idx("15 hd", "dialysable")
    c_cvvhd = col_idx("cvvhd", "hemodiafiltration")
    c_notes = col_idx("renvoi", "prises")

    drugs: list[dict] = []
    dosage_rows: list[dict] = []
    used_drug_ids: set[str] = set()

    for row in rows:
        def val(idx: int | None) -> str:
            return row[idx].strip() if idx is not None and idx < len(row) else ""

        dci = val(c_dci) or val(c_brand)
        if not dci:
            continue
        base_id = slugify(f"drug_{dci}", 50, "drug")
        did = base_id
        n = 2
        while did in used_drug_ids:
            did = f"{base_id}_{n}"
            n += 1
        used_drug_ids.add(did)

        brand_raw = val(c_brand)
        brands = [b.strip() for b in re.split(r"[,;/]", brand_raw) if b.strip()]
        adult_raw = val(c_adult)
        max_m = re.search(r"\(([^)]*max[^)]*)\)|;\s*\(([^)]+)\)", adult_raw, re.I)
        adult_max = (max_m.group(1) or max_m.group(2)).strip() if max_m else ""

        ir15_val = val(c_ir15)
        dialysable: bool | None = None
        if ir15_val.lower() in ("+", "oui", "true"):
            dialysable = True
        elif ir15_val.lower() in ("-", "non", "false"):
            dialysable = False

        form_val = val(c_form)
        notes_val = val(c_notes)
        legends = " · ".join(x for x in (form_val, notes_val) if x)

        drugs.append(
            {
                "id": did,
                "dci": dci,
                "brandNames": brands,
                "therapeuticClass": "Anti-infectieux",
                "adultDose": adult_raw or "—",
                "adultMax24h": adult_max,
                "pediatricDose": val(c_ped) or "—",
                "renal30to15": val(c_ir30) or "—",
                "renalUnder15OrHd": ir15_val or "—",
                "renalCvvHd": val(c_cvvhd) or "—",
                "dialysable": dialysable,
                "dialysableNote": ir15_val if dialysable is not None else "",
                "legends": legends,
                "sources": [default_tag] if default_tag else [],
                "keywords": [dci.lower(), *(b.lower() for b in brands)],
            }
        )
        dosage_rows.append(
            {
                "drug": dci + (f" ({brand_raw})" if brand_raw else ""),
                "dose": f"Adulte : {adult_raw or '—'} | Enfant : {val(c_ped) or '—'}",
                "route": form_val or "—",
                "notes": " · ".join(
                    p
                    for p in (
                        f"IR 30–15 : {val(c_ir30)}" if val(c_ir30) else "",
                        f"IR < 15/Dialyse : {ir15_val}" if ir15_val else "",
                        f"CVVHD : {val(c_cvvhd)}" if val(c_cvvhd) else "",
                        notes_val,
                    )
                    if p
                ),
            }
        )

    anti_proto = {
        "id": "anti_tableau_general",
        "specialtyId": "antiInfectieux",
        "subchapter": "Anti-infectieux",
        "title": "Posologies des anti-infectieux",
        "subtitle": f"{len(drugs)} molécules (adulte, pédiatrie, insuffisance rénale et EER)",
        "updatedTag": default_tag,
        "sources": [default_tag] if default_tag else [],
        "keywords": ["antibiotique", "anti-infectieux", "posologie", "insuffisance renale"],
        "alerts": [],
        "sections": [],
        "diagrams": [],
        "dosageTable": dosage_rows,
        "linkedDrugIds": [d["id"] for d in drugs],
    }
    return drugs, anti_proto


# ---------------------------------------------------------------------------
# Fusion / catalogue
# ---------------------------------------------------------------------------


def ensure_specialty(specialties: list[dict], cat_name: str, extra_idx: list[int]) -> str:
    nkey = norm_key(cat_name)
    alias = SPECIALTY_ALIASES.get(nkey)
    if alias:
        for sp in specialties:
            if sp["id"] == alias:
                return alias
    for sp in specialties:
        if norm_key(sp["name"]) == nkey or norm_key(sp["shortName"]) == nkey:
            sp["name"] = cat_name
            sp["shortName"] = cat_name[:22]
            return sp["id"]

    new_id = slugify(cat_name, 24, f"spec_{len(specialties) + 1}")
    color = EXTRA_COLORS[extra_idx[0] % len(EXTRA_COLORS)]
    extra_idx[0] += 1
    specialties.append(
        {
            "id": new_id,
            "name": cat_name,
            "shortName": cat_name[:22],
            "colorHex": color,
            "icon": "emergency",
            "description": f"Protocoles — {cat_name}",
            "subchapters": [],
        }
    )
    return new_id


def link_protocol_drugs(protocols: list[dict], drugs: list[dict]) -> None:
    if not drugs:
        return
    drug_index: dict[str, str] = {}
    for d in drugs:
        drug_index[norm_key(d["dci"])] = d["id"]
        for br in d.get("brandNames", []):
            drug_index[norm_key(br)] = d["id"]

    for proto in protocols:
        resolved: list[str] = []
        for raw_ref in proto.get("linkedDrugIds", []):
            clean_name = re.sub(r"\s*\([^)]*\)\s*$", "", raw_ref).strip()
            did = drug_index.get(norm_key(clean_name)) or drug_index.get(norm_key(raw_ref))
            if did and did not in resolved:
                resolved.append(did)
        proto["linkedDrugIds"] = resolved


def build_anti_summary_protocol(drugs: list[dict], tags: list[str]) -> dict:
    dosage_rows = []
    for d in drugs:
        brands = ", ".join(d.get("brandNames", []))
        title_col = f"{d['dci']} ({brands})" if brands else d["dci"]
        notes = " · ".join(
            p
            for p in (
                f"IR 30–15 : {d['renal30to15']}" if d.get("renal30to15") and d["renal30to15"] != "—" else "",
                f"IR < 15/Dialyse : {d['renalUnder15OrHd']}" if d.get("renalUnder15OrHd") and d["renalUnder15OrHd"] != "—" else "",
                f"CVVHD : {d['renalCvvHd']}" if d.get("renalCvvHd") and d["renalCvvHd"] != "—" else "",
                d.get("legends", ""),
            )
            if p
        )
        dosage_rows.append(
            {
                "drug": title_col,
                "dose": f"Adulte : {d.get('adultDose', '—')} | Enfant : {d.get('pediatricDose', '—')}",
                "route": "—",
                "notes": notes,
            }
        )
    latest_tag = tags[-1] if tags else ""
    return {
        "id": "anti_tableau_general",
        "specialtyId": "antiInfectieux",
        "subchapter": "Anti-infectieux",
        "title": "Posologies des anti-infectieux",
        "subtitle": f"{len(drugs)} molécules (adulte, pédiatrie, insuffisance rénale et EER)",
        "updatedTag": latest_tag,
        "sources": tags,
        "keywords": ["antibiotique", "anti-infectieux", "posologie", "insuffisance renale"],
        "alerts": [],
        "sections": [],
        "diagrams": [],
        "dosageTable": dosage_rows,
        "linkedDrugIds": [d["id"] for d in drugs],
    }


def merge_protocol_versions(old: dict, new: dict) -> dict:
    """Doublon : le dossier le plus récent est prioritaire, mais on conserve
    le corps clinique de l'ancien si la version récente n'en contient pas."""
    for key in (
        "specialtyId",
        "subchapter",
        "title",
        "subtitle",
        "updatedTag",
        "sources",
        "keywords",
        "linkedDrugIds",
    ):
        value = new.get(key)
        if value not in (None, "", [], {}):
            old[key] = value
    for key in ("sections", "alerts", "diagrams", "dosageTable"):
        if new.get(key):
            old[key] = new[key]
    return old


def find_protocol_match(
    protocols: list[dict],
    explicit_ids: dict[int, str],
    proto: dict,
    exp_id: str,
    dir_title_counts: dict[tuple[str, str], int],
    accum_title_counts: dict[tuple[str, str], int],
) -> int | None:
    if exp_id:
        target_id = slugify(exp_id, 60, "proto")
        for idx, existing in enumerate(protocols):
            if explicit_ids.get(id(existing)) == exp_id or existing.get("id") == target_id:
                return idx

    spec = proto["specialtyId"]
    sub = norm_key(proto.get("subchapter", ""))
    title = norm_key(proto["title"])

    for idx, existing in enumerate(protocols):
        if (
            existing["specialtyId"] == spec
            and norm_key(existing.get("subchapter", "")) == sub
            and norm_key(existing["title"]) == title
        ):
            return idx

    tkey = (spec, title)
    if dir_title_counts.get(tkey, 0) == 1 and accum_title_counts.get(tkey, 0) == 1:
        for idx, existing in enumerate(protocols):
            if (existing["specialtyId"], norm_key(existing["title"])) == tkey:
                return idx
    return None


def finalize_protocol_ids(
    protocols: list[dict], explicit_ids: dict[int, str], locked_ids: set[str]
) -> None:
    """IDs uniques + réalignement de section.id / block.id / diagram.id."""
    title_counts: dict[tuple[str, str], int] = {}
    for p in protocols:
        k = (p["specialtyId"], norm_key(p["title"]))
        title_counts[k] = title_counts.get(k, 0) + 1

    used: set[str] = set(locked_ids)
    for p in protocols:
        exp_id = explicit_ids.get(id(p), "")
        if p.get("id") in locked_ids and id(p) not in explicit_ids:
            continue
        tkey = (p["specialtyId"], norm_key(p["title"]))
        if exp_id:
            base = slugify(exp_id, 60, "proto")
        elif title_counts.get(tkey, 0) > 1 and p.get("subchapter"):
            base = slugify(f"{p['specialtyId']}_{p['subchapter']}_{p['title']}", 60, "proto")
        else:
            base = slugify(f"{p['specialtyId']}_{p['title']}", 60, "proto")

        pid = base
        idx = 2
        while pid in used:
            pid = f"{base}_{idx}"
            idx += 1
        used.add(pid)
        p["id"] = pid

        for s_idx, sec in enumerate(p.get("sections", []), start=1):
            sec["id"] = f"{pid}_s{s_idx}"
            for b_idx, blk in enumerate(sec.get("blocks", []), start=1):
                blk["id"] = f"{pid}_s{s_idx}_b{b_idx}"
        for d_idx, diag in enumerate(p.get("diagrams", []), start=1):
            diag["id"] = f"{pid}_fig_{d_idx}"


def convert_directories(
    source_dirs: list[Path],
    output_json: Path,
    diagrams_dir: Path,
    backup_dir: Path,
    override_tag: str,
    merge: bool,
    clean_diagrams: bool,
) -> tuple[int, int, int, int, int]:
    for sd in source_dirs:
        if not sd.is_dir():
            raise FileNotFoundError(f"Dossier source introuvable : {sd}")

    base_catalog = {
        "edition": "By Dr MOUDENE Anas",
        "disclaimer": "À valider et adapter selon les protocoles locaux avant usage clinique.",
        "specialties": [dict(s, subchapters=list(s["subchapters"])) for s in DEFAULT_SPECIALTIES],
        "protocols": [],
        "drugs": [],
        "techniques": [],
        "antiInfectieux": [],
        "news": [],
        "helpTopics": [],
    }
    if output_json.exists():
        existing = json.loads(output_json.read_text(encoding="utf-8"))
        for key in ("edition", "disclaimer", "news", "helpTopics", "techniques"):
            if key in existing:
                base_catalog[key] = existing[key]
        if existing.get("specialties"):
            base_catalog["specialties"] = existing["specialties"]
        if merge:
            base_catalog["protocols"] = existing.get("protocols", [])
            base_catalog["drugs"] = existing.get("drugs", [])
            base_catalog["antiInfectieux"] = existing.get("antiInfectieux", [])

    protocols: list[dict] = list(base_catalog["protocols"])
    explicit_ids: dict[int, str] = {}
    locked_ids: set[str] = {p["id"] for p in protocols}
    refs_by_proto: dict[int, tuple[Path, list[tuple[Path, str]]]] = {}
    canonical_sub: dict[tuple[str, str], str] = {}
    extra_color_idx = [0]
    replaced_protocols = 0

    for p in protocols:
        sub = p.get("subchapter", "").strip()
        if sub:
            canonical_sub[(p["specialtyId"], norm_key(sub))] = sub

    drugs_by_dci: dict[str, dict] = {}
    for d in base_catalog["drugs"]:
        drugs_by_dci[norm_key(d["dci"])] = d

    loose_svgs_by_name: dict[str, tuple[Path, Path]] = {}
    used_tags: list[str] = []

    # Dossiers dans l'ordre fourni : le dernier écrase les doublons précédents.
    for source_dir in source_dirs:
        dir_tag = override_tag.strip() or source_dir.name
        if dir_tag and dir_tag not in used_tags:
            used_tags.append(dir_tag)

        svg_paths = collect_dir_svgs(source_dir)
        for resolved_svg, orig_svg in svg_paths.items():
            loose_svgs_by_name[orig_svg.name.lower()] = (source_dir, resolved_svg)

        md_files = sorted(
            p for p in source_dir.rglob("*.md") if p.name.lower() not in IGNORED_FILENAMES
        )

        dir_parsed: list[tuple[dict, str, list[tuple[Path, str]]]] = []
        dir_title_counts: dict[tuple[str, str], int] = {}

        for md_path in md_files:
            if md_path.name.lower() == "antiinfectieux.md":
                drugs, _ = parse_antiinfectieux_md(md_path, dir_tag)
                for drug in drugs:
                    drugs_by_dci[norm_key(drug["dci"])] = drug
                continue

            proto, cat_name, exp_id, svg_refs = parse_markdown_protocol(
                md_path, source_dir, svg_paths, dir_tag
            )
            spec_id = ensure_specialty(base_catalog["specialties"], cat_name, extra_color_idx)
            proto["specialtyId"] = spec_id
            sub = proto.get("subchapter", "").strip()
            if sub:
                canonical_sub[(spec_id, norm_key(sub))] = sub

            tkey = (spec_id, norm_key(proto["title"]))
            dir_title_counts[tkey] = dir_title_counts.get(tkey, 0) + 1
            dir_parsed.append((proto, exp_id, svg_refs))

        accum_title_counts: dict[tuple[str, str], int] = {}
        for p in protocols:
            tkey = (p["specialtyId"], norm_key(p["title"]))
            accum_title_counts[tkey] = accum_title_counts.get(tkey, 0) + 1

        for proto, exp_id, svg_refs in dir_parsed:
            match_idx = find_protocol_match(
                protocols, explicit_ids, proto, exp_id, dir_title_counts, accum_title_counts
            )
            explicit_ids[id(proto)] = exp_id
            refs_by_proto[id(proto)] = (source_dir, svg_refs)

            if match_idx is None:
                protocols.append(proto)
                continue

            old = protocols[match_idx]
            locked_ids.discard(old.get("id", ""))
            new_diagrams = bool(proto.get("diagrams"))
            merged = merge_protocol_versions(old, proto)
            if new_diagrams:
                refs_by_proto[id(merged)] = (source_dir, svg_refs)
            if exp_id:
                explicit_ids[id(merged)] = exp_id
            protocols[match_idx] = merged
            replaced_protocols += 1

    for proto in protocols:
        sub = proto.get("subchapter", "").strip()
        if sub:
            proto["subchapter"] = canonical_sub.get((proto["specialtyId"], norm_key(sub)), sub)

    # Dédoublonnage et aplatissement des SVG référencés par les protocoles retenus.
    stem_sources: dict[str, set[tuple[Path, Path]]] = {}
    for proto in protocols:
        ref_entry = refs_by_proto.get(id(proto))
        if not ref_entry:
            continue
        src_dir, refs = ref_entry
        for resolved_svg, _ in refs:
            stem = slugify(resolved_svg.stem, 60, "figure")
            stem_sources.setdefault(stem, set()).add((src_dir, resolved_svg))

    retained_refs: dict[tuple[Path, Path], str] = {}
    used_svg_names: set[str] = set()
    copy_jobs: list[tuple[Path, str]] = []
    multi_source = len(source_dirs) > 1

    for proto in protocols:
        ref_entry = refs_by_proto.get(id(proto))
        if not ref_entry:
            continue
        src_dir, refs = ref_entry
        proto_diagrams: list[dict] = []
        for idx_fig, (resolved_svg, fig_title) in enumerate(refs, start=1):
            pair = (src_dir, resolved_svg)
            if pair not in retained_refs:
                stem = slugify(resolved_svg.stem, 60, "figure")
                if multi_source and len(stem_sources.get(stem, set())) > 1:
                    base_svg = f"{slugify(src_dir.name, 20, 'src')}_{stem}"
                else:
                    base_svg = stem
                candidate = f"{base_svg}.svg"
                c_idx = 2
                while candidate.lower() in used_svg_names:
                    candidate = f"{base_svg}_{c_idx}.svg"
                    c_idx += 1
                used_svg_names.add(candidate.lower())
                retained_refs[pair] = candidate
                copy_jobs.append((resolved_svg, candidate))
            proto_diagrams.append(
                {
                    "id": f"fig_{idx_fig}",
                    "title": fig_title,
                    "asset": retained_refs[pair],
                }
            )
        proto["diagrams"] = proto_diagrams

    for src_dir, resolved_svg in loose_svgs_by_name.values():
        if (src_dir, resolved_svg) in retained_refs:
            continue
        candidate = f"{slugify(resolved_svg.stem, 60, 'figure')}.svg"
        if candidate.lower() not in used_svg_names:
            used_svg_names.add(candidate.lower())
            copy_jobs.append((resolved_svg, candidate))

    finalize_protocol_ids(protocols, explicit_ids, locked_ids)

    final_drugs = list(drugs_by_dci.values())
    used_drug_ids: set[str] = set()
    for d in final_drugs:
        base_d = slugify(f"drug_{d['dci']}", 50, "drug")
        did = base_d
        n = 2
        while did in used_drug_ids:
            did = f"{base_d}_{n}"
            n += 1
        used_drug_ids.add(did)
        d["id"] = did

    base_catalog["protocols"] = protocols
    base_catalog["drugs"] = final_drugs
    if final_drugs:
        base_catalog["antiInfectieux"] = [build_anti_summary_protocol(final_drugs, used_tags)]
    elif not merge:
        base_catalog["antiInfectieux"] = []

    link_protocol_drugs(base_catalog["protocols"], base_catalog["drugs"])

    sub_map: dict[str, list[str]] = {}
    for p in base_catalog["protocols"]:
        sub = p.get("subchapter", "").strip()
        if sub:
            lst = sub_map.setdefault(p["specialtyId"], [])
            if sub not in lst:
                lst.append(sub)
    for sp in base_catalog["specialties"]:
        if not merge:
            sp["subchapters"] = sub_map.get(sp["id"], [])
        else:
            existing_subs = list(sp.get("subchapters", []))
            for sub in sub_map.get(sp["id"], []):
                if sub not in existing_subs:
                    existing_subs.append(sub)
            sp["subchapters"] = existing_subs

    diagrams_dir.mkdir(parents=True, exist_ok=True)
    if clean_diagrams:
        for old_svg in diagrams_dir.glob("*.svg"):
            old_svg.unlink()
    copied_svgs = 0
    for src_svg, flat_name in copy_jobs:
        shutil.copy2(src_svg, diagrams_dir / flat_name)
        copied_svgs += 1

    if output_json.exists():
        backup_dir.mkdir(parents=True, exist_ok=True)
        stamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        shutil.copy2(output_json, backup_dir / f"vitalis_content_{stamp}.json")

    output_json.parent.mkdir(parents=True, exist_ok=True)
    output_json.write_text(
        json.dumps(base_catalog, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )

    return (
        len(base_catalog["protocols"]),
        replaced_protocols,
        len(base_catalog["specialties"]),
        len(base_catalog["drugs"]),
        copied_svgs,
    )


# ---------------------------------------------------------------------------
# CLI
# ---------------------------------------------------------------------------


def parse_args(argv: list[str]) -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description=(
            "Convertit et fusionne un ou plusieurs dossiers Markdown (+ SVG) du plus ancien "
            "au plus récent au format exact vitalis_content.json (priorité au dernier dossier)."
        )
    )
    parser.add_argument(
        "source_dirs",
        nargs="+",
        type=Path,
        help="Dossier(s) source(s) contenant les .md et .svg, du plus ancien au plus récent",
    )
    parser.add_argument(
        "--output",
        type=Path,
        default=Path("app/src/main/assets/vitalis_content.json"),
        help="Fichier JSON cible (défaut: app/src/main/assets/vitalis_content.json)",
    )
    parser.add_argument(
        "--diagrams-dir",
        type=Path,
        default=Path("app/src/main/assets/diagrams"),
        help="Dossier cible des SVG (défaut: app/src/main/assets/diagrams)",
    )
    parser.add_argument(
        "--backup-dir",
        type=Path,
        default=Path(".vitalis_backups"),
        help="Dossier de sauvegarde hors assets (défaut: .vitalis_backups)",
    )
    parser.add_argument(
        "--tag",
        default="",
        help="Tag de version imposé si absent du frontmatter (défaut: nom de chaque dossier)",
    )
    parser.add_argument(
        "--merge",
        action="store_true",
        help="Fusionner en plus avec les protocoles/médicaments déjà présents dans le JSON cible",
    )
    parser.add_argument(
        "--clean-diagrams",
        action="store_true",
        help="Supprimer les anciens .svg du dossier cible avant la copie",
    )
    return parser.parse_args(argv)


def main(argv: list[str] | None = None) -> int:
    args = parse_args(sys.argv[1:] if argv is None else argv)
    n_proto, n_replaced, n_spec, n_drug, n_svg = convert_directories(
        source_dirs=args.source_dirs,
        output_json=args.output,
        diagrams_dir=args.diagrams_dir,
        backup_dir=args.backup_dir,
        override_tag=args.tag,
        merge=args.merge,
        clean_diagrams=args.clean_diagrams,
    )
    print(
        f"[OK] {args.output} mis à jour depuis {len(args.source_dirs)} dossier(s) : "
        f"{n_proto} protocoles ({n_replaced} doublons remplacés par version plus récente), "
        f"{n_spec} spécialités, {n_drug} médicaments, {n_svg} SVG copiés vers {args.diagrams_dir}"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
