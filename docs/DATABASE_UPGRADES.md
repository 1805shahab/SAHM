# Upgrading an existing database

Use these steps when updating an existing SAHM installation that already contains
accounts or recorded trades. For a fresh installation, import schema.sql and
seed.sql using [the backend installation guide](../backend/README.md#installation).

## 1. Prepare the local installation

1. Stop the running push worker.
2. Export the existing database with phpMyAdmin and keep the backup locally.
   A **backups/** directory at the repository root is ignored by Git.
3. Copy the updated PHP source into the deployed **sahm_api** folder.
4. Confirm that the API and CLI migrations use the same database configuration.
   Keep Apache and MySQL available for the local setup.

The database connection is read from config.php and the SAHM_DB_* environment
variables. Environment values used by a terminal may differ from Apache's.

## 2. Run the additive migrations

From the deployed backend directory:

    C:\xampp\php\php.exe migrate_market.php
    C:\xampp\php\php.exe migrate_profile_photo.php
    C:\xampp\php\php.exe migrate_modern.php

| Migration | What it adds or upgrades |
| --- | --- |
| migrate_market.php | Quote provenance fields and market refresh state |
| migrate_profile_photo.php | Profile-photo storage |
| migrate_modern.php | Push preference, daily-history cache, device registrations and push outbox |

The scripts check for existing tables/columns. The modern migration also allows
unknown volumes to remain null and adds the flag describing available high/low
data. These updates preserve existing account and portfolio records.

Importing CREATE TABLE IF NOT EXISTS statements alone does not add columns to
tables that already exist.

## 3. Verify the upgrade

- [ ] The API health endpoint returns success.
- [ ] An existing account can sign in.
- [ ] Its recorded trades and portfolio are still present.
- [ ] Its existing profile can be loaded and edited.
- [ ] A supported stock can load a quote and daily history.
- [ ] Notification settings load successfully.
- [ ] The restarted worker reports readiness when Firebase is configured.

Then verify affected features using the [manual testing checklist](MANUAL_TESTING.md).

## If a migration fails

Keep the error text and check the selected database, credentials and PHP
extensions. Review the database backup before making recovery changes. Running
the app against an incomplete schema can cause missing-table or missing-column
errors.

The scripts do not provide a destructive down-migration. Older app code and a
newer schema should be assessed together before attempting a rollback.
