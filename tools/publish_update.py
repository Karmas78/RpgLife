#!/usr/bin/env python3
"""Publica una nueva versión de RPG Life en GitHub Releases.

Sube el APK y un manifiesto update.json (versionCode, versionName, url, sha256, notes)
a una release del repositorio configurado. La app consulta
https://github.com/<owner>/<repo>/releases/latest/download/update.json

Uso:
  GITHUB_TOKEN=... python3 tools/publish_update.py \
      --apk RPG-Life-v1.2.apk --version-code 3 --version-name 1.2 \
      --notes "Novedades de la versión"

Variables opcionales:
  GITHUB_REPO=Karmas78/RpgLife
"""
import argparse
import hashlib
import json
import os
import sys
import urllib.error
import urllib.request

API = "https://api.github.com"


def request(method, url, token, data=None, content_type="application/json"):
    headers = {
        "Authorization": f"Bearer {token}",
        "Accept": "application/vnd.github+json",
        "User-Agent": "rpglife-publisher",
    }
    body = None
    if data is not None:
        if isinstance(data, (dict, list)):
            body = json.dumps(data).encode("utf-8")
        elif isinstance(data, str):
            body = data.encode("utf-8")
        else:
            body = data
        headers["Content-Type"] = content_type
    req = urllib.request.Request(url, data=body, method=method, headers=headers)
    try:
        with urllib.request.urlopen(req, timeout=60) as resp:
            raw = resp.read()
            if resp.headers.get("Content-Type", "").startswith("application/json"):
                return json.loads(raw.decode("utf-8") or "{}")
            return raw
    except urllib.error.HTTPError as e:
        details = e.read().decode("utf-8", "replace")
        raise RuntimeError(f"{method} {url} -> HTTP {e.code}: {details}") from e


def ensure_repo(token, repo):
    try:
        return request("GET", f"{API}/repos/{repo}", token)
    except RuntimeError as e:
        if "HTTP 404" not in str(e):
            raise
    owner, name = repo.split("/", 1)
    print(f"Creando repositorio público {repo}...")
    return request(
        "POST",
        f"{API}/user/repos",
        token,
        {
            "name": name,
            "description": "RPG Life — canal de actualizaciones de la app Android",
            "private": False,
            "auto_init": True,
            "has_issues": False,
            "has_wiki": False,
        },
    )


def get_or_create_release(token, repo, tag, title, notes):
    try:
        return request("GET", f"{API}/repos/{repo}/releases/tags/{tag}", token)
    except RuntimeError as e:
        if "HTTP 404" not in str(e):
            raise
    return request(
        "POST",
        f"{API}/repos/{repo}/releases",
        token,
        {"tag_name": tag, "name": title, "body": notes, "draft": False, "prerelease": False},
    )


def upload_asset(token, repo, release_id, path, name):
    # Si ya existe un asset con el mismo nombre, se elimina para poder reemplazarlo.
    release = request("GET", f"{API}/repos/{repo}/releases/{release_id}", token)
    for asset in release.get("assets", []):
        if asset.get("name") == name:
            request("DELETE", f"{API}/repos/{repo}/releases/assets/{asset['id']}", token)
    with open(path, "rb") as f:
        content = f.read()
    url = f"https://uploads.github.com/repos/{repo}/releases/{release_id}/assets?name={name}"
    result = request("POST", url, token, content, "application/octet-stream")
    print(f"Subido {name} ({len(content)} bytes): {result.get('browser_download_url')}")
    return result


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", required=True)
    parser.add_argument("--version-code", required=True, type=int)
    parser.add_argument("--version-name", required=True)
    parser.add_argument("--notes", default="")
    parser.add_argument("--repo", default=os.environ.get("GITHUB_REPO", "Karmas78/RpgLife"))
    args = parser.parse_args()

    token = os.environ.get("GITHUB_TOKEN", "").strip()
    if not token:
        sys.exit("Falta GITHUB_TOKEN en el entorno")
    apk_path = os.path.abspath(args.apk)
    if not os.path.isfile(apk_path):
        sys.exit(f"No existe el APK: {apk_path}")
    apk_name = os.path.basename(apk_path)
    sha = hashlib.sha256(open(apk_path, "rb").read()).hexdigest()

    ensure_repo(token, args.repo)
    tag = f"v{args.version_name}"
    release = get_or_create_release(token, args.repo, tag, f"RPG Life {args.version_name}", args.notes)
    release_id = release["id"]
    upload_asset(token, args.repo, release_id, apk_path, apk_name)

    manifest = {
        "versionCode": args.version_code,
        "versionName": args.version_name,
        "url": f"https://github.com/{args.repo}/releases/download/{tag}/{apk_name}",
        "sha256": sha,
        "notes": args.notes,
    }
    manifest_path = os.path.join(os.path.dirname(apk_path), "update.json")
    with open(manifest_path, "w", encoding="utf-8") as f:
        json.dump(manifest, f, ensure_ascii=False, indent=2)
    upload_asset(token, args.repo, release_id, manifest_path, "update.json")
    print("Manifiesto:")
    print(json.dumps(manifest, ensure_ascii=False, indent=2))
    print(f"URL por defecto de la app: https://github.com/{args.repo}/releases/latest/download/update.json")


if __name__ == "__main__":
    main()
