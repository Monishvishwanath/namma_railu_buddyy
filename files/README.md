#  Namma-Railu Buddy

> **MindMatrix VTU Internship Program — Project #15**
> Android App Development using GenAI · Passenger Guide for Local Trains (Karnataka)


## File Structure

```
namma-railu-buddy/
├── index.html                   ← Complete web app (single file, deploy as-is)
├── package.json                 ← Node dependencies (Capacitor + Firebase)
├── capacitor.config.ts          ← Capacitor Android bridge configuration
├── firebase-integration.js      ← Firestore real-time Platform Ping layer
├── firestore.rules              ← Security rules for Firestore
├── android-template/
│   ├── AndroidManifest.xml      ← All Android permissions (GPS, Alarm, Notification)
│   ├── MainActivity.java        ← Capacitor bridge + permission requests
│   ├── GeofenceAlarmService.java← Foreground service for 5km GPS alarm
│   ├── BootReceiver.java        ← Restarts alarm after device reboot
│   └── build.gradle             ← App-level Gradle (Location + Firebase + signing)
└── README.md                    ← This file
```

### GitHub Pages
```bash
cd namma-railu-buddy
git init
git add index.html
git commit -m "feat: Namma-Railu Buddy initial release"
gh repo create namma-railu-buddy --public --source=. --push

