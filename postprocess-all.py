#!/usr/bin/env python3
"""Runs postprocess.py over every XML in test-results/ (in place)."""
import glob
import subprocess
import sys

xmls = glob.glob("test-results/**/*.xml", recursive=True)
if not xmls:
    sys.exit("no XML files in test-results/ - run the test converter first")
for xml in xmls:
    subprocess.run(
        [sys.executable, "postprocess.py", xml, "--fqcn", "SwiftTesting.ExpectationFailure"],
        check=True,
    )
print(f"post-processed {len(xmls)} file(s)")
