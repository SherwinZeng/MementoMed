#!/usr/bin/env bash

set -euo pipefail

readonly LOG_PREFIX="【mingmingzeng@zengxiangruiit@gmail.com】"

usage() {
  printf '%s\n' "Usage: $0 --staged | --range <base> <head> | --commits | --paths"
}

list_candidate_paths() {
  case "$1" in
    --staged)
      git diff --cached --name-only --diff-filter=ACMRTUXB
      ;;
    --range)
      git rev-list --reverse "$2..$3" |
        while IFS= read -r commit_sha; do
          git diff-tree --root --no-commit-id --name-only -r --diff-filter=ACMRTUXB "${commit_sha}"
        done |
        sort -u
      ;;
    --paths)
      cat
      ;;
    --commits)
      while IFS= read -r commit_sha; do
        [[ -n "${commit_sha}" ]] || continue
        git diff-tree --root --no-commit-id --name-only -r --diff-filter=ACMRTUXB "${commit_sha}"
      done |
        sort -u
      ;;
    *)
      usage >&2
      return 2
      ;;
  esac
}

is_forbidden_ai_assistant_path() {
  local path_lower="${1,,}"
  local base_name="${path_lower##*/}"

  if [[ "${path_lower}" =~ (^|/)(\.agents|\.codex|\.claude|\.cline|\.cursor|\.continue|\.gemini|\.copilot|\.roo|\.windsurf|\.aider)(/|$) ]]; then
    return 0
  fi

  if [[ "${path_lower}" =~ ^\.github/(agents|instructions|prompts)/ ]]; then
    return 0
  fi

  case "${base_name}" in
    agents.md|claude.md|gemini.md|copilot.md|copilot-instructions.md|.clinerules|.cursorrules|.windsurfrules|.aider.conf.yml|.aiderignore)
      return 0
      ;;
  esac
  return 1
}

is_forbidden_test_path() {
  local path_lower="${1,,}"
  local base_name="$1"
  base_name="${base_name##*/}"
  local base_name_lower="${base_name,,}"

  if [[ "${path_lower}" =~ (^|/)(test|tests|__tests__|testdata|androidtest|integrationtest|testfixtures|runnertests|__snapshots__|cypress|e2e|playwright)(/|$) ]]; then
    return 0
  fi

  case "${base_name_lower}" in
    *_test.go|*_test.dart|test_*.dart|*_test.py|test_*.py|*.spec.ts|*.spec.tsx|*.spec.js|*.spec.jsx|*.test.ts|*.test.tsx|*.test.js|*.test.jsx|conftest.py|pytest.ini|jest.config.*|vitest.config.*|playwright.config.*|cypress.config.*)
      return 0
      ;;
  esac

  case "${base_name}" in
    *Test.java|*Tests.java|*Spec.java|*IT.java|*Test.kt|*Tests.kt|*Spec.kt|*IT.kt)
      return 0
      ;;
  esac
  return 1
}

main() {
  local -a forbidden_paths=()
  local candidate_paths
  local candidate_path

  case "${1:-}" in
    --staged|--commits|--paths)
      if [[ $# -ne 1 ]]; then
        usage >&2
        exit 2
      fi
      ;;
    --range)
      if [[ $# -ne 3 ]]; then
        usage >&2
        exit 2
      fi
      ;;
    *)
      usage >&2
      exit 2
      ;;
  esac

  candidate_paths="$(list_candidate_paths "$@")"

  while IFS= read -r candidate_path; do
    [[ -n "${candidate_path}" ]] || continue
    if is_forbidden_ai_assistant_path "${candidate_path}" || is_forbidden_test_path "${candidate_path}"; then
      forbidden_paths+=("${candidate_path}")
    fi
  done <<< "${candidate_paths}"

  if (( ${#forbidden_paths[@]} == 0 )); then
    exit 0
  fi

  printf '%s Remote commits must not contain AI assistant configuration or test files.\n' "${LOG_PREFIX}" >&2
  printf ' - %s\n' "${forbidden_paths[@]}" >&2
  exit 1
}

main "$@"
