# Foper - Smali Injection Guide (Photos & Videos permission)

All the logic is inside Foper's `classes.dex`. In the target app you add
ONE method and ONE hook line. No package-name replacing except your own activity name.

## What you need from GitHub Actions
Download the `Foper-classes-dex` artifact (or open Foper's APK in MT Manager and take `classes.dex`).

---

## STEP 1 - Add the dex to the target APK
1. In MT Manager open the target APK (view mode).
2. Look at the existing dex files: `classes.dex`, `classes2.dex`, ...
3. Copy Foper's `classes.dex` into the target APK and rename it to the NEXT free number,
   for example `classes3.dex` if the target already has `classes.dex` and `classes2.dex`.
   (Never overwrite an existing dex.)

## STEP 2 - Add the method at the END of the launcher activity smali
Open the target dex with the Dex editor, open your launcher activity
(e.g. `MainActivity.smali`) and paste this at the very end of the file:

```smali
.method private foper_init()V
    .locals 0

    invoke-static {p0}, Lcom/foper/permission/FoperPermission;->check(Landroid/app/Activity;)V

    return-void
.end method
```

`.locals 0` and `p0` only: it does not touch any other register, so it cannot break the activity.

## STEP 3 - Add the hook inside onCreate
In the same smali file find:

```smali
.method protected onCreate(Landroid/os/Bundle;)V
```

Find the `invoke-super {p0, p1}, ...->onCreate(Landroid/os/Bundle;)V` line
and add this line right AFTER it. Replace `Lyour/package/MainActivity;` with the real class
name written at the top of that smali file (`.class ... Lyour/package/MainActivity;`):

```smali
    invoke-direct {p0}, Lyour/package/MainActivity;->foper_init()V
```

Shortcut (no method needed): you can skip Step 2 and put this single line after `invoke-super` instead.
It works in any activity of any app, because it only uses `p0`:

```smali
    invoke-static {p0}, Lcom/foper/permission/FoperPermission;->check(Landroid/app/Activity;)V
```

If the activity has no `onCreate`, use `onResume`/`onStart` the same way, or add an onCreate:

```smali
.method protected onCreate(Landroid/os/Bundle;)V
    .locals 0

    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
    invoke-static {p0}, Lcom/foper/permission/FoperPermission;->check(Landroid/app/Activity;)V

    return-void
.end method
```
(Change `Landroid/app/Activity;` to the real parent class in the `.super` line of that file,
for example `Landroidx/appcompat/app/AppCompatActivity;`.)

## STEP 4 - Add permissions to the target AndroidManifest.xml
Without these lines Android will refuse to show the permission dialog.
Add them before `<application`:

```xml
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.READ_MEDIA_VIDEO" />
<uses-permission android:name="android.permission.READ_MEDIA_VISUAL_USER_SELECTED" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32" />
```

## STEP 5 - Rebuild, sign, install
Save and exit in MT Manager, let it rebuild and sign, then install and open the app.

---

## Behaviour
```
App opens -> onCreate -> FoperPermission.check(activity)
   permission already allowed?  YES -> nothing shown
   NO -> dialog: [Allow] [Exit]
        Allow -> system permission dialog
                 allowed -> done, never shown again
                 denied  -> our dialog again
                 denied permanently -> app settings page opens
        Exit  -> app closes
```
- Android 14+: "Select photos and videos" (partial access) counts as allowed.
- Android 13+: asks READ_MEDIA_IMAGES + READ_MEDIA_VIDEO. Android 6-12: READ_EXTERNAL_STORAGE.
- Android 5 and below: nothing to ask (granted at install).
- No SharedPreferences needed: the real permission state is checked every launch.

## Troubleshooting
- `ClassNotFoundException ...FoperPermission`: the dex was not added or has a duplicate name.
- Dialog never appears: permission lines missing in the manifest, or the permission is already allowed.
- Rebuild error about `.locals`/registers: make sure you pasted `.locals 0` exactly as shown.
