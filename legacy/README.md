# Legacy COBOL Sources

These files are the original GnuCOBOL programs that power the NatWest
accounting system. They are preserved here verbatim as the system-of-record
for business logic during and after the Java 17 / Spring Boot migration.

| File | Program ID | Responsibility |
|---|---|---|
| `main.cob` | `MainProgram` | CLI menu loop; dispatches to `OperationsProgram` |
| `operations.cob` | `OperationsProgram` | View / credit / debit business logic |
| `data.cob` | `DataProgram` | In-memory balance store (seeded at `1000.00`) |

**Do not modify these files.** They are retained as the authoritative
reference for the migrated Java code. Any behavioural question about the
Java service should be answered by consulting these sources first.

## Building the legacy binary

```bash
cobc -c main.cob -o main.o
cobc -c operations.cob -o operations.o
cobc -c data.cob -o data.o
cobc -x main.o operations.o data.o -o accountsystem
./accountsystem
```
