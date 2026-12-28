"""Usage: python elapsed.py <Minecraft libraries directory> [natives-windows|natives-linux|...]."""
import os, sys, subprocess, tempfile
from pathlib import Path

here = Path(__file__).resolve().parent
base = Path(sys.argv[1]) / 'org/lwjgl'
native = sys.argv[2] if len(sys.argv) > 2 else 'natives-windows'
jars = []
for lib in ('lwjgl', 'lwjgl-glfw', 'lwjgl-opengl'):
    for suffix in ('', '-' + native):
        jar = base / lib / '3.3.3' / f'{lib}-3.3.3{suffix}.jar'
        if suffix and not jar.is_file():  # Prism stores natives under a separate artifact id.
            jar = base / (lib + suffix) / '3.3.3' / f'{lib}{suffix}-3.3.3.jar'
        if not jar.is_file(): raise FileNotFoundError(jar)
        jars.append(str(jar))
with tempfile.TemporaryDirectory() as tmp:
    cp = os.pathsep.join([tmp, *jars])
    source = here.parents[2] / 'src/neoforge/minecraft/21.1/main/java/settingdust/lazyyyyy/neoforge/render/HighlightFrames.java'
    subprocess.run(['javac','--release','21','-cp',cp,'-d',tmp,here/'HighlightElapsed.java',source], check=True)
    subprocess.run(['java','-cp',cp,'HighlightElapsed'], check=True)
