#!/usr/bin/env python3
"""Exporte les bases SQLite protoc (2013/2016/2019/2022) vers Markdown."""

from __future__ import annotations

import argparse
from dataclasses import dataclass, field
from html import unescape
from html.parser import HTMLParser
import json
import os
from pathlib import Path
import re
import sqlite3
import sys
import unicodedata
import urllib.parse


WINDOWS_RESERVED = {
    "CON", "PRN", "AUX", "NUL",
    *(f"COM{i}" for i in range(1, 10)),
    *(f"LPT{i}" for i in range(1, 10)),
}


def slugify(text: str, max_len: int = 80, fallback: str = "item") -> str:
    """Convertit un libellé en nom de fichier/dossier sûr sous Windows."""
    norm = unicodedata.normalize("NFKD", text or "")
    ascii_text = norm.encode("ascii", "ignore").decode("ascii")
    cleaned = re.sub(r'[<>:"/\\|?*\x00-\x1f]+', "_", ascii_text)
    cleaned = re.sub(r"[^A-Za-z0-9._-]+", "_", cleaned).strip(" ._")
    if not cleaned:
        cleaned = fallback
    if cleaned.upper() in WINDOWS_RESERVED:
        cleaned = f"_{cleaned}"
    return cleaned[:max_len].rstrip(" ._") or fallback


def yaml_scalar(value: str | int | None) -> str:
    """Sérialise une valeur scalaire YAML de façon sûre."""
    if value is None:
        return '""'
    if isinstance(value, int):
        return str(value)
    return json.dumps(str(value), ensure_ascii=False)


def clean_inline_ws(text: str) -> str:
    return re.sub(r"[ \t\r\n]+", " ", text)


class HtmlToMarkdown(HTMLParser):
    """Convertisseur HTML -> Markdown GFM léger (stdlib) extrayant aussi #/table et #/figure."""

    SKIP_TAGS = {"head", "script", "style", "svg"}
    HEADING_LEVELS = {"h1": 1, "h2": 2, "h3": 3, "h4": 4, "h5": 5, "h6": 6}

    def __init__(self) -> None:
        super().__init__(convert_charrefs=True)
        self._skip_depth = 0
        self._parts: list[str] = []
        self._list_stack: list[tuple[str, int]] = []
        self._in_pre = False
        self._in_table = False
        self._table_rows: list[tuple[list[str], bool]] = []
        self._current_row: list[str] = []
        self._current_row_is_header = False
        self._in_cell = False
        self._cell_parts: list[str] = []
        self._cell_colspan = 1
        self.table_refs: list[str] = []
        self.figure_refs: list[str] = []

    def _emit(self, txt: str) -> None:
        if self._in_cell:
            self._cell_parts.append(txt)
        else:
            self._parts.append(txt)

    def _record_ref(self, url: str) -> None:
        if not url:
            return
        m_tbl = re.search(r"#/table/([^/?#\"']+)", url)
        if m_tbl:
            key = urllib.parse.unquote(m_tbl.group(1)).strip()
            if key and key not in self.table_refs:
                self.table_refs.append(key)
        m_fig = re.search(r"#/figure/([^/?#\"']+)", url)
        if m_fig:
            key = urllib.parse.unquote(m_fig.group(1)).strip()
            if key and key not in self.figure_refs:
                self.figure_refs.append(key)

    def handle_starttag(self, tag: str, attrs: list[tuple[str, str | None]]) -> None:
        tag = tag.lower()
        attr_map = dict(attrs)
        if tag in ("a", "img"):
            self._record_ref(attr_map.get("href") or attr_map.get("src") or "")

        if self._skip_depth > 0 or tag in self.SKIP_TAGS:
            if tag in self.SKIP_TAGS or self._skip_depth > 0:
                self._skip_depth += 1
            return

        # Préserver les images inline (hors références internes #/figure|#/table,
        # qui sont déjà exportées via les tables liées art_figure/art_tableau).
        if tag == "img":
            src = (attr_map.get("src") or "").strip()
            alt = clean_inline_ws(attr_map.get("alt") or "").strip()
            if src and not re.search(r"#/(figure|table)/", src):
                label = alt or Path(urllib.parse.unquote(src)).stem
                self._emit(f" ![{label}]({src}) ")
            elif alt:
                self._emit(f" {alt} ")
            return

        if tag == "table":
            self._in_table = True
            self._table_rows = []
            return
        if self._in_table:
            if tag == "tr":
                self._current_row = []
                self._current_row_is_header = False
            elif tag in ("th", "td"):
                self._in_cell = True
                self._cell_parts = []
                if tag == "th":
                    self._current_row_is_header = True
                try:
                    self._cell_colspan = max(1, int(attr_map.get("colspan") or "1"))
                except ValueError:
                    self._cell_colspan = 1
            elif tag == "br" and self._in_cell:
                self._cell_parts.append(" ")
            elif tag in ("strong", "b") and self._in_cell:
                self._cell_parts.append("**")
            elif tag in ("em", "i") and self._in_cell:
                self._cell_parts.append("*")
            return

        if tag in self.HEADING_LEVELS:
            lvl = self.HEADING_LEVELS[tag]
            self._emit(f"\n\n{'#' * lvl} ")
        elif tag in ("p", "div", "section", "article"):
            self._emit("\n\n")
        elif tag == "br":
            self._emit("  \n")
        elif tag == "hr":
            self._emit("\n\n---\n\n")
        elif tag == "blockquote":
            self._emit("\n\n> ")
        elif tag == "ul":
            self._list_stack.append(("ul", 0))
            self._emit("\n")
        elif tag == "ol":
            self._list_stack.append(("ol", 0))
            self._emit("\n")
        elif tag == "li":
            indent = "  " * max(0, len(self._list_stack) - 1)
            if self._list_stack and self._list_stack[-1][0] == "ol":
                kind, idx = self._list_stack[-1]
                idx += 1
                self._list_stack[-1] = (kind, idx)
                self._emit(f"\n{indent}{idx}. ")
            else:
                self._emit(f"\n{indent}- ")
        elif tag in ("strong", "b"):
            self._emit("**")
        elif tag in ("em", "i"):
            self._emit("*")
        elif tag == "code":
            self._emit("`")
        elif tag == "pre":
            self._in_pre = True
            self._emit("\n\n```\n")
        elif tag == "sup":
            self._emit("^")
        elif tag == "sub":
            self._emit("_")

    def handle_endtag(self, tag: str) -> None:
        tag = tag.lower()
        if self._skip_depth > 0:
            self._skip_depth -= 1
            return

        if self._in_table:
            if tag in ("strong", "b") and self._in_cell:
                self._cell_parts.append("**")
            elif tag in ("em", "i") and self._in_cell:
                self._cell_parts.append("*")
            elif tag in ("p", "li", "div") and self._in_cell:
                self._cell_parts.append(" ")
            elif tag in ("th", "td") and self._in_cell:
                cell_text = clean_inline_ws("".join(self._cell_parts)).strip().replace("|", "\\|")
                self._current_row.append(cell_text)
                for _ in range(self._cell_colspan - 1):
                    self._current_row.append("")
                self._in_cell = False
            elif tag == "tr":
                if any(c for c in self._current_row):
                    self._table_rows.append((self._current_row, self._current_row_is_header))
            elif tag == "table":
                self._in_table = False
                self._parts.append(self._format_gfm_table())
            return

        if tag in self.HEADING_LEVELS:
            self._emit("\n\n")
        elif tag in ("p", "blockquote"):
            self._emit("\n\n")
        elif tag in ("ul", "ol"):
            if self._list_stack:
                self._list_stack.pop()
            self._emit("\n\n")
        elif tag in ("strong", "b"):
            self._emit("**")
        elif tag in ("em", "i"):
            self._emit("*")
        elif tag == "code":
            self._emit("`")
        elif tag == "pre":
            self._in_pre = False
            self._emit("\n```\n\n")

    def handle_data(self, data: str) -> None:
        if self._skip_depth > 0:
            return
        if self._in_pre:
            self._emit(data)
        else:
            self._emit(clean_inline_ws(unescape(data)))

    def _format_gfm_table(self) -> str:
        if not self._table_rows:
            return ""
        col_count = max(len(r[0]) for r in self._table_rows)
        if col_count == 0:
            return ""
        norm_rows = [r + [""] * (col_count - len(r)) for r, _ in self._table_rows]
        header = norm_rows[0]
        body = norm_rows[1:]
        lines = [
            "| " + " | ".join(header) + " |",
            "| " + " | ".join(["---"] * col_count) + " |",
            *("| " + " | ".join(r) + " |" for r in body),
        ]
        return "\n\n" + "\n".join(lines) + "\n\n"

    def to_markdown(self) -> str:
        text = "".join(self._parts)
        text = re.sub(r"[ \t]+\n", "\n", text)
        text = re.sub(r"\n{3,}", "\n\n", text)
        text = re.sub(r"(\*\*|\*)\s+\1", " ", text)
        return text.strip()


def convert_html(raw_html: str | None) -> tuple[str, list[str], list[str]]:
    if not raw_html:
        return "", [], []
    parser = HtmlToMarkdown()
    parser.feed(raw_html)
    parser.close()
    return parser.to_markdown(), parser.table_refs, parser.figure_refs


@dataclass
class DbSchema:
    tables: set[str]
    article_cols: set[str]
    tableau_cols: set[str]
    antiinfectieux_cols: set[str]


@dataclass
class ExportStats:
    db_name: str
    edition: str
    articles: int = 0
    categories: int = 0
    subcategories: int = 0
    tables_linked: int = 0
    figures_linked: int = 0
    antiinfectieux: int = 0
    skipped_reason: str | None = None
    sample_paths: list[str] = field(default_factory=list)


def open_sqlite_readonly(db_path: Path) -> sqlite3.Connection:
    resolved = db_path.resolve()
    uri = "file:" + urllib.parse.quote(resolved.as_posix(), safe="/:") + "?mode=ro"
    return sqlite3.connect(uri, uri=True)


def inspect_schema(conn: sqlite3.Connection) -> DbSchema:
    cur = conn.cursor()
    tables = {
        r[0]
        for r in cur.execute(
            "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'"
        ).fetchall()
    }

    def cols_of(table: str) -> set[str]:
        if table not in tables:
            return set()
        return {r[1] for r in cur.execute(f'PRAGMA table_info("{table}")').fetchall()}

    return DbSchema(
        tables=tables,
        article_cols=cols_of("art_article"),
        tableau_cols=cols_of("art_tableau"),
        antiinfectieux_cols=cols_of("antiinfectieux"),
    )


def unique_path(target: Path, used: set[Path]) -> Path:
    candidate = target
    idx = 2
    while candidate in used:
        candidate = target.with_name(f"{target.stem}_{idx}{target.suffix}")
        idx += 1
    used.add(candidate)
    return candidate


def load_chapter_map(conn: sqlite3.Connection) -> dict[int, tuple[int, int, str]]:
    rows = conn.execute(
        "SELECT id_chapitre, parent_chapitre, ordre_chapitre, nom_chapitre FROM art_chapitre"
    ).fetchall()
    return {cid: (parent or 0, ordre or 0, (nom or "").strip()) for cid, parent, ordre, nom in rows}


def build_category_folders(
    chapter_map: dict[int, tuple[int, int, str]],
) -> tuple[dict[int, Path], dict[int, tuple[str, str]]]:
    """Retourne (id_chapitre -> sous-chemin relatif, id_chapitre -> (categorie, sous_categorie))."""
    roots = sorted(
        [(cid, ordre, nom) for cid, (parent, ordre, nom) in chapter_map.items() if parent == 0],
        key=lambda x: (x[1], x[0]),
    )
    root_folders: dict[int, tuple[Path, str]] = {}
    used_roots: set[Path] = set()
    for pos, (cid, ordre, nom) in enumerate(roots, start=1):
        prefix = f"{(ordre or pos):02d}_{slugify(nom, 60, f'chap_{cid}')}"
        folder = unique_path(Path(prefix), used_roots)
        root_folders[cid] = (folder, nom or f"Chapitre {cid}")

    rel_paths: dict[int, Path] = {}
    labels: dict[int, tuple[str, str]] = {}
    for cid, (folder, cname) in root_folders.items():
        rel_paths[cid] = folder
        labels[cid] = (cname, "")

    subs_by_parent: dict[int, list[tuple[int, int, str]]] = {}
    for cid, (parent, ordre, nom) in chapter_map.items():
        if parent != 0:
            subs_by_parent.setdefault(parent, []).append((cid, ordre, nom))

    for parent_id, children in subs_by_parent.items():
        parent_folder, parent_name = root_folders.get(
            parent_id, (Path(f"00_chap_{parent_id}"), f"Chapitre {parent_id}")
        )
        used_subs: set[Path] = set()
        for pos, (cid, ordre, nom) in enumerate(sorted(children, key=lambda x: (x[1], x[0])), start=1):
            prefix = f"{(ordre or pos):02d}_{slugify(nom, 60, f'sub_{cid}')}"
            sub_folder = unique_path(parent_folder / prefix, used_subs)
            rel_paths[cid] = sub_folder
            labels[cid] = (parent_name, nom or f"Sous-chapitre {cid}")

    return rel_paths, labels


def load_article_metadata(
    conn: sqlite3.Connection, tables: set[str]
) -> tuple[dict[int, list[str]], dict[int, list[str]]]:
    keywords: dict[int, list[str]] = {}
    drugs: dict[int, list[str]] = {}

    if {"idx_articlemot", "idx_mot"} <= tables:
        for aid, mot, prec in conn.execute(
            """
            SELECT am.id_article, m.mot_mot, am.precision_mot
            FROM idx_articlemot am
            JOIN idx_mot m ON m.id_mot = am.id_mot
            ORDER BY m.mot_mot
            """
        ):
            label = (mot or "").strip()
            if prec and prec.strip() and prec.strip().lower() != "none":
                label = f"{label} ({prec.strip()})"
            if label:
                keywords.setdefault(aid, []).append(label)

    if {"idx_articlemed", "idx_med"} <= tables:
        for aid, dci, prec in conn.execute(
            """
            SELECT am.id_article, m.dci_med, am.precision_med
            FROM idx_articlemed am
            JOIN idx_med m ON m.id_med = am.id_med
            ORDER BY m.dci_med
            """
        ):
            label = (dci or "").strip()
            if prec and prec.strip() and prec.strip().lower() != "none":
                label = f"{label} ({prec.strip()})"
            if label:
                drugs.setdefault(aid, []).append(label)

    return keywords, drugs


def load_tables_and_figures(
    conn: sqlite3.Connection, schema: DbSchema
) -> tuple[dict[str, tuple[str, str]], dict[str, str]]:
    table_map: dict[str, tuple[str, str]] = {}
    if "art_tableau" in schema.tables:
        has_nom = "nom_tableau" in schema.tableau_cols
        sql = (
            "SELECT id_tableau, nom_tableau, titre_tableau, contenu_tableau FROM art_tableau"
            if has_nom
            else "SELECT id_tableau, CAST(id_tableau AS TEXT), titre_tableau, contenu_tableau FROM art_tableau"
        )
        for tid, nom, titre, html_body in conn.execute(sql):
            md_tbl, _, _ = convert_html(html_body)
            clean_title = (titre or nom or f"Tableau {tid}").strip()
            entry = (clean_title, md_tbl)
            if nom:
                table_map[str(nom).strip()] = entry
            table_map[str(tid)] = entry

    fig_map: dict[str, str] = {}
    if "art_figure" in schema.tables:
        for fid, nom, content in conn.execute(
            "SELECT id_figure, nom_figure, contenu_figure FROM art_figure"
        ):
            if content:
                if nom:
                    fig_map[str(nom).strip()] = content
                fig_map[str(fid)] = content

    return table_map, fig_map


def build_antiinfectieux_markdown(
    conn: sqlite3.Connection, schema: DbSchema, edition: str
) -> tuple[str, int]:
    if "antiinfectieux" not in schema.tables:
        return "", 0
    cols = schema.antiinfectieux_cols
    is_modern = {"ir_30_15_af", "ir_inf15_hd_af", "ir_cvvhd_af", "renvois_af"} <= cols

    has_med = {"idx_medcom", "idx_med"} <= schema.tables
    if has_med:
        med_expr = "COALESCE(m.dci_med, ''), COALESCE(mc.nom_medcom, ''), COALESCE(mc.forme_medcom, '')"
        join_sql = (
            "LEFT JOIN idx_medcom mc ON mc.id_medcom = a.id_medcom "
            "LEFT JOIN idx_med m ON m.id_med = mc.id_med"
        )
        order_sql = "ORDER BY LOWER(COALESCE(m.dci_med, mc.nom_medcom, '')), a.id_af"
    else:
        med_expr = "CAST(a.id_medcom AS TEXT), '', ''"
        join_sql = ""
        order_sql = "ORDER BY a.id_af"

    if is_modern:
        extra_cols = "a.ir_30_15_af, a.ir_inf15_hd_af, a.ir_cvvhd_af, a.renvois_af"
        headers = [
            "DCI", "Spécialité", "Forme", "Adulte", "Enfant",
            "IR 30–15 mL/min", "IR < 15 / HD", "CVVHD / EER continue", "Renvois",
        ]
    else:
        extra_cols = "a.prise_af, a.insurenal_af, a.dialysable_af, a.hemodiafiltration_af"
        headers = [
            "DCI", "Spécialité", "Forme", "Adulte", "Enfant",
            "Prises / j", "Insuffisance rénale", "Dialysable", "Hémodiafiltration",
        ]

    sql = f"""
        SELECT {med_expr}, COALESCE(a.adulte_af, ''), COALESCE(a.enfant_af, ''), {extra_cols}
        FROM antiinfectieux a
        {join_sql}
        {order_sql}
    """
    rows = conn.execute(sql).fetchall()
    lines = [
        f"# Anti-infectieux — {edition}",
        "",
        f"Total : **{len(rows)}** molécules / entrées.",
        "",
        "| " + " | ".join(headers) + " |",
        "| " + " | ".join(["---"] * len(headers)) + " |",
    ]
    for row in rows:
        cells = [clean_inline_ws(str(v or "")).strip().replace("|", "\\|") for v in row]
        lines.append("| " + " | ".join(cells) + " |")
    return "\n".join(lines) + "\n", len(rows)


def format_frontmatter(
    article_id: int,
    edition: str,
    title: str,
    category: str,
    subcategory: str,
    pages: str,
    keywords: list[str],
    drugs: list[str],
) -> str:
    lines = [
        "---",
        f"id: {article_id}",
        f"edition: {yaml_scalar(edition)}",
        f"title: {yaml_scalar(title)}",
        f"category: {yaml_scalar(category)}",
        f"subcategory: {yaml_scalar(subcategory)}",
        f"pages: {yaml_scalar(pages)}",
        "keywords:" + ("" if keywords else " []"),
        *(f"  - {yaml_scalar(k)}" for k in keywords),
        "drugs:" + ("" if drugs else " []"),
        *(f"  - {yaml_scalar(d)}" for d in drugs),
        "---",
    ]
    return "\n".join(lines)


def export_database(db_path: Path, out_root: Path, include_svg: bool, dry_run: bool) -> ExportStats:
    edition = db_path.stem
    stats = ExportStats(db_name=db_path.name, edition=edition)

    if not db_path.exists():
        stats.skipped_reason = "fichier introuvable"
        return stats
    if db_path.stat().st_size == 0:
        stats.skipped_reason = "fichier vide (0 octet)"
        return stats

    conn = open_sqlite_readonly(db_path)
    try:
        schema = inspect_schema(conn)
        if not {"art_article", "art_chapitre"} <= schema.tables:
            stats.skipped_reason = (
                f"base vide ou schéma incomplet (tables présentes : {len(schema.tables)})"
            )
            return stats

        chapter_map = load_chapter_map(conn)
        rel_folders, chapter_labels = build_category_folders(chapter_map)
        stats.categories = sum(1 for p, _, _ in chapter_map.values() if p == 0)
        stats.subcategories = sum(1 for p, _, _ in chapter_map.values() if p != 0)

        kw_map, drug_map = load_article_metadata(conn, schema.tables)
        table_map, fig_map = load_tables_and_figures(conn, schema)

        edition_dir = out_root / slugify(edition, 40, "edition")
        fig_dir = edition_dir / "_figures"
        used_files: set[Path] = set()
        written_svgs: dict[str, Path] = {}
        used_svgs: set[Path] = set()

        order_sql = "ORDER BY id_chapitre, ordre_article, id_article"
        articles = conn.execute(
            f"""
            SELECT id_article, id_chapitre, ordre_article, titre_article,
                   texte_article, prempage_article, derpage_article
            FROM art_article
            {order_sql}
            """
        ).fetchall()

        index_tree: dict[str, dict[str, list[tuple[str, str]]]] = {}

        for aid, cid, ordre, titre, html_body, p1, p2 in articles:
            title = (titre or f"Article {aid}").strip()
            cat_rel = rel_folders.get(cid, Path("00_divers"))
            cat_name, sub_name = chapter_labels.get(cid, ("Divers", ""))
            fname = f"{(ordre or 0):02d}_{slugify(title, 70, f'art_{aid}')}.md"
            md_rel = unique_path(cat_rel / fname, used_files)
            md_abs = edition_dir / md_rel

            body_md, tbl_refs, fig_refs = convert_html(html_body)
            table_blocks = [table_map[k] for k in tbl_refs if k in table_map]
            stats.tables_linked += len(table_blocks)

            figure_links: list[tuple[str, str]] = []
            for fkey in fig_refs:
                if fkey not in fig_map:
                    continue
                stats.figures_linked += 1
                if not include_svg:
                    continue
                if fkey not in written_svgs:
                    svg_name = f"{slugify(fkey, 70, 'fig')}.svg"
                    svg_path = unique_path(fig_dir / svg_name, used_svgs)
                    written_svgs[fkey] = svg_path
                    if not dry_run:
                        svg_path.parent.mkdir(parents=True, exist_ok=True)
                        svg_path.write_text(fig_map[fkey], encoding="utf-8")
                rel_svg = os.path.relpath(written_svgs[fkey], md_abs.parent).replace("\\", "/")
                figure_links.append((fkey, rel_svg))

            pages = ""
            if p1 is not None and p2 is not None:
                pages = str(p1) if p1 == p2 else f"{p1}-{p2}"
            elif p1 is not None:
                pages = str(p1)

            stats.articles += 1
            if len(stats.sample_paths) < 3:
                stats.sample_paths.append(md_rel.as_posix())

            index_tree.setdefault(cat_name, {}).setdefault(sub_name, []).append(
                (title, md_rel.as_posix())
            )

            if not dry_run:
                fm = format_frontmatter(
                    aid, edition, title, cat_name, sub_name, pages,
                    kw_map.get(aid, []), drug_map.get(aid, []),
                )
                doc_parts = [fm, "", f"# {title}"]
                meta_bits = [b for b in (cat_name, sub_name, f"p. {pages}" if pages else "") if b]
                if meta_bits:
                    doc_parts.extend(["", f"*{' · '.join(meta_bits)}*"])
                if body_md:
                    doc_parts.extend(["", body_md])
                if table_blocks:
                    doc_parts.extend(["", "## Tableaux associés"])
                    for t_title, t_md in table_blocks:
                        doc_parts.extend(["", f"### {t_title}", "", t_md])
                if figure_links:
                    doc_parts.extend(["", "## Figures associées"])
                    for f_name, f_rel in figure_links:
                        doc_parts.extend(["", f"![{f_name}]({f_rel})"])
                md_abs.parent.mkdir(parents=True, exist_ok=True)
                md_abs.write_text("\n".join(doc_parts).rstrip() + "\n", encoding="utf-8")

        anti_md, anti_cnt = build_antiinfectieux_markdown(conn, schema, edition)
        stats.antiinfectieux = anti_cnt
        if not dry_run:
            edition_dir.mkdir(parents=True, exist_ok=True)
            if anti_md:
                (edition_dir / "antiinfectieux.md").write_text(anti_md, encoding="utf-8")
            idx_lines = [f"# Sommaire — {edition}", ""]
            if anti_md:
                idx_lines.extend([f"- [Tableau des anti-infectieux ({anti_cnt} entrées)](antiinfectieux.md)", ""])
            for cat_name, subs in index_tree.items():
                idx_lines.extend([f"## {cat_name}", ""])
                for sub_name, entries in subs.items():
                    if sub_name:
                        idx_lines.extend([f"### {sub_name}", ""])
                    for a_title, a_rel in entries:
                        idx_lines.append(f"- [{a_title}]({a_rel})")
                    idx_lines.append("")
            (edition_dir / "INDEX.md").write_text("\n".join(idx_lines).rstrip() + "\n", encoding="utf-8")

        return stats
    finally:
        conn.close()


def parse_args(argv: list[str]) -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Exporte une ou plusieurs bases SQLite protoc*.db vers des fiches Markdown classées par catégorie."
    )
    parser.add_argument("dbs", nargs="+", type=Path, help="Chemin(s) vers les fichiers .db")
    parser.add_argument("--out", type=Path, default=Path("docs"), help="Dossier cible (défaut: docs)")
    parser.add_argument("--no-svg", action="store_true", help="Ne pas extraire les fichiers SVG liés")
    parser.add_argument("--dry-run", action="store_true", help="Simule l'export sans écrire aucun fichier")
    return parser.parse_args(argv)


def main(argv: list[str] | None = None) -> int:
    args = parse_args(sys.argv[1:] if argv is None else argv)
    for db_path in args.dbs:
        st = export_database(db_path, args.out, include_svg=not args.no_svg, dry_run=args.dry_run)
        if st.skipped_reason:
            print(f"[AVERTISSEMENT] {st.db_name} ignorée : {st.skipped_reason}")
            continue
        mode = "SIMULATION" if args.dry_run else "EXPORTÉ"
        print(
            f"[{mode}] {st.db_name} -> {args.out / slugify(st.edition, 40, 'edition')}: "
            f"{st.articles} articles, {st.categories} catégories, {st.subcategories} sous-catégories, "
            f"{st.tables_linked} tableaux liés, {st.figures_linked} figures liées, "
            f"{st.antiinfectieux} anti-infectieux"
        )
        for sample in st.sample_paths:
            print(f"    ex: {sample}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
