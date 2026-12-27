---
title: Kongi privacy policy
permalink: /privacy/
lang: en
---

# Kongi privacy policy

[한국어](../ko/privacy/)

Effective December 22, 2026

Kongi is a habit app for Android phones and Wear OS, made by Debugyu (MinGyu Son), an individual developer. This policy explains what Kongi stores and where, when it sends anything off your device, and how you can delete it.

## Summary

- If you don't sign in, your habits, records, Kongi, its house and its postcards stay on your device. The developer can't see them.
- If you sign in with Google, Kongi backs up your habits, records, Kongi, its house and its postcards to Google Firebase. Signing in is optional.
- If the app crashes, it sends a crash report. Crash reports never include what you typed, such as habit names, and you can turn them off in Settings.
- Kongi has no ads and no usage analytics. Your personal information is never sold or given to other companies.

## 1. What Kongi collects and why

| Data | When | Why | How long it is kept |
|---|---|---|---|
| Google account details: name, email address, profile photo address, Firebase user ID | When you sign in with Google | To know who is signed in and to tie the backup to that account | Until you delete the account |
| Backup: habits (name, icon, days of the week or times a week, daily goal, reminder times, order in the list, whether it is archived, when it was created), the count and the goal for each day, the days each habit earned a bamboo leaf, Kongi (name, the day you brought it home, the day it first reached each stage), its house (what you brought home, how you arranged it, the effects you chose, the snacks you gave, the leaves you spent), and its postcards (the week, the place, Kongi's stage, the leaves given back, the name, icon and number of days of each habit you kept that week, whether it came with a backdrop for the yard, whether you have read it), and when you last changed each habit, each day's count, Kongi's name and the house | When you sign in, and whenever any of it changes while you are signed in | So you can keep going on a new phone or after reinstalling | Until you delete your account or all data |
| IP address at sign-in | When you sign in with Google | Firebase uses it to stop abuse and fraudulent sign-ins | A few weeks |
| Crash reports: where in the code the crash happened, device model, OS version, app version, the device's technical state at the time (memory, storage and so on), Crashlytics installation ID, and the error log the app keeps | When the app crashes, unless you turned crash reports off | To find and fix the crash | 90 days |
| Install details: Firebase installation ID, app version, the device's language and country settings, time zone, OS version | When you open the app | To switch backup off remotely for a while if the server has a problem | Until the developer deletes them |
| App integrity result (Google Play Integrity) | When the app backs up | To check that requests to the backup server come from the real app | The evidence is not kept. The resulting token is valid for at most 7 days |

The app's error log never contains habit names, Kongi's name, email addresses or sign-in tokens.

When you delete a habit, its name and records are removed from the backup. A "deleted" mark stays so that your other devices learn about the deletion, along with the days the habit earned a leaf, so that you keep your leaves. Postcards you already received keep the name of the habit as it was that week. All of this goes too when you delete your account or all data.

## 2. What stays on your device

If you don't sign in, your habits, records, Kongi, its house, its postcards and app settings stay on your phone.

If Google backup is on for your phone, Android can include this app's habits, records, Kongi, its house, its postcards and settings in your Google account's device backup. Google runs that backup, and the developer can't see it. You can turn it off in your phone's settings.

Your phone and watch exchange today's habits (name, icon, progress), Kongi's name and state, the room and effects you arranged, your vibration setting and the check-ins you make on the watch through the Wear OS connection in Google Play services. This data doesn't pass through any server of the developer's. The watch app doesn't sign in, back up or send crash reports.

If you save a postcard picture as a wallpaper, it goes to the Kongi album in your phone's gallery. On Android 9 and lower, it goes where you choose to save it. If you send a postcard picture, only the app you pick gets it. The pictures and their file names contain no habit names or dates.

## 3. Permissions

| Permission | Used for |
|---|---|
| Notifications | Habit reminders |
| Alarms & reminders (optional) | Sending reminders at the exact time you set, when "Right on time" is on |
| Run at startup | Scheduling reminders again after the phone restarts |
| Internet and network state | Sign-in, backup and crash reports |

Kongi doesn't ask for location, contacts, camera, photos or microphone, and doesn't use the advertising ID.

## 4. Who else handles your data

Kongi doesn't sell or give your personal information to anyone. It uses Google to do the following work:

| Provider | Work |
|---|---|
| Google LLC (Firebase) | Sign-in (Firebase Authentication), backup storage (Cloud Firestore), crash reports (Crashlytics), remote settings (Remote Config), app integrity checks (App Check) |

Google processes this data on the developer's behalf. Google may also use some technical data from Crashlytics and Remote Config, such as IP addresses, to run and improve Firebase, under the [Google Privacy Policy](https://policies.google.com/privacy). See [Privacy and security in Firebase](https://firebase.google.com/support/privacy) for details.

Your data may be stored and processed in the United States and other countries where Google has data centers. It is always sent over an encrypted connection (HTTPS). If you don't sign in, no account details or backup leave your device. If you turn crash reports off, no crash reports leave it either. The install details sent when you open the app are needed for the app to work and can't be turned off.

## 5. Deleting your account and data {#delete-account}

### In the app

- Delete account (Settings > Account and backup > Delete account): deletes your backup, your sign-in account (Firebase), and the habits, records, Kongi, its house and its postcards on this device. You pick your Google account once more to confirm.
- Delete all data (Settings > Delete all data): deletes the habits, records, Kongi, its house and its postcards on this device, and your backup too if you are signed in. You stay signed in.
- Sign out (Settings > Account and backup > Sign out): deletes the data on this device only and keeps your backup. Sign in with the same account to get it back.

### Without the app

If you have uninstalled the app or can't use it, send an email titled "Delete my Kongi account" to [debugyu.dev@gmail.com](mailto:debugyu.dev@gmail.com) from the email address of the Google account you signed in with. Once I confirm the email came from that account, I will delete your backup and sign-in account within 10 days and reply to let you know.

### What remains afterwards

- Crash reports aren't linked to your account, so they aren't deleted separately. They are deleted automatically after 90 days.
- After Firebase removes deleted account data from its live systems, it removes it from its backup systems within 180 days.
- Data on your device is deleted when you delete it in the app or uninstall the app. Postcard pictures you saved to your gallery or another folder stay until you delete them yourself.

## 6. Your rights

You can ask to see, correct or delete your data, or ask the developer to stop processing it, at any time. You can see, change and delete your habits, records and Kongi in the app yourself. For anything else, email the address below and I will act on it and reply within 10 days.

## 7. How your data is protected

- Everything sent off your device goes over an encrypted connection (HTTPS).
- Firestore security rules let only you, while signed in, read and write your backup.
- App Check blocks requests to the backup server that don't come from the real app.
- The app's logs and crash reports never contain what you typed, email addresses or sign-in tokens.

## 8. Children

Anyone can use Kongi, whatever their age. Signing in with Google and backing up are for people 14 and over: Korean law requires a parent's or guardian's consent before personal information of a child under 14 can be processed, and Kongi has no way to ask for it. Without signing in you can use everything except backup, and your habits, records, Kongi, its house and its postcards stay on your device. If I learn that a child under 14 has backed up data, I will delete it without delay. A parent or guardian can also ask for deletion at the address below.

## 9. Contact

- Name: Debugyu (MinGyu Son)
- Email: [debugyu.dev@gmail.com](mailto:debugyu.dev@gmail.com)

## 10. Changes to this policy

When this policy changes, this page is updated along with its effective date. A change that adds to the data Kongi collects is posted here at least 7 days before it takes effect.
