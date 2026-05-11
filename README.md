# Calm Tide — Polylex demo app

A small meditation/wellness Android app that demonstrates [Polylex](https://github.com/Polylex/polylex-sdk) end to end:

> **Edit a string. Merge a PR. Every language ships — without an app update.**

This repo is a *consumer* of the Polylex SDK + GitHub Action, not part of either. It's what you'd build for your own app.

## What you'll see in the demo

There are three flows worth recording, in order of impact:

### 1. Merge a PR → strings ship

1. Open a PR that adds (or changes) a few `<string>` entries in `app/src/main/res/values/strings.xml`
2. Merge it
3. The [`translate.yml`](.github/workflows/translate.yml) workflow runs:
   - Polylex extracts the delta against the previously-deployed English bundle
   - Translates only the new/changed keys into every target locale via Gemini
   - Uploads versioned bundles to a Cloudflare R2 bucket and rewrites `manifest.json`
4. Launch the app → switch language → new strings render. No APK update.

Rough wall-clock: ~30–45 seconds from merge to translations live on the CDN.

### 2. Add a new language

Edit `target_locales` in `.github/workflows/translate.yml`:

```diff
- target_locales: hi,ja,fr,es,ar
+ target_locales: hi,ja,fr,es,ar,it
```

Merge. The action sees existing English unchanged but a new locale, so it translates the entire source into Italian and deploys. App picks it up on next launch.

### 3. Correct a translation (coming in v0.3)

Tracked as [OQ-007 in the decision log](https://github.com/Polylex/polylex-sdk/blob/main/POLYLEX_DECISIONS.md). Design: a `workflow_dispatch`-able patch step that re-deploys with one corrected key without re-translating from English. Not in v0.2.

## Build & run locally

The Polylex SDK isn't published to Maven Central yet, so this app consumes it via Gradle composite build. Clone both repos side-by-side:

```
~/your-workspace/
├── polylex-sdk/           ← clone https://github.com/Polylex/polylex-sdk
└── polylex-demo-app/      ← this repo
```

Then:

```bash
./gradlew :app:installDebug
```

Override the SDK path via `-Ppolylex.sdk.path=/abs/path/to/polylex-sdk` if you don't want them side-by-side.

The app fetches translations from the live demo R2 bucket by default. Override at install time:

```bash
./gradlew :app:installDebug \
  -Ppolylex.manifestUrl=https://your-cdn.example.com/manifest.json
```

## How the SDK is integrated

Two touchpoints, both visible in the source. Nothing else in the codebase changes.

**1. `Polylex.initialize(...)` in the Application class** — [`CalmTideApplication.kt`](app/src/main/kotlin/dev/calmtide/CalmTideApplication.kt):

```kotlin
class CalmTideApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Polylex.initialize(
            config = PolylexConfig(
                manifestUrl = BuildConfig.POLYLEX_MANIFEST_URL,
                enableLogging = BuildConfig.DEBUG,
            ),
            context = applicationContext,
        )
    }
}
```

**2. `attachBaseContext(...)` wrapper in the Activity** — [`MainActivity.kt`](app/src/main/kotlin/dev/calmtide/MainActivity.kt):

```kotlin
override fun attachBaseContext(newBase: Context) {
    super.attachBaseContext(PolylexContextWrapper.wrap(newBase))
}
```

That's the full client-side integration. Every existing `stringResource(R.string.X)` and `getString(R.string.X)` now resolves through Polylex's in-memory cache first, falling back to the bundled `strings.xml` on any miss.

## Repo layout

```
polylex-demo-app/
├── .github/workflows/
│   └── translate.yml                          ← the magic — runs polylex-action on PR merge
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── kotlin/dev/calmtide/
│       │   ├── CalmTideApplication.kt          ← Polylex.initialize
│       │   ├── MainActivity.kt                 ← PolylexContextWrapper.wrap
│       │   ├── HomeScreen.kt
│       │   └── HomeViewModel.kt
│       └── res/values/
│           ├── strings.xml                     ← the source of truth; edit this to trigger the demo
│           └── themes.xml
├── gradle/
├── settings.gradle.kts
├── build.gradle.kts
└── README.md
```

## Required GitHub secrets (for the workflow)

If you fork this and want to deploy to your own bucket, set these on your repo:

- `GEMINI_API_KEY` — from [Google AI Studio](https://aistudio.google.com/apikey)
- `AWS_ACCESS_KEY_ID` + `AWS_SECRET_ACCESS_KEY` — for the S3-compatible bucket
- `S3_ENDPOINT` — required for Cloudflare R2 (the `https://<accountid>.r2.cloudflarestorage.com` URL); omit the secret entirely for AWS S3

See [polylex-action's Cloudflare R2 setup guide](https://github.com/Polylex/polylex-action/blob/main/docs/setup/cloudflare-r2.md) for a step-by-step walkthrough of provisioning a bucket.

## License

[Apache License 2.0](LICENSE).
