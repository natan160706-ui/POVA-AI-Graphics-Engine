package com.pova.bussidasset;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public class MainActivity extends Activity {
    private static final int PICK_ARCHIVE=10, PICK_REPLACEMENT=11, CREATE_OUTPUT=12;
    private Uri archiveUri, replacementUri;
    private EditText entryPath;
    private TextView status;
    private Button buildButton, listButton;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(22,24,22,22);
        root.setBackgroundColor(0xFF101820);
        TextView title=new TextView(this); title.setText("POVA BUSSID ASSET EDITOR"); title.setTextSize(22); title.setTextColor(0xFFFFFFFF); title.setTypeface(null,1); root.addView(title);
        TextView sub=new TextView(this); sub.setText("Ganti file aset di dalam arsip ZIP langsung dari HP. Tidak perlu root."); sub.setTextColor(0xFFB8C7D9); sub.setTextSize(14); sub.setPadding(0,8,0,14); root.addView(sub);
        addButton(root,"1. PILIH ARSIP ZIP",v->pick(PICK_ARCHIVE));
        listButton=new Button(this); listButton.setText("2. LIHAT ISI ZIP / PILIH FILE TARGET"); listButton.setEnabled(false); listButton.setOnClickListener(v->listEntries()); root.addView(listButton);
        addButton(root,"3. PILIH FILE ASET PENGGANTI",v->pick(PICK_REPLACEMENT));
        TextView label=new TextView(this); label.setText("Path file target di dalam ZIP"); label.setTextColor(0xFFFFFFFF); label.setPadding(0,14,0,6); root.addView(label);
        entryPath=new EditText(this); entryPath.setSingleLine(true); entryPath.setHint("Pilih dari daftar isi ZIP"); entryPath.setTextColor(0xFFFFFFFF); entryPath.setHintTextColor(0xFF8795A5); root.addView(entryPath);
        buildButton=new Button(this); buildButton.setText("4. SIMPAN ZIP HASIL EDIT"); buildButton.setOnClickListener(v->createOutput()); root.addView(buildButton);
        status=new TextView(this); status.setTextColor(0xFFB8C7D9); status.setText("Status: pilih arsip ZIP terlebih dahulu."); status.setPadding(0,14,0,0); root.addView(status);
        TextView note=new TextView(this); note.setTextColor(0xFFFFD27A); note.setTextSize(12); note.setPadding(0,16,0,0);
        note.setText("BATASAN: hanya mengganti file biasa di dalam ZIP tanpa enkripsi. Belum bisa membongkar Unity AssetBundle, OBB/PACK khusus, file terenkripsi, atau format proprietary BUSSID. Mengganti file dengan format/ukuran tidak cocok bisa membuat game error. Backup file asli dan gunakan aset yang kamu punya izin untuk pakai.");
        root.addView(note); setContentView(root);
    }
    private void addButton(LinearLayout root,String text, android.view.View.OnClickListener l){ Button b=new Button(this); b.setText(text); b.setOnClickListener(l); root.addView(b); }
    private void pick(int code){ Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,code); }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data); if(result!=RESULT_OK||data==null)return;
        Uri u=data.getData(); if(u==null)return;
        try { getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch(Exception ignored){}
        if(request==PICK_ARCHIVE){ archiveUri=u; listButton.setEnabled(true); status.setText("Arsip dipilih. Tekan LIHAT ISI ZIP untuk mencari file target."); }
        else if(request==PICK_REPLACEMENT){ replacementUri=u; status.setText("File pengganti dipilih."); }
        else if(request==CREATE_OUTPUT){ new Thread(()->writeZip(u)).start(); }
    }
    private void listEntries(){
        if(archiveUri==null)return;
        status.setText("Membaca daftar isi ZIP...");
        new Thread(()->{
            ArrayList<String> names=new ArrayList<>();
            try(InputStream in=getContentResolver().openInputStream(archiveUri); ZipInputStream zip=new ZipInputStream(new BufferedInputStream(in))){
                ZipEntry e; while((e=zip.getNextEntry())!=null){ if(!e.isDirectory()) names.add(e.getName()); zip.closeEntry(); }
                runOnUiThread(()->{
                    if(names.isEmpty()){status.setText("ZIP kosong atau format tidak terbaca.");return;}
                    String[] items=names.toArray(new String[0]);
                    new AlertDialog.Builder(this).setTitle("Pilih file target ("+items.length+")").setItems(items,(d,which)->{entryPath.setText(items[which]);status.setText("Target dipilih: "+items[which]);}).setPositiveButton("Tutup",null).show();
                    status.setText("Ditemukan "+items.length+" file. Pilih target dari daftar.");
                });
            }catch(Exception ex){runOnUiThread(()->status.setText("Tidak bisa membaca ZIP: "+ex.getMessage()));}
        }).start();
    }
    private void createOutput(){
        if(archiveUri==null||replacementUri==null||entryPath.getText().toString().trim().isEmpty()){status.setText("Pilih ZIP, file pengganti, dan file target.");return;}
        Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT); i.setType("application/zip"); i.addCategory(Intent.CATEGORY_OPENABLE); i.putExtra(Intent.EXTRA_TITLE,"BUSSID_ASSET_EDITED.zip"); startActivityForResult(i,CREATE_OUTPUT);
    }
    private void writeZip(Uri out){
        runOnUiThread(()->{buildButton.setEnabled(false);status.setText("Memeriksa file target...");});
        String target=entryPath.getText().toString().trim().replace("\\","/");
        byte[] buffer=new byte[8192]; boolean found=false;
        try(InputStream check=getContentResolver().openInputStream(archiveUri); ZipInputStream scan=new ZipInputStream(new BufferedInputStream(check))){
            ZipEntry e; while((e=scan.getNextEntry())!=null){if(!e.isDirectory()&&e.getName().equals(target)){found=true;break;}scan.closeEntry();}
        }catch(Exception ex){finishStatus("Gagal membaca ZIP: "+ex.getMessage());return;}
        if(!found){finishStatus("Path target tidak ditemukan. ZIP hasil tidak dibuat; pilih path yang benar.");return;}
        try(InputStream raw=getContentResolver().openInputStream(archiveUri);
            ZipInputStream zin=new ZipInputStream(new BufferedInputStream(raw));
            OutputStream os=getContentResolver().openOutputStream(out);
            ZipOutputStream zout=new ZipOutputStream(new BufferedOutputStream(os))){
            ZipEntry e;
            while((e=zin.getNextEntry())!=null){
                ZipEntry ne=new ZipEntry(e.getName()); if(e.getTime()>0)ne.setTime(e.getTime()); zout.putNextEntry(ne);
                if(!e.isDirectory()&&e.getName().equals(target)){
                    try(InputStream rep=getContentResolver().openInputStream(replacementUri)){int n;while((n=rep.read(buffer))>0)zout.write(buffer,0,n);}
                }else if(!e.isDirectory()){int n;while((n=zin.read(buffer))>0)zout.write(buffer,0,n);}
                zout.closeEntry(); zin.closeEntry();
            }
            zout.finish(); finishStatus("Selesai! File target sudah diganti. ZIP baru tersimpan. Impor hanya jika format asetnya memang cocok.");
        }catch(Exception ex){finishStatus("Gagal memproses ZIP: "+ex.getMessage());}
    }
    private void finishStatus(String message){runOnUiThread(()->{status.setText(message);buildButton.setEnabled(true);});}
}