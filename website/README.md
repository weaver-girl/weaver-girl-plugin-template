# Plugin Template Site

The plugin-development sub-site for [`weaver-girl-plugin-template`](../README.md). A static
React + Vite application, styled on the same design system as the
main [Weaver-Girl site](https://weaver-girl.github.io/) and linked to it from every page.

| Route | What it is |
| --- | --- |
| `/` | Overview: what the template is, where the plugin sits, the six invariants, the twelve examples. |
| `/contract` | The lifecycle, `PluginContext`, identity, metadata and class-loader rules. |
| `/join-points` | Every join point with what it can and cannot do, matching, introductions. |
| `/guide` | Rename, depend, write, test, package, end-to-end — six steps. |
| `/extensions` | trace, metric, health, events, alerts, sampling, context, taint. |
| `/recipes` | Six copyable plugin shapes. |
| `/docs` | The repository's sixteen reference pages, deep-linked. |

## Development

```bash
npm ci
npm run dev        # http://localhost:5173
npm run lint
npm run build      # production build into dist/
npm run preview    # serve the production build locally
```

Set `BASE_PATH` when building for GitHub Pages (the site is served from
`/weaver-girl-plugin-template/`); the deployment workflow derives it from the
repository name automatically. Local development uses `/`.

## Deployment

Every push to `main` that touches `website/` builds the site and publishes it to
GitHub Pages under `https://weaver-girl.github.io/weaver-girl-plugin-template/`
via [`.github/workflows/pages-plugin-site.yml`](../.github/workflows/pages-plugin-site.yml).
The workflow mirrors `index.html` at each declared route so a hard refresh on a
sub-route works without a Pages 404.

GitHub Pages must point at the `GitHub Actions` source (Settings → Pages), the
same as the main site.

## Content

All copy lives in [`src/data/content.ts`](src/data/content.ts); the canonical
engineering manual is the repository's [`docs/`](../docs) directory, and the
sub-site quotes it rather than replacing it.
