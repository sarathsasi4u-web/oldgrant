# TinyTots 3D

A native Android study app for kids ages 1-6, built with Kotlin + Jetpack Compose,
featuring a hand-written OpenGL ES 2.0 cel-shaded ("cartoon") 3D engine for a
bouncing robot mascot and a set of real, rotating 3D shapes.

The project is 100% self-contained source code - no external 3D model files,
textures, or downloaded art assets are required to build it. All 3D geometry
(cube, sphere, cone, cylinder, pyramid, donut, and the mascot character) is
generated procedurally, and every shading effect (toon banding, rim light,
dark outline) is done with a custom GLSL shader pair.

## Lessons

- **Shapes** - real rotating 3D shapes (tap to cycle colors, hear the shape name)
- **Numbers** - 1 to 10
- **Alphabet** - A to Z with a matching word and emoji
- **Colors** - seven-color palette with matching swatches
- **Animals** - ten animals with their sounds
- **My Stars** - per-lesson progress, all stored locally on-device

Every lesson speaks aloud using the on-device Android TextToSpeech engine, gives a
short chime on every tap, and awards a star (with a bouncy animation) once a child
has visited every item in a lesson - the lesson then resets so it can be repeated.

A simple arithmetic "parent gate" protects the Settings screen from small children.

## Privacy

No ads, no accounts, no analytics, no network access at all (the manifest requests
no `INTERNET` permission). The only thing ever stored is a small local star count
per lesson (Jetpack DataStore), which `Settings -> Reset all stars` can clear.

## Requirements

- Android Studio (Koala or newer) or the Android SDK command line tools
- JDK 17+
- Android SDK Platform 34 and Build-Tools 34.0.0

## Building

```
./gradlew assembleDebug
```

or open the project root in Android Studio and let it sync - the Gradle wrapper
is already checked in, so no separate Gradle install is required.

## Project layout

```
app/src/main/java/com/tinytots/study3d/
  gl/          procedural mesh generation + OpenGL ES toon-shading renderer
  data/        lesson content and local progress storage
  speech/      TextToSpeech wrapper
  audio/       generated tap/success chimes (no audio files needed)
  ui/          Jetpack Compose screens, components, theme
  navigation/  Navigation-Compose routes and NavHost
```
