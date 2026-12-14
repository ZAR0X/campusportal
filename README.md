# Placement Drive Portal (CampusHire, iteration 1)

Students register, browse and filter placement drives, apply and withdraw. An admin adds drives and shortlists applicants.

```
CampusPortal/
├── database/   schema.sql (tables), seed.sql (demo data)
├── backend/    Spring Boot 4.2 + JPA + MySQL   (Maven)  -> http://localhost:8080/api
├── frontend/   plain HTML/CSS/JS + fetch       (static) -> http://localhost:5500
└── ui-tests/   Selenium 4.55 + TestNG 7.12 + JDBC (Maven)
```

## Run it (4 terminals' worth of steps)

1. **Database** (same MySQL `campushire` database and user as last time). `schema.sql` drops and re-creates the 3 portal tables; `seed.sql` resets the demo data and is safe to re-run before every demo.
   ```bash
   mysql -u campushire -p < database/schema.sql
   mysql -u campushire -p < database/seed.sql
   ```
2. **Backend** (needs the DB password in `DB_PASSWORD`):
   ```bash
   cd backend
   export DB_PASSWORD='your-mysql-password'
   mvn spring-boot:run
   ```
   Ready when the log shows `Tomcat started on port 8080`. Quick check: http://localhost:8080/api/drives
3. **Frontend** (any static server on port 5500; VS Code Live Server also uses 5500):
   ```bash
   cd frontend
   python3 -m http.server 5500
   ```
   Open http://localhost:5500/index.html
4. **UI tests** (backend and frontend must be running; Chrome installed):
   ```bash
   cd ui-tests
   export DB_PASSWORD='your-mysql-password'
   mvn test
   ```
   Headless: `mvn test -Dheadless=true`. In Eclipse: right-click `testng.xml` → Run As → TestNG Suite (add `DB_PASSWORD` in the run configuration's Environment tab).
   Results: `ui-tests/test-output/results.csv`, screenshots of failures in `ui-tests/test-output/screenshots/`, TestNG report in `ui-tests/target/surefire-reports/`.

## Demo logins (seed.sql)
| Role | Email | Password |
|---|---|---|
| Admin | admin@portal.com | admin123 |
| Student (CSE) | aarav@student.com | pass123 |
| Student (IT) | priya@student.com | pass123 |
| Student (ECE) | rohan@student.com | pass123 |

## REST API
| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/auth/register | Register a student |
| POST | /api/auth/login | Check password against the BCrypt hash, create a session, return `{token, user}` |
| GET | /api/auth/me | The logged-in user and role, read from the database |
| POST | /api/auth/logout | Delete the session row |
| GET | /api/drives?branch=&company= | List drives, optional filters |
| GET | /api/drives/{id} | One drive (JD page, company page) |
| POST | /api/drives | Add a drive (admin) |
| POST | /api/applications | Apply `{driveId}` (the student is taken from the session) |
| GET | /api/applications/user/{userId} | My applications |
| DELETE | /api/applications/{id} | Withdraw |
| GET | /api/applications/drive/{driveId} | Applicants of a drive |
| PUT | /api/applications/{id}/status | `{status: "SHORTLISTED"}` |

## Pages and key element ids
| Page | Ids used by tests |
|---|---|
| index.html (login) | loginEmail, loginPassword, loginBtn, loginError |
| register.html | regName, regEmail, regPassword, regBranch (dropdown), regTerms (checkbox), registerBtn, regMsg |
| drives.html | welcomeUser, branchFilter, companyFilter, drivesTable, drivesTableWrap (scrolls), applyBtn-&lt;driveId&gt;, jdBtn-&lt;driveId&gt;, companyLink-&lt;driveId&gt; (new window), quickLink-&lt;driveId&gt; (visible on hover only), jdFrame (iframe) |
| my-applications.html | myAppsTable, withdrawBtn-&lt;appId&gt; (confirm alert), status-&lt;appId&gt;, appsMsg |
| admin.html | driveCompany, driveRole, driveBranch, drivePackage, driveLastDate, driveDescription, addDriveBtn, adminMsg, adminDrivesTable, applicantDriveSelect, applicantsTable, shortlistBtn-&lt;appId&gt;, appStatus-&lt;appId&gt; |
| jd.html (in iframe) | jdTitle, jdDescription |
| company.html (new window) | companyName |

## Test cases (ui-tests/testng.xml)
| ID | Test method | Selenium topics |
|---|---|---|
| TC01 | RegisterTest.tc01_registerNewStudent | id/name/CSS locators, Select, checkbox, DB check |
| TC02 | LoginTest.tc02_validStudentLogin | sendKeys, click, explicit wait, getText |
| TC03 | LoginTest.tc03_wrongPasswordShowsError | error message, URL check |
| TC04 | DrivesTest.tc04_drivesTableLoads | web table traversal (XPath), row count vs DB |
| TC05 | DrivesTest.tc05_filterByBranch | Select dropdown, wait for dynamic rows |
| TC06 | ApplyWithdrawTest.tc06_applyToDrive | linkText, relative XPath, DB join check |
| TC07 | ApplyWithdrawTest.tc07_withdrawApplication | JS confirm alert, invisibility wait, DB check |
| TC08 | DrivesTest.tc08_viewJobDescriptionInIframe | switchTo().frame / defaultContent |
| TC09 | DrivesTest.tc09_companyProfileInNewWindow | window handles, close, switch back |
| TC10 | AdminTest.tc10_adminAddsDrive | form handling, JavascriptExecutor, explicit wait |
| TC11 | AdminTest.tc11_adminShortlistsApplicant | dynamic rows with XPath/CSS, DB check |
| TC12 | DrivesTest.tc12_hoverAndScroll | Actions hover, JavascriptExecutor scroll |
| SEC | SecurityTest (4 tests) | student blocked from admin page, fake token rejected, logout deletes session row, other-branch drive not applyable |

TC01 also checks that the stored password is a BCrypt hash, not the plain text.

### Why the UI tests need the DB password
The test plan asks to verify results directly in MySQL (TC01 user row, TC04 row count, TC06/TC07 application row, TC10 new drive, TC11 status, session rows). The tests open a JDBC connection for that, and also use it to put data back before a re-run (TC06 deletes its old application, TC11 resets the status). No password is stored in the project: it is read from `DB_PASSWORD`.

Tests are re-runnable: TC01/TC10 use unique names, TC06 deletes its old application first, TC11 resets the seeded application to APPLIED. Running `seed.sql` gives a fully clean start.

## Security (gaps in the original document, now fixed)
| Gap in the document | Fix |
|---|---|
| Passwords stored in plain text | BCrypt hash (`spring-security-crypto`). Login compares against the hash. |
| User and role kept in `localStorage` and trusted by the pages | The browser keeps only a random 64-char session token. Pages call `GET /api/auth/me`, and the role comes from the `users` table. |
| Backend checked the user only at login | `AuthInterceptor` runs before every `/api` call: looks the token up in the `sessions` table, checks expiry (8 h), loads the user and role from the DB, and enforces `@RequiresRole` on admin/student endpoints. |
| Client sent its own `userId` when applying | The student is taken from the session; the body only has `driveId`. |
| Any user could read or withdraw anyone's applications | Students see and withdraw only their own; admins see all. |
| Students could apply to any drive | Only drives for their own branch, and only before the last date. |
| Admin endpoints open to anyone | `POST /api/drives`, applicants list and shortlist require role `ADMIN` in the DB. |
| Logout only cleared the browser | Logout deletes the session row on the server. |
| No input validation | Email format, password 6–72 chars, known branches, package range, last date not in the past, text lengths; DB `CHECK` constraints on role and status. |
| CORS open to any site (`*`) | Only `http://localhost:5500` and `http://127.0.0.1:5500` (`portal.frontend-origins`). |
| Errors could return stack traces | `GlobalExceptionHandler` returns `{"message": ...}` with a proper status code. |

Remaining, acceptable for a local training demo: no HTTPS, no login rate limiting, the token is in `localStorage` (an HttpOnly cookie is safer against XSS), and a student can still withdraw after being shortlisted.
