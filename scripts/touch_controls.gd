extends Control
## Mobile gamepad overlay. Emits analog movement, camera drag and action button states.
signal move_vector_changed(value: Vector2)
signal look_delta(value: Vector2)
signal action_changed(action: StringName, pressed: bool)

const ACTIONS := {
	"JUMP": Vector2(0.78, 0.68),
	"SPRINT": Vector2(0.92, 0.83),
	"INTERACT": Vector2(0.64, 0.84),
	"CROUCH": Vector2(0.64, 0.68),
	"AIM": Vector2(0.78, 0.91),
	"FIRE": Vector2(0.92, 0.94)
}
const JOYSTICK_CENTER := Vector2(0.16, 0.80)
const JOYSTICK_RADIUS := 0.115
const DEAD_ZONE := 0.12
const LOOK_SENSITIVITY := 0.006

var _touch_modes: Dictionary = {}
var _stick_touch := -1
var _look_touch := -1
var _stick_value := Vector2.ZERO
var _stick_origin := Vector2.ZERO
var _button_states: Dictionary = {}
var _mouse_look := false

func _ready() -> void:
	set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	mouse_filter = Control.MOUSE_FILTER_IGNORE
	queue_redraw()

func _input(event: InputEvent) -> void:
	if event is InputEventScreenTouch:
		if event.pressed:
			_begin_pointer(event.index, event.position)
		else:
			_end_pointer(event.index)
	elif event is InputEventScreenDrag:
		_move_pointer(event.index, event.position, event.relative)
	elif event is InputEventMouseButton and event.button_index == MOUSE_BUTTON_LEFT:
		if event.pressed:
			_begin_pointer(-2, event.position)
		else:
			_end_pointer(-2)
	elif event is InputEventMouseMotion and _mouse_look:
		look_delta.emit(event.relative * LOOK_SENSITIVITY)

func _begin_pointer(id: int, pos: Vector2) -> void:
	var size := get_viewport_rect().size
	if pos.x < size.x * 0.40 and pos.y > size.y * 0.48 and _stick_touch == -1:
		_stick_touch = id
		_stick_origin = size * JOYSTICK_CENTER
		_touch_modes[id] = "stick"
		_update_stick(pos)
		queue_redraw()
		return
	var action := _button_at(pos, size)
	if action != &"":
		_touch_modes[id] = String(action)
		_button_states[action] = true
		action_changed.emit(action, true)
		queue_redraw()
		return
	if pos.x > size.x * 0.46 and _look_touch == -1:
		_look_touch = id
		_touch_modes[id] = "look"
		if id == -2:
			_mouse_look = true

func _move_pointer(id: int, pos: Vector2, relative: Vector2) -> void:
	var mode: String = _touch_modes.get(id, "")
	if mode == "stick":
		_update_stick(pos)
	elif mode == "look":
		look_delta.emit(relative * LOOK_SENSITIVITY)

func _end_pointer(id: int) -> void:
	var mode: String = _touch_modes.get(id, "")
	if mode == "stick":
		_stick_touch = -1
		_stick_value = Vector2.ZERO
		move_vector_changed.emit(Vector2.ZERO)
		queue_redraw()
	elif mode == "look":
		_look_touch = -1
		_mouse_look = false
	elif mode != "":
		var action := StringName(mode)
		_button_states[action] = false
		action_changed.emit(action, false)
	_touch_modes.erase(id)

func _update_stick(pos: Vector2) -> void:
	var size := get_viewport_rect().size
	var radius: float = minf(size.x, size.y) * JOYSTICK_RADIUS
	var delta := (pos - _stick_origin).limit_length(radius)
	_stick_value = delta / radius
	if _stick_value.length() < DEAD_ZONE:
		_stick_value = Vector2.ZERO
	else:
		var strength: float = (_stick_value.length() - DEAD_ZONE) / (1.0 - DEAD_ZONE)
		_stick_value = _stick_value.normalized() * strength
	move_vector_changed.emit(_stick_value)
	queue_redraw()

func _button_at(pos: Vector2, size: Vector2) -> StringName:
	var radius: float = minf(size.x, size.y) * 0.055
	for key in ACTIONS:
		if pos.distance_to(size * ACTIONS[key]) <= radius * 1.35:
			return StringName(key)
	return &""

func _draw() -> void:
	var size := get_viewport_rect().size
	var unit: float = minf(size.x, size.y)
	var center := size * JOYSTICK_CENTER
	var radius: float = unit * JOYSTICK_RADIUS
	draw_circle(center, radius, Color(0.08, 0.10, 0.13, 0.34))
	draw_arc(center, radius, 0.0, TAU, 48, Color(0.85, 0.90, 1.0, 0.58), 2.0)
	draw_circle(center + _stick_value * radius, unit * 0.043, Color(0.78, 0.86, 1.0, 0.58))
	for key in ACTIONS:
		var p: Vector2 = size * ACTIONS[key]
		var pressed: bool = _button_states.get(StringName(key), false)
		var fill := Color(0.35, 0.68, 1.0, 0.72) if pressed else Color(0.08, 0.10, 0.13, 0.40)
		draw_circle(p, unit * 0.055, fill)
		draw_arc(p, unit * 0.055, 0.0, TAU, 36, Color(0.9, 0.94, 1.0, 0.72), 2.0)
		draw_string(get_theme_default_font(), p + Vector2(-unit * 0.027, unit * 0.012), key, HORIZONTAL_ALIGNMENT_CENTER, -1, int(unit * 0.022), Color.WHITE)
	draw_rect(Rect2(Vector2(size.x * 0.025, size.y * 0.035), Vector2(size.x * 0.13, size.y * 0.12)), Color(0.02, 0.04, 0.06, 0.42), true)
	draw_rect(Rect2(Vector2(size.x * 0.025, size.y * 0.035), Vector2(size.x * 0.13, size.y * 0.12)), Color(0.8, 0.88, 1.0, 0.42), false, 2.0)
	draw_string(get_theme_default_font(), Vector2(size.x * 0.82, size.y * 0.065), "★ ★", HORIZONTAL_ALIGNMENT_LEFT, -1, int(unit * 0.025), Color(1.0, 0.92, 0.7, 0.9))
