@echo off
rem ===== Edit the two lines marked CHANGE ME once, then just double-click this file =====
set "JWT_SECRET=DWLByYKykPwYJsaNSeMDVJqlDgG2CsFD7q6obCzTH9Q="
set "DB_USERNAME=root"
set "DB_PASSWORD=Santhu@2006"
set "DATA_GOV_API_KEY=579b464db66ec23bdd000001d8d153d93cb1457f500b7b45b4eeaacd"
rem ^^^ CHANGE ME: put your real MySQL password and data.gov.in key inside the quotes

start "FarmConnect Backend" cmd /k "cd /d %~dp0backend && mvn spring-boot:run"
start "FarmConnect AI Service" cmd /k "cd /d %~dp0ai-service && .venv\Scripts\python.exe -m uvicorn app:app --host 127.0.0.1 --port 8000"
echo Backend and AI service are starting in two new windows.
echo Now open the frontend folder in VS Code and use Live Server on index.html.
pause