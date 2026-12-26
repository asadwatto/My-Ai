@echo off
title AD AI 43s - 1-Click Complete GitHub Uploader (App + Code Included!)
echo ========================================================================
echo   AD AI 43s Complete Repo Uploader (.github + Base APK Parts + Code)
echo ========================================================================
echo.
where git >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [INFO] Git CLI install nahi hai. Koi masla nahi!
    echo Browser mein nayi GitHub repo kholein, "uploading an existing file" par click karein,
    echo aur saare folders (apk, scripts, src_common, src_v1_clean, src_v2_ultra, .github)
    echo drag-and-drop kar ke Commit daba dein!
    echo (Agar Windows .github skip kar de to Actions -> set up a workflow yourself mein
    echo WORKFLOW_BACKUP_COPY_PASTE.yml ka code paste kar ke Commit daba dein!)
    pause
    exit /b 0
)
set /p REPO_URL="Apni Nayi GitHub Repo ka URL paste karein (e.g. https://github.com/USERNAME/AD-AI-43s.git): "
if "%REPO_URL%"=="" exit /b 1
git init
git branch -M main
git add -A
git commit -m "AD AI 43s Complete App + Part 1 & Part 2 Auto Flow"
git remote remove origin >nul 2>nul
git remote add origin "%REPO_URL%"
git push -u origin main --force
echo.
echo [DONE] Mukammal Base App + Updated Code upload ho gaya!
echo Ab sirf 2 minute wait karein — GitHub Repo ke "Releases" (v1.0) aur "Actions" mein
echo aapki Ready Signed APK (AD_AI_V2_Ultra_Cloned_Signed.apk) khud ban kar aa jayegi!
pause
