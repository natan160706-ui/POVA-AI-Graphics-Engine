package id.pova.gameadblock;

import android.app.Activity;
import android.content.Intent;
import android.net.VpnService;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private TextView status, count;
    private static final int VPN_REQUEST = 41;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setPadding(28,40,28,28);
        root.setGravity(Gravity.CENTER_HORIZONTAL); root.setBackgroundColor(0xff080d19);
        TextView logo = new TextView(this); logo.setText("🛡️  POVA"); logo.setTextSize(32); logo.setTextColor(0xff55d9ff); logo.setGravity(Gravity.CENTER); root.addView(logo);
        TextView sub = new TextView(this); sub.setText("GAME ADBLOCK"); sub.setTextColor(-1); sub.setTextSize(18); sub.setPadding(0,4,0,28); root.addView(sub);
        status = new TextView(this); status.setText("STATUS: NONAKTIF"); status.setTextColor(0xffff7777); status.setTextSize(18); root.addView(status);
        Button on = new Button(this); on.setText("AKTIFKAN PEMBLOKIR"); root.addView(on);
        Button off = new Button(this); off.setText("MATIKAN"); root.addView(off);
        count = new TextView(this); count.setText("Filter DNS aktif saat VPN berjalan.\nIklan yang memakai DNS terenkripsi atau server pihak pertama bisa lolos."); count.setTextColor(0xffc4d1e4); count.setPadding(0,26,0,0); root.addView(count);
        setContentView(root);
        on.setOnClickListener(v -> { Intent i=VpnService.prepare(this); if(i!=null) startActivityForResult(i,VPN_REQUEST); else startService(new Intent(this,AdBlockVpnService.class).setAction("START")); });
        off.setOnClickListener(v -> { stopService(new Intent(this,AdBlockVpnService.class)); status.setText("STATUS: NONAKTIF"); status.setTextColor(0xffff7777); });
    }
    @Override protected void onActivityResult(int r,int c,Intent d){ super.onActivityResult(r,c,d); if(r==VPN_REQUEST && c==RESULT_OK) startService(new Intent(this,AdBlockVpnService.class).setAction("START")); }
}
