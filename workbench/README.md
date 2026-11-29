# TenIO Workbench

[Open TenIO Workbench](https://congcoi123.dev/tenio-workbench)

A static project generator for TenIO and LibGDX on desktop and web. Choose Applications, Games, or Development, try the interactive preview, and download a starter ZIP. The generator runs in the browser and does not require an account, AI service, or API key.

The three templates share a small authoritative server. Grid Studio paints and erases tiles, Checkpoint Relay accepts only the next checkpoint, and Connection Lab toggles signals. The generated Java code uses Checkstyle, explicit imports, and the TenIO Draw Maven layout. `shared` holds the protocol, `server` runs TenIO Core, and `client-core` holds the shared LibGDX app. `client-desktop` and `client-web` provide platform launchers and transport adapters. The browser client compiles with TeaVM and uses native WebSocket and MessagePack. Desktop clients use the official Java SDK with Zero.

## Showcases

- [Game Box Online](https://game-box-online.com)
- [Gold Miner Online](https://www.youtube.com/watch?v=BBv5IQFHLjc)
- [Brick Game Online](https://www.youtube.com/watch?v=nojkJMAfG6Y)
- [TenIO Draw](https://github.com/tengames/tenio-draw), a vibe-coded collaborative drawing app. [Watch the demo](https://youtu.be/_4BLv9Fzpa4).

## Preview locally

```sh
python -m http.server 8000
```

Open http://localhost:8000.

## Publish on GitHub Pages

1. Push the contents of this folder to the root of a GitHub repository on branch `main`.
2. In **Settings → Pages → Build and deployment**, choose **GitHub Actions**.
3. Run **Deploy to GitHub Pages** from the **Actions** tab, or push another commit to `main`. Open the URL shown by the deployment job.

The generator site is static. Each downloaded starter runs its own Java server separately. For a remotely hosted starter web client running over HTTPS, configure a reachable WSS endpoint.

## Work with any coding model

Open the generated project's root `BUILD-WITH-AI.md`, `AGENTS.md`, and `SKILL.md`. They are plain Markdown. If your assistant cannot read files directly, attach them or paste the relevant sections into chat. The selected skill also appears under `.agents/skills/` for tools that discover skills automatically.

## Maintain the templates

Edit `templates/project/`, then run `python scripts/build-manifest.py` before committing. Skill sources shipped with the site are under `templates/guides/`. The generated manifest is committed so GitHub Pages can publish the site without a build step.

The vendored MessagePack library is `@msgpack/msgpack` 3.1.2. Its license is included with the generated browser client.
