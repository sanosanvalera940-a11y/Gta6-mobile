extends Node
## Small GDScript adapter for the native Rust gameplay module.
## Add this node to a gameplay scene after the GDExtension library is built.

var core: RustGameCore

func _ready() -> void:
    core = RustGameCore.new()
    add_child(core)

func movement_velocity(input: Vector2, speed: float) -> Vector3:
    return core.movement_velocity(input, speed)

func damage_player(amount: float) -> float:
    return core.apply_damage(amount)

func heal_player(amount: float) -> float:
    return core.heal(amount)

func set_wanted_level(level: int) -> int:
    return core.set_wanted_level(level)

func add_wanted_star() -> int:
    return core.raise_wanted_level()

func clear_wanted_level() -> void:
    core.clear_wanted_level()
