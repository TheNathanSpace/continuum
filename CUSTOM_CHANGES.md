# Custom Continuum Changes

This fork mirrors upstream [`cygnusx-1-org/continuum`](https://github.com/cygnusx-1-org/continuum) and adds the following custom features and build automation on top.

## Custom Features

### Feed & Post Actions
- **Remove subreddit from multireddit (long-press post)**: When browsing an owned multireddit (signed-in Reddit multireddit or anonymous local multireddit), long-pressing a post offers **Remove subreddit from multireddit**. Selecting it removes the post's subreddit from the multireddit and immediately filters posts from that subreddit out of the current feed without needing to refresh.
- **Filter this subreddit (long-press post)**: When browsing any feed, long-pressing a post offers **Filter this subreddit**. Selecting it adds the post's subreddit to your configured default post filter and immediately filters posts from that subreddit out of the current feed without needing to refresh. If no default post filter is configured yet, an inline dialog lets you pick an existing compatible filter or create a new one (applied to all feeds) on the spot.
- **Feed image height cap**: Images, GIFs, link previews, and gallery carousels in scrolling feeds are capped to the phone's screen height (`displayMetrics.heightPixels`) with `FIT_CENTER` scaling, preventing very tall images from requiring excessive scrolling while keeping shorter images at their natural aspect ratio.
- **Album options stay hidden while swiping**: In the Reddit gallery viewer and Imgur/image-host album viewer, tapping to hide the image options keeps them hidden on the next and previous pages. Each page used to draw its own bar and always show it again when you scrolled.

### Post Filter Settings
- **Default post filter setting**: In **Settings → Post Filter**, tapping a filter lets you **Set as default filter** / **Unset as default filter** for the **Filter this subreddit** action. The active default filter is marked with a **Default filter** badge, rejects wildcard-only filters, and stays in sync automatically if the filter is renamed or deleted.
- **Post filter deletion confirmation**: Deleting a post filter now prompts with a confirmation dialog (`Are you sure you want to delete "<name>"?`) to prevent accidental taps instead of Edit.

## Build, Sync & Release Automation (Obtainium)
- **Automated upstream sync** (`.github/workflows/sync-upstream.yml`): Checks daily (and on manual dispatch) for new stable releases from `cygnusx-1-org/continuum`, merges them into `master`, and triggers a mirrored custom release. Opens a GitHub issue with instructions if a merge conflict occurs.
- **Automated signed GitHub Releases** (`.github/workflows/custom-release.yml` + `gradle/custom-version.init.gradle`): Builds signed `arm64-v8a` and `armeabi-v7a` APKs on `master` pushes and upstream syncs using `<upstreamVersion>-custom.<N>` tags and monotonically increasing `versionCode = upstreamVersionCode * 100 + N` without modifying `app/build.gradle`. Designed for automatic updates via [Obtainium](https://github.com/ImranR98/Obtainium).
