# HomeHub deployment

From the repository root on Windows, run:

```powershell
.\deploy\deploy-homehub.ps1
```

The script builds the Java backend and video frontend locally, uploads the release over SSH, then updates only `javaserver` and `homehub-video-frontend` in `/opt/docker`. OpenSSH prompts for the server password; the password is not stored in the script.

The one-time `dinner` to `homehub` database migration is already applied on the current server. Routine deployments verify that `homehub.meal_users` and `homehub.video_users` exist and do not rerun the migration. Each deployment keeps timestamped image and Compose backups under `/opt/docker/backups`.
