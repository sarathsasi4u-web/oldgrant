package com.tinytots.study3d.gl

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.cos
import kotlin.math.sin

/**
 * Procedural low-poly mesh generation. Every shape used in the app is built here
 * from plain trigonometry, so the project needs no external 3D model files
 * (.obj/.glb) or textures - it is fully self-contained and buildable from source.
 *
 * Each vertex is interleaved as: position.xyz, normal.xyz (stride = 6 floats).
 */
object Geometry {

    class Mesh(data: FloatArray) {
        val vertexCount: Int = data.size / STRIDE_FLOATS
        val buffer: FloatBuffer = ByteBuffer
            .allocateDirect(data.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(data); position(0) }

        companion object {
            const val STRIDE_FLOATS = 6
            const val STRIDE_BYTES = STRIDE_FLOATS * 4
        }
    }

    private class Builder {
        val data = ArrayList<Float>(256)

        fun vertex(px: Float, py: Float, pz: Float, nx: Float, ny: Float, nz: Float) {
            data.add(px); data.add(py); data.add(pz)
            data.add(nx); data.add(ny); data.add(nz)
        }

        /** Flat-shaded triangle: normal computed from the face winding (great for a low-poly toon look). */
        fun flatTriangle(
            ax: Float, ay: Float, az: Float,
            bx: Float, by: Float, bz: Float,
            cx: Float, cy: Float, cz: Float
        ) {
            val ux = bx - ax; val uy = by - ay; val uz = bz - az
            val vx = cx - ax; val vy = cy - ay; val vz = cz - az
            var nx = uy * vz - uz * vy
            var ny = uz * vx - ux * vz
            var nz = ux * vy - uy * vx
            val len = kotlin.math.sqrt(nx * nx + ny * ny + nz * nz).let { if (it < 1e-6f) 1f else it }
            nx /= len; ny /= len; nz /= len
            vertex(ax, ay, az, nx, ny, nz)
            vertex(bx, by, bz, nx, ny, nz)
            vertex(cx, cy, cz, nx, ny, nz)
        }

        /** Flat-shaded quad, split into two triangles, given corners in CCW order. */
        fun flatQuad(
            ax: Float, ay: Float, az: Float,
            bx: Float, by: Float, bz: Float,
            cx: Float, cy: Float, cz: Float,
            dx: Float, dy: Float, dz: Float
        ) {
            flatTriangle(ax, ay, az, bx, by, bz, cx, cy, cz)
            flatTriangle(ax, ay, az, cx, cy, cz, dx, dy, dz)
        }

        fun build() = Mesh(data.toFloatArray())
    }

    fun cube(size: Float): Mesh {
        val h = size / 2f
        val b = Builder()
        // +X
        b.flatQuad(h, -h, -h, h, h, -h, h, h, h, h, -h, h)
        // -X
        b.flatQuad(-h, -h, h, -h, h, h, -h, h, -h, -h, -h, -h)
        // +Y
        b.flatQuad(-h, h, -h, -h, h, h, h, h, h, h, h, -h)
        // -Y
        b.flatQuad(-h, -h, h, -h, -h, -h, h, -h, -h, h, -h, h)
        // +Z
        b.flatQuad(-h, -h, h, h, -h, h, h, h, h, -h, h, h)
        // -Z
        b.flatQuad(h, -h, -h, -h, -h, -h, -h, h, -h, h, h, -h)
        return b.build()
    }

    fun box(width: Float, height: Float, depth: Float): Mesh {
        val hx = width / 2f; val hy = height / 2f; val hz = depth / 2f
        val b = Builder()
        b.flatQuad(hx, -hy, -hz, hx, hy, -hz, hx, hy, hz, hx, -hy, hz)
        b.flatQuad(-hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz, -hx, -hy, -hz)
        b.flatQuad(-hx, hy, -hz, -hx, hy, hz, hx, hy, hz, hx, hy, -hz)
        b.flatQuad(-hx, -hy, hz, -hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz)
        b.flatQuad(-hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz)
        b.flatQuad(hx, -hy, -hz, -hx, -hy, -hz, -hx, hy, -hz, hx, hy, -hz)
        return b.build()
    }

    /** Smooth-shaded UV sphere: normals equal the outward radial direction. */
    fun sphere(radius: Float, latBands: Int = 12, longBands: Int = 16): Mesh {
        val b = Builder()
        for (lat in 0 until latBands) {
            val theta1 = Math.PI * lat / latBands
            val theta2 = Math.PI * (lat + 1) / latBands
            for (lon in 0 until longBands) {
                val phi1 = 2 * Math.PI * lon / longBands
                val phi2 = 2 * Math.PI * (lon + 1) / longBands

                val p1 = sphericalPoint(radius, theta1, phi1)
                val p2 = sphericalPoint(radius, theta2, phi1)
                val p3 = sphericalPoint(radius, theta2, phi2)
                val p4 = sphericalPoint(radius, theta1, phi2)

                smoothTriangle(b, p1, p4, p3, radius)
                smoothTriangle(b, p1, p3, p2, radius)
            }
        }
        return b.build()
    }

    private fun sphericalPoint(r: Float, theta: Double, phi: Double): FloatArray {
        val x = (r * sin(theta) * cos(phi)).toFloat()
        val y = (r * cos(theta)).toFloat()
        val z = (r * sin(theta) * sin(phi)).toFloat()
        return floatArrayOf(x, y, z)
    }

    private fun smoothTriangle(b: Builder, p1: FloatArray, p2: FloatArray, p3: FloatArray, radius: Float) {
        for (p in arrayOf(p1, p2, p3)) {
            b.vertex(p[0], p[1], p[2], p[0] / radius, p[1] / radius, p[2] / radius)
        }
    }

    fun cone(radius: Float, height: Float, segments: Int = 20): Mesh {
        val b = Builder()
        val top = floatArrayOf(0f, height / 2f, 0f)
        val baseY = -height / 2f
        for (i in 0 until segments) {
            val a1 = 2 * Math.PI * i / segments
            val a2 = 2 * Math.PI * (i + 1) / segments
            val p1 = floatArrayOf((radius * cos(a1)).toFloat(), baseY, (radius * sin(a1)).toFloat())
            val p2 = floatArrayOf((radius * cos(a2)).toFloat(), baseY, (radius * sin(a2)).toFloat())
            // side
            b.flatTriangle(p2[0], p2[1], p2[2], p1[0], p1[1], p1[2], top[0], top[1], top[2])
            // base (fan, facing down)
            b.flatTriangle(0f, baseY, 0f, p1[0], p1[1], p1[2], p2[0], p2[1], p2[2])
        }
        return b.build()
    }

    fun cylinder(radius: Float, height: Float, segments: Int = 20): Mesh {
        val b = Builder()
        val topY = height / 2f
        val baseY = -height / 2f
        for (i in 0 until segments) {
            val a1 = 2 * Math.PI * i / segments
            val a2 = 2 * Math.PI * (i + 1) / segments
            val x1 = (radius * cos(a1)).toFloat(); val z1 = (radius * sin(a1)).toFloat()
            val x2 = (radius * cos(a2)).toFloat(); val z2 = (radius * sin(a2)).toFloat()
            // side quad
            b.flatQuad(x2, baseY, z2, x1, baseY, z1, x1, topY, z1, x2, topY, z2)
            // top fan
            b.flatTriangle(0f, topY, 0f, x2, topY, z2, x1, topY, z1)
            // bottom fan
            b.flatTriangle(0f, baseY, 0f, x1, baseY, z1, x2, baseY, z2)
        }
        return b.build()
    }

    /** Square-base pyramid. */
    fun pyramid(base: Float, height: Float): Mesh {
        val h = base / 2f
        val topY = height / 2f
        val baseY = -height / 2f
        val top = floatArrayOf(0f, topY, 0f)
        val c1 = floatArrayOf(-h, baseY, -h)
        val c2 = floatArrayOf(-h, baseY, h)
        val c3 = floatArrayOf(h, baseY, h)
        val c4 = floatArrayOf(h, baseY, -h)
        val b = Builder()
        b.flatTriangle(c1[0], c1[1], c1[2], c2[0], c2[1], c2[2], top[0], top[1], top[2])
        b.flatTriangle(c2[0], c2[1], c2[2], c3[0], c3[1], c3[2], top[0], top[1], top[2])
        b.flatTriangle(c3[0], c3[1], c3[2], c4[0], c4[1], c4[2], top[0], top[1], top[2])
        b.flatTriangle(c4[0], c4[1], c4[2], c1[0], c1[1], c1[2], top[0], top[1], top[2])
        b.flatQuad(c1[0], c1[1], c1[2], c4[0], c4[1], c4[2], c3[0], c3[1], c3[2], c2[0], c2[1], c2[2])
        return b.build()
    }

    /** Torus (donut) - handy as a fun "ring" shape. */
    fun torus(majorRadius: Float, minorRadius: Float, majorSegments: Int = 20, minorSegments: Int = 12): Mesh {
        val b = Builder()
        for (i in 0 until majorSegments) {
            val u1 = 2 * Math.PI * i / majorSegments
            val u2 = 2 * Math.PI * (i + 1) / majorSegments
            for (j in 0 until minorSegments) {
                val v1 = 2 * Math.PI * j / minorSegments
                val v2 = 2 * Math.PI * (j + 1) / minorSegments
                val p1 = torusPoint(majorRadius, minorRadius, u1, v1)
                val p2 = torusPoint(majorRadius, minorRadius, u2, v1)
                val p3 = torusPoint(majorRadius, minorRadius, u2, v2)
                val p4 = torusPoint(majorRadius, minorRadius, u1, v2)
                b.flatQuad(
                    p1[0], p1[1], p1[2], p4[0], p4[1], p4[2],
                    p3[0], p3[1], p3[2], p2[0], p2[1], p2[2]
                )
            }
        }
        return b.build()
    }

    private fun torusPoint(rMajor: Float, rMinor: Float, u: Double, v: Double): FloatArray {
        val x = ((rMajor + rMinor * cos(v)) * cos(u)).toFloat()
        val y = (rMinor * sin(v)).toFloat()
        val z = ((rMajor + rMinor * cos(v)) * sin(u)).toFloat()
        return floatArrayOf(x, y, z)
    }
}
