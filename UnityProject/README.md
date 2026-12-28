# Gta6-mobile — Unity migration

This is a new Unity/C# prototype kept on the `unity-migration` branch. The existing Godot project on `main` is preserved.

## Build APK with GitHub Actions

Unity Android builds require a Unity Personal/Pro license activation. Before running the workflow, add a repository Actions secret named `UNITY_LICENSE` containing the Unity license file contents. Then open Actions → Build Unity Android APK → Run workflow. Download the `Gta6-mobile-Unity-APK` artifact after a successful run.

The initial scene is generated at runtime by `Assets/Scripts/GameBootstrap.cs`. This is only a basic 3D prototype; vehicles, missions, map streaming, audio, save system and production UI are not implemented yet.
