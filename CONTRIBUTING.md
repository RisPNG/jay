# Contributing to Jay

Jay builds directly on Clock You's source, and a lot of what makes it useful comes from the work already done there, mainly the base clock features. I keep this structure mainly because I want to contribute back to the projects I build on whenever I can. Jay benefits directly from Clock You, and I do not want generally useful improvements to become trapped in the fork just because I happened to need them here first.

Keeping `main` as Clock You, `main-canary` as Clock You plus contributions still waiting upstream, and `jay` as the social extension makes that relationship explicit. It preserves the original upstream history, gives suitable changes a clear route back, and keeps my additions distinguishable from the work Jay was built on.

## Where things belong

Jay uses Clock You's alarm services, Room database, activities, and Android manifest components directly. This is possible because the extension happens in the source code. A runtime plugin would not be able to safely share all of that by injecting features into another APK.

The social code lives together so that someone reading the project can understand what Jay adds:

- `server/` contains the complete Jay server and PostgreSQL protocol.
- `app/src/main/java/com/bnyro/clock/social/` contains social storage, networking, synchronization, workers, and group UI.
- `device_alias_words.json` contains the generated device-name vocabulary.
- `SocialDatabase` keeps group and remote-revision state separate from Clock You's database.
- `SharedAlarmLink` connects remote alarms to unchanged Clock You `Alarm` rows.

Some Jay's social features have to be built on top of the clock core implementation itself. Changes to Clock You-owned files for those features commonly stay within these integration points, but not limited to:

- application startup and dependency construction.
- the home navigation list.
- the alarm list's group labels, editing permissions, and source filter.
- the alarm editor's group selector.
- alarm create, edit, and delete dispatch.
- shared-alarm time-zone resolution during scheduling.
- ringing, snooze, and early-dismiss actions.
- the timer's start dispatch, including the group a group timer is started for.
- timer add-time, reset, and stop dispatch, and the ringing timer's answer actions.
- the timer list's group labels and action permissions.
- the saved-timer sheet's group template field.
- settings, launcher branding, dependencies, resources, and manifest declarations.

The existing clock behaviour is the foundation for these connections. For example, a shared alarm uses Clock You's alarm scheduling too. Maintaining a second scheduler just for groups would mean fixing the same problems in two places, and the two could eventually behave differently.

For changes that are useful to Clock You on its own, the starting point is a focused contribution branch from `main`, with the work submitted upstream. This includes alarms, clocks, timers, the stopwatch, settings, onboarding, notifications, and pickers. Social groups, shared alarms, membership, synchronization, social notifications, entitlements, and the server are developed directly on `jay`.

The [architecture guide](docs/architecture.md) describes the social protocol, persistence and worker boundaries. [Server deployment](docs/server.md#deployment) and [performance guidance](docs/server.md#performance) cover operations and release acceptance.

## Android editions

The `full` and `lite` product flavors share the clock, social and audio implementation. `fullRelease` uses `com.rispng.jay`; `liteRelease` uses `com.rispng.jay.lite`. Both editions display Jay as the launcher name. `fullDebug` retains `com.rispng.jay.debug`. There is no Lite debug variant.

On `jay`, build with `./gradlew assembleFullDebug assembleFullRelease assembleLiteRelease bundleFullRelease bundleLiteRelease`. Run the JVM suite with `./gradlew testFullDebugUnitTest testFullReleaseUnitTest testLiteReleaseUnitTest`. The release tests cover edition-specific access behaviour. Stable release automation publishes both editions' APKs and app bundles, plus the full debug APK. Prereleases publish all three APKs without app bundles.

Use the Java runtime in [mise.toml](mise.toml) for these checks. If the shell selects a system installation of Java, prefix the Gradle command with `mise exec --`. Android 16 notification tests require Java 21, and the build workflows use the same mise configuration.

Firebase is initialized from Gradle properties. The editions share `jayFirebaseProjectId` and `jayFirebaseApiKey`; their Android application IDs use `jayFirebaseReleaseApplicationId`, `jayFirebaseLiteApplicationId` and `jayFirebaseDebugApplicationId`. Register each package in the Firebase project. Release automation reads the Lite ID from `FIREBASE_LITE_APPLICATION_ID`. Each production package has its own Play listing and must be included in the hosted app-link configuration with its Play signing certificate when verified links are enabled.

See [shared sounds and Play access](docs/entitlements.md) for installation purchase verification and profile operator overrides.

## Building shared audio

The Android build uses NDK 29.0.14206865 and CMake 3.31.6, pinned in `app/build.gradle.kts`. Install these through Android SDK Manager before building, or allow Android Gradle Plugin to install them after accepting the SDK licenses. CMake fetches the official libFLAC 1.5.0 source archive and verifies its pinned SHA-256. Initial native configuration requires network access; subsequent builds reuse the source in the build cache.

`app/src/main/cpp/social/flac_encoder.c` implements the shared-audio encoder using libFLAC. It builds for armeabi-v7a, arm64-v8a, x86 and x86_64, retaining API 24 support. The library is statically linked into `libjay_audio.so`; command-line programs, C++ bindings, Ogg support and background encoding threads are disabled. The Xiph BSD license is included in the APK at `assets/licenses/libFLAC.txt`. Keep its version, source hash and license synchronized when updating the library.

## How the branches fit together

There are three long-lived branches, with merges flowing in one direction: `main` -> `main-canary` -> `jay`. Contribution branches join that flow while their work is waiting upstream.

```mermaid
flowchart LR
    upstream[Clock You] --> main
    main --> canary[main-canary]
    main --> contributions[Active contribution branches]
    contributions -->|while pending upstream| canary
    canary --> jay
```

| Branch | What it is for |
| --- | --- |
| `main` | The clean Clock You base, with its exact upstream history, original commit messages, and commit hashes. |
| Contribution branches | Clock You improvements in one specific area, intended for upstream. Each starts from `main` and receives base updates from there. |
| `main-canary` | Clock You together with every active contribution still waiting upstream. It contains no social code and publishes nothing. |
| `jay` | The social extension on top of `main-canary`, with the integration points described above. All prereleases and stable releases come from here. |

Each contribution branch delivers one complete change within one application area. Changes may span files within that area. Give each change one owning branch. When a contribution needs another pending change, record the prerequisite and submission order, then review the dependent PR against its intended base to make sure it introduces only its own work.

Contribution branches and `main-canary` use Clock You's build, dependency, and CI configuration as it appears on `main`. Keep `mise.toml` and other mise configuration, personal development scripts and editor settings, and other Jay-specific tooling on `jay`.

Contributions may edit tests already present on Clock You's `main` when the change requires it. Keep new test cases, test files, and fixtures on `jay`, including regression coverage for Clock You features. The same rule applies to `main-canary`.

An `upstream` remote points to Clock You. Preserving its history in `main` means we can compare and update the base without creating another copy of the same commits. `main` always feeds into `main-canary`, even when there are no pending contributions, and every active contribution branch is merged into `main-canary` while it waits upstream.

Fixes follow the same arrangement. A Clock You defect is fixed on its contribution branch, then brought into `main-canary` and `jay`. A social defect is fixed directly on `jay`. This keeps the fix with the work it belongs to, so an upstream contribution includes its own corrections.

Pushing to `jay` publishes a prerelease when the head commit message begins with `dev release `, or a stable release when it begins with `Release `. Other messages publish neither. The [release guide](docs/releases.md) explains the version rules and cleanup of previous releases, so check the head message before a push.

## Bringing in upstream changes

An upstream update involves the contribution branches as well as the three long-lived branches. Keeping them current means the work we send back to Clock You is based on what Clock You actually has now.

### Before starting any implementation...

A good starting point is fetching `origin` with pruning and fetching `upstream`, then reviewing the upstream changes alongside the local branches, their remote counterparts, and any linked worktrees. Uncommitted work needs to be preserved throughout the update. Looking at all of this first helps avoid overlooking a contribution just because it is checked out somewhere else.

The upstream main branch is merged into `main` without squashing, preserving the original history. If `origin/main` already has the update, it can be used after checking that it matches `upstream/main`.

### Reviewing incoming Clock You changes

Before carrying the updated `main` into contribution branches or `main-canary`, review every newly imported Clock You commit and the resulting code against the applicable standards in `AGENTS.md` and the surrounding implementation. Check features, fixes, and refactors for behavior and interactions with active contributions. Report any concrete deviation to me with the upstream commit, affected code, relevant standard, practical effect, and recommended correction; say when the review finds no actionable issues.

For a Clock You-owned issue worth correcting upstream, consider a contribution branch for its specific area from the updated `main`; use separate branches when the review finds issues in different areas. Keep `main` identical to upstream, verify each correction on its branch, and bring the branches into `main-canary` and then `jay` with the other pending contributions. State dependencies and overlapping changes when a correction relates to another contribution. Review the integrated behavior again during final verification.

### Keeping contributions current

The next part is identifying which contributions are still pending. When Clock You accepts a contribution, its accepted implementation becomes the one we use, including any changes made during upstream review. Once that implementation is in `main`, the old contribution branch no longer needs updates or further merges into `main-canary`.

Every contribution that is still active receives the updated `main`, including those checked out in linked worktrees. Conflicts are resolved on the contribution branch so its pending changes work alongside the accepted upstream implementation. Base updates come from `main`; bringing in `main-canary` or `jay` would also bring unrelated contributions or social code into the upstream work.

From there, the updated `main` is merged into `main-canary`, followed by every active contribution branch. Finally, `main-canary` is merged into `jay`, where conflict resolution stays within the documented integration points.

### Pending contribution dependencies

| Owner to submit first | Dependent contribution | Scope to check after the prerequisite reaches `main` |
| --- | --- | --- |
| `centered-fab-layout` | `advanced-alarm-menu` | Keep the alarm menu in the dependent PR. The FAB sizing and layout repair belong to the owner. |
| `settings-information` | `alarm-snooze-limit`, `alarm-timeout-and-restart`, and `timer-repetitions-and-timeouts` | Keep the feature-specific explanations with their features. The shared info controls, general settings explanations, and picker previews belong to the owner. |
| `timer-notification-lifecycle` | `timer-repetitions-and-timeouts` | Keep the monotonic countdown and notification lifecycle in the first PR. The dependent PR adds repeat scheduling, per-timer timeouts, and repeat backup progress. |
| `alarm-timeout-and-restart` and `timer-repetitions-and-timeouts` | `ringing-priority` | Keep ring selection and handoff in the dependent PR. The alarm and timer models, settings, and timing policies belong to their respective owners. |

For a contribution with several prerequisites, verify its diff against their combined tree. Once the prerequisites reach `main`, update the contribution from `main` and check the upstream PR diff again.

The alarm recurrence, snooze limit, timeout, and automatic snooze migration contributions each add a different Room migration from the same upstream schema version. Allocate the next migration on the accepted upstream base as each PR is prepared. `alarm-snooze-duration-default` owns the fifteen-minute default for new alarms. `alarm-snooze-limit` owns the cap on the number of snoozes.

### Tidying up finished branches

Local contribution branches can be removed when their tracked branches have been deleted from `origin` and their work is preserved in `main` or `main-canary`, or superseded by an accepted upstream implementation. Linked worktrees and uncommitted changes need a check before removal too.

A missing remote branch on its own does not tell us whether the work is safe to remove. If there is work that has not been preserved, the branch stays, and that outstanding work should be noted in the update. This cleanup and the contribution branch updates are part of keeping the repository current, even if the accepted changes have already reached `main-canary` and `jay`.

### Checking the result and sharing it

Before merging into `main-canary` or pushing, compare each active contribution branch with `main` and every other active contribution. Check patches and behaviour for duplicate changes, including equivalent implementations with different commit hashes. Resolve overlap in the affected contribution branches and repeat the comparison against each intended PR base. Compare `main-canary` with `main` and check that all resulting diffs follow the build, tooling, and test rules above.

Use Clock You's Gradle tasks to verify changed contribution branches and `main-canary`. For an upstream update, run Jay's server tests against PostgreSQL, run its Android unit tests, and compile its debug and release variants.

Device checks cover creation, update, deletion, snooze, early dismissal, reboot rescheduling, invitation links, and server switching. If a check could not be completed, please include that in the update so the next person knows what still needs attention.

Once the update is ready and committing and pushing have been agreed, any remaining conflict resolutions are committed and all updated branches are pushed to `origin/main`, every active contribution branch, `main-canary`, and `jay`. Checking the `jay` head message against the [release rules](docs/releases.md) beforehand makes sure the push publishes the intended kind of build. A final comparison between the local branches and their remote counterparts confirms that the complete update was shared.

For example, if Clock You accepts a timer improvement with some changes, those changes come into `main` first. Any other pending contributions are updated from that base, then everything flows through `main-canary` into `jay`. The old timer contribution stops being merged, and its local branch can be cleaned up once its tracked remote branch is gone and its work is accounted for. Jay gets the accepted implementation, and the remaining contributions stay ready for upstream review.
