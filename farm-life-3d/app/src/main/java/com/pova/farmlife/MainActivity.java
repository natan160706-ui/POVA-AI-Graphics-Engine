package com.pova.farmlife;

import android.app.Activity;
import android.app.AlertDialog;
import android.opengl.GLSurfaceView;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

public class MainActivity extends Activity {
    private FarmView game;
    private TextView hud;
    private int day = 1, money = 120, seeds = 5, harvest = 0;
    private boolean planted = false, grown = false;
    private String selectedGender = "Belum dipilih";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        showCharacterSelection();
    }

    private void showCharacterSelection() {
        new AlertDialog.Builder(this)
            .setTitle("POVA FARM LIFE — Pilih Karakter")
            .setMessage("Pilih karakter untuk memulai kisah di Lembah Arunika. Model visual dan kostum gender masih tahap pengembangan.")
            .setItems(new String[]{"Laki-laki", "Perempuan"}, (dialog, which) -> {
                selectedGender = which == 0 ? "Laki-laki" : "Perempuan";
                launchFarm();
            })
            .setCancelable(false)
            .show();
    }

    private void launchFarm() {
        FrameLayout root = new FrameLayout(this);
        game = new FarmView();
        root.addView(game);
        hud = new TextView(this);
        hud.setTextColor(Color.WHITE); hud.setTextSize(16);
        hud.setPadding(18,12,18,12);
        hud.setBackgroundColor(0x990D2819);
        updateHud();
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.LEFT);
        root.addView(hud,hp);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.BOTTOM|Gravity.CENTER_VERTICAL);
        controls.setPadding(18,10,18,18);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);
        root.addView(controls,cp);

        LinearLayout pad = new LinearLayout(this);
        pad.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = new LinearLayout(this);
        Button up = control("▲",0,-1), left = control("◀",-1,0), down = control("▼",0,1), right = control("▶",1,0);
        row.addView(left); row.addView(down); row.addView(right);
        pad.addView(up); pad.addView(row);
        controls.addView(pad);
        LinearLayout spacer = new LinearLayout(this);
        controls.addView(spacer,new LinearLayout.LayoutParams(0,1,1));
        Button action = new Button(this); action.setText("TANAM / PANEN");
        action.setTextSize(13); action.setOnClickListener(v -> doAction());
        controls.addView(action);
        Button next = new Button(this); next.setText("HARI BERIKUTNYA");
        next.setTextSize(11); next.setOnClickListener(v -> nextDay());
        controls.addView(next);
        setContentView(root);
    }

    private Button control(String label, final float x, final float z) {
        Button b = new Button(this); b.setText(label);
        b.setTextSize(18); b.setPadding(0,0,0,0);
        b.setOnTouchListener((v,e)->{
            if(e.getAction()==MotionEvent.ACTION_DOWN) game.setMove(x,z);
            if(e.getAction()==MotionEvent.ACTION_UP || e.getAction()==MotionEvent.ACTION_CANCEL) game.setMove(0,0);
            return true;
        });
        return b;
    }

    private void doAction() {
        if (!planted) {
            if(seeds>0){ planted=true; grown=false; seeds--; hud.setText("Benih ditanam! Sirami dengan menunggu hari berikutnya."); }
            else hud.setText("Benih habis. Beli benih dengan hasil panen.");
        } else if (grown) {
            planted=false; grown=false; harvest+=3; money+=45;
            hud.setText("Panen berhasil! +45 koin.");
        } else hud.setText("Tanaman belum matang. Lanjutkan hari.");
        updateHud();
    }
    private void nextDay() {
        day++;
        if(planted) grown=true;
        if(day%3==0) seeds++;
        updateHud();
    }
    private void updateHud() {
        if(hud!=null) hud.setText("POVA FARM LIFE 3D   |   "+selectedGender+"   |   Hari "+day+"\nKoin: "+money+"   Benih: "+seeds+"   Panen: "+harvest);
    }

    class FarmView extends GLSurfaceView {
        FarmRenderer renderer;
        FarmView() {
            super(MainActivity.this);
            setEGLContextClientVersion(2);
            renderer = new FarmRenderer();
            setRenderer(renderer);
            setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        }
        void setMove(float x,float z){ renderer.moveX=x; renderer.moveZ=z; }
    }

    static class FarmRenderer implements GLSurfaceView.Renderer {
        private final float[] projection=new float[16], view=new float[16], model=new float[16], mv=new float[16], mvp=new float[16];
        private FloatBuffer cube;
        private int program, posHandle, mvpHandle, colorHandle;
        volatile float moveX=0, moveZ=0;
        float px=0, pz=4, facing=0;
        boolean planted=false;
        private static final float[] VERTICES={
            -.5f,-.5f,-.5f, .5f,-.5f,-.5f, .5f,.5f,-.5f, -.5f,-.5f,-.5f, .5f,.5f,-.5f, -.5f,.5f,-.5f,
            -.5f,-.5f,.5f, .5f,-.5f,.5f, .5f,.5f,.5f, -.5f,-.5f,.5f, .5f,.5f,.5f, -.5f,.5f,.5f,
            -.5f,-.5f,-.5f, -.5f,.5f,-.5f, -.5f,.5f,.5f, -.5f,-.5f,-.5f, -.5f,.5f,.5f, -.5f,-.5f,.5f,
            .5f,-.5f,-.5f, .5f,.5f,-.5f, .5f,.5f,.5f, .5f,-.5f,-.5f, .5f,.5f,.5f, .5f,-.5f,.5f,
            -.5f,-.5f,-.5f, -.5f,-.5f,.5f, .5f,-.5f,.5f, -.5f,-.5f,-.5f, .5f,-.5f,.5f, .5f,-.5f,-.5f,
            -.5f,.5f,-.5f, -.5f,.5f,.5f, .5f,.5f,.5f, -.5f,.5f,-.5f, .5f,.5f,.5f, .5f,.5f,-.5f
        };
        @Override public void onSurfaceCreated(javax.microedition.khronos.opengles.GL10 gl, javax.microedition.khronos.egl.EGLConfig cfg) {
            GLES20.glClearColor(0.55f,0.78f,0.94f,1f);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            String vs="attribute vec4 aPosition; uniform mat4 uMVP; void main(){ gl_Position=uMVP*aPosition; }";
            String fs="precision mediump float; uniform vec4 uColor; void main(){ gl_FragColor=uColor; }";
            int v=shader(GLES20.GL_VERTEX_SHADER,vs), f=shader(GLES20.GL_FRAGMENT_SHADER,fs);
            program=GLES20.glCreateProgram(); GLES20.glAttachShader(program,v); GLES20.glAttachShader(program,f); GLES20.glLinkProgram(program);
            posHandle=GLES20.glGetAttribLocation(program,"aPosition");
            mvpHandle=GLES20.glGetUniformLocation(program,"uMVP");
            colorHandle=GLES20.glGetUniformLocation(program,"uColor");
            cube=ByteBuffer.allocateDirect(VERTICES.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            cube.put(VERTICES).position(0);
        }
        int shader(int type,String src){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,src);GLES20.glCompileShader(s);return s;}
        @Override public void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 gl,int w,int h){
            GLES20.glViewport(0,0,w,h); Matrix.perspectiveM(projection,0,48f,(float)w/Math.max(1,h),0.1f,100f);
        }
        @Override public void onDrawFrame(javax.microedition.khronos.opengles.GL10 gl){
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
            px+=moveX*0.075f; pz+=moveZ*0.075f;
            px=Math.max(-13,Math.min(13,px)); pz=Math.max(-13,Math.min(13,pz));
            Matrix.setLookAtM(view,0,px+8,10,pz+12,px,0,pz-1,0,1,0);
            GLES20.glUseProgram(program);
            draw(0,-.35f,0,36,.5f,36,new float[]{.25f,.56f,.25f,1}); // grass
            // farmhouse, walls and roof
            draw(-6,1,-6,4,2.5f,4,new float[]{.88f,.72f,.48f,1});
            draw(-6,2.8f,-6,4.5f,.65f,4.5f,new float[]{.55f,.18f,.12f,1});
            draw(-6,0.8f,-3.94f,1,.9f,.12f,new float[]{.25f,.13f,.08f,1});
            // field plots
            draw(0,-.04f,-3,5,.12f,4,new float[]{.32f,.22f,.12f,1});
            draw(0,-.01f,-3,4.5f,.05f,3.5f,new float[]{.43f,.29f,.14f,1});
            // rows and plants
            for(int i=0;i<3;i++) for(int j=0;j<3;j++){
                float x=-1.4f+i*1.4f, z=-4.1f+j*1.1f;
                draw(x,.18f,z,.12f,.35f,.12f,new float[]{.18f,.48f,.12f,1});
                draw(x,.38f,z,.42f,.22f,.32f,new float[]{.28f,.68f,.18f,1});
            }
            // pond, path and fence
            draw(7,-.08f,-5,5,.12f,4,new float[]{.18f,.55f,.78f,1});
            draw(0,-.05f,3,2,.1f,18,new float[]{.68f,.56f,.36f,1});
            for(int i=-9;i<=9;i+=3){draw(i,.35f,-10,.12f,.8f,.12f,new float[]{.72f,.55f,.3f,1});draw(i,.35f,10,.12f,.8f,.12f,new float[]{.72f,.55f,.3f,1});}
            // trees
            tree(-10,-5); tree(10,-9); tree(11,4); tree(-10,8); tree(4,-11);
            // player: stylized 3D farmer
            draw(px,.45f,pz,.65f,.9f,.48f,new float[]{.18f,.32f,.78f,1});
            draw(px,1.12f,pz,.48f,.48f,.46f,new float[]{.91f,.68f,.49f,1});
            draw(px,1.42f,pz,.62f,.16f,.62f,new float[]{.83f,.22f,.12f,1});
            draw(px-.2f,-.05f,pz,.2f,.45f,.22f,new float[]{.22f,.18f,.14f,1});
            draw(px+.2f,-.05f,pz,.2f,.45f,.22f,new float[]{.22f,.18f,.14f,1});
        }
        void tree(float x,float z){
            draw(x,.65f,z,.35f,1.4f,.35f,new float[]{.35f,.2f,.1f,1});
            draw(x,1.65f,z,1.8f,1.8f,1.8f,new float[]{.12f,.42f,.16f,1});
            draw(x-.5f,1.35f,z+.2f,1.1f,1.1f,1.1f,new float[]{.16f,.5f,.18f,1});
        }
        void draw(float x,float y,float z,float sx,float sy,float sz,float[] color){
            Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz);
            Matrix.multiplyMM(mv,0,view,0,model,0); Matrix.multiplyMM(mvp,0,projection,0,mv,0);
            GLES20.glUniformMatrix4fv(mvpHandle,1,false,mvp,0); GLES20.glUniform4fv(colorHandle,1,color,0);
            GLES20.glEnableVertexAttribArray(posHandle); cube.position(0);
            GLES20.glVertexAttribPointer(posHandle,3,GLES20.GL_FLOAT,false,0,cube);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36);
        }
    }
}
