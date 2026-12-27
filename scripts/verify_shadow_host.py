"""Smoke-test a packaged worker with two synthetic, independent game observations."""
import argparse
import base64
import hashlib
import os
from pathlib import Path
import subprocess
import tempfile
import zipfile


def verify(jar):
    with tempfile.TemporaryDirectory() as temp, zipfile.ZipFile(jar) as host:
        hashes = host.read("shadow/digests").decode().splitlines()
        paths = []
        for name, expected in zip(("worker.jar", "llama.jar", "shadow.gguf"), hashes, strict=True):
            path = Path(host.extract("shadow/" + name, temp))
            with path.open("rb") as data:
                if hashlib.file_digest(data, "sha256").hexdigest() != expected:
                    raise ValueError(f"Wrong digest for {name}")
            paths.append(path)
        questions = []
        for item in ("torch", "shield"):
            prompt = ("<|im_start|>system\nYou are Shadow. The player holds a " + item +
                      ".<|im_end|>\n<|im_start|>user\nWhat do I hold? Reply with only the item name."
                      "<|im_end|>\n<|im_start|>assistant\n")
            questions.append(base64.b64encode(prompt.encode()).decode())
        accelerate = str("shadow/qwen3-4b" in host.namelist()).lower()
        result = subprocess.run(["java", "-Xmx128m", "-Dpowers.shadow.accelerate=" + accelerate, "-Djava.io.tmpdir=" + temp,
                                 "--enable-native-access=ALL-UNNAMED", "-cp",
                                 os.pathsep.join(map(str, paths[:2])), "com.powers.shadow.ShadowWorker", paths[2]],
                                text=True, input="\n".join(questions) + "\n", capture_output=True, timeout=240,
                                cwd=temp)
        if result.returncode:
            raise RuntimeError(result.stderr[-1200:])
        replies = [base64.b64decode(line.removeprefix("SHADOW_REPLY ")).decode().lower()
                   for line in result.stdout.splitlines() if line.startswith("SHADOW_REPLY ")]
        if len(replies) != 2 or "torch" not in replies[0] or "shield" not in replies[1]:
            raise RuntimeError(f"Unexpected inference results {replies!r}")
        print("Verified packaged runtime, model, independent item observations and worker exit.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("jar", type=Path)
    verify(parser.parse_args().jar)
