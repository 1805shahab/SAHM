# Manual testing checklist

Use a local development backend and dedicated test accounts. Mark each item only
after verifying it. Choose the sections affected by the change under review.

## Build and connection

- [ ] The Android app builds with the configured JDK, SDK and Firebase JSON.
- [ ] The PHP health endpoint succeeds.
- [ ] Connection settings use the correct emulator or LAN address.
- [ ] A connection failure produces a visible error.
- [ ] Local-network access is requested where Android requires it.

## Accounts and profile photos

- [ ] Register and sign in with email/password.
- [ ] Incorrect credentials produce an error.
- [ ] Edit the profile and confirm the saved values after reopening it.
- [ ] Choose a profile photo, check its preview and save.
- [ ] Cancel photo selection and confirm that existing edits remain.
- [ ] Reopen the app and check that the saved photo loads.
- [ ] Remove the photo and save; initials appear in its place.

## Markets and history

- [ ] Search for a supported stock and open its details.
- [ ] Switch between 1M, 3M and 1Y.
- [ ] Tap a candle and check the displayed date and OHLC values.
- [ ] Check source/date labels and the delayed-data description.
- [ ] Add and remove the stock from the watchlist.
- [ ] Load history, disconnect the API and check saved-history behaviour.

## Portfolio and manual sync

- [ ] Record a buy and check the position quantity and cost.
- [ ] Record a partial sell and check the remaining position and history.
- [ ] An oversell produces a validation error.
- [ ] Record a trade while disconnected; it appears in the pending list.
- [ ] Reconnect and tap Sync; the accepted trade appears in server history.
- [ ] Retry the same pending request and confirm it does not create a duplicate.

## Community and privacy

Use accounts A and B for the ownership checks.

- [ ] Publish, edit and delete A's own thesis.
- [ ] B can read public content but cannot edit or delete A's thesis.
- [ ] Follow/unfollow, like/unlike and add a comment.
- [ ] Save a text draft, leave the editor and reopen it.
- [ ] Private positions are visible to their owner.
- [ ] Follower-only positions follow the configured visibility rule.
- [ ] Sign-out does not submit another account's pending trades.

## Push notifications

Keep A signed in on one device; use B on a second device or emulator.

- [ ] Start the PHP push worker.
- [ ] Enable push for A and accept the device permission.
- [ ] Trigger an activity from B that notifies A.
- [ ] Check notification display with A in the foreground and background.
- [ ] Tap the notification and confirm that SAHM opens.
- [ ] Disable push on A's device and check that it stops displaying alerts.
- [ ] Sign out of A and confirm that its alerts are not displayed for another account.

See [the Firebase checklist](FIREBASE_SETUP.md) for configuration details.

## UI and accessibility checks

- [ ] Navigate all screens affected by the change.
- [ ] Check with the keyboard visible and hidden.
- [ ] Scroll to the final control; its entire shape and label are visible.
- [ ] Navigation and system bars do not cover buttons.
- [ ] Selected filters have a visible state.
- [ ] Check readability with a larger device font setting.
- [ ] Confirm that loading, empty, offline and error states are understandable.

## Record results

For failed checks, record the screen, steps, expected/actual result, device/Android
version and visible error. Use [the troubleshooting guide](TROUBLESHOOTING.md).
Remove credentials and private user information from any shared evidence.
