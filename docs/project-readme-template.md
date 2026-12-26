<!--
Copy this file to {project}/README.md and replace the placeholders.
Use English, keep the sections in this order, and remove unused sections and comments.

Small projects: keep the overview, Quick start, one working example, and verification.
APIs: add HTTP contract. For a CLI or worker, use an equivalent interface section.
Larger services: add local development and operations as needed. Link to detailed
architecture, deployment, or troubleshooting guides in the project's docs/ folder.
Avoid repeating generated documentation or listing features that have not shipped.

Before publishing, try the commands from a fresh checkout, check relative links,
and use sample data. Keep the Quick start, HTTP contract, and Tests and CI headings
stable when the repository index links to them.
-->

# {Project name}

<!-- Optional: add a badge for this project's workflow only. -->

{What can someone do with this project? Mention the core stack in one or two sentences.}

<!-- Mention access restrictions, shared data, or destructive behavior before first use. -->

## Quick start

{Prerequisites and starting directory. Start at the repository root.}

```bash
cd {project-directory}
{setup and start commands}
```

{How to check that startup succeeded. Link to .env.example if applicable.}

## Try the API

<!-- Rename to "Usage" for non-HTTP projects. -->
{One useful action with sample input.}

```bash
{runnable example}
```

{Expected result, including any ID or header needed for the next step.}

## HTTP contract

<!-- For a large API, summarize the main flow and link to OpenAPI. -->

| Method | Path | Success |
| --- | --- | --- |
| {method} | `{path}` | {status and response} |

{Only the rules callers need, such as validation, authorization, pagination, and errors.}

## Local development

<!-- Optional: include only when the development workflow differs from Quick start. -->
{How to run, debug, or open interactive documentation.}

## Tests and CI

<!-- Use "Verification" if the project only has a manual check. -->
{Prerequisites and working directory.}

```bash
{test or verification command}
```

{What the check covers. Link to the actual workflow if available.}

## Health and shutdown

<!-- Optional for long-running services. -->
{How to check readiness, diagnose a startup failure, and stop safely.
Flag commands that delete persistent data.}
