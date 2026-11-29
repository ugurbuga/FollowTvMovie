# AI Agent Instructions & Repository Guidelines

All AI assistants, LLMs, and agents working on the **FollowTvMovie** repository must strictly follow the rules below:

---

## 📦 Shared Version Catalog (`libs.versions.toml`) Rules
1. **Central Master Catalog (`~/shared-libs/libs.versions.toml`)**: The file `~/shared-libs/libs.versions.toml` (located at `System.getProperty("user.home") + "/shared-libs/libs.versions.toml"`) is the single, common master version catalog across ALL user projects.
2. **Adding/Modifying Dependencies**: Whenever you add a new library dependency or update a library version for this project, you MUST modify the central master catalog file at `~/shared-libs/libs.versions.toml`.
3. **Pre-Sync Overwrite**: Every time a Gradle sync or build is initiated, `settings.gradle.kts` automatically copies `~/shared-libs/libs.versions.toml` into the project's local `gradle/libs.versions.toml` before dependency resolution executes. Do NOT make standalone changes to `gradle/libs.versions.toml` without updating the central file.

---

## 🔍 Mandatory Pre-Task File Inspection
Before starting any new task, answering architectural questions, or making code modifications:
1. **Read [PROJECT_OVERVIEW.md](file:///Users/ugurbuga/AndroidStudioProjects/FollowTvMovie/docs/PROJECT_OVERVIEW.md)**: This is the single source of truth for current project architecture, module structure, dependencies, and completed features.
2. **Consult [FOLLOW_TV_MOVIE_OLD_ANALYSIS.md](file:///Users/ugurbuga/AndroidStudioProjects/FollowTvMovie/docs/FOLLOW_TV_MOVIE_OLD_ANALYSIS.md)**: Use this document as the reference guide when migrating legacy Android features or checking original design/API specifications.
3. **Check Active Plan File:** Check if there is an active plan file in `docs/` (e.g. `docs/UI_AND_FEATURE_IMPROVEMENTS_PLAN.md` or similar). If a plan file exists and has uncompleted steps, continue execution from the first uncompleted step. If new user requirements arrive, append them to the existing plan file.

---

## 📝 Mandatory Documentation Maintenance & Planning Workflow
Whenever you receive a request, add a feature, refactor code, or update UI:
1. **Plan File First:** Always create or update a detailed step-by-step plan file under `docs/` BEFORE making any code changes.
2. **Sequential Step Execution & [TAMAMLANDI] Tracking:** Execute each step ONE BY ONE. Immediately after completing each step, update the plan document by appending `[TAMAMLANDI]` to that step's heading. Do NOT wait for all steps to finish before updating the plan file.
3. **Completed Plans Cleanup:** Only when ALL steps in the plan file are executed, tested, verified, and marked as `[TAMAMLANDI]`, delete the plan file from `docs/` to keep the workspace clean.
4. **Update [PROJECT_OVERVIEW.md](file:///Users/ugurbuga/AndroidStudioProjects/FollowTvMovie/docs/PROJECT_OVERVIEW.md):** Every code change and architecture modification MUST be recorded in `docs/PROJECT_OVERVIEW.md` immediately to ensure complete state transfer across different AI models and sessions.

---

## 🛠️ Architecture & Code Standards
* **Clean Architecture:** Keep business logic in `:core:domain`, network/data in `:core:data`, UI themes/components in `:core:designsystem`, feature screens in `:feature:*`, and navigation/DI in `:shared`.
* **Design Philosophy & Consistency:** Strictly adhere to the Design Philosophy defined in [PROJECT_OVERVIEW.md](file:///Users/ugurbuga/AndroidStudioProjects/FollowTvMovie/docs/PROJECT_OVERVIEW.md). Never create inconsistent, one-off UI patterns or custom tab bars. Always reuse and extend shared components from `:core:designsystem` (e.g. `FollowTvTabBar`, `PosterCard`, `FollowTvBackButton`).
* **String Resources:** Never hardcode UI strings. Store default English strings in `composeResources/values/strings.xml` and Turkish translations in `composeResources/values-tr/strings.xml`, accessing via `Res.string.*`.
* **Previews:** Her eklenen screen ve component için Light ve Dark mode preview'ları eksiksiz eklenmelidir (Always provide both Light Mode and Dark Mode `@Preview`s for every Compose screen and reusable component).
