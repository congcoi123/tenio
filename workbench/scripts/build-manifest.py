"""Package the text templates and portable skill guides for the static generator."""

import json
from pathlib import Path


def load_files(folder):
    """Return project-relative paths paired with their UTF-8 contents."""
    return {
        path.relative_to(folder).as_posix(): path.read_text(encoding="utf-8")
        for path in sorted(folder.rglob("*"))
        if path.is_file()
    }


root = Path(__file__).resolve().parent.parent / "templates"
runtime_config = json.loads((root / "runtimes.json").read_text(encoding="utf-8"))
manifest = {
    "runtimes": {
        name: {"tokens": tokens, "files": load_files(root / "runtimes" / name)}
        for name, tokens in runtime_config.items()
    },
    "project": load_files(root / "project"),
    "skills": {
        folder.name: load_files(folder)
        for folder in sorted((root / "guides").iterdir())
        if folder.is_dir()
    },
    "references": load_files(root / "guides" / "tenio-libgdx-development" / "references"),
}
(root / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False) + "\n", encoding="utf-8")
