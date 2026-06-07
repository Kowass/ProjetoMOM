@echo off
REM Inicia o broker MOM embarcado (tcp://localhost:61616).
java -jar "%~dp0..\target\projeto-mom.jar" broker
pause
