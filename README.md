# Card Processor Platform — Windsurf AI Blueprint

Projeto base para criação assistida por IA de uma plataforma processadora de cartões de crédito usando:

- SDD — Spec Driven Development
- Java 21+ / Quarkus
- React + TypeScript
- DDD
- Arquitetura Hexagonal
- Event-Driven Architecture
- Harness CI/CD + IA
- PCI DSS by design
- Observabilidade, segurança e reprocessamento

## Como usar no Windsurf

1. Descompacte este pacote.
2. Abra a pasta no Windsurf.
3. Leia primeiro `START_HERE.md`.
4. Ative as rules em `.windsurf/rules`.
5. Use os prompts em `.windsurf/workflows` para iniciar a geração.
6. Peça para a IA executar por fases, nunca tudo de uma vez.

## Ordem recomendada

1. `specs/00-product-vision.md`
2. `specs/01-domain-map.md`
3. `specs/02-architecture.md`
4. `specs/03-security-pci.md`
5. `.windsurf/workflows/01-bootstrap-project.md`
6. `.windsurf/workflows/02-generate-backend-core.md`
7. `.windsurf/workflows/03-generate-frontend-backoffice.md`
8. `.windsurf/workflows/04-harness-pipelines.md`
