# Phase 1 Data Model: Timetracker

## EntryTime

Time of day.

| Field | Type | Rules |
|-------|------|-------|
| hour | Int | 0..23 |
| minute | Int | 0..59 |

- Comparable by `hour * 60 + minute`.
- Format: `HH:mm` (zero-padded).
- Parse: `HH:mm` → `EntryTime`; rejects out-of-range.

## EntryDate

Calendar day.

| Field | Type | Rules |
|-------|------|-------|
| year | Int | > 0 |
| month | Int | 1..12 |
| day | Int | 1..31 (calendar-valid for the month) |

- Format: `dd.MM.yyyy` (zero-padded day/month, 4-digit year).
- Parse: `dd.MM.yyyy` → `EntryDate`.
- `yearMonth()` → `YearMonth(year, month)`.
- Ordered by year, then month, then day.

## YearMonth

Month scope for view/export/import.

| Field | Type | Rules |
|-------|------|-------|
| year | Int | > 0 |
| month | Int | 1..12 |

- `displayName()` → e.g. "May 2026".
- `previous()` / `next()` for month navigation.

## TimeEntry

One tracked span.

| Field | Type | Rules |
|-------|------|-------|
| id | String | stable within a session; unique |
| date | EntryDate | required |
| start | EntryTime | required |
| end | EntryTime | required; **MUST be strictly after `start`** |
| label | String | non-blank; **MUST NOT contain a comma** |

- **Invariant**: `end > start` (same calendar day). Enforced by a validating
  factory returning a success/failure result; the UI surfaces the failure.
- Ordering within a day: by `start` ascending.

## Label

- Free text, comma-free, non-blank.
- Presets: `"Present"`, `"Home office"` (extensible list in
  `PresetLabels`).

## Relationships & Collections

- A `TimeEntry` belongs to exactly one `EntryDate`, which maps to one
  `YearMonth`.
- The repository holds a flat collection of `TimeEntry`. Listing groups by
  `EntryDate` (descending day), entries within a day ascending by `start`.
- Export/import operate on the subset of entries whose `date.yearMonth()`
  equals the selected `YearMonth`.

## Validation Summary (testable)

1. Reject `end <= start`.
2. Reject blank label or label containing `,`.
3. Reject malformed date/time strings on parse.
4. Round-trip: `decode(encode(entries)) == entries` (ignoring reassigned ids).
