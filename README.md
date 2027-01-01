# Smart Resume Screening and Recruitment System

## Install
1. JDK 17 or 21
2. Apache Maven 3.9+
3. MySQL Server 8 (MySQL Workbench is optional)
4. IntelliJ IDEA Community or VS Code (optional)

## Run
Set your MySQL password (the default is `root`):
- Windows PowerShell: `$env:DB_PASSWORD="yourpassword"`
- macOS/Linux: `export DB_PASSWORD=yourpassword`

Then run `mvn test` followed by `mvn spring-boot:run` and open http://localhost:8080.
The database and tables are created automatically. Internet is needed for Maven and Bootstrap.

## Try it
1. Register a recruiter, create a job and tick Publish.
2. Sign out, register a candidate, upload a PDF/DOCX, apply.
3. Sign in as the recruiter to rank, download and update status.

## Architecture (for interviews)
- `web`: REST controller. Handles HTTP only.
- `service`: business rules, ownership checks, resume parsing, scoring.
- `repo`: Spring Data JPA interfaces; queries are derived from method names.
- `model`: JPA entities (10 tables) and enums.
- `config`: session login, BCrypt password hashing, CSRF protection, role rules.

Flow: upload, extract text (PDFBox/POI), whole-word skill search, store, apply, compare skills, save score.
Score = (skill% x skill-weight + experience% x experience-weight) / total weight (see application.properties).
5 of 6 skills = 83.33%.

## Known limits
Keyword matching only (no AI; "no Java experience" still counts as Java). Scanned-image PDFs are not read.
Experience is the first "N years" phrase found. Anyone can register as a recruiter, so restrict that before real use.
Scores are fixed at the time of applying. The demo has no pagination or email notifications.
