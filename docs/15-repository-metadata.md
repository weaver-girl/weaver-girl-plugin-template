# 15 — Repository metadata (GitHub description, topics, template status)

A template repository has metadata that lives on GitHub, not in the tree: the one-line description, the
topic chips, the homepage link, and whether it is a template. This page records what this template
ships them as, and the commands to apply them after you fork it.

The canonical values are in [`.github/repository-metadata.json`](../.github/repository-metadata.json).
GitHub does not read that file by itself; the commands below push it.

## The values, and why

| Field | Value | Why |
| --- | --- | --- |
| Description | "Java agent plugin template for Weaver-Girl: bytecode instrumentation, APM and IAST hooks with a testkit and end-to-end verification. Complete examples for every extension point." | One line, English (the GitHub description is not localized), names the product, the domain, and the thing that makes it credible (`testkit` + end-to-end). |
| Homepage | `https://weaver-girl.github.io/weaver-girl-plugin-template/` | The template's own sub-site (deployed from `website/`). It links on to the base site, so a visitor lands on the plugin guide first and can step up to the product from there. |
| Topics | `java`, `java-agent`, `bytecode`, `instrumentation`, `bytebuddy`, `apm`, `iast`, `observability`, `tracing`, `metrics`, `opentelemetry`, `plugin-framework`, `weaver-girl` | Discovery. Every entry is an existing GitHub topic except the product name, which is added so the org's repos cluster. |
| Template | `true` | The "Use this template" button is a separate setting from README copy; keep it on. |

## Why topics are not in the README

A README is for a reader who arrived; topics are for a reader who is searching. Keeping them in one
machine-readable file makes them easy to review and to re-apply, and stops a search term from drifting
into prose.

## Applying the metadata

`gh` (logged in to the org) can set all of it:

```bash
# description and homepage
gh repo edit weaver-girl/weaver-girl-plugin-template \
  --description "Java agent plugin template for Weaver-Girl: bytecode instrumentation, APM and IAST hooks with a testkit and end-to-end verification. Complete examples for every extension point." \
  --homepage "https://weaver-girl.github.io/weaver-girl-plugin-template/"

# topics (one --add-topic per value; --remove-topic to drop one)
for topic in java java-agent bytecode instrumentation bytebuddy apm iast \
             observability tracing metrics opentelemetry plugin-framework weaver-girl; do
  gh repo edit weaver-girl/weaver-girl-plugin-template --add-topic "$topic"
done
```

Applying `repository-metadata.json` in one step (requires `jq`):

```bash
repo=weaver-girl/weaver-girl-plugin-template
meta=.github/repository-metadata.json
gh repo edit "$repo" \
  --description "$(jq -r .description "$meta")" \
  --homepage "$(jq -r .homepage "$meta")"
for topic in $(jq -r '.topics[]' "$meta"); do
  gh repo edit "$repo" --add-topic "$topic"
done
```

Verify:

```bash
gh repo view "$repo" --json description,homepageUrl,repositoryTopics,isTemplate
```

`repositoryTopics` should list every topic, `description` should match, and `isTemplate` should be
`true`. A topic GitHub rejects (an invalid slug) fails the `gh` call with the reason; fix the entry in
`repository-metadata.json` rather than deleting it silently.

## After you copy the template

1. Change `description`, `homepage` and `topics` in `repository-metadata.json` to the product's.
2. Re-run the apply commands against the new repository.
3. Keep `isTemplate` only if you want others to fork it. A product repository should usually set it to
   `false`.

## What the README carries instead

The README (English [README.md](../README.md), 简体中文 [README.zh-CN.md](../README.zh-CN.md)) carries the
same facts in prose a person reads: what the template is, how to build it, which documents exist. The two
files are parallel — the same sections in the same order — so a change to one is a checklist item in the
other. The language switcher line at the top of each file is the only structural difference.
