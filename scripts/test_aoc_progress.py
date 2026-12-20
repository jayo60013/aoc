import tempfile
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path

from scripts import aoc_progress, render_progress


class ProgressInputTests(unittest.TestCase):
    def calculate(self, cases):
        suite = ET.Element(
            "testsuite",
            name="com.aoc.y2015.day05.Day05Test",
            tests=str(len(cases)),
            failures=str(sum(outcome == "failure" for _, outcome in cases)),
            errors=str(sum(outcome == "error" for _, outcome in cases)),
            skipped=str(sum(outcome == "skipped" for _, outcome in cases)),
        )
        for index, (argument, outcome) in enumerate(cases, start=1):
            case = ET.SubElement(
                suite,
                "testcase",
                name=f'[{index}] "{argument}", "2"',
                classname="com.aoc.y2015.day05.Day05Test",
            )
            if outcome:
                ET.SubElement(case, outcome)
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "report.xml"
            ET.ElementTree(suite).write(path)
            evidence = aoc_progress.Evidence()
            aoc_progress.parse_suite(path, 1, evidence)
        result = evidence.parts[((2015, 5), 1)]
        return aoc_progress.calculate_part(1, result, has_tests=True, reliable=True)

    def test_input_alone_is_complete(self):
        result = self.calculate([("input", None)])
        self.assertEqual("complete", result["status"])
        self.assertEqual([], result["issues"])

    def test_other_inputs_do_not_affect_progress(self):
        result = self.calculate([
            ("part1_sample", "failure"),
            ("sample", "error"),
            ("other", "skipped"),
            ("input", None),
        ])
        self.assertEqual("complete", result["status"])
        self.assertEqual([], result["issues"])
        self.assertEqual([], result["failures"])

    def test_missing_input_is_unknown(self):
        result = self.calculate([("part1_sample", None)])
        self.assertEqual("unknown", result["status"])
        self.assertIn("Missing input invocation", result["issues"])

    def test_failed_or_skipped_input_is_not_complete(self):
        for outcome, status in (("failure", "failed"), ("error", "failed"), ("skipped", "skipped")):
            with self.subTest(outcome=outcome):
                result = self.calculate([("sample", None), ("input", outcome)])
                self.assertEqual(status, result["status"])


class ShortYearTests(unittest.TestCase):
    def test_2025_and_2026_accept_only_12_days(self):
        self.assertEqual(12, render_progress.problem_count(2025))
        self.assertEqual(12, render_progress.problem_count(2026))
        self.assertEqual(25, render_progress.problem_count(2024))

    def test_2025_day_13_is_invalid(self):
        report = {
            "status": "complete",
            "issues": [],
            "days": [{
                "year": 2025,
                "day": 13,
                "stars": 0,
                "status": "unattempted",
                "part1": {"status": "unattempted"},
                "part2": {"status": "unattempted"},
            }],
            "years": [{"year": 2025, "days": 1, "stars": 0}],
            "totals": {"days": 1, "stars": 0},
        }
        with self.assertRaises(ValueError):
            render_progress.validate_report(report)


if __name__ == "__main__":
    unittest.main()
