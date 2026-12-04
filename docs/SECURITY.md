# Security Policy

## Supported versions

Until the first stable release, security fixes are applied to the active development branch. After release, supported versions will be listed here.

## Reporting a vulnerability

Do not publish exploit details, credentials, private chart images or sensitive user data in public issues. Report suspected vulnerabilities through GitHub's private vulnerability reporting feature where enabled, or contact the repository owner through a verified private channel.

Include affected component, impact, reproduction steps, and any safe proof-of-concept details. Allow reasonable time for investigation and remediation before public disclosure.

## Secure development requirements

- Keep API keys and credentials out of source control.
- Validate and constrain uploaded files.
- Enforce authentication and per-user authorization before exposing analyses.
- Use private storage for chart artifacts.
- Keep dependencies updated and scan for known vulnerabilities.
- Review changes to authentication, upload handling, data access and AI provider integrations carefully.
