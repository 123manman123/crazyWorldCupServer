# Smoke Scripts

## `smoke-auth-prediction-settlement.ps1`

Checks this chain end to end:

- user register and auto login
- admin login
- temp match creation
- prediction submit
- match finish and settlement
- point log, profile points, and ranking verification

Prerequisites:

- backend is running at `http://127.0.0.1:6545/api`
- MySQL and Redis are available
- base data has been imported
- default admin account can log in, usually `admin / 123456`
- if the database was upgraded from an older snapshot, run `src/main/resources/db/migration-admin-operation-log.sql` first

Run:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\smoke-auth-prediction-settlement.ps1
```

Optional parameters:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\smoke-auth-prediction-settlement.ps1 `
  -BaseUrl "http://127.0.0.1:6545/api" `
  -AdminUsername "admin" `
  -AdminPassword "123456" `
  -UserPassword "123456"
```

Notes:

- the script writes a temp user, a temp match, and a temp prediction record
- it is intended for local integration or test databases
- it creates its own future match so the flow does not depend on existing fixture data
