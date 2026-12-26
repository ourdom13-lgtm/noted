# Publishing this app on GitHub — step by step

You do **not** need to know git. Pick one of the two routes below.

---

## Route A — someone does it for you (5 minutes of your time)

You need two small things:

### 1. Your GitHub username

Go to <https://github.com>, click your avatar (top right). The word under your
name is your username — for example `sokha-dev`. That's all.

### 2. A temporary access token

This is a long password that lets a tool create the repository and upload the
files for you. It expires on its own.

1. Open <https://github.com/settings/tokens/new?scopes=repo,workflow&description=noted-publish>.
2. If GitHub asks you to log in, do that first, then open the link again.
3. **Expiration**: choose **7 days**.
4. The two scopes `repo` and `workflow` are already ticked by the link above —
   if not, tick them yourself. (`repo` = create the repository and push code,
   `workflow` = upload the build workflow file.)
5. Scroll to the bottom and click **Generate token**.
6. Copy the string that starts with `ghp_…` — GitHub shows it only once.

Then send: **username + token** (and, if you want a different repository name
than `noted`, mention it). When it's done, delete the token at
<https://github.com/settings/tokens> so it can never be reused.

### 3. Your first release

Once the code is on GitHub the workflow `Build APK` appears under the
**Actions** tab. To publish an installable download, someone creates one tag:

```bash
git tag v1.0.0 && git push origin v1.0.0
```

or, entirely in the browser: **Releases → Draft a new release → Choose a tag →
type `v1.0.0` → Create new tag → Publish release**. The workflow builds the APK
and attaches `noted-1.0.0.apk` to that release page — that download link is the
"installable app" you share with people.

---

## Route B — you do it yourself, with buttons only

No terminal, no git.

1. **Download the project.** Get the `noted-repo.zip` file that was prepared for
   you and unpack it (double-click).
2. **Create an empty repository.** On <https://github.com> click **+ → New
   repository**. Name it `noted`, keep it **Public**, and do **not** tick
   "Add a README" — then **Create repository**.
3. **Upload the project.** On the new (empty) repository page click
   **uploading an existing file**. Drag *everything inside* the unpacked folder
   into the page — including the `app`, `gradle`, `keystore` folders and the
   `.github` folder if your file browser shows it (press `Ctrl/Cmd + Shift + .`
   to reveal dot-folders on macOS).
   Then click **Commit changes**.
4. **Publish the installer.** Click **Releases → Draft a new release**, click
   **Choose a tag**, type `v1.0.0`, choose **Create new tag on publish**,
   then **Publish release**. A button called **Build APK** runs under the
   **Actions** tab; when it finishes, the APK is attached to the release page.
5. Share the release link. People download the `.apk`, tap it, allow
   "install unknown apps", and the app installs.

> If step 3 refuses to upload the `.github` folder, that is only the build
> automation — the app still works, you just build the APK on your own computer
> (`./gradlew assembleRelease`) and upload the APK to the release page by hand.

---

## What is already done for you

- The project was incomplete (13 missing illustrations, the logo, the launcher
  icon, 8 font files and the Gradle wrapper were absent) — all recreated.
- Package renamed to `com.noted.app`; app name "Noted".
- A shared **sideload signing key** is committed at
  `keystore/noted-debug.keystore`, so every build is signed identically and
  people can install updates over an existing install. Read the "Signing"
  section of the README before you ever consider Google Play.
- `.gitignore`, MIT `LICENSE`, and the build→release workflow are in place.

## Want a different name?

```bash
./tools/rename.sh "My Notes" com.yourname.mynotes
```

…or tell whoever is publishing it and they will run it for you.
