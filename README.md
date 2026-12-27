# AD AI V8 Complete Suite — 4 Signed Android APKs + Windows PC Standalone `.EXE`

## Is V8 Package Mein Kya-Kya Hai:
1. **Zero Parent Scale Bug & Zero Fake Finger Taps:**
   - Screen scaling (`82%` parent frame bug) aur blind coordinate touches (`MotionEvent`) mukammal remove kar diye gaye hain taake koi touch kabhi misalign na ho aur OTP ke baad app wapas username screen par na phanse.
   - Sirf Native Android `performClick()`, `IME_ACTION_DONE/NEXT`, aur `AccessibilityNodeInfo.ACTION_CLICK` use kiya gaya hai.
2. **Sign-In Ke Foran Baad Direct `Contact info -> Add email`:**
   - Sign-in mukammal hote hi Chat, Notifications aur Settings ko bypass kar ke seedha **Accounts Center Contact Info (`personal_info/contact_points/`)** khulta hai (aur floating bar mein `✉ AC` button se aap kisi bhi waqt direct khol sakte hain).
3. **1-Second Instant Auth-Only `Clear Data`:**
   - Bloks/GraphQL/Shader caches ko delete nahi karta — sirf Auth session tokens & cookies clear karta hai taake app 15s black screen ke bajaye ~1 second mein seedha Step 1 par reopen ho.
4. **Windows PC Standalone `.EXE` (`AD_AI_Studio_PC.exe`):**
   - GitHub Actions `windows-latest` runner har push par aap ke liye tayyar **`AD_AI_Studio_PC.exe`** aur **`AD_AI_Windows_PC_EXE_V8.zip`** bana کر `Releases -> v8-latest` mein upload karta hai (built-in Ruby + Baba + Emerald APIs, Auto OTP polling, Direct Contact Info jump, aur Firebase Admin Sync ke sath).
5. **Standalone Android Admin App (`AD_AI_Admin.apk` — Password: `Asad1234@`):**
   - Saved Accounts Vault, `Asad-XXXX` Single/Bulk Keys, HWID Block/Kick, aur Built-in Ruby/Baba/Emerald Mail API Tester.

## GitHub (`My-Ai`) Mein Kaise Upload Karein:
1. Is ZIP ko Extract karein.
2. Saare folders (`.github`, `admin_app_src`, `Admin_Panel`, `Logos`, `pc_adai_desktop_studio`, `scripts`, `src_common`, `src_v1_clean`, `src_v2_ultra`, `src_v3_gemini`) apni `My-Ai` repo mein Drag & Drop kar ke **Commit changes** daba dein.
3. ~3-4 minute mein `Releases -> v8-latest` ke andar **4 Signed Android APKs + `AD_AI_Studio_PC.exe`** ek sath download ke liye mil jayengi!
