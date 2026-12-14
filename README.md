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
4. **UI tests** (backend and frontend must be running; Chrome installed).
   Settings live in `.env` files inside `ui-tests/` (read with the dotenv-java library):
   | File | Holds |
   |---|---|
   | `.env` | `TEST_ENV=local` or `deployed`, plus `BROWSER`, `HEADLESS`, `TIMEOUT` |
   | `.env.local` | `BASE_URL`, `DB_URL`, `DB_USER`, `DB_PASSWORD`, student and admin logins for the local site |
   | `.env.deployed` | the same keys for the deployed site |
   | `.env.example` | template, the only one committed to git |

   Put your MySQL password in `DB_PASSWORD` in `.env.local` once. To test the deployed site, fill in `.env.deployed` and change `TEST_ENV=deployed` in `.env`. A `-DKEY=value` flag or a real environment variable overrides the files for one run (for example `-DTEST_ENV=deployed` or `-DBROWSER=firefox`).
   ```bash
   cd ui-tests
   mvn test                                   # full regression (testng.xml)
   ```
   | Command | What it runs |
   |---|---|
   | `mvn test -Dsuite=testng-smoke.xml` | only the `smoke` group |
   | `mvn test -Dsuite=testng-parallel.xml` | 3 classes at a time, one browser each |
   | `mvn test -Dsuite=testng-crossbrowser.xml` | Chrome and Safari side by side (`safaridriver --enable` once first) |
   | `mvn test -Dsuite=testng-failure-demo.xml` | 2 tests that fail on purpose (screenshot + failure analysis) |
   | `mvn test -DBROWSER=firefox` / `-DHEADLESS=true` | another browser / no window |
   | `mvn test -DTEST_ENV=deployed` | the deployed site, without editing `.env` |

   In Eclipse: right-click any `testng*.xml` → Run As → TestNG Suite. Nothing to add in the run configuration: the `.env` files are read from the `ui-tests` folder.

   Outputs: `ui-tests/test-output/custom-report.html` (custom report), `results.csv` (every result + failure analysis), `screenshots/`, `healing-log.csv`; `ui-tests/logs/automation.log` (Log4j); TestNG default reports in `ui-tests/target/surefire-reports/` (`index.html`, `emailable-report.html`).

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

## UI design
Same design as the original React CampusHire: ivory background, one orange accent, General Sans + Instrument Serif fonts, split orange login, frosted sidebar with avatar and log out, white cards, quiet tables and status pills. Only the look changed; the pages do the same things as before.

## Pages and key element ids
| Page | Ids used by tests |
|---|---|
| index.html (login) | loginEmail, loginPassword (name=password), loginBtn, loginError, registerLink |
| register.html | regName, regEmail (name=email), regPassword, regBranch (dropdown), regTerms (checkbox), registerBtn, regMsg |
| sidebar (logged-in pages) | mainNav, navDrives, navMyApps, welcomeUser, userAvatar, userRole, logoutBtn |
| drives.html | branchFilter, companyFilter, drivesTable, drivesTableWrap (scrolls), driveCount, driveRow-&lt;id&gt;, applyBtn-&lt;id&gt;, jdBtn-&lt;id&gt;, companyLink-&lt;id&gt; (new window), quickLink-&lt;id&gt; (visible on hover only), jdFrame (iframe), drivesMsg |
| my-applications.html | myAppsTable, appRow-&lt;id&gt;, withdrawBtn-&lt;id&gt; (confirm alert), status-&lt;id&gt;, appsMsg, noApps |
| admin.html | driveCompany, driveRole, driveBranch, drivePackage, driveLastDate, driveDescription, addDriveBtn, adminMsg, adminDrivesTable, applicantDriveSelect, applicantsTable, shortlistBtn-&lt;id&gt;, appStatus-&lt;id&gt; |
| jd.html (in iframe) | jdTitle, jdDescription |
| company.html (new window) | companyName, companyRole, companyBranch, companyPackage, companyLastDate |

## Test framework (ui-tests)
Hybrid framework: Page Object Model + data-driven + reusable utilities, Maven + TestNG.
```
src/test/java/com/placement/tests/
├── base/BaseTest            browser per test (@BeforeMethod/@AfterMethod), @Parameters("browser")
├── driver/                  DriverFactory (chrome/firefox/edge/safari), DriverManager (ThreadLocal, for parallel runs)
├── pages/                   page objects with PageFactory @FindBy: BasePage, AppShellPage (sidebar),
│                            LoginPage, RegisterPage, DrivesPage, JobDescriptionFrame, CompanyPage,
│                            MyApplicationsPage, AdminPage
├── listeners/               TestListener (ITestListener), SuiteListener (ISuiteListener),
│                            RetryAnalyzer (IRetryAnalyzer), CustomReporter (IReporter)
├── utils/                   Config, DBUtil (JDBC), WaitUtils (fluent + smart waits), JsUtils, CsvDataReader,
│                            ScreenshotUtil, SelfHealingLocator, FailureAnalyzer
└── tests/                   one class per area (below)
src/test/resources/          config.properties (object repository / settings), log4j2.xml,
                             testdata/invalid-logins.csv, practice/widgets.html
```

### Test cases
| ID | Test | Main topics |
|---|---|---|
| TC01 | RegisterTest.tc01_registerNewStudent | XML parameter, Select, checkbox, DB check, hashed password |
| TC02 | LoginTest.tc02_validStudentLogin | page objects, explicit wait, getText |
| TC03 | LoginTest.tc03_wrongPasswordShowsError | error message, URL check |
| TC04 | DrivesTest.tc04_drivesTableLoads | header, row and column traversal, cell by dynamic XPath, DB count |
| TC05 | DrivesTest.tc05_filterByBranch | DataProvider (4 branches), Select, wait for dynamic rows |
| TC06 | ApplyWithdrawTest.tc06_applyToDrive | linkText navigation, XPath axis, DB JOIN check |
| TC07 | ApplyWithdrawTest.tc07_withdrawApplication | confirm alert accept, dependsOnMethods, DB check |
| TC08 | DrivesTest.tc08_viewJobDescriptionInIframe | frame by WebElement, by name, parentFrame |
| TC09 | DrivesTest.tc09_companyProfileInNewWindow | window handles, soft assertions |
| TC10 | AdminTest.tc10_adminAddsDrive | form handling, JS setValue, explicit wait, DB check |
| TC11 | AdminTest.tc11_adminShortlistsApplicant | dynamic XPath with predicate, RetryAnalyzer, DB check |
| TC12 | DrivesTest.tc12_hoverAndScroll | Actions hover, JS scroll of table and page |
| | LoginTest (3 more) | CSV DataProvider, keyboard-only login (Actions TAB/ENTER), getAttribute/clear, invocationCount |
| | RegisterTest (2 more) | terms validation, every Select method |
| | DrivesTest (3 more) | company filter, WindowType.TAB, JS click on a hidden link, frame by index |
| | ApplyWithdrawTest.withdrawCancelKeepsApplication | alert dismiss, priority |
| | SecurityTest (4) | role from server, fake token, logout deletes session, branch eligibility |
| | LocatorsTest (5) | id, name, className, tagName, linkText, partialLinkText, absolute vs relative XPath, axes, dynamic XPath, CSS |
| | BrowserCommandsTest (5) | navigate to/back/forward/refresh, title, page source, window size/position, implicit/explicit/fluent waits |
| | PracticeWidgetsTest (9) | drag and drop, multi-select, static table, alert + prompt, double/right click, SHIFT key, nested frames, hidden element |
| | SelfHealingTest (2) | self-healing locator |
| | DeliberateFailureTest (2) | failure screenshots and analysis (failure-demo suite only) |

`PracticeWidgetsTest` uses a small page inside the test project, because the portal itself has no drag and drop, multi-select or prompt. Nothing was added to the app for it.

### Selenium / TestNG syllabus coverage
| Syllabus topic | Where |
|---|---|
| Selenium setup | `pom.xml` (selenium-java, testng, mysql, log4j); Selenium Manager downloads drivers |
| WebDriver basics: launch, navigation, browser commands | BaseTest, BrowserCommandsTest |
| Locators: ID, Name, ClassName, TagName, LinkText, XPath, CSS | LocatorsTest, every page object |
| XPath and CSS: absolute vs relative, axes, dynamic XPath | LocatorsTest, DrivesPage.cell, AdminPage, MyApplicationsPage |
| WebElement actions: click, sendKeys, clear, getText, getAttribute | BasePage.type, LoginTest.loginFormElements |
| Buttons, text boxes, checkboxes, radio buttons, dropdowns | Register, admin and drives forms (no radio buttons in the app) |
| Dropdowns: Select methods, single vs multi-select | RegisterTest.branchDropdownSelectMethods, PracticeWidgetsTest.multiSelectDropdown |
| Waits: implicit, explicit, fluent | BrowserCommandsTest, WaitUtils |
| Alerts, frames, windows | ApplyWithdrawTest (confirm), PracticeWidgetsTest (alert, prompt, nested frames), DrivesTest (iframe, new window, new tab) |
| Actions: mouse and keyboard, drag and drop | DrivesTest hover, LoginTest keyboard, PracticeWidgetsTest drag/double/right click/SHIFT |
| JavaScriptExecutor: scroll, JS click, hidden elements | JsUtils, DrivesTest.tc12 / jsClickOnHiddenQuickLink, AdminPage date |
| Web tables: static and dynamic, rows and columns | DrivesPage, PracticeWidgetsTest.staticTableTraversal |
| TestNG annotations | @Test, @BeforeMethod, @AfterMethod, @BeforeClass, @AfterClass across the tests |
| Assertions: hard and soft | Assert everywhere, SoftAssert in tc09 |
| Priority, invocationCount, dependsOnMethods, groups | LoginTest, ApplyWithdrawTest, groups smoke/regression/db/security/widgets/ai |
| DataProvider, XML parameters | LoginTest (CSV), DrivesTest.tc05, RegisterTest/AdminTest `@Parameters` |
| Parallel execution | testng-parallel.xml (classes), testng-crossbrowser.xml (tests), ThreadLocal driver |
| Reporting: default and custom | target/surefire-reports, CustomReporter, `Reporter.log` |
| Framework design, POM, PageFactory | pages/, base/, utils/ |
| Maven integration | surefire plugin, `-Dsuite`, `-Dbrowser`, `-Dheadless` |
| Logging (Log4j) | log4j2.xml, logs/automation.log, logger in every class |
| Screenshots and failure handling, listeners | TestListener, SuiteListener, RetryAnalyzer, ScreenshotUtil |
| Cross-browser | DriverFactory, testng-crossbrowser.xml |
| AI integration | SelfHealingLocator (self-healing + learned locators), WaitUtils.waitForStableRowCount (intelligent wait), FailureAnalyzer (failure classification in the reports). These are rule-based, not a trained model. AI-assisted test generation and test optimization are not implemented. |

### Why the UI tests need the DB password
The test plan asks to verify results directly in MySQL (TC01 user row, TC04 row count, TC06/TC07 application row, TC10 new drive, TC11 status, session rows). The tests open a JDBC connection for that, and also use it to put data back before a re-run (TC06 deletes its old application, TC11 resets the status). The password is in `ui-tests/.env.local` (or `.env.deployed`), which git ignores.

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
