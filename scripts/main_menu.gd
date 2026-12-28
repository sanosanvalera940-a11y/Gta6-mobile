extends Control

func _ready() -> void:
    $PlayButton.pressed.connect(_on_play_pressed)

func _on_play_pressed() -> void:
    $PlayButton.text = "СКОРО..."
    $PlayButton.disabled = true
