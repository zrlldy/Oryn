# Oryn

An Android tablet app for booking the admin department's conference room. The tablet sits beside the door: it shows whether the room is free, and employees book it there.

Oryn is the companion to the AdminDesk web app. The two do not share data yet: Oryn has no server, and everything it saves stays on the tablet.

## Features

- **Room state at a glance:** Available, In use or Closed, with today's schedule.
- **Login:** username and 4-digit PIN. The app logs out after 60 seconds without a touch.
- **Booking:** 30 or 60 minutes, from 8:00 AM to 6:00 PM, today or up to 13 days ahead, without overlaps.
- **Meeting details:** subject, guests who can accept or decline, agenda, description and attached files.
- **Schedule:** day, week and month views, with search.
- **Privacy:** before login, only times are shown, never names or subjects. After login, only the person who booked and the guests see the description, agenda and files.
- **Settings:** room name and employees, behind an admin PIN that is chosen the first time Settings opens.

Oryn sends no messages. Guests see an invitation when they log in on the tablet.

## Requirements

- Android Studio
- A tablet or emulator with Android 7.0 (API 24) or newer

## Run it

Open the project in Android Studio and run `app`.

From a terminal on macOS, use the JDK that comes with Android Studio:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew :app:installDebug
```

On first launch, open **Settings**, choose an admin PIN and add the employees.

## Development

| Task | Command |
|---|---|
| Debug APK | `./gradlew :app:assembleDebug` |
| Unit tests | `./gradlew :app:testDebugUnitTest` |
| Instrumented tests (needs a device) | `./gradlew :app:connectedDebugAndroidTest` |
| Lint | `./gradlew :app:lintDebug` |
| Emulator screen in a browser | `python3 tools/mirror.py` |

Kotlin, XML views with ViewBinding, and Material 3 components in a light purple and lavender palette.

## Documentation

- [Design system](docs/design-system.md)
- [Specs](docs/superpowers/specs): behavior and scope. Where two differ, the newer one is current.
