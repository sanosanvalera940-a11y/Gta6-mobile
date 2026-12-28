extends Node
## Placeholder bridge. The native Rust GDExtension is not included in this build.
## Kept as a harmless stub so the project can be imported and exported without Rust.

func movement_velocity(input: Vector2, speed: float) -> Vector3:
	return Vector3(input.x, 0.0, input.y) * speed

func damage_player(amount: float) -> float:
	return maxf(0.0, 100.0 - amount)

func heal_player(amount: float) -> float:
	return minf(100.0, 100.0 + amount)

func set_wanted_level(level: int) -> int:
	return clampi(level, 0, 5)

func add_wanted_star() -> int:
	return 1

func clear_wanted_level() -> void:
	pass
