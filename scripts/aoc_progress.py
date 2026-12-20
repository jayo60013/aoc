#!/usr/bin/env python3
"""Calculate Advent of Code progress from the dedicated Gradle XML reports."""

import argparse
import json
import re
import sys
import xml.etree.ElementTree as ET
from dataclasses import dataclass, field
from pathlib import Path


CLASS_NAME = re.compile(r"com\.aoc\.y([1-9]\d{3})\.day(\d{2})\.Day(\d{2})Test")
SOURCE_PATH = re.compile(r"y([1-9]\d{3})/day(\d{2})/Day(\d{2})(Test)?\.java")
INVOCATION = re.compile(r'^\[(\d+)\]\s+"([^"]+)",\s*(\S.*)$')
METHOD = re.compile(r"^(test\w+)\(")


@dataclass
class PartEvidence:
    cases: list = field(default_factory=list)
    issues: list = field(default_factory=list)
    failures: list = field(default_factory=list)
    suites: int = 0


@dataclass
class Evidence:
    days: dict = field(default_factory=dict)
    parts: dict = field(default_factory=dict)
    issues: list = field(default_factory=list)
    invalid_parts: set = field(default_factory=set)


def class_day(name):
    match = CLASS_NAME.fullmatch(name)
    if not match or match[2] != match[3] or not 1 <= int(match[2]) <= 25:
        return None
    return int(match[1]), int(match[2])


def part_evidence(evidence, day, part):
    return evidence.parts.setdefault((day, part), PartEvidence())


def discover_sources(project, evidence):
    """Record days with a solution or test, independently of XML availability."""
    for kind in ("main", "test"):
        root = project / "src" / kind / "java" / "com" / "aoc"
        if not root.is_dir():
            evidence.issues.append(f"Missing source directory: {root}")
            evidence.invalid_parts.update((1, 2))
            continue
        for path in sorted(root.glob("y*/day*/Day*.java")):
            match = SOURCE_PATH.fullmatch(path.relative_to(root).as_posix())
            if not match or match[2] != match[3] or not 1 <= int(match[2]) <= 25:
                continue
            if (kind == "test") != bool(match[4]):
                continue
            day = int(match[1]), int(match[2])
            evidence.days.setdefault(day, set()).add(kind)


def parse_suite(path, part, evidence):
    try:
        suite = ET.parse(path).getroot()
    except (ET.ParseError, OSError) as exc:
        evidence.issues.append(f"Cannot read XML {path}: {exc}")
        evidence.invalid_parts.add(part)
        return
    if suite.tag != "testsuite":
        evidence.issues.append(f"Unexpected XML root in {path}: {suite.tag}")
        evidence.invalid_parts.add(part)
        return

    name = suite.get("name", "")
    day = class_day(name)
    if day is None:
        evidence.issues.append(f"Unexpected test suite in {path}: {name!r}")
        evidence.invalid_parts.add(part)
        return
    evidence.days.setdefault(day, set()).add("report")
    result = part_evidence(evidence, day, part)
    result.suites += 1
    if result.suites > 1:
        result.issues.append("Duplicate test suites")

    cases = suite.findall("testcase")
    expected_counts = {
        "tests": len(cases),
        "failures": sum(case.find("failure") is not None for case in cases),
        "errors": sum(case.find("error") is not None for case in cases),
        "skipped": sum(case.find("skipped") is not None for case in cases),
    }
    for key, actual in expected_counts.items():
        if suite.get(key) != str(actual):
            result.issues.append(f"Suite {key} count does not match test cases")

    for case in cases:
        case_name = case.get("name", "")
        if case.get("classname") != name:
            result.issues.append(f"Unexpected testcase classname: {case_name!r}")
            continue
        method = METHOD.match(case_name)
        if method and method[1] != f"testSolvePart{part}":
            if method[1].startswith("testSolvePart"):
                result.issues.append(f"Unexpected part method: {case_name}")
            continue

        status_nodes = [child for child in case if child.tag in ("failure", "error", "skipped")]
        for child in case:
            if child.tag not in ("failure", "error", "skipped", "system-out", "system-err"):
                result.issues.append(f"Unrecognized testcase element {child.tag}: {case_name}")
        if len(status_nodes) > 1:
            result.issues.append(f"Multiple outcomes for invocation: {case_name}")
        for node in status_nodes:
            if node.tag not in ("failure", "error"):
                continue
            result.failures.append({
                "test": case_name,
                "type": node.tag,
                "message": node.get("message", ""),
            })
        outcome = status_nodes[0].tag if status_nodes else "passed"

        invocation = INVOCATION.fullmatch(case_name)
        if not invocation:
            result.issues.append(f"Unrecognized or missing invocation arguments: {case_name}")
            result.cases.append((None, None, outcome, case_name))
            continue
        index, argument = invocation[1], invocation[2]
        result.cases.append((index, argument, outcome, case_name))


def parse_reports(project, report_dirs):
    evidence = Evidence()
    discover_sources(project, evidence)
    for part, directory in sorted(report_dirs.items()):
        if not directory.is_dir():
            evidence.issues.append(f"Missing part {part} report directory: {directory}")
            evidence.invalid_parts.add(part)
            continue
        files = sorted(directory.glob("TEST-*.xml"))
        if not files:
            evidence.issues.append(f"No XML reports in part {part} directory: {directory}")
            evidence.invalid_parts.add(part)
        for path in files:
            parse_suite(path, part, evidence)
    return evidence


def calculate_part(part, result, has_tests, reliable):
    if result is None:
        return {
            "status": "unknown" if has_tests else "unattempted",
            "failures": [],
            "issues": ["Missing part report"] if has_tests else [],
        }

    issues = list(result.issues)
    indexes = [index for index, _, _, _ in result.cases if index is not None]
    if len(indexes) != len(set(indexes)):
        issues.append("Duplicate invocation index")
    names = [name for _, _, _, name in result.cases]
    if len(names) != len(set(names)):
        issues.append("Duplicate test invocation")
    arguments = [argument for _, argument, _, _ in result.cases if argument is not None]

    sample_pattern = re.compile(rf"(?:sample|p{part}s\d*)")
    samples = [argument for argument in arguments if sample_pattern.fullmatch(argument)]
    inputs = [argument for argument in arguments if argument == "input"]
    for argument in arguments:
        if argument != "input" and not sample_pattern.fullmatch(argument):
            issues.append(f"Unrecognized input argument: {argument}")
    if not samples:
        issues.append("Missing sample invocation")
    if not inputs:
        issues.append("Missing input invocation")
    if not reliable:
        issues.append("Part reports are not verified as a complete run")

    if result.failures:
        status = "failed"
    elif any(outcome == "skipped" for _, _, outcome, _ in result.cases):
        status = "skipped"
    elif issues:
        status = "unknown"
    else:
        status = "complete"
    return {
        "status": status,
        "failures": sorted(result.failures, key=lambda failure: (
            failure["test"], failure["type"], failure["message"]
        )),
        "issues": sorted(set(issues)),
    }


def calculate_progress(evidence, complete_run):
    days = []
    for day, sources in sorted(evidence.days.items()):
        parts = [
            calculate_part(
                part,
                evidence.parts.get((day, part)),
                "test" in sources or "report" in sources,
                complete_run and part not in evidence.invalid_parts,
            )
            for part in (1, 2)
        ]
        stars = sum(part["status"] == "complete" for part in parts)
        if all(part["status"] == "unattempted" for part in parts):
            status = "unattempted"
        elif any(part["status"] == "failed" for part in parts) and not stars:
            status = "failing"
        elif stars == 2:
            status = "complete"
        elif stars:
            status = "partial"
        else:
            status = "incomplete"
        days.append({
            "year": day[0],
            "day": day[1],
            "status": status,
            "part1": parts[0],
            "part2": parts[1],
            "stars": stars,
        })

    issues = list(evidence.issues)
    if not complete_run:
        issues.append("Complete unfiltered Gradle execution was not confirmed")
    if any(part["issues"] for day in days for part in (day["part1"], day["part2"])):
        issues.append("Some puzzle parts have insufficient evidence")
    years = []
    for year in sorted({day["year"] for day in days}):
        year_days = [day for day in days if day["year"] == year]
        years.append({
            "year": year,
            "days": len(year_days),
            "stars": sum(day["stars"] for day in year_days),
        })
    return {
        "status": "incomplete" if issues else "complete",
        "issues": sorted(set(issues)),
        "days": days,
        "years": years,
        "totals": {"days": len(days), "stars": sum(day["stars"] for day in days)},
    }


def serialize_report(report):
    return json.dumps(report, indent=2, ensure_ascii=True) + "\n"


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--project-root", type=Path, default=Path(__file__).resolve().parent.parent)
    parser.add_argument("--part1-dir", type=Path)
    parser.add_argument("--part2-dir", type=Path)
    parser.add_argument(
        "--complete-run",
        action="store_true",
        help="Confirm both report directories come from the same complete, unfiltered Gradle run",
    )
    args = parser.parse_args(argv)
    project = args.project_root.resolve()
    directories = {
        1: args.part1_dir or project / "build/test-results/testPart1",
        2: args.part2_dir or project / "build/test-results/testPart2",
    }
    report = calculate_progress(parse_reports(project, directories), args.complete_run)
    sys.stdout.write(serialize_report(report))
    return 0 if report["status"] == "complete" else 1


if __name__ == "__main__":
    sys.exit(main())
