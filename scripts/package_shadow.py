"""Build a self-contained host JAR from the normal Fabric build, using Java 25 and Python 3.11+."""
import argparse
import hashlib
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "src/shadowWorker"
QWEN3 = {
    "llama.jar": ("https://repo.maven.apache.org/maven2/io/github/arnej27959/jllama/4.9.3/jllama-4.9.3.jar",
                  "ce0a2bf49d9e1f72cd743a478c91c50301929bb9462966e0d9ffef2b2341e152"),
    "shadow.gguf": ("https://huggingface.co/unsloth/Qwen3-4B-Instruct-2507-GGUF/resolve/"
                    "a06e946bb6b655725eafa393f4a9745d460374c9/Qwen3-4B-Instruct-2507-Q3_K_M.gguf",
                    "9c6e0763577125a994a9bea0bbd7a737ac4498b8a6a4e0f788727553af1806c9"),
}
COMPACT = {
    "llama.jar": ("https://repo.maven.apache.org/maven2/de/kherud/llama/4.2.0/llama-4.2.0.jar",
                  "f8ed8a8420f0648dac695514d03bf627e8c5c8e31edcbbfd0ecee31a71dec0a9"),
    "shadow.gguf": ("https://huggingface.co/Qwen/Qwen2.5-1.5B-Instruct-GGUF/resolve/"
                    "91cad51170dc346986eccefdc2dd33a9da36ead9/qwen2.5-1.5b-instruct-q4_k_m.gguf",
                    "6a1a2eb6d15622bf3c96857206351ba97e1af16c30d7a74ee38970e434e9407e"),
}


def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def dependency(cache, name, url, expected):
    target = cache / name
    if not target.exists():
        with tempfile.TemporaryDirectory(dir=cache) as scratch:
            part = Path(scratch) / name
            with urllib.request.urlopen(url, timeout=90) as source, part.open("wb") as output:
                shutil.copyfileobj(source, output, 1024 * 1024)
            if digest(part) != expected:
                raise ValueError(f"Incorrect download checksum for {name}")
            part.replace(target)
    elif digest(target) != expected:
        raise ValueError(f"Invalid cached file {target}")
    return target


def package(base, cache, compact=False):
    artifacts = COMPACT if compact else QWEN3
    if not compact:
        cache = cache / "qwen3-4b"
    cache.mkdir(parents=True, exist_ok=True)
    runtime, model = (dependency(cache, name, *pair) for name, pair in artifacts.items())
    output = base.with_name(base.stem + ("-shadow-compact.jar" if compact else "-shadow.jar"))
    with tempfile.TemporaryDirectory(dir=base.parent) as scratch:
        temp = Path(scratch)
        classes = temp / "classes"
        worker = temp / "worker.jar"
        subprocess.run(["javac", "--release", "25", "-encoding", "UTF-8", "-proc:none", "-cp", runtime,
                        "-d", classes, *sorted((SOURCE / "java").rglob("*.java"))], check=True)
        subprocess.run(["jar", "--create", "--file", worker, "--date=2026-01-01T00:00:00Z",
                        "-C", classes, "."], check=True)
        tests = temp / "test-classes"
        cp = os.pathsep.join(map(str, (worker, runtime)))
        subprocess.run(["javac", "--release", "25", "-proc:none", "-cp", cp, "-d", tests,
                        *sorted((SOURCE / "test").rglob("*.java"))], check=True)
        subprocess.run(["java", "-cp", str(tests) + os.pathsep + cp, "com.powers.shadow.ReplyCheck"], check=True)
        staged = temp / output.name
        shutil.copyfile(base, staged)
        with zipfile.ZipFile(staged, "a") as jar:
            if "shadow/digests" in jar.namelist() or "fabric.mod.json" not in jar.namelist():
                raise ValueError("Expected a standard POWERS mod JAR")
            for path in (worker, runtime, model):
                jar.write(path, "shadow/" + path.name, compress_type=zipfile.ZIP_STORED)
            jar.writestr("shadow/digests", "\n".join([digest(worker), *(v[1] for v in artifacts.values())]))
            if not compact:
                jar.writestr("shadow/qwen3-4b", "Qwen3-4B-Instruct-2507 Q3_K_M\n")
            for path in sorted((SOURCE / "licenses").glob("*.txt")):
                jar.write(path, "shadow/licenses/" + path.name)
        staged.replace(output)
    print(output)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("jar", type=Path)
    parser.add_argument("--cache", type=Path, default=ROOT / "build/shadow-cache")
    parser.add_argument("--compact", action="store_true", help="Portable CPU host with Qwen2.5 1.5B")
    args = parser.parse_args()
    package(args.jar, args.cache, args.compact)
