# DebugDeck

An in-app network inspector for Android. DebugDeck captures every request/response your app
makes through OkHttp and gives you a Jetpack Compose UI — right inside your app — to search,
filter, and inspect them: headers, bodies with syntax-highlighted JSON, timing, status, cURL
export, and share.

Ships as two artifacts with an identical public API:

| Artifact | Use in | What it does |
|---|---|---|
| `debugdeck` | debug builds | Full implementation — captures traffic into a local Room database and renders the inspector UI |
| `debugdeck-no-op` | release builds | Same API, does nothing — no storage, no UI, negligible footprint |

Swapping between them is a one-line `implementation` change, so none of DebugDeck's code or
dependencies ever ship to production.

---

## Install

```kotlin
dependencies {
    debugImplementation("com.mkglobals.app:debugdeck:0.1.0-alpha01")
    releaseImplementation("com.mkglobals.app:debugdeck-no-op:0.1.0-alpha01")
}
```

Minimum SDK 24.

## Setup

**1. Initialize once**, typically in `Application.onCreate()`:

```kotlin
class SampleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DebugDeck.init(this) {
            enableNetwork = true
            shakeToOpen = true
            maxTransactions = 200
            redactHeaders = listOf("Authorization", "Cookie")
            notificationEnabled = true
        }
    }
}
```

**2. Attach the interceptor** to any `OkHttpClient` you want inspected:

```kotlin
val client = OkHttpClient.Builder()
    .addInterceptor(authInterceptor)
    .addInterceptor(DebugDeckInterceptor(context))
    .build()
```

Order matters: application interceptors only see the request as it exists when they run, so add
`DebugDeckInterceptor` *after* any interceptor that adds headers (e.g. auth), or those headers
won't show up in the captured transaction. For an order-independent setup, register it with
`OkHttpClient.Builder.addNetworkInterceptor` instead, which always runs last.

**3. Open the dashboard** however fits your app — a debug menu item, a shake gesture (enabled by
default via `shakeToOpen`), or the persistent notification (`notificationEnabled`):

```kotlin
DebugDeck.launch(context)
```

## Configuration

All options are set through the `DebugDeck.init` DSL:

| Option | Default | Description |
|---|---|---|
| `enableNetwork` | `true` | Turn capture on/off without removing the interceptor |
| `shakeToOpen` | `true` | Open the dashboard on a shake gesture |
| `maxTransactions` | `200` | Oldest transactions are trimmed once this cap is hit |
| `redactHeaders` | `["Authorization"]` | Header names (case-insensitive) masked in the UI by default, with a tap-to-reveal toggle. The real value is still captured — only the on-screen display is masked |
| `notificationEnabled` | `true` | Show a persistent notification with a live transaction count while capturing |
| `maxContentLength` | `250_000` | Max bytes of a request/response body read into memory and stored |

## What you get

- **Dashboard** — entry point showing capture status and a live transaction count.
- **Network Inspector** — searchable, filterable transaction list (by HTTP method and status
  family), each row showing method, status, path, duration, and size at a glance.
- **Transaction detail** — Overview (timing/connection/size), Request, and Response tabs, with:
  - Syntax-highlighted, selectable JSON body viewer
  - Header redaction with tap-to-reveal
  - Copy as cURL
  - Share as text or as a file

## License

```
Copyright 2026 MK Global Tech Ventures

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

See [LICENSE](LICENSE) for the full text.
