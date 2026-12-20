#!/usr/bin/env python3
"""Generate progress artifacts from a fresh pair of Gradle test reports."""

import argparse
import os
import sys
import tempfile
from pathlib import Path

from scripts import aoc_progress, render_progress


def check_inputs(project):
    evidence = aoc_progress.Evidence()
    aoc_progress.discover_sources(project, evidence)
    if evidence.issues:
        raise ValueError("Cannot discover puzzle tests:\n" + "\n".join(evidence.issues))
    missing = []
    for (year, day), sources in sorted(evidence.days.items()):
        if "test" not in sources:
            continue
        path = Path("src/test/resources") / f"y{year}" / f"day{day:02}" / "input"
        if not (project / path).is_file():
            missing.append(path.as_posix())
    if missing:
        raise ValueError(
            "Missing local puzzle inputs (dashboard was not updated):\n"
            + "\n".join(missing)
        )


def write_atomic(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    name = None
    try:
        with tempfile.NamedTemporaryFile(
            mode="w", encoding="utf-8", newline="\n", dir=path.parent, delete=False
        ) as output:
            name = output.name
            output.write(content)
        if path.exists():
            os.chmod(name, path.stat().st_mode & 0o777)
        os.replace(name, path)
    finally:
        if name is not None and os.path.exists(name):
            os.unlink(name)


def generate(project):
    check_inputs(project)
    directories = {
        part: project / "build" / "test-results" / f"testPart{part}"
        for part in (1, 2)
    }
    evidence = aoc_progress.parse_reports(project, directories)
    if evidence.issues or evidence.invalid_parts:
        raise ValueError("Cannot generate progress from test reports:\n" + "\n".join(evidence.issues))

    report = aoc_progress.calculate_progress(evidence, complete_run=True)
    incomplete = []
    for day in report["days"]:
        for number, part in enumerate(("part1", "part2"), start=1):
            result = day[part]
            part_evidence = evidence.parts.get(((day["year"], day["day"]), number))
            skipped = part_evidence is not None and any(
                outcome == "skipped" for _, _, outcome, _ in part_evidence.cases
            )
            if result["issues"] or result["status"] == "unknown" or skipped:
                details = "; ".join(result["issues"]) or ("skipped" if skipped else result["status"])
                incomplete.append(f"{day['year']} day {day['day']:02} {part}: {details}")
    if report["status"] != "complete" or incomplete:
        raise ValueError(
            "Incomplete test results (dashboard was not updated):\n"
            + "\n".join(incomplete or report["issues"])
        )
    report_json = aoc_progress.serialize_report(report)
    svg = render_progress.render(report)
    json_file = project / "build" / "reports" / "progress" / "progress.json"
    svg_file = project / "docs" / "progress.svg"
    write_atomic(json_file, report_json)
    write_atomic(svg_file, svg)
    print(f"Generated {json_file.relative_to(project)} and {svg_file.relative_to(project)}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check-inputs", action="store_true", help="Only check required local inputs")
    args = parser.parse_args()
    try:
        if args.check_inputs:
            check_inputs(Path.cwd())
        else:
            generate(Path.cwd())
    except (OSError, ValueError) as exc:
        print(exc, file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
