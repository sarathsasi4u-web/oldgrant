package com.tinytots.study3d.gl

/** The 3D shapes taught in the Shapes lesson, each backed by a procedurally generated mesh. */
enum class ShapeKind(val displayName: String, val emoji: String) {
    CUBE("Cube", "■"),
    SPHERE("Ball", "⚽"),
    CONE("Cone", "🍦"),
    CYLINDER("Cylinder", "🪣"),
    PYRAMID("Pyramid", "🔺"),
    TORUS("Donut", "🍩");

    fun buildMesh(): Geometry.Mesh = when (this) {
        CUBE -> Geometry.cube(1.4f)
        SPHERE -> Geometry.sphere(0.85f)
        CONE -> Geometry.cone(0.8f, 1.4f)
        CYLINDER -> Geometry.cylinder(0.7f, 1.3f)
        PYRAMID -> Geometry.pyramid(1.4f, 1.4f)
        TORUS -> Geometry.torus(0.7f, 0.3f)
    }
}

/** A friendly rainbow palette kids can cycle through by tapping a shape. */
val KID_COLOR_PALETTE: List<FloatArray> = listOf(
    floatArrayOf(0.98f, 0.42f, 0.42f), // red
    floatArrayOf(1.00f, 0.65f, 0.15f), // orange
    floatArrayOf(1.00f, 0.85f, 0.20f), // yellow
    floatArrayOf(0.35f, 0.78f, 0.45f), // green
    floatArrayOf(0.25f, 0.62f, 0.95f), // blue
    floatArrayOf(0.65f, 0.45f, 0.90f), // purple
    floatArrayOf(0.95f, 0.45f, 0.75f)  // pink
)

val KID_COLOR_NAMES: List<String> = listOf(
    "Red", "Orange", "Yellow", "Green", "Blue", "Purple", "Pink"
)
