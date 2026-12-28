"""Run the production HighlightFrames state machine against deterministic frame traces."""
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory

here = Path(__file__).resolve().parent
root = here.parents[2]
source = root / 'src/neoforge/minecraft/21.1/main/java/settingdust/lazyyyyy/neoforge/render/HighlightFrames.java'
with TemporaryDirectory() as out:
    subprocess.run(['javac', '--release', '21', '-d', out, source, here / 'HighlightWork.java'], check=True)
    subprocess.run(['java', '-cp', out, 'HighlightWork'], check=True)
