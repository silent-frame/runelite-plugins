# Security

## Reporting a problem
Please report security problems privately through GitHub: this repo's **Security** tab, then **Report a vulnerability**. Don't open a public issue.

Things we want to hear about:
- a plugin behavior that could expose a player's data or account
- a plugin feature that breaks Jagex's or RuneLite's rules
- a plugin that interferes with other plugins
- anything private committed to this repo

## How our plugins are kept safe
In short:
- no network or file access by default
- no libraries beyond what Plugin Hub's standard build provides
- compiled code checked automatically against Plugin Hub's forbidden APIs
- sensitive APIs allowed only with a written, reviewed reason
- every change reviewed by a second person

Details: [docs/security-model.md](docs/security-model.md).
