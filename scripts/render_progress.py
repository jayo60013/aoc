#!/usr/bin/env python3
"""Render an Advent of Code progress JSON report as a standalone SVG."""

import argparse
import json
import sys
import xml.etree.ElementTree as ET
from pathlib import Path


SVG = "http://www.w3.org/2000/svg"
ET.register_namespace("", SVG)

BACKGROUND = "#0f0f23"
TEXT = "#cccccc"
GREEN = "#00cc00"
GOLD = "#ffff66"
MUTED = "#333340"
RED = "#cc4444"

WIDTH = 824
GRID_X = 82
CELL_WIDTH = 24
TOTAL_X = 758
GRID_Y = 150
ROW_HEIGHT = 28
FONT = "Consolas, 'Liberation Mono', Menlo, monospace"
PART_STATUSES = {"complete", "failed", "skipped", "unknown", "unattempted"}
DAY_STATUSES = {"complete", "partial", "failing", "incomplete", "unattempted"}
SHORT_YEARS = {2025, 2026}


def problem_count(year):
    return 12 if year in SHORT_YEARS else 25


def element(parent, tag, **attributes):
    return ET.SubElement(parent, f"{{{SVG}}}{tag}", {key: str(value) for key, value in attributes.items()})


def label(parent, x, y, text, color=TEXT, size=13, **attributes):
    node = element(parent, "text", x=x, y=y, fill=color, **{"font-size": size}, **attributes)
    node.text = str(text)
    return node


def star(parent, x, y, size=8):
    # A path avoids relying on the availability or appearance of a star glyph.
    points = "0,-1 .225,-.309 .951,-.309 .364,.118 .588,.809 0,.382 -.588,.809 -.364,.118 -.951,-.309 -.225,-.309"
    element(parent, "polygon", points=points, fill=GOLD, transform=f"translate({x} {y}) scale({size})")


def validate_report(report):
    if not isinstance(report, dict) or report.get("status") not in {"complete", "incomplete"}:
        raise ValueError("Invalid report status")
    if not isinstance(report.get("issues"), list) or not all(isinstance(item, str) for item in report["issues"]):
        raise ValueError("Report issues must be a list of strings")
    if not isinstance(report.get("days"), list) or not isinstance(report.get("years"), list):
        raise ValueError("Report days and years must be lists")

    days = {}
    for day in report["days"]:
        if not isinstance(day, dict):
            raise ValueError("Invalid day entry")
        year, number, stars = day.get("year"), day.get("day"), day.get("stars")
        if type(year) is not int or not 2015 <= year <= 9999:
            raise ValueError(f"Invalid Advent of Code year: {year!r}")
        if type(number) is not int or not 1 <= number <= problem_count(year):
            raise ValueError(f"Invalid day: {number!r}")
        if type(stars) is not int or not 0 <= stars <= 2:
            raise ValueError(f"Invalid star count for {year} day {number}")
        key = year, number
        if key in days:
            raise ValueError(f"Duplicate day: {year} day {number}")
        if day.get("status") not in DAY_STATUSES:
            raise ValueError(f"Invalid day status for {year} day {number}")
        parts = [day.get("part1"), day.get("part2")]
        if any(not isinstance(part, dict) or part.get("status") not in PART_STATUSES for part in parts):
            raise ValueError(f"Invalid part status for {year} day {number}")
        if stars != sum(part["status"] == "complete" for part in parts):
            raise ValueError(f"Star count does not match part statuses for {year} day {number}")
        days[key] = day

    years = {}
    for item in report["years"]:
        if not isinstance(item, dict):
            raise ValueError("Invalid yearly total")
        year = item.get("year")
        if type(year) is not int or not 2015 <= year <= 9999 or year in years:
            raise ValueError(f"Invalid or duplicate yearly total: {year!r}")
        year_days = [day for (day_year, _), day in days.items() if day_year == year]
        if (type(item.get("days")) is not int or item["days"] != len(year_days)
                or type(item.get("stars")) is not int
                or item["stars"] != sum(day["stars"] for day in year_days)):
            raise ValueError(f"Inconsistent yearly totals for {year}")
        years[year] = item
    if {year for year, _ in days} - years.keys():
        raise ValueError("Missing yearly totals")
    totals = report.get("totals")
    if (not isinstance(totals, dict) or type(totals.get("days")) is not int
            or totals["days"] != len(days) or type(totals.get("stars")) is not int
            or totals["stars"] != sum(day["stars"] for day in days.values())):
        raise ValueError("Inconsistent overall totals")
    return days, years


def render(report):
    days, years = validate_report(report)
    last_year = max([2015, *years])
    all_years = range(2015, last_year + 1)
    height = GRID_Y + len(all_years) * ROW_HEIGHT + 87
    complete_days = sum(day["stars"] == 2 for day in days.values())
    svg = ET.Element(f"{{{SVG}}}svg", {
        "width": str(WIDTH),
        "height": str(height),
        "viewBox": f"0 0 {WIDTH} {height}",
        "role": "img",
        "aria-labelledby": "dashboard-title dashboard-description",
    })
    element(svg, "title", id="dashboard-title").text = "Advent of Code progress"
    description = (
        f"{report['totals']['stars']} stars and {complete_days} completed days. "
        f"Years 2015 through {last_year}; years 2025 and 2026 have 12 problems, "
        "and other years have 25. "
        "Gold stars show completed parts; red exclamation marks indicate test failures. "
        "A question mark indicates uncertain or skipped results. "
        f"Report status: {report['status']}."
    )
    if report["issues"]:
        description += " " + "; ".join(report["issues"])
    element(svg, "desc", id="dashboard-description").text = description
    element(svg, "rect", x=0, y=0, width=WIDTH, height=height, fill=BACKGROUND)
    content = element(svg, "g", **{"font-family": FONT})

    label(content, 28, 38, "Advent of Code", GREEN, 22)
    label(content, 235, 38, "[progress]", TEXT, 15)
    star_count = report["totals"]["stars"]
    label(content, 28, 72, f"{star_count} {'star' if star_count == 1 else 'stars'}", GOLD, 15)
    label(content, 150, 72, f"{complete_days} completed {'day' if complete_days == 1 else 'days'}", TEXT, 15)
    if report["status"] == "incomplete":
        label(content, 28, 99, "! report incomplete; some results are uncertain", RED, 12)

    label(content, 28, 131, "year", TEXT, 11)
    for number in range(1, 26):
        label(content, GRID_X + (number - 1) * CELL_WIDTH + CELL_WIDTH / 2, 131,
              f"{number:02}", TEXT, 10, **{"text-anchor": "middle"})
    label(content, TOTAL_X, 131, "stars", TEXT, 11, **{"text-anchor": "end"})
    element(content, "line", x1=28, y1=140, x2=WIDTH - 28, y2=140,
            stroke=MUTED, **{"stroke-width": 1})

    for row, year in enumerate(all_years):
        y = GRID_Y + row * ROW_HEIGHT + 11
        label(content, 28, y + 4, year, GREEN, 13)
        for number in range(1, problem_count(year) + 1):
            day = days.get((year, number))
            center = GRID_X + (number - 1) * CELL_WIDTH + CELL_WIDTH / 2
            group = element(content, "g", **{"data-year": year, "data-day": number})
            state = "unattempted" if day is None else day["status"]
            parts = "" if day is None else (
                f"; part 1 {day['part1']['status']}; part 2 {day['part2']['status']}"
            )
            element(group, "title").text = f"{year} day {number:02}: {state}{parts}"
            stars = 0 if day is None else day["stars"]
            if stars == 0:
                element(group, "rect", x=center - 2, y=y - 2, width=4, height=4, fill=MUTED)
            elif stars == 1:
                star(group, center - 3, y, 4)
            else:
                star(group, center - 5, y, 4)
                star(group, center + 5, y, 4)
            if day is not None:
                statuses = {day["part1"]["status"], day["part2"]["status"]}
                if "failed" in statuses:
                    label(group, center + 7, y + 4, "!", RED, 11, **{"font-weight": "bold"})
                elif statuses & {"unknown", "skipped"}:
                    label(group, center + 7, y + 4, "?", TEXT, 10)
        problem_total = problem_count(year) * 2
        label(content, TOTAL_X, y + 4, f"{years.get(year, {}).get('stars', 0):2} / {problem_total}",
              GOLD if year in years and years[year]["stars"] else TEXT, 12,
              **{"text-anchor": "end"})

    legend_y = GRID_Y + len(all_years) * ROW_HEIGHT + 17
    element(content, "line", x1=28, y1=legend_y - 15, x2=WIDTH - 28, y2=legend_y - 15,
            stroke=MUTED, **{"stroke-width": 1})
    element(content, "rect", x=29, y=legend_y - 6, width=4, height=4, fill=MUTED)
    label(content, 41, legend_y, "no stars / no tests", TEXT, 11)
    star(content, 228, legend_y - 4, 4)
    label(content, 239, legend_y, "one part", TEXT, 11)
    star(content, 330, legend_y - 4, 4)
    star(content, 340, legend_y - 4, 4)
    label(content, 351, legend_y, "both parts", TEXT, 11)
    label(content, 470, legend_y, "!", RED, 12, **{"font-weight": "bold"})
    label(content, 482, legend_y, "test failure", TEXT, 11)
    label(content, 605, legend_y, "?", TEXT, 11)
    label(content, 617, legend_y, "unknown / skipped", TEXT, 11)
    return ET.tostring(svg, encoding="unicode", short_empty_elements=True) + "\n"


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("input", type=Path, help="Structured progress JSON")
    parser.add_argument("--output", type=Path, default=Path("docs/progress.svg"))
    args = parser.parse_args(argv)
    try:
        with args.input.open(encoding="utf-8") as source:
            report = json.load(source)
        svg = render(report)
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(svg, encoding="utf-8")
    except (OSError, ValueError, json.JSONDecodeError) as exc:
        print(f"Cannot render progress: {exc}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
