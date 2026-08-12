#!/usr/bin/env python3
"""Enrich and normalize Memento Med medical vocabulary seed SQL.

The script preserves manually curated translations and descriptions, enforces the subject-prefix
ID rule, and can optionally enrich pronunciation and abbreviation fields through external APIs.

Author: sherwinzeng <zengxiangruiit@gmail.com>
"""

from __future__ import annotations

import argparse
import json
import os
import re
import time
import urllib.error
import urllib.parse
import urllib.request
from dataclasses import dataclass
from pathlib import Path
from typing import Any


DEFAULT_SQL_PATH = Path("infra/docker/mysql/data/memento_medical_education_medical_terms.sql")
DEFAULT_CACHE_PATH = Path("/tmp/memento-med-medical-term-enrichment-cache.json")

DEPARTMENT_ID_PREFIX = {
    "cardiovascular_medicine": 10,
    "neurology": 20,
    "laboratory_medicine": 30,
    "medical_imaging": 40,
    "obstetrics_and_gynecology": 50,
}

DEPARTMENT_ORDER = {
    department_code: index
    for index, department_code in enumerate(DEPARTMENT_ID_PREFIX.keys())
}

LEARNERS_ENDPOINT = "https://www.dictionaryapi.com/api/v3/references/learners/json/{term}"
UMLS_SEARCH_ENDPOINT = "https://uts-ws.nlm.nih.gov/rest/search/current"
UMLS_ATOMS_ENDPOINT = "https://uts-ws.nlm.nih.gov/rest/content/current/CUI/{cui}/atoms"

ABBREVIATION_TERM_TYPES = {"AB", "ACR", "ACR/PT", "ABBREVIATION", "SHORTFORM"}
KNOWN_SHORT_FORM_PATTERN = re.compile(r"^[A-Za-z0-9][A-Za-z0-9&./+-]*(?: [A-Za-z0-9][A-Za-z0-9&./+-]*)?$")
UPPER_SHORT_FORM_PATTERN = re.compile(r"^[A-Z0-9][A-Z0-9&./+-]{1,14}$")
ROW_PATTERN = re.compile(r"    \(\n(.*?)\n    \)(?:,|\nON DUPLICATE)", re.S)


@dataclass
class MedicalTermRow:
    """Structured row from the seed SQL file."""

    values: dict[str, Any]

    def string(self, column: str) -> str | None:
        value = self.values.get(column)
        return value if isinstance(value, str) else None

    def int_value(self, column: str) -> int:
        value = self.values[column]
        if isinstance(value, int):
            return value
        return int(value)

    def set_value(self, column: str, value: Any) -> None:
        self.values[column] = value


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Normalize IDs and enrich medical vocabulary seed SQL."
    )
    parser.add_argument("--sql", type=Path, default=DEFAULT_SQL_PATH, help="Seed SQL path.")
    parser.add_argument(
        "--cache-file",
        type=Path,
        default=DEFAULT_CACHE_PATH,
        help="JSON cache path for external API responses.",
    )
    parser.add_argument("--dry-run", action="store_true", help="Validate and print stats only.")
    parser.add_argument(
        "--skip-id-prefix",
        action="store_true",
        help="Do not rewrite IDs from the department prefix rule.",
    )
    parser.add_argument(
        "--enrich-pronunciation",
        action="store_true",
        help="Use Merriam-Webster Learner's Dictionary API to fill blank pronunciation values.",
    )
    parser.add_argument(
        "--enrich-abbreviation",
        action="store_true",
        help="Use UMLS REST API to fill blank abbreviation values conservatively.",
    )
    parser.add_argument(
        "--overwrite-pronunciation",
        action="store_true",
        help="Overwrite existing pronunciation values when API data is available.",
    )
    parser.add_argument(
        "--overwrite-abbreviation",
        action="store_true",
        help="Overwrite existing abbreviation values when UMLS data is available.",
    )
    parser.add_argument(
        "--limit",
        type=int,
        default=0,
        help="Limit API enrichment to the first N eligible rows. Zero means no limit.",
    )
    parser.add_argument(
        "--sleep-seconds",
        type=float,
        default=0.05,
        help="Delay between external API calls.",
    )
    return parser.parse_args()


def unquote_sql(value: str) -> Any:
    normalized_value = value.strip().rstrip(",")
    if normalized_value == "NULL":
        return None
    if re.fullmatch(r"-?\d+", normalized_value):
        return int(normalized_value)
    if normalized_value == "CURRENT_TIMESTAMP(3)":
        return normalized_value
    if normalized_value.startswith("'") and normalized_value.endswith("'"):
        return normalized_value[1:-1].replace("''", "'").replace("\\\\", "\\")
    raise ValueError(f"Unsupported SQL value: {value}")


def quote_sql(value: Any) -> str:
    if value is None:
        return "NULL"
    if isinstance(value, int):
        return str(value)
    if value == "CURRENT_TIMESTAMP(3)":
        return value
    escaped_value = str(value).replace("\\", "\\\\").replace("'", "''")
    return f"'{escaped_value}'"


def parse_seed_sql(sql_text: str) -> tuple[list[str], list[MedicalTermRow]]:
    columns_match = re.search(
        r"INSERT INTO `edu_medical_term` \(\n(.*?)\n\) VALUES",
        sql_text,
        flags=re.S,
    )
    if not columns_match:
        raise ValueError("Cannot find edu_medical_term INSERT column list.")
    columns = [
        line.strip().strip(",").strip("`")
        for line in columns_match.group(1).splitlines()
        if line.strip()
    ]
    rows: list[MedicalTermRow] = []
    for block in ROW_PATTERN.findall(sql_text):
        raw_values = [line.strip().rstrip(",") for line in block.splitlines()]
        if len(raw_values) != len(columns):
            raise ValueError(
                f"Row value count {len(raw_values)} does not match column count {len(columns)}."
            )
        rows.append(
            MedicalTermRow(
                {
                    column: unquote_sql(raw_value)
                    for column, raw_value in zip(columns, raw_values, strict=True)
                }
            )
        )
    return columns, rows


def validate_rows(rows: list[MedicalTermRow]) -> None:
    ids = [row.int_value("id") for row in rows]
    english_terms = [row.string("english_term") or "" for row in rows]
    departments = [row.string("department_code") or "" for row in rows]
    if len(rows) != 2500:
        raise ValueError(f"Expected 2500 rows, got {len(rows)}.")
    if len(set(ids)) != len(ids):
        raise ValueError("Duplicate IDs found in seed SQL.")
    if len({term.lower() for term in english_terms}) != len(english_terms):
        raise ValueError("Duplicate English terms found in seed SQL.")
    unknown_departments = sorted(set(departments) - set(DEPARTMENT_ID_PREFIX))
    if unknown_departments:
        raise ValueError(f"Unsupported department codes: {unknown_departments}")


def enforce_department_id_prefix(rows: list[MedicalTermRow]) -> int:
    changed_count = 0
    grouped_rows: dict[str, list[MedicalTermRow]] = {
        department_code: []
        for department_code in DEPARTMENT_ID_PREFIX
    }
    for row in rows:
        department_code = row.string("department_code")
        if department_code not in grouped_rows:
            raise ValueError(f"Unsupported department code: {department_code}")
        grouped_rows[department_code].append(row)
    for department_code, department_rows in grouped_rows.items():
        ordered_rows = sorted(department_rows, key=lambda item: item.int_value("id"))
        prefix = DEPARTMENT_ID_PREFIX[department_code]
        for index, row in enumerate(ordered_rows, start=1):
            new_id = prefix * 10_000_000 + 10_000 + index
            if row.int_value("id") != new_id:
                row.set_value("id", new_id)
                changed_count += 1
    return changed_count


def load_cache(cache_file: Path) -> dict[str, Any]:
    if not cache_file.exists():
        return {}
    return json.loads(cache_file.read_text(encoding="utf-8"))


def save_cache(cache_file: Path, cache: dict[str, Any]) -> None:
    cache_file.parent.mkdir(parents=True, exist_ok=True)
    cache_file.write_text(
        json.dumps(cache, ensure_ascii=False, indent=2, sort_keys=True),
        encoding="utf-8",
    )


def http_get_json(url: str, params: dict[str, str], cache_key: str, cache: dict[str, Any]) -> Any:
    if cache_key in cache:
        return cache[cache_key]
    request_url = f"{url}?{urllib.parse.urlencode(params)}"
    request = urllib.request.Request(request_url, headers={"Accept": "application/json"})
    try:
        with urllib.request.urlopen(request, timeout=20) as response:
            payload = json.loads(response.read().decode("utf-8"))
    except urllib.error.HTTPError as error:
        if error.code == 404:
            payload = None
        else:
            raise
    cache[cache_key] = payload
    return payload


def normalize_headword(value: str) -> str:
    return re.sub(r"[^a-z0-9 ]+", "", value.lower()).strip()


def extract_ipa_from_learners_response(payload: Any, english_term: str) -> str | None:
    if not isinstance(payload, list):
        return None
    normalized_term = normalize_headword(english_term)
    dict_entries = [entry for entry in payload if isinstance(entry, dict)]
    exact_entries = []
    for entry in dict_entries:
        meta_id = str(entry.get("meta", {}).get("id", ""))
        headword = str(entry.get("hwi", {}).get("hw", ""))
        normalized_meta = normalize_headword(meta_id.split(":", 1)[0])
        normalized_headword = normalize_headword(headword.replace("*", ""))
        if normalized_term in {normalized_meta, normalized_headword}:
            exact_entries.append(entry)
    for entry in exact_entries or dict_entries:
        pronunciations = entry.get("hwi", {}).get("prs", [])
        if not isinstance(pronunciations, list):
            continue
        for pronunciation in pronunciations:
            if not isinstance(pronunciation, dict):
                continue
            ipa = pronunciation.get("ipa")
            if isinstance(ipa, str) and ipa.strip():
                return format_pronunciation(ipa)
    return None


def format_pronunciation(pronunciation: str) -> str:
    stripped_value = pronunciation.strip()
    if stripped_value.startswith("/") and stripped_value.endswith("/"):
        return stripped_value
    return f"/{stripped_value}/"


def enrich_pronunciations(
    rows: list[MedicalTermRow],
    api_key: str | None,
    cache: dict[str, Any],
    overwrite: bool,
    limit: int,
    sleep_seconds: float,
) -> int:
    if not api_key:
        print("MW_LEARNERS_API_KEY is missing; pronunciation enrichment skipped.")
        return 0
    changed_count = 0
    processed_count = 0
    for row in rows:
        current_pronunciation = row.string("pronunciation")
        if current_pronunciation and not overwrite:
            continue
        english_term = row.string("english_term")
        if not english_term:
            continue
        if limit and processed_count >= limit:
            break
        endpoint = LEARNERS_ENDPOINT.format(term=urllib.parse.quote(english_term))
        payload = http_get_json(
            endpoint,
            {"key": api_key},
            f"mw:{english_term.lower()}",
            cache,
        )
        processed_count += 1
        pronunciation = extract_ipa_from_learners_response(payload, english_term)
        if pronunciation:
            row.set_value("pronunciation", pronunciation)
            changed_count += 1
        time.sleep(sleep_seconds)
    return changed_count


def extract_cuis_from_umls_search(payload: Any) -> list[str]:
    if not isinstance(payload, dict):
        return []
    results = payload.get("result", {}).get("results", [])
    if not isinstance(results, list):
        return []
    cuis: list[str] = []
    for result in results:
        if not isinstance(result, dict):
            continue
        ui = result.get("ui")
        if isinstance(ui, str) and ui.startswith("C") and ui not in cuis:
            cuis.append(ui)
    return cuis[:3]


def score_abbreviation_candidate(candidate: str, term_type: str | None, english_term: str) -> int:
    normalized_candidate = candidate.strip()
    if normalize_headword(normalized_candidate) == normalize_headword(english_term):
        return -1
    if len(normalized_candidate) < 2 or len(normalized_candidate) > 16:
        return -1
    if " " in normalized_candidate and len(normalized_candidate.split()) > 2:
        return -1
    if term_type and term_type.upper() in ABBREVIATION_TERM_TYPES:
        return 100 - len(normalized_candidate)
    if UPPER_SHORT_FORM_PATTERN.fullmatch(normalized_candidate):
        return 80 - len(normalized_candidate)
    if KNOWN_SHORT_FORM_PATTERN.fullmatch(normalized_candidate):
        upper_count = sum(character.isupper() for character in normalized_candidate)
        if upper_count and any(character in normalized_candidate for character in "-&/"):
            return 50 - len(normalized_candidate)
    return -1


def extract_abbreviation_from_atoms(payload: Any, english_term: str) -> str | None:
    if not isinstance(payload, dict):
        return None
    results = payload.get("result", [])
    if not isinstance(results, list):
        return None
    scored_candidates: list[tuple[int, str]] = []
    for atom in results:
        if not isinstance(atom, dict):
            continue
        name = atom.get("name")
        if not isinstance(name, str):
            continue
        language = atom.get("language")
        if language and language != "ENG":
            continue
        term_type = atom.get("termType")
        candidate = name.strip()
        score = score_abbreviation_candidate(candidate, str(term_type), english_term)
        if score >= 0:
            scored_candidates.append((score, candidate))
    if not scored_candidates:
        return None
    scored_candidates.sort(key=lambda item: (-item[0], len(item[1]), item[1]))
    return scored_candidates[0][1]


def enrich_abbreviations(
    rows: list[MedicalTermRow],
    api_key: str | None,
    cache: dict[str, Any],
    overwrite: bool,
    limit: int,
    sleep_seconds: float,
) -> int:
    if not api_key:
        print("UMLS_API_KEY is missing; abbreviation enrichment skipped.")
        return 0
    changed_count = 0
    processed_count = 0
    for row in rows:
        current_abbreviation = row.string("abbreviation")
        if current_abbreviation and not overwrite:
            continue
        english_term = row.string("english_term")
        if not english_term:
            continue
        if limit and processed_count >= limit:
            break
        search_payload = http_get_json(
            UMLS_SEARCH_ENDPOINT,
            {
                "apiKey": api_key,
                "string": english_term,
                "searchType": "exact",
                "pageSize": "10",
            },
            f"umls-search:{english_term.lower()}",
            cache,
        )
        processed_count += 1
        for cui in extract_cuis_from_umls_search(search_payload):
            atoms_payload = http_get_json(
                UMLS_ATOMS_ENDPOINT.format(cui=cui),
                {
                    "apiKey": api_key,
                    "language": "ENG",
                    "pageSize": "200",
                },
                f"umls-atoms:{cui}",
                cache,
            )
            abbreviation = extract_abbreviation_from_atoms(atoms_payload, english_term)
            if abbreviation:
                row.set_value("abbreviation", abbreviation)
                changed_count += 1
                break
        time.sleep(sleep_seconds)
    return changed_count


def render_seed_sql(columns: list[str], rows: list[MedicalTermRow]) -> str:
    sorted_rows = sorted(
        rows,
        key=lambda row: (
            DEPARTMENT_ORDER[row.string("department_code") or ""],
            row.int_value("id"),
        ),
    )
    lines = [
        "-- Initial medical English vocabulary data for the medical education database.",
        "-- Author: sherwinzeng <zengxiangruiit@gmail.com>",
        "",
        "USE `memento_medical_education`;",
        "",
        "INSERT INTO `edu_medical_term` (",
    ]
    lines.extend(render_column_list(columns))
    lines.append(") VALUES")
    row_blocks = [render_row(columns, row) for row in sorted_rows]
    lines.append(",\n".join(row_blocks))
    lines.extend(
        [
            "ON DUPLICATE KEY UPDATE",
            "    `id` = VALUES(`id`),",
            "    `chinese_definition` = VALUES(`chinese_definition`),",
            "    `term_description` = VALUES(`term_description`),",
            "    `pronunciation` = VALUES(`pronunciation`),",
            "    `abbreviation` = VALUES(`abbreviation`),",
            "    `department_code` = VALUES(`department_code`),",
            "    `difficulty_code` = VALUES(`difficulty_code`),",
            "    `compound_term` = VALUES(`compound_term`),",
            "    `clinical_example` = VALUES(`clinical_example`),",
            "    `enabled` = VALUES(`enabled`),",
            "    `updated_at` = CURRENT_TIMESTAMP(3);",
            "",
        ]
    )
    return "\n".join(lines)


def render_column_list(columns: list[str]) -> list[str]:
    rendered_columns = []
    for index, column in enumerate(columns):
        suffix = "," if index < len(columns) - 1 else ""
        rendered_columns.append(f"    `{column}`{suffix}")
    return rendered_columns


def render_row(columns: list[str], row: MedicalTermRow) -> str:
    rendered_values = []
    for index, column in enumerate(columns):
        suffix = "," if index < len(columns) - 1 else ""
        rendered_values.append(f"        {quote_sql(row.values[column])}{suffix}")
    return "    (\n" + "\n".join(rendered_values) + "\n    )"


def print_stats(rows: list[MedicalTermRow], id_changes: int, pronunciation_changes: int, abbreviation_changes: int) -> None:
    department_counts: dict[str, int] = {}
    compound_count = 0
    pronunciation_count = 0
    abbreviation_count = 0
    description_count = 0
    for row in rows:
        department_code = row.string("department_code") or ""
        department_counts[department_code] = department_counts.get(department_code, 0) + 1
        compound_count += row.int_value("compound_term")
        pronunciation_count += 1 if row.string("pronunciation") else 0
        abbreviation_count += 1 if row.string("abbreviation") else 0
        description_count += 1 if row.string("term_description") else 0
    print(f"id_changes={id_changes}")
    print(f"pronunciation_changes={pronunciation_changes}")
    print(f"abbreviation_changes={abbreviation_changes}")
    print(f"descriptions={description_count}")
    print(f"pronunciations={pronunciation_count}")
    print(f"abbreviations={abbreviation_count}")
    print(f"compound_terms={compound_count}")
    print(f"departments={dict(sorted(department_counts.items()))}")


def main() -> None:
    args = parse_args()
    sql_text = args.sql.read_text(encoding="utf-8")
    columns, rows = parse_seed_sql(sql_text)
    validate_rows(rows)

    cache = load_cache(args.cache_file)
    id_changes = 0
    pronunciation_changes = 0
    abbreviation_changes = 0

    if not args.skip_id_prefix:
        id_changes = enforce_department_id_prefix(rows)

    if args.enrich_pronunciation:
        pronunciation_changes = enrich_pronunciations(
            rows,
            os.getenv("MW_LEARNERS_API_KEY"),
            cache,
            args.overwrite_pronunciation,
            args.limit,
            args.sleep_seconds,
        )

    if args.enrich_abbreviation:
        abbreviation_changes = enrich_abbreviations(
            rows,
            os.getenv("UMLS_API_KEY"),
            cache,
            args.overwrite_abbreviation,
            args.limit,
            args.sleep_seconds,
        )

    validate_rows(rows)
    print_stats(rows, id_changes, pronunciation_changes, abbreviation_changes)
    if args.enrich_pronunciation or args.enrich_abbreviation:
        save_cache(args.cache_file, cache)
    if not args.dry_run:
        args.sql.write_text(render_seed_sql(columns, rows), encoding="utf-8")


if __name__ == "__main__":
    main()
