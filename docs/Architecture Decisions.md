# ADR-001 — Library Owns Loans

## Decision

The Library is the single source of truth for all Loan objects.

## Reason

Loans represent historical borrowing events involving multiple entities.

Storing loans in multiple places (Library and Member) risks inconsistent state.

Objects that need loan information should obtain it from the Library rather than maintaining duplicate copies.

## Engineering Law

Every important piece of information should have one authoritative owner.