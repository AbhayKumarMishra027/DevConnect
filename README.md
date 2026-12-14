# DevConnect

Spring Boot Lab 01 - Abhay Kumar - Group B

DevConnect stores developer profiles and projects in PostgreSQL. Projects have an owner and can include additional developers as members.

Based on the instructor's [Group B DevConnect starter](https://github.com/ayushsharmasst/DevConnectGroupB). The submission history starts with a clean snapshot of the completed lab.

## Run locally

Use Java 17 or later and PostgreSQL. The Maven Wrapper downloads Maven on its first run. In PostgreSQL, use an administrator account to create a dedicated application role and database.

```sql
CREATE ROLE devconnect_user LOGIN;
\password devconnect_user
CREATE DATABASE devconnectb OWNER devconnect_user;
```

Run the following in PowerShell. Enter the password you set for the application role when prompted.

```powershell
$env:DEVCONNECT_DB_URL = 'jdbc:postgresql://localhost:5432/devconnectb'
$env:DEVCONNECT_DB_USER = 'devconnect_user'
$env:DEVCONNECT_DB_PASSWORD = (Get-Credential -UserName devconnect_user -Message 'PostgreSQL').GetNetworkCredential().Password
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Hibernate creates or updates the tables in the configured database. Use a dedicated lab database. On macOS or Linux, export the same variables and use `./mvnw` in place of `.\mvnw.cmd`. The API listens on port 8080 by default.

## Endpoints

| Method | Route | Success |
| --- | --- | --- |
| POST | `/api/v1/developers` | 201 |
| GET | `/api/v1/developers` | 200 |
| GET | `/api/v1/developers/{id}` | 200 |
| PUT | `/api/v1/developers/{id}` | 200 |
| PATCH | `/api/v1/developers/{id}` | 200 |
| GET | `/api/v1/developers/search?skill=Java` | 200 |
| POST | `/api/v1/projects` | 201 |
| GET | `/api/v1/projects` | 200 |
| GET | `/api/v1/projects/{id}` | 200 |
| PUT | `/api/v1/projects/{id}` | 200 |
| PATCH | `/api/v1/projects/{id}` | 200 |
| GET | `/api/v1/projects/search?skill=Java` | 200 |
| GET | `/api/v1/projects/developer/{developerId}` | 200 |
| GET | `/health` | 200 |
| GET | `/api/v1/status` | 200 |

## JSON contracts

- Developers require `name`, `email`, `phoneNumber`, and `bio`. Optional fields are `city`, `yearsOfExperience` (a nonnegative number), `gitHubUrl`, `linkedInUrl`, and `skillIds` (existing numeric skill IDs). Email, phone number and both profile URLs are unique when set.
- Projects require `title`, `description`, `status`, and `ownerId` (an existing developer). Status values are `OPEN`, `IN_PROGRESS`, `COMPLETED`, and `CANCELLED`. Optional `members` is a list of objects with `developerId` and an optional `role` of `OWNER`, `ADMIN`, `MENTOR`, or `CONTRIBUTOR`. A developer may appear once in the members list. Ownership is tracked separately. Project titles can repeat.
- Responses include the request fields, the generated `developerId` or `projectId`, and the server-managed `createdAt` and `updatedAt` timestamps. Relationships appear as IDs and member summaries. Text fields allow up to 255 characters.

PUT replaces the editable fields and requires all required fields. Omitted or null optional values clear those fields, and omitted or null collections become empty. PATCH treats omitted and explicitly null fields as unchanged. A supplied collection replaces that collection. Use `[]` to clear skills or members.

Skill search matches the whole skill name without regard to case. Project search checks the owner's and the members' skills. Projects by developer returns projects they own or belong to. List requests with no results return `[]`. Missing records and missing related IDs return 404. Invalid input returns 400. Duplicate developer values or duplicate project members return 409.

## Postman

The lab API assigns existing skills. With the application started, run this SQL in the lab database to create the skill used by the collection and get its ID.

```sql
INSERT INTO skills (name, category) VALUES ('Java', 'Language')
ON CONFLICT (name) DO NOTHING;
SELECT id FROM skills WHERE name = 'Java';
```

Import `DevConnect.postman_collection.json`. Set `skillId` to the returned ID and adjust `baseUrl` if needed. Run the Developer folder first, then Project. The create requests save the returned IDs as collection variables.

## Verification

- The Maven Wrapper test and package commands passed on Java 21 targeting Java 17. The existing Spring Boot context test ran against PostgreSQL 18.3 using a dedicated non-superuser account.
- The application started twice against PostgreSQL. All 55 HTTP checks passed, covering both modules, DTO fields, server-managed IDs and timestamps, PUT, PATCH with explicit null, case-insensitive search, empty results, invalid input, missing records, duplicate conflicts, and relationship changes.
- After restarting the application, three GET checks confirmed that the saved developer, project, and project skill search results persisted.
- The Postman collection passed validation against the v2.1 collection schema.

The test JVM used `Asia/Kolkata` because this PostgreSQL installation rejected the Windows JVM's default `Asia/Calcutta` identifier. If you see that error, set `JAVA_TOOL_OPTIONS` to `-Duser.timezone=Asia/Kolkata` before running the Maven Wrapper.
