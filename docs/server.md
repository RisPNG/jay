# Jay server

The server keeps the group side of Jay in sync: identities, memberships, shared alarms and timers, delivery records, and alarm responses. Django REST Framework handles JSON requests and the Django ORM owns PostgreSQL state. Channels handles authenticated live streams. A separate worker handles alarm deadlines, push delivery and audio verification.

It also tracks when each member is expected to answer an alarm. If no dismissal or snooze arrives before the ringing deadline, the server records an ignored outcome, including when the device is offline. With **Answer as one**, a member's dismissal or missed response resolves the group's corresponding occurrences, while a snooze moves every member's next ring and response deadline to the same time. Devices using the same imported profile are one member and always answer together.

While Jay is open, authenticated server-sent events tell it when something changes. Firebase and periodic synchronization help it catch up in the background. Hold to ring also uses Firebase to wake updated apps in the background; a fresh live lease starts the sound and an informational notification, and release or lease expiry clears both.

## Local development

Run `mise install` in the repository root to install the versions in [mise.toml](../mise.toml). With mise active, run the commands directly. If `python` still selects a system installation, use `mise exec -- python -m venv .venv` when creating the environment.

The checked-in locks target Linux x86-64 and Python 3.11.14. Other self-host platforms require matching verified dependency artifacts. For local development, a virtual environment keeps the server dependencies together. From the `server/` directory:

```sh
python -m venv .venv
.venv/bin/python -m pip install --require-hashes -r requirements-test.lock
.venv/bin/python -m pip install --no-deps -e .
```

The API and migrations use `DATABASE_URL` to find PostgreSQL. With a local database available, the setup looks like this:

```sh
export DATABASE_URL='postgresql://jay:jay@127.0.0.1:5432/jay'
export SECRET_KEY='a-development-only-secret'
.venv/bin/python manage.py migrate --noinput
.venv/bin/uvicorn jay_server.asgi:application --reload
```

Run `.venv/bin/python manage.py run_worker` in another terminal. The web process does not run background jobs. `.env` loading is opt-in: set `LOAD_ENV_FILE=true` to read `server/.env`; exported variables take precedence. The example file lists configuration without credentials.

If you would rather start the API and a separate development database together, run this from the repository root:

```sh
docker compose -f server/compose.yaml up --build
```

Set `SECRET_KEY` before starting Compose. Its migration service completes before web and worker start. For an initial installation, use an empty PostgreSQL database and apply its schema with `manage.py migrate`.

The Android emulator can reach this API at `http://10.0.2.2:8000`. Use a debug build for local HTTP testing; release builds require HTTPS.

## Configuration

| Variable | Purpose |
| --- | --- |
| `DATABASE_URL` | PostgreSQL connection URL used by the API and migrations |
| `PUBLIC_URL` | Canonical public API base URL used in invitations and group-ring wakeups; must match the server address configured in the app |
| `INVITE_LIFETIME_HOURS` | Default lifetime of a reusable invitation, 24 hours |
| `SECRET_KEY` | Required signing secret, identical on web and worker replicas |
| `ALLOWED_HOSTS` | Comma-separated public hostnames; include the Render hostname and custom domain |
| `TRUST_PROXY` | Trust the HTTPS forwarding header only when requests pass through a trusted proxy |
| `DATABASE_POOL_SIZE` | Maximum pooled connections per process; size against the database connection budget |
| `IDENTITY_INACTIVITY_TIMEOUT_DAYS` | Removes identities unseen for this many days together with the groups they solely lead, defaulting to 120; profiles with operator-granted sound access are retained; 0 disables the sweep |
| `SHARED_SOUND_ACCESS` | Shared-sound upload policy: `play` (default) requires a verified paid installation or an operator grant for the current profile; `everyone` grants access to every authenticated device, subject to group edit permissions |
| `B2_S3_ENDPOINT` | Backblaze B2 S3-compatible endpoint |
| `B2_BUCKET_NAME` | Private B2 bucket that stores normalised shared sounds |
| `B2_APPLICATION_KEY_ID` | B2 application key ID scoped to the sound bucket |
| `B2_APPLICATION_KEY` | B2 application key secret scoped to the sound bucket |

The variables below are currently relevant to the official jay.poppybit.com deployment. You can self-host without Firebase or Google Play credentials. Without Firebase, Jay still synchronises on launch, on manual refresh, after local group operations, and periodically in the background. Google Play credentials are used only when `SHARED_SOUND_ACCESS` is `play`; an `everyone` server does not use them:

| Variable | Purpose |
| --- | --- |
| `ANDROID_APP_LINKS` | JSON object mapping Android package names to lists of SHA-256 signing certificate fingerprints; defaults to `{}` |
| `FIREBASE_CREDENTIALS_JSON` | Optional Firebase service-account JSON for immediate synchronization pushes and background group-ring wakeups |
| `GOOGLE_PLAY_CREDENTIALS_JSON` | Optional Play Integrity service-account JSON for paid-app entitlement verification |
| `PLAY_ENTITLEMENT_LIFETIME_HOURS` | Lifetime of a verified Play entitlement, defaulting to 48 hours |

## Shared sounds on your own server

If you are hosting Jay yourself and want everyone on your server to use shared sounds, set:

```env
SHARED_SOUND_ACCESS=everyone
```

With the included Compose file, run this from the repository root:

```sh
SHARED_SOUND_ACCESS=everyone docker compose -f server/compose.yaml up --build -d
```

This allows new sound uploads without a Play purchase, including from GitHub and debug builds. Any group member can receive and play sounds already uploaded to their group, and the API permits selecting an existing group sound. The app learns what is available during synchronization, and access on an `everyone` server does not expire or need Play verification.

You still decide who can edit each group, and you still provide the storage. The access setting makes shared sounds available without Play verification, it does not supply somewhere to store the audio. Google Play credentials are not needed for `everyone` mode.

### Storage for shared sounds

The included Docker Compose setup earlier runs web, worker, migrations and PostgreSQL, but audio storage is setup separately. Shared sounds need a private storage bucket and credentials. The project uses Backblaze B2 through its S3-compatible API, so that is the setup this guide covers. Other S3-compatible storage may work too, but it has not been tested or covered.

Once the storage and application key are set up, these variables connect the Jay API server to the bucket:

| Variable | What to provide |
| --- | --- |
| `B2_S3_ENDPOINT` | Your bucket's S3-compatible endpoint. |
| `B2_BUCKET_NAME` | The private bucket's name. |
| `B2_APPLICATION_KEY_ID` | The ID of an application key scoped to that bucket. |
| `B2_APPLICATION_KEY` | The corresponding secret key, kept on the server. |

The key needs to support uploading, reading, and deleting sound objects. Android uploads and downloads directly through temporary signed URLs, so the storage endpoint must be reachable by both the server and members' devices. The bucket itself stays private.

For example, you can run the Jay API on your own machine and keep the audio in your B2 bucket. You cover the API hosting and storage costs; users on that server do not need Play access when its policy is `everyone`. Setting `everyone` without configuring storage still leaves uploads unavailable.

## Shared links

Shared links currently use the hard-coded domain `jay.poppybit.com`, even when you change the API address in the app. For the distributed app to verify links, Android needs to retrieve `https://jay.poppybit.com/.well-known/assetlinks.json` directly over HTTPS, without authentication or redirects.

For a self-hosted server, there is no extra link setup. Invitations will still use `jay.poppybit.com` but carry your server's address in the `server` parameter, so they open the app and connect back to your server. Hosting the verification file is part of operating the official domain and publishing the distributed app.

I intend to make this configurable and will add a guide when that is available.

## Tests

After installing the test dependencies, run the server tests from the repository root. The runner uses the PostgreSQL version in [mise.toml](../mise.toml).

```sh
bash server/test.sh
```

The runner creates a temporary PostgreSQL cluster on a private Unix socket, applies all migrations, and removes the cluster when the tests finish. It disables `.env` loading and explicitly isolates all database and provider settings. Tests never use your development database or service credentials. CI uses the same runner.

Pass pytest arguments to run a smaller selection:

```sh
bash server/test.sh -q tests/test_django_api.py
```


## API

`/docs` serves the pinned, self-hosted Scalar reference; `/openapi.json` is generated from DRF serializers. Authentication uses `Authorization: Bearer …` and `X-Jay-Identity-ID`. Every mutation except registration requires a UUID `Idempotency-Key`. Group-scoped changes carry the current `membership_id`, including DELETE bodies. Group creation supplies both its UUID and the creator membership UUID. Configuration writes include a timezone-aware `saved_at`; greater `(saved_at, operation UUID)` wins. Deletes remain terminal.

`GET /v1/sync` returns the identity scope. Membership entries identify group scopes at `GET /v1/groups/{id}/sync`. Treat cursors as opaque strings and stage incomplete snapshots. Alarm delivery acknowledgement follows successful local scheduling and is independent of sound readiness. An audio upload is defined once, uploaded to staging using a renewable signed URL, completed with HTTP 202 and verified by the worker before downloads become available.

The [architecture guide](architecture.md) describes ordering, synchronization and worker boundaries. The checked-in [API schema](openapi.json) is validated against the generated schema by the test runner.

## Profile deletion

The app's **Reset identity** action retires the current profile. For a deletion request received outside the app, verify ownership first, then run `.venv/bin/python manage.py delete_profile IDENTITY_ID` from `server/`. Both paths disable profile access and queue the same membership cleanup.

Groups where the profile is the only leader are deleted with their shared alarms, timers and sounds, even if other members remain. Groups with another leader keep their shared content. After the 30-day retention period and membership cleanup, the worker removes profile details and personal history and clears author references on retained content. A minimal retired-profile record prevents old credentials from recreating it.

## Deployment

Run the web process and background worker from the same application version, with the same database, signing secret and provider settings. Use HTTPS, set `DEBUG=false`, configure `ALLOWED_HOSTS`, and enable `TRUST_PROXY` only behind a trusted proxy. PostgreSQL must provide a direct or session-pooled connection for the live listener's `LISTEN` subscription.

From `server/`, install the runtime dependencies and apply migrations once before starting the application processes:

```sh
.venv/bin/python -m pip install --require-hashes -r requirements.lock
.venv/bin/python -m pip install --no-deps .
.venv/bin/python manage.py migrate --noinput
```

Run these as separate supervised processes, adjusting the bind address and port for your environment:

```sh
.venv/bin/uvicorn jay_server.asgi:application --host 0.0.0.0 --port 8000
.venv/bin/python manage.py run_worker
```

For background group ringing, apply migration `0015` before starting the updated web and worker processes, then publish the updated app. Existing 1.2.5 and 1.2.6 apps keep their available group features. Background-ring support is registered per push token, so updating one device does not send unsupported ring wakeups to older devices using the same profile. Set `PUBLIC_URL` to the API address configured in the app; Firebase credentials and a running worker are required for background wakeups.

Use `/health/live` for web liveness, `/health/ready` for database and schema readiness, and `manage.py check_worker` for worker progress and failures. Stop processes gracefully, keep database backups, and test restoration. Rolling deployments require schema compatibility between overlapping versions.

For hourly shared alarms, apply migrations and finish replacing both web and worker processes before publishing an hourly-capable app or creating an hourly alarm. Older backend workers cannot process the new recurrence unit. After hourly alarms exist, rolling back to a backend that does not support them requires first removing or converting those schedules. The database migration retains the existing calendar cycle fields for deployment overlap.

The API advertises `hourly_alarm_recurrence=true`. A profile becomes eligible for hourly shared alarms when it uses an app advertising `X-Jay-Protocol: 3`; any existing hourly schedules then become available to it. This enrollment persists so an older device using the same profile does not cancel its updated device's schedules. Profiles that have never used a compatible app are excluded from hourly scheduling and missed-response penalties. Older apps continue to synchronize normal alarms and receive no unsupported hourly recurrence values.

Jay 1.2.4 and 1.2.5 can use the same groups without a compatibility setting. The API advertises `advanced_group_timing=true`, enabling shared repeats, missed-alarm restarts, and per-item ringing timeouts in 1.2.5 after its next synchronization. Legacy requests remain accepted, and edits that omit the new fields retain the stored policy. Existing alarm deadlines remain unchanged during migration. Older devices use their global ringing limits, do not schedule later timer repeats, and cannot restart missed alarms offline, so those features can differ between versions. Early legacy timeout reports cannot end a longer alarm policy or bypass its automatic restart.

Answer as one removes a completed one-shot timer, or the final repeat, for every member so older devices stop too. Intermediate repeat answers retain the series; 1.2.4 does not interpret those occurrence answers. A legacy dismissal can answer the first repeat it received, but cancelling a repeating series requires 1.2.5. Its cancellation request includes the observed `run_id`, protecting a newer run from a delayed cancellation. Older queued requests retain their original meaning after an app upgrade.

After updating a worker affected by the shared-sound verification `NotSupportedError`, run `.venv/bin/python manage.py retry_sound_verifications` once. Run it after every worker is updated and older workers have stopped: the command requeues failed verification jobs for sounds still awaiting verification with a fresh retry window.

## Performance

Size web and worker processes from measured traffic and resource use. Account for all process pools, live-listener connections and deployment overlap when setting the database connection budget. Long-lived streams and group fan-out affect capacity beyond ordinary request rates.

Load-test representative group sizes, concurrent connections, shared edits, deadline bursts and offline reconnections in an isolated environment. Measure response and synchronization latency, errors, worker backlog, CPU, memory and database connections, including recovery after failures. Check audio transfer and playback separately on real devices: metadata scheduling must proceed while audio is pending, with the default ringtone available when needed. Passing local tests alone does not establish production capacity.

## Production app links

For the official deployment, copy the complete contents of [`android-app-links.json`](../server/android-app-links.json) into `ANDROID_APP_LINKS` and redeploy. These are public production certificate fingerprints for Play and directly distributed APKs.

Set `ANDROID_APP_LINKS` to a JSON object containing both `com.rispng.jay` and `com.rispng.jay.lite`, with each package's Play app-signing SHA-256 certificate fingerprints. Include the production APK signing certificate too when distributing APKs outside Play. The upload certificate alone does not verify a Play-signed installation. Debug and unrelated packages are never published in the association response. After deployment, verify `https://jay.poppybit.com/.well-known/assetlinks.json` and reinstall or reverify each release edition on a device.

Only release manifests register `/join` and `/profile`. If Android selects Lite while Full is installed, Lite forwards the original link to Full. If link verification is disabled or the browser handles the URL, a page offers explicit Full and Lite buttons. The browser hands profile fragments directly to the selected app as an intent extra; they are not sent to the server or Play Store. The selected edition's store page is the fallback when it is absent.
