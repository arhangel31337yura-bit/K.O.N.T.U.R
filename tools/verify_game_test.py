"""Reject empty game-test runs even if Forge returns a successful exit code."""
from pathlib import Path
import re, subprocess, os
root = Path(__file__).resolve().parents[1]
wrapper = root / ('gradlew.bat' if os.name == 'nt' else 'gradlew')
log = root / 'run/logs/latest.log'
previous = log.stat().st_mtime_ns if log.exists() else None
subprocess.run([str(wrapper), 'runGameTestServer', '-x', 'downloadAssets'], cwd=root, check=True)
if not log.exists() or log.stat().st_mtime_ns == previous:
    raise SystemExit('Missing fresh server log')
if not re.search(r'All [1-9][0-9]* required tests passed', log.read_text(encoding='utf-8')):
    raise SystemExit('No successful required GameTest found')
print('GameTest OK')
