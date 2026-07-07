package com.tinytots.study3d.gl

/**
 * "Bobo" the cartoon robot buddy - assembled entirely from primitive meshes
 * (sphere head, box body, cylinder legs, cone antenna, small sphere eyes).
 * No external model file is needed; the whole character is procedural geometry.
 */
object MascotMesh {

    class Part(
        val mesh: Geometry.Mesh,
        val color: FloatArray,
        val offsetX: Float,
        val offsetY: Float,
        val offsetZ: Float,
        /** Extra per-part rotation around Y, in degrees, applied on top of the mascot's own spin. */
        val spinPhase: Float = 0f
    )

    private val bodyColor = floatArrayOf(0.25f, 0.62f, 0.95f)
    private val headColor = floatArrayOf(1.00f, 0.85f, 0.35f)
    private val limbColor = floatArrayOf(0.98f, 0.55f, 0.20f)
    private val eyeColor = floatArrayOf(0.05f, 0.08f, 0.12f)
    private val antennaColor = floatArrayOf(0.95f, 0.45f, 0.75f)

    val parts: List<Part> by lazy {
        listOf(
            // body
            Part(Geometry.box(0.9f, 1.0f, 0.6f), bodyColor, 0f, -0.35f, 0f),
            // head
            Part(Geometry.sphere(0.55f, 10, 14), headColor, 0f, 0.55f, 0f),
            // eyes
            Part(Geometry.sphere(0.09f, 6, 8), eyeColor, -0.2f, 0.6f, 0.48f),
            Part(Geometry.sphere(0.09f, 6, 8), eyeColor, 0.2f, 0.6f, 0.48f),
            // antenna stalk + tip
            Part(Geometry.cylinder(0.04f, 0.35f, 8), limbColor, 0f, 1.15f, 0f),
            Part(Geometry.sphere(0.11f, 6, 8), antennaColor, 0f, 1.35f, 0f),
            // arms
            Part(Geometry.cylinder(0.11f, 0.55f, 10), limbColor, -0.58f, -0.2f, 0f),
            Part(Geometry.cylinder(0.11f, 0.55f, 10), limbColor, 0.58f, -0.2f, 0f),
            // legs
            Part(Geometry.cylinder(0.14f, 0.5f, 10), bodyColor, -0.25f, -1.0f, 0f),
            Part(Geometry.cylinder(0.14f, 0.5f, 10), bodyColor, 0.25f, -1.0f, 0f)
        )
    }
}
