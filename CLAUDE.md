# CLAUDE.md — qa-java-cucumber-spring-boot

## Project Identity

Spring Boot 4.1 + Playwright Java 1.65 + Cucumber 8 + TestNG 7 test automation framework.  
Java 21. Custom "kelvin" framework layer in `src/main/java/com/qa/kelvin/`.

## Build & Test Commands

```bash
mvn test                                      # full Cucumber BDD suite
mvn test -Dcucumber.filter.tags="@bing"     # search tests only
mvn test -Dcucumber.filter.tags="@visa"       # visa form tests only
mvn test -Dspring.profiles.active=remote      # remote Playwright browser
mvn test -Dbrowser.headless=false              # watch the tests locally
mvn test-compile                              # compile only, no browser opened
```

Playwright browsers are installed automatically by `maven-antrun-plugin` during `process-test-resources`.

## Architecture Rules

### Never break these invariants:
- **One Playwright per thread.** `Playwright`, `Browser`, `BrowserContext`, and `Page` are all `@ThreadScopeBean` (scope name: `"browserscope"`). The BrowserScope class is in `com.qa.kelvin.scope`.
- **Cleanup after every scenario.** `CucumberHooks.cleanupBrowser()` in `com.qa.bdd` must close BrowserContext → Browser → Playwright and call `scope.clearCurrentThread()` after each scenario. Without this the browser stays open forever.
- **Parallel runner uses 2 threads.** `CucumberRunner` in `com.qa` has `@DataProvider(parallel=true)` with `dataproviderthreadcount=2` in surefire.

### Scope name is lowercase `"browserscope"` (NOT `"browserScope"`).
Any lookup via `getBeanFactory().getRegisteredScope(...)` must use the lowercase form.

### `@ThreadScopeBean` = `@Bean @Scope("browserscope")`.
Do not use `@Scope("thread")` or Spring's built-in `SimpleThreadScope` directly.

### `destroyMethod` is intentionally omitted for Playwright beans.
BrowserScope does not invoke destruction callbacks. Lifecycle is managed by `CucumberHooks`.

## Page Object Conventions

- Page classes: `@Page` (meta-annotation: `@Component + @Scope("browserscope")`)
- Page fragments: `@PageFragment` (same)
- Inject `Page` from Playwright via `@Autowired protected Page page` in `Base`
- `Base.browserContext()` returns the thread-scoped `BrowserContext`
- Multi-window: annotate the page class with `@Window("Title Prefix")` — `WindowAspect` swaps `Base.page` before/after each method call

## Known Issues / Decisions

- Bing search uses `application.url=https://www.bing.com`.
- Bing result count thresholds are selenium (2), java (5), and spring (3).
- **exec:java was replaced by antrun** — `com.microsoft.playwright.CLI.main()` calls `System.exit()`, which killed Maven when run via `exec:java`. Fixed with `maven-antrun-plugin` using `fork="true"`.
- **surefire-testng provider is explicit** — `spring-boot-starter-test` pulls in JUnit 5, causing surefire to auto-select JUnitPlatformProvider. The `surefire-testng` dependency in the plugin forces TestNG.

## Test Naming

The `@bing` scenarios in `search.feature` use `BingSteps` and the page objects in `com.qa.page.bing`. The parallel TestNG suite uses `Bing1Test` and `Bing2Test` from `com.qa.testNG.bingtest`.

Local browsers start headless by default.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Rules:
- For codebase questions, first run `graphify query "<question>"` when graphify-out/graph.json exists. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).

## Browser automation

Use `npx -y -p @playwright/cli@0.1.27 playwright-cli` for browser automation. It runs headless by default and writes artifacts to the ignored `.playwright-cli/` folder. A bare `npx playwright-cli` can fetch a different npm package.
