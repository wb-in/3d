# Security Policy

## Sensitive Files & Credentials

The following files must **never** be committed to version control:
- Release or debug keystores (`*.jks`, `*.keystore`, `*.keystore.base64`)
- Keystore passwords or signing environment files (`.env`)
- Personal Access Tokens (`github_pat_*`) or API keys

All release signing credentials must be stored exclusively in **GitHub Repository Secrets** (`Settings -> Secrets and variables -> Actions`).

## Reporting a Vulnerability

If you discover a security issue, please open a private security advisory in the GitHub repository or contact the maintainer (Tamal Mitra) directly without exposing secrets in public issues.
