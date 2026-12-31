# Contract: CSV Format

The interchange and persistence format. This is a hard contract: export and
import MUST round-trip losslessly.

## Structure

- UTF-8 text, `\n` line separator (a trailing `\n` after the last row is
  permitted; import tolerates `\r\n`).
- Line 1 is the header, exactly:

  ```text
  Day,Start,End,Type
  ```

- Each subsequent non-empty line is one entry:

  ```text
  <Day>,<Start>,<End>,<Type>
  ```

## Field formats

| Column | Format | Example |
|--------|--------|---------|
| Day | `dd.MM.yyyy` | `20.05.2026` |
| Start | `HH:mm` (24h) | `09:00` |
| End | `HH:mm` (24h), strictly after Start | `10:00` |
| Type | free text, comma-free, non-blank | `Home office` |

## Example (from the feature request)

```text
Day,Start,End,Type
20.05.2026,11:00,11:30,Home office
20.05.2026,09:00,10:00,Home office
19.05.2026,08:00,16:00,Present
18.05.2026,09:00,17:00,Present
```

## Encode rules

- Header always emitted first.
- One line per entry ordered by day descending, then start descending, matching
  the example (latest day and latest start first).
- No quoting/escaping: because `Type` is comma-free, fields never need quoting.

## Decode rules

- The header line, if present, is skipped (case-sensitive match of
  `Day,Start,End,Type`); a missing header is tolerated.
- Each data line is split into exactly 4 fields on `,`.
- A line that does not have 4 fields, has an unparseable Day/Start/End, or has
  `End <= Start`, is collected as a parse error (with its line number) and
  excluded; valid lines are still imported.
- Result type: `CsvDecodeResult(entries: List<TimeEntry>, errors: List<RowError>)`.

## Round-trip guarantee

For any list of valid entries `E`:

```text
decode(encode(E)).entries  ==  E    (field-for-field; ids are not part of CSV)
```
