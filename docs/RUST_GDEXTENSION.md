# Rust gameplay core

The project now contains a native Rust module exposed to Godot 4 through GDExtension.

## Layout

- `rust/Cargo.toml` — Rust crate manifest.
- `rust/src/lib.rs` — native `RustGameCore` node.
- `bin/game_core.gdextension` — platform library mapping.
- `scripts/rust_gameplay_bridge.gd` — GDScript adapter for gameplay scenes.

## Native API

`RustGameCore` currently provides:
- `movement_velocity(input: Vector2, speed: float) -> Vector3`
- `apply_damage(amount: float) -> float`
- `heal(amount: float) -> float`
- `get_health() -> float`
- `set_wanted_level(level: int) -> int`
- `raise_wanted_level() -> int`
- `get_wanted_level() -> int`
- `clear_wanted_level()`

Wanted level is clamped to 0–5 and health to 0–100.

## Build

The GitHub Actions Android workflow compiles the host Linux library for headless Godot validation and the Android arm64 library for APK export. The Android extension is packaged into the APK as a native shared library.

This is the first native gameplay foundation. It does not yet replace the current touch overlay or provide a playable character; those will be connected in the next gameplay implementation step.
