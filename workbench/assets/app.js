import { createZip } from './zip.js';

const recipes = {
    studio: {
        title: 'Grid Studio', packageName: 'dev.tenio.studio', skill: 'tenio-libgdx-applications',
        action: 'Click a tile to paint or erase',
        description: 'A collaborative pixel workspace. Paint and erase tiles on the same board from desktop and web.',
        next: 'Add a palette command and a bounded undo history. Decide how undo interacts with other users’ edits.'
    },
    relay: {
        title: 'Checkpoint Relay', packageName: 'dev.tenio.relay', skill: 'tenio-libgdx-games',
        action: 'Click the next checkpoint in reading order',
        description: 'A cooperative checkpoint game. Everyone can advance the shared runner by one tile, in order. The final tile loops back to the beginning.',
        next: 'Add authoritative round phases, a finish timer, and a score. Verify that simultaneous clicks cannot skip checkpoints.'
    },
    lab: {
        title: 'Connection Lab', packageName: 'dev.tenio.lab', skill: 'tenio-libgdx-development',
        action: 'Click a tile to toggle a signal',
        description: 'A small protocol playground. Toggle signals and observe committed revisions across desktop Zero and web MessagePack.',
        next: 'Add a ping/echo command and display round-trip time. Exercise disconnects, malformed messages, and local queue rejection.'
    }
};

const form = document.querySelector('#project-form');
const projectName = document.querySelector('#project-name');
const packageName = document.querySelector('#package-name');
const serverRuntime = document.querySelector('#server-runtime');
const board = document.querySelector('#demo-board');
const status = document.querySelector('#status');
const download = document.querySelector('#download');
const colors = ['', '#aaf5ce', '#c7b9fc', '#ffca91', '#68b991', '#7664a9'];
const javaReserved = new Set(('abstract assert boolean break byte case catch char class const continue default do '
    + 'double else enum extends final finally float for goto if implements import instanceof int interface long '
    + 'native new package private protected public return short static strictfp super switch synchronized this throw '
    + 'throws transient try void volatile while true false null _ var yield record sealed permits').split(' '));

let mode = 'studio';
let tiles = [];
let runner = 0;
let colorIndex = 0;

function slugify(name) {
    return name.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
}

function updateOutput() {
    document.querySelector('#output-name').textContent = projectName.value.trim() || 'Untitled project';
    document.querySelector('#output-file').textContent = (slugify(projectName.value) || 'project') + '.zip';
    document.querySelector('#output-runtime').textContent = serverRuntime.selectedOptions[0].textContent;
    status.textContent = '';
    projectName.setCustomValidity('');
    packageName.setCustomValidity('');
}

function draw() {
    [...board.children].forEach((button, index) => {
        button.style.backgroundColor = colors[tiles[index]];
        button.setAttribute('aria-pressed', String(Boolean(tiles[index])));
        button.setAttribute('aria-label', 'Tile ' + (index + 1) + (mode === 'relay' && runner === index ? ', runner' : ''));
    });
}

function reset() {
    tiles = new Array(48).fill(0);
    runner = 0;
    colorIndex = 0;
    if (mode === 'studio') {
        [3, 4, 10, 13, 17, 22, 25, 30, 34, 37, 43, 44].forEach((index, step) => {
            tiles[index] = step < 6 ? 1 : 4;
        });
        [19, 20, 27, 28].forEach(index => { tiles[index] = 5; });
    } else if (mode === 'relay') {
        tiles[0] = 2;
    } else {
        [2, 8, 13, 19, 28, 33, 38, 45].forEach(index => { tiles[index] = 3; });
    }
    document.querySelector('#preview-hint').textContent = recipes[mode].action;
    draw();
}

for (let index = 0; index < 48; index++) {
    const button = document.createElement('button');
    button.className = 'tile';
    button.type = 'button';
    button.addEventListener('click', () => {
        if (mode === 'relay') {
            if (index !== (runner + 1) % tiles.length) {
                document.querySelector('#preview-hint').textContent = 'Next checkpoint: tile ' + ((runner + 1) % tiles.length + 1);
                return;
            }
            tiles[runner] = 0;
            runner = index;
            tiles[runner] = 2;
            document.querySelector('#preview-hint').textContent = 'Checkpoint ' + (runner + 1) + ' / ' + tiles.length;
        } else {
            const active = mode === 'lab' ? 3 : [1, 4, 2, 5][colorIndex++ % 4];
            tiles[index] = tiles[index] ? 0 : active;
        }
        draw();
    });
    board.append(button);
}

for (const input of form.querySelectorAll('input[type="radio"]')) {
    input.addEventListener('change', () => {
        const previous = recipes[mode];
        mode = input.value;
        const recipe = recipes[mode];
        if (projectName.value === previous.title) {
            projectName.value = recipe.title;
        }
        if (packageName.value === previous.packageName) {
            packageName.value = recipe.packageName;
        }
        document.querySelector('#preview-title').textContent = recipe.title;
        for (const card of document.querySelectorAll('.skill')) {
            card.classList.toggle('selected', card.dataset.mode === mode);
        }
        reset();
        updateOutput();
    });
}

document.querySelector('#reset').addEventListener('click', reset);
projectName.addEventListener('input', updateOutput);
packageName.addEventListener('input', updateOutput);
serverRuntime.addEventListener('change', updateOutput);
reset();
updateOutput();

let manifestPromise;
function loadManifest() {
    manifestPromise ??= fetch(new URL('../templates/manifest.json', import.meta.url), { cache: 'no-cache' })
        .then(response => {
            if (!response.ok) {
                throw new Error('Starter files could not be loaded.');
            }
            return response.json();
        }).catch(error => {
            manifestPromise = undefined;
            throw error;
        });
    return manifestPromise;
}

function materialize(manifest, selected, runtimeKey, title, javaPackage) {
    const runtime = manifest.runtimes[runtimeKey];
    const recipe = recipes[selected];
    const slug = slugify(title);
    const values = {
        TITLE: title, SLUG: slug, PACKAGE: javaPackage, PACKAGE_PATH: javaPackage.replaceAll('.', '/'),
        MODE: selected, ACTION: recipe.action, DESCRIPTION: recipe.description, SKILL: recipe.skill,
        ...runtime.tokens
    };
    const fill = text => text.replace(/@([A-Z_]+)@/g, (token, key) => {
        if (key in runtime.tokens) {
            return runtime.tokens[key].replace(/@([A-Z_]+)@/g, (nested, field) => values[field] ?? nested);
        }
        return values[key] ?? token;
    });
    const project = Object.fromEntries(Object.entries({ ...manifest.project, ...runtime.files }).map(([path, content]) =>
        [fill(path), path.endsWith('/msgpack.min.js') ? content : fill(content)]));
    for (const [path, content] of Object.entries(manifest.skills[recipe.skill])) {
        project['.agents/skills/' + recipe.skill + '/' + path] = content;
    }
    for (const [path, content] of Object.entries(manifest.references)) {
        project['guides/' + path] = content;
    }
    project['SKILL.md'] = manifest.skills[recipe.skill]['SKILL.md'];
    for (const [path, content] of Object.entries(manifest.skills[recipe.skill])) {
        if (path.startsWith('references/') || path.startsWith('assets/')) {
            project[path] = content;
        }
    }
    project['BUILD-WITH-AI.md'] = '# Build further with your coding agent\n\n'
        + 'Provide `AGENTS.md`, `SKILL.md`, and the relevant project files to your model. '
        + 'These are plain Markdown files. Open the linked references or attach them when the model cannot read your filesystem.\n\n'
        + '## Copy this request\n\n'
        + '> Read AGENTS.md and SKILL.md. Inspect the source and run the starter. '
        + recipe.next + ' Keep the selected ' + runtime.tokens.SERVER_RUNTIME + ' server mode. Preserve desktop Zero and web WebSocket/MessagePack. '
        + 'Run Maven validation and verify the change with both clients.\n';
    return Object.fromEntries(Object.entries(project).map(([path, content]) => [slug + '/' + path, content]));
}

form.addEventListener('submit', async event => {
    event.preventDefault();
    const title = projectName.value.trim();
    const javaPackage = packageName.value.trim();
    if (!/^[a-zA-Z][a-zA-Z0-9 ._-]{1,47}$/.test(title)) {
        projectName.setCustomValidity('Use 2–48 characters, starting with a letter. Use letters, numbers, spaces, dots, hyphens or underscores.');
        projectName.reportValidity();
        return;
    }
    if (!/^[a-z][a-z0-9]*(\.[a-z][a-z0-9]*)+$/.test(javaPackage)
            || javaPackage.split('.').some(part => javaReserved.has(part))) {
        packageName.setCustomValidity('Enter a lowercase Java package such as dev.tenio.studio, without Java keywords.');
        packageName.reportValidity();
        return;
    }
    download.disabled = true;
    status.textContent = 'Preparing your starter…';
    const selected = mode;
    const runtimeKey = serverRuntime.value;
    try {
        const manifest = await loadManifest();
        const blob = createZip(materialize(manifest, selected, runtimeKey, title, javaPackage));
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = slugify(title) + '.zip';
        document.body.append(link);
        link.click();
        link.remove();
        setTimeout(() => URL.revokeObjectURL(link.href), 30000);
        status.textContent = 'ZIP ready. Open README.md to run it, or BUILD-WITH-AI.md to continue with a model.';
    } catch (error) {
        status.textContent = 'Download failed. Serve the site over HTTP or GitHub Pages, then retry.';
        console.error(error);
    } finally {
        download.disabled = false;
    }
});
