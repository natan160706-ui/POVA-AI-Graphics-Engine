package com.pova.bussidasset;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.zip.*;

public class MainActivity extends Activity {
    private static final int PICK_ARCHIVE=10, PICK_REPLACEMENT=11, CREATE_OUTPUT=12;
    private Uri archiveUri, replacementUri;
    private EditText entryPath;
    private TextView status;
    private Button buildButton;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(24,28,24,24);
        root.setBackgroundColor(0xFF101820);
        TextView title=new TextView(this); title.setText("POVA BUSSID ASSET EDITOR"); title.setTextSize(23); title.setTextColor(0xFFFFFFFF); title.setTypeface(null,1);
        root.addView(title);
        TextView sub=new TextView(this); sub.setText("Ganti satu file di dalam arsip ZIP tanpa membongkar struktur file lainnya."); sub.setTextColor(0xFFB8C7D9); sub.setTextSize(14); sub.setPadding(0,10,0,18); root.addView(sub);
        addButton(root,"1. PILIH ARSIP ZIP / MOD",v->pick(PICK_ARCHIVE));
        addButton(root,"2. PILIH FILE ASET PENGGANTI",v->pick(PICK_REPLACEMENT));
        TextView label=new TextView(this); label.setText("Nama/lokasi file di dalam ZIP (contoh: assets/environment/clouds.png)"); label.setTextColor(0xFFFFFFFF); label.setPadding(0,18,0,8); root.addView(label);
        entryPath=new EditText(this); entryPath.setSingleLine(true); entryPath.setHint("path/file_di_dalam_zip"); entryPath.setTextColor(0xFFFFFFFF); entryPath.setHintTextColor(0xFF8795A5); root.addView(entryPath);
        buildButton=new Button(this); buildButton.setText("3. BUAT ZIP HASIL EDIT"); buildButton.setOnClickListener(v->createOutput()); root.addView(buildButton);
        status=new TextView(this); status.setTextColor(0xFFB8C7D9); status.setText("Status: belum ada file dipilih."); status.setPadding(0,18,0,0); root.addView(status);
        TextView note=new TextView(this); note.setTextColor(0xFFFFD27A); note.setTextSize(12); note.setPadding(0,20,0,0);
        note.setText("Catatan: versi awal mendukung arsip ZIP yang tidak terenkripsi. File OBB/PACK khusus, Unity bundle, atau aset terenkripsi belum didukung. Selalu simpan salinan asli dan gunakan aset milik sendiri/yang diizinkan.");
        root.addView(note);
        setContentView(root);
    }
    private void addButton(LinearLayout root,String text, android.view.View.OnClickListener l){ Button b=new Button(this); b.setText(text); b.setOnClickListener(l); root.addView(b); }
    private void pick(int code){ Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,code); }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data); if(result!=RESULT_OK||data==null)return;
        Uri u=data.getData(); if(u==null)return;
        try { getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch(Exception ignored){}
        if(request==PICK_ARCHIVE){ archiveUri=u; status.setText("Arsip ZIP dipilih. Pilih file pengganti."); }
        if(request==PICK_REPLACEMENT){ replacementUri=u; status.setText("File pengganti dipilih. Isi path file target di dalam ZIP."); }
        if(request==CREATE_OUTPUT){ Uri out=u; new Thread(()->writeZip(out)).start(); }
    }
    private void createOutput(){
        if(archiveUri==null||replacementUri==null||entryPath.getText().toString().trim().isEmpty()){ status.setText("Pilih ZIP, file pengganti, dan isi path target terlebih dahulu."); return; }
        Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT); i.setType("application/zip"); i.addCategory(Intent.CATEGORY_OPENABLE); i.putExtra(Intent.EXTRA_TITLE,"BUSSID_ASSET_EDITED.zip"); startActivityForResult(i,CREATE_OUTPUT);
    }
    private void writeZip(Uri out){
        runOnUiThread(()->{buildButton.setEnabled(false);status.setText("Sedang memproses ZIP...");});
        String target=entryPath.getText().toString().trim().replace("\\\\","/");
        boolean found=false; byte[] buffer=new byte[8192];
        try(InputStream raw=getContentResolver().openInputStream(archiveUri);
            ZipInputStream zin=new ZipInputStream(new BufferedInputStream(raw));
            OutputStream os=getContentResolver().openOutputStream(out);
            ZipOutputStream zout=new ZipOutputStream(new BufferedOutputStream(os))){
            ZipEntry e;
            while((e=zin.getNextEntry())!=null){
                ZipEntry ne=new ZipEntry(e.getName()); if(e.getTime()>0)ne.setTime(e.getTime());
                zout.putNextEntry(ne);
                if(!e.isDirectory() && e.getName().equals(target)){
                    try(InputStream rep=getContentResolver().openInputStream(replacementUri)){ int n; while((n=rep.read(buffer))>0)zout.write(buffer,0,n); }
                    found=true;
                } else if(!e.isDirectory()) { int n; while((n=zin.read(buffer))>0)zout.write(buffer,0,n); }
                zout.closeEntry(); zin.closeEntry();
            }
            zout.finish();
            final boolean ok=found;
            runOnUiThread(()->status.setText(ok?"Selesai! File target berhasil diganti. ZIP hasil tersimpan.":"GAGAL: path target tidak ditemukan di ZIP. Cek ejaan dan huruf besar/kecil."));
        } catch(Exception ex){ runOnUiThread(()->status.setText("Gagal memproses: "+ex.getMessage())); }
        finally { runOnUiThread(()->buildButton.setEnabled(true)); }
    }
}
