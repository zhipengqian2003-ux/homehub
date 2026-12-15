# HomeHub deployment

From the repository root on Windows, run:

```powershell
.\deploy\deploy-homehub.ps1
```

The script builds the Java backend and video frontend locally, uploads the release over SSH, then updates only `javaserver` and `homehub-video-frontend` in `/opt/docker`.

To avoid password prompts, install the PowerShell SSH module once and configure the password with the helper. It prompts securely once and sets `HOMEHUB_SSH_PASSWORD` for the current and future PowerShell sessions:

```powershell
Install-Module Posh-SSH -Scope CurrentUser
.\deploy\configure-ssh-password.ps1
```

Then run the deploy command. The deployment script reads the variable into a secure PowerShell credential; it does not write the password into this repository or pass it in SSH command arguments. Windows stores user environment variables as plaintext, so use SSH key authentication instead if you want to avoid saving the password on the PC. If the variable is not set, the script falls back to OpenSSH and prompts normally.

The one-time `dinner` to `homehub` database migration is already applied on the current server. Routine deployments verify that `homehub.meal_users` and `homehub.video_users` exist and do not rerun the migration. Each deployment keeps timestamped image and Compose backups under `/opt/docker/backups`.
