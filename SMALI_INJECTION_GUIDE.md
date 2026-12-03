# Foper - Smali Injection Guide
## Photos & Videos Permission Injector

---

## STEP 1: Add this Method to your Target Activity's .smali file
(e.g., MainActivity.smali - paste at the END of the file, before the last `.end class`)

```smali
# ============================================================
# FoperPermission - checkAndRequest method
# Paste this ENTIRE block at end of target activity smali
# ============================================================

.method private foper_checkAndRequest()V
    .locals 3

    # Get SharedPreferences
    const-string v0, "foper_prefs"
    const/4 v1, 0x0
    invoke-virtual {p0, v0, v1}, Landroid/app/Activity;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v0

    # Check saved preference
    const-string v1, "photos_videos_granted"
    const/4 v2, 0x0
    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v0

    if-eqz v0, :not_saved

    # Already granted by pref - return
    return-void

    :not_saved

    # Check Android version for permission names
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v1, 0x21  # 33 = Android 13

    if-lt v0, v1, :old_android

    # Android 13+ - READ_MEDIA_IMAGES & READ_MEDIA_VIDEO
    const-string v0, "android.permission.READ_MEDIA_IMAGES"
    invoke-static {p0, v0}, Landroidx/core/content/ContextCompat;->checkSelfPermission(Landroid/content/Context;Ljava/lang/String;)I
    move-result v0
    if-nez v0, :show_dialog

    const-string v0, "android.permission.READ_MEDIA_VIDEO"
    invoke-static {p0, v0}, Landroidx/core/content/ContextCompat;->checkSelfPermission(Landroid/content/Context;Ljava/lang/String;)I
    move-result v0
    if-nez v0, :show_dialog

    goto :all_granted

    :old_android
    # Android < 13 - READ_EXTERNAL_STORAGE
    const-string v0, "android.permission.READ_EXTERNAL_STORAGE"
    invoke-static {p0, v0}, Landroidx/core/content/ContextCompat;->checkSelfPermission(Landroid/content/Context;Ljava/lang/String;)I
    move-result v0
    if-nez v0, :show_dialog

    goto :all_granted

    :all_granted
    # Save to prefs
    const-string v0, "foper_prefs"
    const/4 v1, 0x0
    invoke-virtual {p0, v0, v1}, Landroid/app/Activity;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v0
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;
    move-result-object v0
    const-string v1, "photos_videos_granted"
    const/4 v2, 0x1
    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V
    return-void

    :show_dialog
    invoke-direct {p0}, L<YOUR_PACKAGE>/MainActivity;->foper_showDialog()V
    return-void

.end method


.method private foper_showDialog()V
    .locals 4

    # Create AlertDialog.Builder
    new-instance v0, Landroid/app/AlertDialog$Builder;
    invoke-direct {v0, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    # Set title
    const-string v1, "Photos & Videos Permission"
    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    # Set message
    const-string v1, "This app needs access to your Photos & Videos to work properly.\n\nPlease allow this permission to continue."
    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    # setCancelable false
    const/4 v1, 0x0
    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setCancelable(Z)Landroid/app/AlertDialog$Builder;

    # Create Allow listener (anonymous inner class simulation)
    new-instance v1, L<YOUR_PACKAGE>/MainActivity$FoperAllowListener;
    invoke-direct {v1, p0}, L<YOUR_PACKAGE>/MainActivity$FoperAllowListener;-><init>(L<YOUR_PACKAGE>/MainActivity;)V
    const-string v2, "Allow"
    invoke-virtual {v0, v2, v1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    # Create Exit listener
    new-instance v1, L<YOUR_PACKAGE>/MainActivity$FoperExitListener;
    invoke-direct {v1, p0}, L<YOUR_PACKAGE>/MainActivity$FoperExitListener;-><init>(L<YOUR_PACKAGE>/MainActivity;)V
    const-string v2, "Exit"
    invoke-virtual {v0, v2, v1}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    # Build and show
    invoke-virtual {v0}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;
    move-result-object v0
    invoke-virtual {v0}, Landroid/app/AlertDialog;->show()V

    return-void

.end method


.method private foper_requestPermissions()V
    .locals 3

    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v1, 0x21

    if-lt v0, v1, :old_perm

    # Android 13+ permissions array
    const/4 v0, 0x2
    new-array v0, v0, [Ljava/lang/String;
    const-string v1, "android.permission.READ_MEDIA_IMAGES"
    const/4 v2, 0x0
    aput-object v1, v0, v2
    const-string v1, "android.permission.READ_MEDIA_VIDEO"
    const/4 v2, 0x1
    aput-object v1, v0, v2
    goto :do_request

    :old_perm
    const/4 v0, 0x1
    new-array v0, v0, [Ljava/lang/String;
    const-string v1, "android.permission.READ_EXTERNAL_STORAGE"
    const/4 v2, 0x0
    aput-object v1, v0, v2

    :do_request
    const/16 v1, 0x3E9  # Request code 1001
    invoke-static {p0, v0, v1}, Landroidx/core/app/ActivityCompat;->requestPermissions(Landroid/app/Activity;[Ljava/lang/String;I)V

    return-void

.end method


.method public foper_onRequestPermissionsResult(I[Ljava/lang/String;[I)V
    .locals 5
    .param p1, "requestCode"
    .param p2, "permissions"
    .param p3, "grantResults"

    const/16 v0, 0x3E9  # 1001

    if-ne p1, v0, :not_our_code

    # Check all results
    const/4 v0, 0x0
    array-length v1, p3
    const/4 v2, 0x0

    :check_loop
    if-ge v2, v1, :all_ok

    aget v3, p3, v2
    if-nez v3, :denied

    add-int/lit8 v2, v2, 0x1
    goto :check_loop

    :all_ok
    # Save granted
    const-string v0, "foper_prefs"
    const/4 v3, 0x0
    invoke-virtual {p0, v0, v3}, Landroid/app/Activity;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v0
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;
    move-result-object v0
    const-string v3, "photos_videos_granted"
    const/4 v4, 0x1
    invoke-interface {v0, v3, v4}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V
    goto :done

    :denied
    invoke-direct {p0}, L<YOUR_PACKAGE>/MainActivity;->foper_showDialog()V
    goto :done

    :not_our_code
    :done
    return-void

.end method
```

---

## STEP 2: Hook code — Add inside onCreate method

Find `invoke-super ... onCreate` in your target MainActivity.smali, and **after that line**, add:

```smali
    # === FOPER HOOK - Photos & Videos Permission ===
    invoke-direct {p0}, L<YOUR_PACKAGE>/MainActivity;->foper_checkAndRequest()V
    # === END FOPER HOOK ===
```

---

## STEP 3: Hook onRequestPermissionsResult

Find `onRequestPermissionsResult` method in MainActivity.smali, add this line inside it **after** the super call:

```smali
    invoke-virtual {p0, p1, p2, p3}, L<YOUR_PACKAGE>/MainActivity;->foper_onRequestPermissionsResult(I[Ljava/lang/String;[I)V
```

---

## STEP 4: Replace `<YOUR_PACKAGE>`

Replace ALL occurrences of `<YOUR_PACKAGE>` with your target app's package path.

**Example:** If package is `com.example.myapp`, replace with `com/example/myapp`

---

## STEP 5: Add Listener inner classes (create new .smali files)

### File: `MainActivity$FoperAllowListener.smali`
```smali
.class public Lcom/YOUR/PACKAGE/MainActivity$FoperAllowListener;
.super Ljava/lang/Object;
.implements Landroid/content/DialogInterface$OnClickListener;

.field final synthetic this$0:Lcom/YOUR/PACKAGE/MainActivity;

.method public constructor <init>(Lcom/YOUR/PACKAGE/MainActivity;)V
    .locals 0
    iput-object p1, p0, Lcom/YOUR/PACKAGE/MainActivity$FoperAllowListener;->this$0:Lcom/YOUR/PACKAGE/MainActivity;
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

.method public onClick(Landroid/content/DialogInterface;I)V
    .locals 1
    invoke-interface {p1}, Landroid/content/DialogInterface;->dismiss()V
    iget-object v0, p0, Lcom/YOUR/PACKAGE/MainActivity$FoperAllowListener;->this$0:Lcom/YOUR/PACKAGE/MainActivity;
    invoke-direct {v0}, Lcom/YOUR/PACKAGE/MainActivity;->foper_requestPermissions()V
    return-void
.end method
```

### File: `MainActivity$FoperExitListener.smali`
```smali
.class public Lcom/YOUR/PACKAGE/MainActivity$FoperExitListener;
.super Ljava/lang/Object;
.implements Landroid/content/DialogInterface$OnClickListener;

.field final synthetic this$0:Lcom/YOUR/PACKAGE/MainActivity;

.method public constructor <init>(Lcom/YOUR/PACKAGE/MainActivity;)V
    .locals 0
    iput-object p1, p0, Lcom/YOUR/PACKAGE/MainActivity$FoperExitListener;->this$0:Lcom/YOUR/PACKAGE/MainActivity;
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

.method public onClick(Landroid/content/DialogInterface;I)V
    .locals 1
    invoke-interface {p1}, Landroid/content/DialogInterface;->dismiss()V
    iget-object v0, p0, Lcom/YOUR/PACKAGE/MainActivity$FoperExitListener;->this$0:Lcom/YOUR/PACKAGE/MainActivity;
    invoke-virtual {v0}, Landroid/app/Activity;->finishAffinity()V
    invoke-static {}, Ljava/lang/System;->exit(I)V
    return-void
.end method
```

---

## STEP 6: Add Permissions to AndroidManifest.xml of target APK

In MT Manager, open AndroidManifest.xml and add these before `<application`:

```xml
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.READ_MEDIA_VIDEO" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="29" />
```

---

## Logic Summary

```
App Opens
    ↓
checkAndRequest() called in onCreate
    ↓
Is "photos_videos_granted" = true in SharedPrefs?
    YES → Do nothing, continue normally
    NO  ↓
        ↓
Show Dialog: "Photos & Videos Permission"
    [Allow]              [Exit]
       ↓                    ↓
requestPermissions()    finishAffinity()
       ↓                System.exit(0)
System Permission Dialog
    [Grant]      [Deny]
       ↓             ↓
Save to prefs    Show Dialog again
Continue app
```
