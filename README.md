# AD AI — Admin Loop & 43s Web App Package (v2 — No ADB / No PC.bat)

Is package mein aapki tamam hidayat ke mutabiq sab fixes aur Web App shamil hain (koi ADB ya `PC.bat` nahi rakha gaya):

1. **Top HUD Status Bar Fix:** `[⚙ Admin #N]`, `[⚡ Auto ON]`, aur `[Clear Data]` buttons ab status bar (`5G` / Wi-Fi / Battery) ke bilkul niche saaf jagah par rahenge.
2. **In-App Admin Page:** App ke andar `⚙ Admin` button dabate hi Dark-Mode Admin Page khulega jahan aap **Age Loop Rules**, **Name Loop Rules**, **Password**, aur **Speed** set kar sakte hain (aur Web App se 1-tap JSON import bhi kar sakte hain).
3. **Standalone Web App (`web_app/AD_AI_Studio_WebApp.html`):** Browser mein seedha kholein — bina ADB ke loop rules test karein, live 43s phone simulator chalayein, aur config JSON copy karein.
4. **Direct `Add email` Jump & Instant Clipboard Watcher:** Login ke baad internal `MwaWebViewAccountsCenterActivity` ke zariye seedha Accounts Center khulta hai aur clipboard copy hote hi zero-delay paste + Next hota hai.
5. **Selective Fast `Clear Data`:** Meta ke tamam session folders (`app_light_prefs`, `no_backup`, `databases`, `app_webview`, cookies) wipe hote hain magar `Auto ON`, HUD buttons, aur Admin Loop Rules hamesha mehfooz rehte hain.
6. **Fixed `AD AI` Home Screen Icon:** Pure-Python binary VectorDrawable patcher ke zariye green Android robot fallback khatam kar ke `AD AI` custom icon fix kar diya gaya hai.

---

## Apni `My-Ai` GitHub Repo Mein Kaise Update Karein (Sirf 1 Minute):
Chunke aapki `My-Ai` repo ke **`Releases (v1 / AD)`** mein `part01..part08` pehle se upload hain, aapko dubara 148MB APK upload karne ki zaroorat **nahi** hai:

1. Is ZIP ko PC par **Extract** karein.
2. Apni `My-Ai` repo mein **`Add file` -> `Upload files`** kholein aur extracted folders/files (`.github`, `scripts`, `src_common`, `src_v1_clean`, `src_v2_ultra`, `web_app`, `README.md`, `WORKFLOW_BACKUP_COPY_PASTE.yml`) drag-and-drop kar ke **`Commit changes`** daba dein.
3. *(Agar Windows `.github` skip kar de to `.github/workflows/main.yml` khol kar `WORKFLOW_BACKUP_COPY_PASTE.yml` ka code paste kar ke Commit daba dein).*
4. ~2 minute mein `Releases -> AD (v1)` ke andar aapki nayi **`AD_AI_V2_Ultra_Cloned_Signed.apk`** khud attach ho jayegi!
