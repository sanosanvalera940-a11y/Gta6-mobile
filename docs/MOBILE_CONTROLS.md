# Mobile gamepad controls

This is the first touch-control prototype based on the uploaded mission reference.

## Reference observations
- The clip alternates between dialogue/cutscene sections and third-person gameplay.
- Gameplay shows a behind-the-character camera, a lower-left map/HUD area, wanted-level stars at the upper right, and on-screen mission/alert text.
- The outdoor section includes walking/running and a police-alert/combat sequence.
- The clip does not clearly show the original physical/controller mapping, so this prototype uses a conventional mobile gamepad layout rather than claiming to reproduce unseen button bindings.

## Add to a gameplay scene
Instance res://scenes/TouchControls.tscn as the last child of the gameplay CanvasLayer (or directly above the 3D view). Connect:
- move_vector_changed(Vector2) to the player movement controller.
- look_delta(Vector2) to the third-person camera.
- action_changed(StringName, bool) to jump, sprint, interact, crouch, aim and fire handlers.

The HUD is an overlay prototype; it is not yet connected to a player controller because the project does not have a playable character scene/controller at this stage. The minimap panel is a placeholder, not a functioning map.
