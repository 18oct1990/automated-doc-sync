@echo off
:: Launcher for doc-syncer
:: Passes the project root (directory containing this script) explicitly,
:: so the jar works correctly regardless of the working directory.
java -jar "%~dp0target\doc-syncer.jar" "%~dp0"
