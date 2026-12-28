package com.kibork.gta6mobile

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class CityRenderer : GLSurfaceView.Renderer {
    private val view = FloatArray(16)
    private val projection = FloatArray(16)
    private val vp = FloatArray(16)
    private var program = 0
    private var aPosition = 0
    private var aColor = 0
    private var uMvp = 0
    private var playerX = 0f
    private var playerZ = 0f
    private var yaw = 0f
    private var pitch = 0.45f
    private var lastX = 0f
    private var lastY = 0f
    private var moving = false
    private val vertices = floatArrayOf(
        -0.5f,0f,-0.5f, 0.5f,0f,-0.5f, 0.5f,1f,-0.5f, -0.5f,0f,-0.5f, 0.5f,1f,-0.5f, -0.5f,1f,-0.5f,
        -0.5f,0f,0.5f, 0.5f,0f,0.5f, 0.5f,1f,0.5f, -0.5f,0f,0.5f, 0.5f,1f,0.5f, -0.5f,1f,0.5f,
        -0.5f,0f,-0.5f, -0.5f,0f,0.5f, -0.5f,1f,0.5f, -0.5f,0f,-0.5f, -0.5f,1f,0.5f, -0.5f,1f,-0.5f,
        0.5f,0f,-0.5f, 0.5f,0f,0.5f, 0.5f,1f,0.5f, 0.5f,0f,-0.5f, 0.5f,1f,0.5f, 0.5f,1f,-0.5f,
        -0.5f,1f,-0.5f, 0.5f,1f,-0.5f, 0.5f,1f,0.5f, -0.5f,1f,-0.5f, 0.5f,1f,0.5f, -0.5f,1f,0.5f,
        -0.5f,0f,-0.5f, 0.5f,0f,-0.5f, 0.5f,0f,0.5f, -0.5f,0f,-0.5f, 0.5f,0f,0.5f, -0.5f,0f,0.5f
    )
    private val buffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().put(vertices).also { it.position(0) }
    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.40f, 0.66f, 0.82f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        val vs = "attribute vec3 aPosition; uniform mat4 uMvp; void main(){ gl_Position=uMvp*vec4(aPosition,1.0); }"
        val fs = "precision mediump float; uniform vec4 uColor; void main(){ gl_FragColor=uColor; }"
        val v = shader(GLES20.GL_VERTEX_SHADER, vs); val f = shader(GLES20.GL_FRAGMENT_SHADER, fs)
        program = GLES20.glCreateProgram(); GLES20.glAttachShader(program,v); GLES20.glAttachShader(program,f); GLES20.glLinkProgram(program)
        aPosition = GLES20.glGetAttribLocation(program,"aPosition"); uMvp = GLES20.glGetUniformLocation(program,"uMvp"); aColor = GLES20.glGetUniformLocation(program,"uColor")
    }
    private fun shader(type:Int, source:String):Int { val s=GLES20.glCreateShader(type); GLES20.glShaderSource(s,source); GLES20.glCompileShader(s); return s }
    override fun onSurfaceChanged(gl:GL10?, width:Int, height:Int) { GLES20.glViewport(0,0,width,height); Matrix.perspectiveM(projection,0,62f,width.toFloat()/height.coerceAtLeast(1),0.1f,250f) }
    override fun onDrawFrame(gl:GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        val cx=playerX+sin(yaw)*12f; val cz=playerZ-cos(yaw)*12f
        Matrix.setLookAtM(view,0,cx,9f+pitch*5f,cz,playerX,0f,playerZ,0f,1f,0f)
        Matrix.multiplyMM(vp,0,projection,0,view,0)
        draw(0f,-0.08f,0f,180f,0.1f,180f,0.20f,0.34f,0.24f)
        for (i in -5..5) for (j in -5..5) {
            if ((i+j)%3==0) continue
            val h=2f+((i*i+j*j)%5)
            draw(i*13f,h/2f,j*13f,5f,h,5f,0.36f,0.38f,0.43f)
        }
        draw(playerX,0.9f,playerZ,0.8f,1.8f,0.8f,0.86f,0.70f,0.52f)
    }
    private fun draw(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        val model=FloatArray(16); val mvp=FloatArray(16)
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz)
        Matrix.multiplyMM(mvp,0,vp,0,model,0)
        GLES20.glUseProgram(program); GLES20.glUniformMatrix4fv(uMvp,1,false,mvp,0); GLES20.glUniform4f(aColor,r,g,b,1f)
        GLES20.glEnableVertexAttribArray(aPosition); GLES20.glVertexAttribPointer(aPosition,3,GLES20.GL_FLOAT,false,0,buffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,vertices.size/3); GLES20.glDisableVertexAttribArray(aPosition)
    }
    fun touch(x:Float,y:Float,w:Int,h:Int,down:Boolean) { moving=down; lastX=x; lastY=y }
    fun drag(x:Float,y:Float,w:Int,h:Int) {
        val dx=x-lastX; val dy=y-lastY
        if (lastX>w*0.48f) { yaw-=dx*0.004f; pitch=(pitch-dy*0.002f).coerceIn(0.1f,1.2f) }
        else if (moving) { playerX+=dx*0.035f; playerZ+=dy*0.035f }
        lastX=x; lastY=y
    }
}
