"""Original locally synthesised audio; no recordings or third-party samples. Requires numpy, ffmpeg."""
from pathlib import Path
import subprocess, tempfile, wave
import numpy as np
OUT = Path(__file__).resolve().parents[1] / "app/src/main/res/raw"
OUT.mkdir(parents=True, exist_ok=True)
SR = 24000

def wav(path, samples):
    samples = np.asarray(samples)
    peak = max(float(np.abs(samples).max()), 1e-6)
    samples = (samples / max(peak, 1) * 32767).astype("<i2")
    with wave.open(str(path), "wb") as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(SR); f.writeframes(samples.tobytes())

def chime(name, notes, length):
    t = np.arange(int(SR * length)) / SR
    x = np.zeros_like(t)
    for i, freq in enumerate(notes):
        u = t - i * 0.085
        env = np.where(u >= 0, np.minimum(np.maximum(u, 0) / .012, 1) * np.exp(-np.maximum(u, 0) * 9), 0)
        x += env * (np.sin(2*np.pi*freq*u) + .15*np.sin(2*np.pi*freq*2*u)) * .22
    x *= np.minimum((length-t)/.05, 1)
    wav(OUT / (name + ".wav"), x)

chime("atlas_tap", [660], .18)
chime("atlas_correct", [523.251, 659.255, 783.991], .65)
chime("atlas_reflect", [440, 523.251], .55)
chime("atlas_complete", [523.251, 659.255, 783.991, 1046.502], .95)
# Frequencies and modulation complete whole cycles in 32 seconds. Boundary samples match smoothly.
duration = 32
t = np.arange(SR * duration) / SR
x = np.zeros_like(t)
for i, freq in enumerate([130.8125, 164.8125, 196, 261.625, 392]):
    x += (.65 + .35*np.sin(2*np.pi*t/duration + i)) * np.sin(2*np.pi*freq*t + i*.4) * .055
with tempfile.TemporaryDirectory() as tmp:
    source = Path(tmp)/"ambient.wav"; wav(source, x)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str(source), "-c:a", "libvorbis", "-q:a", "3", str(OUT/"atlas_ambient.ogg")], check=True)
print("Original audio written to", OUT)
