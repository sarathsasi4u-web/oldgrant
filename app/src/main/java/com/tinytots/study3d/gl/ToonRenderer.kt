package com.tinytots.study3d.gl

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.sin

private const val VERTEX_SHADER = """
    uniform mat4 uMVPMatrix;
    uniform mat4 uMVMatrix;
    uniform mat3 uNormalMatrix;
    uniform float uOutlineWidth;
    attribute vec3 aPosition;
    attribute vec3 aNormal;
    varying vec3 vNormal;
    varying vec3 vViewPos;
    void main() {
        vec3 pos = aPosition + aNormal * uOutlineWidth;
        vViewPos = (uMVMatrix * vec4(pos, 1.0)).xyz;
        vNormal = normalize(uNormalMatrix * aNormal);
        gl_Position = uMVPMatrix * vec4(pos, 1.0);
    }
"""

private const val FRAGMENT_SHADER = """
    precision mediump float;
    varying vec3 vNormal;
    varying vec3 vViewPos;
    uniform vec3 uColor;
    uniform float uIsOutline;
    void main() {
        if (uIsOutline > 0.5) {
            gl_FragColor = vec4(0.06, 0.05, 0.09, 1.0);
            return;
        }
        vec3 N = normalize(vNormal);
        vec3 L = normalize(vec3(0.45, 0.65, 0.85));
        float diff = max(dot(N, L), 0.0);
        float band;
        if (diff > 0.85) {
            band = 1.05;
        } else if (diff > 0.5) {
            band = 0.8;
        } else if (diff > 0.22) {
            band = 0.55;
        } else {
            band = 0.35;
        }
        vec3 V = normalize(-vViewPos);
        float rim = smoothstep(0.5, 1.0, 1.0 - max(dot(N, V), 0.0));
        vec3 finalColor = uColor * band + vec3(1.0) * rim * 0.30;
        gl_FragColor = vec4(clamp(finalColor, 0.0, 1.0), 1.0);
    }
"""

/**
 * Shared cartoon "toon shading" pipeline: quantized (banded) lighting plus a rim
 * highlight, and a dark inverted-hull outline pass around every mesh. This is
 * what gives the plain procedural geometry its 3D-cartoon look.
 */
abstract class BaseToonRenderer : GLSurfaceView.Renderer {

    protected var program = 0
    private var aPositionLoc = 0
    private var aNormalLoc = 0
    private var uMvpLoc = 0
    private var uMvLoc = 0
    private var uNormalMatrixLoc = 0
    private var uColorLoc = 0
    private var uIsOutlineLoc = 0
    private var uOutlineWidthLoc = 0

    protected val projectionMatrix = FloatArray(16)
    protected val viewMatrix = FloatArray(16)

    protected open val clearColor = floatArrayOf(0.95f, 0.97f, 1.0f, 1.0f)
    protected open val cameraDistance = 4.2f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(clearColor[0], clearColor[1], clearColor[2], clearColor[3])
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)

        program = createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        aPositionLoc = GLES20.glGetAttribLocation(program, "aPosition")
        aNormalLoc = GLES20.glGetAttribLocation(program, "aNormal")
        uMvpLoc = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        uMvLoc = GLES20.glGetUniformLocation(program, "uMVMatrix")
        uNormalMatrixLoc = GLES20.glGetUniformLocation(program, "uNormalMatrix")
        uColorLoc = GLES20.glGetUniformLocation(program, "uColor")
        uIsOutlineLoc = GLES20.glGetUniformLocation(program, "uIsOutline")
        uOutlineWidthLoc = GLES20.glGetUniformLocation(program, "uOutlineWidth")

        Matrix.setLookAtM(viewMatrix, 0, 0f, 0f, cameraDistance, 0f, 0f, 0f, 0f, 1f, 0f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        if (width == 0 || height == 0) return
        GLES20.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.toFloat()
        Matrix.perspectiveM(projectionMatrix, 0, 45f, aspect, 0.5f, 20f)
    }

    protected fun drawPart(mesh: Geometry.Mesh, color: FloatArray, modelMatrix: FloatArray) {
        val mv = FloatArray(16)
        Matrix.multiplyMM(mv, 0, viewMatrix, 0, modelMatrix, 0)
        val mvp = FloatArray(16)
        Matrix.multiplyMM(mvp, 0, projectionMatrix, 0, mv, 0)
        val normalMatrix = computeNormalMatrix3(mv)

        val buffer = mesh.buffer
        buffer.position(0)
        GLES20.glVertexAttribPointer(aPositionLoc, 3, GLES20.GL_FLOAT, false, Geometry.Mesh.STRIDE_BYTES, buffer)
        GLES20.glEnableVertexAttribArray(aPositionLoc)
        buffer.position(3)
        GLES20.glVertexAttribPointer(aNormalLoc, 3, GLES20.GL_FLOAT, false, Geometry.Mesh.STRIDE_BYTES, buffer)
        GLES20.glEnableVertexAttribArray(aNormalLoc)

        GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvp, 0)
        GLES20.glUniformMatrix4fv(uMvLoc, 1, false, mv, 0)
        GLES20.glUniformMatrix3fv(uNormalMatrixLoc, 1, false, normalMatrix, 0)
        GLES20.glUniform3fv(uColorLoc, 1, color, 0)

        // Pass 1: inverted-hull outline (front faces culled, mesh pushed out along its normals).
        GLES20.glCullFace(GLES20.GL_FRONT)
        GLES20.glUniform1f(uIsOutlineLoc, 1f)
        GLES20.glUniform1f(uOutlineWidthLoc, 0.035f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)

        // Pass 2: normal cel-shaded surface.
        GLES20.glCullFace(GLES20.GL_BACK)
        GLES20.glUniform1f(uIsOutlineLoc, 0f)
        GLES20.glUniform1f(uOutlineWidthLoc, 0f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
    }

    private fun computeNormalMatrix3(mv: FloatArray): FloatArray {
        val inverted = FloatArray(16)
        Matrix.invertM(inverted, 0, mv, 0)
        val transposed = FloatArray(16)
        Matrix.transposeM(transposed, 0, inverted, 0)
        return floatArrayOf(
            transposed[0], transposed[1], transposed[2],
            transposed[4], transposed[5], transposed[6],
            transposed[8], transposed[9], transposed[10]
        )
    }

    private fun createProgram(vertexSrc: String, fragmentSrc: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSrc)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)
        return prog
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }
}

/** Thread-safe (GL render thread reads, UI thread writes) state for the single-shape scene. */
class ShapeSceneState(initialShape: ShapeKind) {
    @Volatile var shape: ShapeKind = initialShape
        private set
    @Volatile var mesh: Geometry.Mesh = initialShape.buildMesh()
        private set
    @Volatile var color: FloatArray = KID_COLOR_PALETTE[4]
    @Volatile var spin: Boolean = true

    fun setShape(newShape: ShapeKind) {
        shape = newShape
        mesh = newShape.buildMesh()
    }

    fun cycleColor(): Int {
        val currentIndex = KID_COLOR_PALETTE.indexOfFirst { it === color }.coerceAtLeast(0)
        val nextIndex = (currentIndex + 1) % KID_COLOR_PALETTE.size
        color = KID_COLOR_PALETTE[nextIndex]
        return nextIndex
    }
}

/** Renders a single rotating, cel-shaded 3D shape - used by the Shapes lesson. */
class ShapeToonRenderer(private val state: ShapeSceneState) : BaseToonRenderer() {
    override val clearColor = floatArrayOf(0.93f, 0.97f, 1.0f, 1.0f)
    private var angle = 0f
    private var lastTimeNanos = 0L

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        val now = System.nanoTime()
        val dt = if (lastTimeNanos == 0L) 0f else (now - lastTimeNanos) / 1_000_000_000f
        lastTimeNanos = now
        if (state.spin) angle += dt * 38f
        val breathe = 1f + 0.045f * sin(now / 1_000_000_000.0 * 1.6).toFloat()

        val model = FloatArray(16)
        Matrix.setIdentityM(model, 0)
        Matrix.rotateM(model, 0, angle, 0.35f, 1f, 0.12f)
        Matrix.scaleM(model, 0, breathe, breathe, breathe)

        drawPart(state.mesh, state.color, model)
    }
}

/** Renders the bobbing, spinning cartoon robot mascot used throughout the app. */
class MascotToonRenderer : BaseToonRenderer() {
    override val clearColor = floatArrayOf(0f, 0f, 0f, 0f)
    private var angle = 0f
    private var time = 0f
    private var lastTimeNanos = 0L

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        val now = System.nanoTime()
        val dt = if (lastTimeNanos == 0L) 0f else (now - lastTimeNanos) / 1_000_000_000f
        lastTimeNanos = now
        time += dt
        angle += dt * 22f
        val bob = sin(time * 2.2f) * 0.09f

        for (part in MascotMesh.parts) {
            val model = FloatArray(16)
            Matrix.setIdentityM(model, 0)
            Matrix.translateM(model, 0, 0f, bob, 0f)
            Matrix.rotateM(model, 0, angle, 0f, 1f, 0f)
            Matrix.translateM(model, 0, part.offsetX, part.offsetY, part.offsetZ)
            drawPart(part.mesh, part.color, model)
        }
    }
}
