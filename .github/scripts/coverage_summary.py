import glob
import xml.etree.ElementTree as ET

print("## Unit test coverage (JaCoCo)\n")
print("| Module | Line | Instruction | Branch |")
print("|---|---|---|---|")

for report in sorted(glob.glob("*/build/reports/coverage/test/debug/report.xml")):
    module = report.replace("\\", "/").split("/")[0]
    root = ET.parse(report).getroot()
    counters = {c.get("type"): c for c in root.findall("counter")}

    def percent(kind):
        counter = counters.get(kind)
        if counter is None:
            return "-"
        missed = int(counter.get("missed"))
        covered = int(counter.get("covered"))
        total = missed + covered
        return f"{covered * 100 / total:.1f}%" if total else "-"

    print(f"| {module} | {percent('LINE')} | {percent('INSTRUCTION')} | {percent('BRANCH')} |")
