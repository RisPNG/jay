<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="104" height="104" alt="Jay app icon">
</p>

<h1 align="center">Jay</h1>

<p align="center">
  Set alarms and timers on your Android phone and share them with a group.
</p>

<p align="center">
  <img src="https://img.shields.io/github/license/RisPNG/jay" alt="License badge">
  <img src="https://img.shields.io/github/downloads/RisPNG/jay/total" alt="Downloads badge">
  <img src="https://img.shields.io/github/last-commit/RisPNG/jay" alt="Last commit badge">
  <img src="https://img.shields.io/github/repo-size/RisPNG/jay" alt="Repo size badge">
  <img src="https://img.shields.io/github/stars/RisPNG/jay" alt="Stars badge">
</p>

<p align="center">
  <a href="#what-you-can-do">What you can do</a> ·
  <a href="#download">Download</a> ·
  <a href="#getting-started">Getting started</a> ·
  <a href="#privacy-and-your-data">Privacy and your data</a> ·
  <a href="#self-hosting">Self-hosting</a> ·
  <a href="#contributing">Contributing</a>
</p>

[Download Jay for Android 7.0 or newer](#download). You can use it on your own or [invite someone to a group](#getting-started). Jay creates a profile on your phone. You can choose a name and export the profile to use it on another device.

**No registration. No ads. Self-hostable.**

## What you can do

| Together | On your own |
| --- | --- |
| **Share alarms.** Set the schedule once and synchronize it to your group. | **Keep your daily routine.** Personal alarms, advanced recurrence, world clocks, a stopwatch, and clock widgets come from Clock You. |
| **Start a group countdown.** Hold the timer start button to choose a group, or use a saved group timer. | **Save your usual timers.** Keep a duration, label, sound, vibration pattern, and add-time amount together. |
| **Answer as one.** Let an alarm response apply to the group, or keep responses individual. | **Control timers where you are.** Pause, resume, add time, or reset from the app and notification controls. |
| **See what happened.** Check shared alarm activity, membership changes, and responses. | **Choose how it rings.** Configure full-screen timer alerts, gradual volume increase, vibration, and volume-button actions. |
| **Choose who can edit.** Allow everyone or only group leaders to change shared alarms and timers. | **Use more than one device.** Export and import your profile to continue as the same member. |

Here is how some of that works in practice:

### Share alarms across the world

People in a group might live in different time zones, so Jay lets you choose what a shared alarm actually means:

- **Each person's local time:** a 7:00 AM alarm rings at 7:00 AM wherever each member lives.
- **One group time zone:** schedule a shared moment across time zones, such as a call or study session.

The alarm's recurrence, label, snooze settings, vibration, and sound selection are shared too. Timers work from one common expiry time, so everyone is counting down to the same moment.

### Answering together

With **Answer as one** enabled, dismissing an alarm or leaving it unanswered resolves the corresponding occurrence for the group. Snoozing stops the current ring for everyone and schedules the later ring on every member's device. This is useful when the group wants one response to control the alarm together.

For a group timer, a member with edit permission can dismiss it for everyone when this setting is enabled. Otherwise, dismissing its ring stays local. Adding time, resetting, and cancelling a shared timer always follow the group's edit permissions.

### Shared sounds

You can use each device's default sound, keep it silent, or send a custom sound to the group. Custom files can include video when they have an audio track that your device can decode. Jay prepares the audio and downloads it to the other devices so they can play it locally.

<details>
<summary><strong>A note on shared sounds</strong></summary>

The following only applies to shared items. Personal items are not affected by this.

The Google Play version of Jay is paid, with the only difference being the ability to upload custom sounds for shared alarms and timers.

Keeping Jay's hosted service running does have ongoing costs. The API and PostgreSQL database both need hosting, but those costs are relatively small: the API mainly acts as a middle layer, while the database mostly stores text and metadata.

Audio is the more expensive part. Custom sounds need to be stored as files and delivered to the rest of the group, so shared sound uploads are the one feature tied to Play access.

Receiving and playing shared sounds is still free. Only the person uploading the sound needs the paid version.

The Play version remains a one-time purchase. I see it more as a way to support Jay and help cover the hosted service than as paying for a feature.

Jay can also be fully self-hosted. If you provide your own server and storage, shared sounds can be made available to everyone there without Play access.

That self-hosting option is intentional. Jay should not become unusable just because the official servers stop running someday. The hosted service can disappear without taking the project itself with it.

The [full server guide](docs/server.md) covers the setup, and the [access guide](docs/entitlements.md) explains the checks.

</details>

## Download

<p align="center">
  <a href="https://github.com/RisPNG/jay/releases/latest"><img src="ghbadge.png" width="180" alt="Get it on GitHub"></a>
  <a href="https://play.google.com/store/apps/details?id=com.rispng.jay"><img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" width="180" alt="Get it on Google Play"></a>
</p>

On the [latest GitHub release](https://github.com/RisPNG/jay/releases/latest), open **Assets**. For a regular installation, choose `jay-{version}.apk`. To verify a Google Play purchase for [shared sounds](#shared-sounds), install Jay through Google Play.

| File | When to use it |
|---|---|
| `jay-{version}.apk` | Install the full edition directly on your phone. |
| `jay-lite-{version}.apk` | Install Lite alongside the full edition. Both appear as Jay in the launcher. |
| `jay-{version}-debug.apk` | Troubleshoot an issue using a separate installation. |
| `jay-{version}.aab` or `jay-lite-{version}.aab` | Distribute the full or Lite edition through Google Play. Use an APK to install Jay directly. |

Download the APK, open it on your phone, and allow installation from the app you used to download it if Android asks. Complete Jay's permission setup so Android can schedule alarms, show notifications, and display ringing alerts as intended.

If you want to try work that is still being tested, look for prereleases in [all releases](https://github.com/RisPNG/jay/releases). Otherwise, the latest production APK is the one to get.

## Getting started

1. **Open Jay and optionally change your name.** Your profile is created automatically; no email address or password is needed.
2. **Create a group in the Groups tab.** Invite the people you want to share alarms or timers with. Invite links expire after 24 hours by default and can be used by multiple people until then.
3. **Share an alarm.** Choose the group in the alarm editor and set its schedule. Members receive it through synchronization.
4. **Try a countdown.** Hold the timer start button to choose the group. Save a group timer if you want to use it again.
5. **Choose the group's rules.** Decide who can make changes and whether members answer alarms individually or together.

For example, a household can share a wake-up alarm and let whoever gets up first answer it. A study group can save a timer and reuse it for the next session. You can keep your own alarms and timers alongside those; they do not all have to belong to a group.

### Using another device

Use **Export profile** on your existing device, then open the profile link on the other one. Jay asks before importing because this replaces the receiving device's current identity, along with the groups and shared alarms shown there.

Keep that link private, since anyone with it can use the profile. If you are inviting a friend, send a group invitation instead. Devices using the same profile count as one member, so their shared-alarm responses apply across those devices too.

<details>
<summary><strong>How shared links and offline use work</strong></summary>

Invitations and profile exports use ordinary HTTPS links. A verified installation opens them in Jay. Without the app, the browser redirects to Jay's Google Play listing; that fallback requires the listing to be available to the recipient. If it is unavailable, install the APK from GitHub and reopen the original link. Installation does not automatically redeem an invitation.

Group changes require a connection. Already synchronized alarms use local Android scheduling. Jay receives live updates while open, uses Firebase for prompt background synchronization when configured, and also synchronizes on launch, after local operations, on manual refresh, and periodically in the background. Offline devices receive changes when they reconnect; immediate delivery is not guaranteed.

</details>

## Privacy and your data

Read the [privacy policy](docs/privacy-policy.md) for how Jay handles your identity, group activity, and data on hosted or self-hosted servers.

## Self-hosting

To run your own Jay server, see the [server guide](docs/server.md) for setup, storage requirements and configuration.

## Contributing

If something does not work as expected, or you have an idea that could make Jay more useful, please [open an issue](https://github.com/RisPNG/jay/issues). Please try to include as much detail as possible such as your Jay version, Android version, reproduction steps, and what is expected to happen. It makes the problem much easier to debug. Keep anything confidential like profile links, invitation tokens, and credentials out of the issue.

If you want to contribute code, start with the [contributing guide](CONTRIBUTING.md). It explains how Jay builds on Clock You's source, the branch pipeline, and where each kind of change belongs.

If you submit a Clock You contribution upstream, follow [Clock You's contribution rules](https://github.com/you-apps/ClockYou/blob/main/CONTRIBUTING), including its AI usage guidelines.

## Credits

Jay builds on [Clock You](https://github.com/you-apps/ClockYou) by [You Apps](https://github.com/you-apps) and [its contributors](https://github.com/you-apps/ClockYou/graphs/contributors). The alarms, world clocks, stopwatch, widgets, and much of the Android behaviour come from their work. Thank you for making that available for others to build on.

## License

Jay is free and open-source software under the [GNU General Public License v3.0](LICENSE).

Jay and Jay Lite include libFLAC for shared sounds. Their Android packages include the [libFLAC license](app/src/main/assets/licenses/libFLAC.txt), the GPL, and the [third-party notices](THIRD-PARTY-NOTICES). The [server notices](server/THIRD-PARTY-NOTICES) cover the Scalar API reference.
