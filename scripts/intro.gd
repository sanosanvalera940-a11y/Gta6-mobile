extends Control

const MENU_SCENE := "res://scenes/MainMenu.tscn"
const VIDEO_PATH := "res://assets/intro/intro.ogv"

@onready var video: VideoStreamPlayer = $Video
@onready var skip_button: Button = $SkipButton

var leaving := false

func _ready() -> void:
    skip_button.pressed.connect(_open_menu)
    if ResourceLoader.exists(VIDEO_PATH):
        video.stream = load(VIDEO_PATH)
        video.finished.connect(_open_menu)
        video.play()
    else:
        # Temporary fallback until the intro video is added to the project.
        await get_tree().create_timer(2.0).timeout
        _open_menu()

func _open_menu() -> void:
    if leaving:
        return
    leaving = true
    get_tree().change_scene_to_file(MENU_SCENE)
