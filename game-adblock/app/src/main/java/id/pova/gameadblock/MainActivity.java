package id.pova.gameadblock;

import android.app.Activity;
import android.content.Intent;
import android.net.VpnService;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

public class MainActivity extends Activity {
    private AdView adView;
    private static final int VPN_REQUEST = 41;

    private TextView makeText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        MobileAds.initialize(this, initializationStatus -> {});

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(24,32,24,24);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xff080d19);

        TextView logo = makeText("POVA", 34, 0xff55d9ff);
        logo.setGravity(Gravity.CENTER);
        logo.setTypeface(null, 1);
        root.addView(logo);

        TextView sub = makeText("GAME ADBLOCK  •  GAME FRIENDLY", 14, 0xffffffff);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0,4,0,24);
        root.addView(sub);

        TextView intro = makeText("Kurangi iklan yang tidak wajib saat bermain.\nIklan bonus/reward dari game tetap perlu ditonton sampai selesai agar hadiah dan pemasangan livery berhasil.", 14, 0xffd5e2f5);
        intro.setGravity(Gravity.CENTER);
        intro.setPadding(14,16,14,16);
        intro.setBackgroundColor(0xff142238);
        root.addView(intro);

        Button on = new Button(this);
        on.setText("AKTIFKAN FILTER DNS");
        root.addView(on);

        Button off = new Button(this);
        off.setText("MATIKAN FILTER");
        root.addView(off);

        TextView note = makeText("CATATAN\n• Filter DNS tidak dapat memilih durasi iklan 10 detik.\n• Iklan video wajib dan iklan satu domain dengan game mungkin tetap muncul.\n• Jika bonus tidak muncul, matikan filter lalu coba lagi.", 13, 0xffc4d1e4);
        note.setPadding(4,22,4,20);
        root.addView(note);

        TextView adLabel = makeText("IKLAN / DUKUNG PENGEMBANG", 11, 0xff8fa6c8);
        adLabel.setGravity(Gravity.CENTER);
        adLabel.setPadding(0,10,0,8);
        root.addView(adLabel);

        adView = new AdView(this);
        adView.setAdSize(AdSize.BANNER);
        adView.setAdUnitId("ca-app-pub-3940256099942544/9214589741");
        root.addView(adView);
        adView.loadAd(new AdRequest.Builder().build());

        setContentView(root);

        on.setOnClickListener(v -> {
            Intent i = VpnService.prepare(this);
            if (i != null) startActivityForResult(i, VPN_REQUEST);
            else startService(new Intent(this, AdBlockVpnService.class).setAction("START"));
        });
        off.setOnClickListener(v -> stopService(new Intent(this, AdBlockVpnService.class)));
    }

    @Override protected void onActivityResult(int r, int c, Intent d) {
        super.onActivityResult(r, c, d);
        if (r == VPN_REQUEST && c == RESULT_OK)
            startService(new Intent(this, AdBlockVpnService.class).setAction("START"));
    }

    @Override protected void onResume() {
        super.onResume();
        if (adView != null) adView.resume();
    }

    @Override protected void onPause() {
        if (adView != null) adView.pause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        if (adView != null) adView.destroy();
        super.onDestroy();
    }
}
