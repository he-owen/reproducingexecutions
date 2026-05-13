# CISC 615 — GUI Input Reproduction

Selenium and OculiX implementations of the same 5 tests.

## Prerequisites

- Java 17
- Maven 3.9+
- Google Chrome installed at `C:\Program Files\Google\Chrome\Application\chrome.exe`
- Windows (OculiX tests use PowerShell for Chrome cleanup)

## Run the tests

```powershell
# Selenium suite (Part 2 only — no creds needed)
mvn -f demo/pom.xml test "-Dtest=SeleniumTests#wikipediaSearch*+googleSearch*+saucedemoCart*+udCisc108*"

# OculiX suite (Part 2 only — no creds needed)
mvn -f demo/pom.xml test "-Dtest=OculixTests#wikipediaSearch*+googleSearch*+saucedemoCart*+udCisc108*"

# Full suite including Part 1 (needs UD CAS credentials + manual authenticator approval)
$env:UD_USERNAME = "your_ud_username"
$env:UD_PASSWORD = "your_ud_password"
mvn -f demo/pom.xml test
```

## Notes

- OculiX tests drive the live screen with OCR. While they run, don't touch the mouse/keyboard and don't let the screen lock.
- The CISC 615 test (Part 1) prompts you to approve a push notification on your authenticator app — you have 90 seconds.
