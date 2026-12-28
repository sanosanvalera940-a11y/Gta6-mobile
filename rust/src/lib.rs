use godot::prelude::*;

struct GameCoreExtension;

#[gdextension]
unsafe impl ExtensionLibrary for GameCoreExtension {}

/// Native Rust gameplay component exposed to Godot as the RustGameCore node.
#[derive(GodotClass)]
#[class(base=Node)]
struct RustGameCore {
    base: Base<Node>,
    health: f32,
    wanted_level: i32,
}

#[godot_api]
impl INode for RustGameCore {
    fn init(base: Base<Node>) -> Self {
        Self {
            base,
            health: 100.0,
            wanted_level: 0,
        }
    }
}

#[godot_api]
impl RustGameCore {
    /// Returns a world-space movement vector from a 2D input vector.
    #[func]
    fn movement_velocity(&self, input: Vector2, speed: f32) -> Vector3 {
        let direction = input.normalized();
        Vector3::new(direction.x * speed, 0.0, direction.y * speed)
    }

    /// Applies damage and returns the remaining health.
    #[func]
    fn apply_damage(&mut self, amount: f32) -> f32 {
        self.health = (self.health - amount.max(0.0)).clamp(0.0, 100.0);
        self.health
    }

    /// Restores health, capped at 100.
    #[func]
    fn heal(&mut self, amount: f32) -> f32 {
        self.health = (self.health + amount.max(0.0)).clamp(0.0, 100.0);
        self.health
    }

    #[func]
    fn get_health(&self) -> f32 {
        self.health
    }

    /// Sets the wanted level in the inclusive range 0..=5.
    #[func]
    fn set_wanted_level(&mut self, level: i32) -> i32 {
        self.wanted_level = level.clamp(0, 5);
        self.wanted_level
    }

    #[func]
    fn get_wanted_level(&self) -> i32 {
        self.wanted_level
    }

    /// Adds one wanted star, up to five.
    #[func]
    fn raise_wanted_level(&mut self) -> i32 {
        self.wanted_level = (self.wanted_level + 1).min(5);
        self.wanted_level
    }

    /// Clears the wanted level.
    #[func]
    fn clear_wanted_level(&mut self) {
        self.wanted_level = 0;
    }
}
