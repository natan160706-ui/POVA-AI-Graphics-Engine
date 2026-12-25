package id.pova.gameadblock;

import android.net.VpnService;
import android.os.ParcelFileDescriptor;
import android.content.Intent;
import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class AdBlockVpnService extends VpnService {
    private ParcelFileDescriptor tun;
    private Thread worker;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private static final String[] BLOCK = {
        "doubleclick.net","googlesyndication.com","googleadservices.com","adservice.google.com",
        "adnxs.com","applovin.com","unityads.unity3d.com"," ironsrc.com","vungle.com",
        "打"
    };
    @Override public int onStartCommand(Intent intent,int flags,int id) {
        if(intent!=null && "STOP".equals(intent.getAction())) { stopSelf(); return START_NOT_STICKY; }
        if(running.get()) return START_STICKY;
        try {
            Builder b = new Builder().setSession("POVA Game AdBlock").addAddress("10.77.0.2",32)
                .addDnsServer("10.77.0.1").addRoute("10.77.0.1",32).setMtu(1500);
            tun=b.establish();
            if(tun==null) { stopSelf(); return START_NOT_STICKY; }
            running.set(true);
            worker=new Thread(this::loop,"pova-dns-filter"); worker.start();
        } catch(Exception e) { stopSelf(); }
        return START_STICKY;
    }
    private void loop() {
        byte[] packet=new byte[32767];
        try (FileInputStream in=new FileInputStream(tun.getFileDescriptor()); FileOutputStream out=new FileOutputStream(tun.getFileDescriptor())) {
            while(running.get()) {
                int n=in.read(packet); if(n<28) continue;
                int ihl=(packet[0]&15)*4; if((packet[0]>>4)!=4 || (packet[9]&255)!=17) continue;
                int dstPort=((packet[ihl+2]&255)<<8)|(packet[ihl+3]&255);
                if(dstPort!=53) continue;
                int dnsLen=n-ihl-8; if(dnsLen<12) continue;
                byte[] query=Arrays.copyOfRange(packet,ihl+8,n);
                boolean blocked=shouldBlock(query);
                byte[] answer;
                if(blocked) answer=blockedReply(query); else answer=forward(query);
                if(answer==null) continue;
                byte[] response=makePacket(packet,ihl,answer);
                out.write(response);
            }
        } catch(Exception ignored) { }
    }
    private boolean shouldBlock(byte[] q) {
        try {
            int p=12; StringBuilder name=new StringBuilder();
            while(p<q.length && q[p]!=0) { int l=q[p++]&255; if(l==0||p+l>q.length) break; if(name.length()>0)name.append('.'); name.append(new String(q,p,l,java.nio.charset.StandardCharsets.US_ASCII)); p+=l; }
            String host=name.toString().toLowerCase(Locale.US);
            for(String d:BLOCK) if(!d.startsWith(" ") && host.endsWith(d.trim())) return true;
        } catch(Exception ignored) {}
        return false;
    }
    private byte[] blockedReply(byte[] q) {
        byte[] a=new byte[12]; System.arraycopy(q,0,a,0,2); a[2]=(byte)0x81; a[3]=(byte)0x83; a[4]=0; a[5]=1; return a;
    }
    private byte[] forward(byte[] q) {
        try { DatagramSocket s=new DatagramSocket(); protect(s); s.setSoTimeout(2500);
            s.send(new DatagramPacket(q,q.length,InetAddress.getByName("1.1.1.1"),53));
            byte[] buf=new byte[4096]; DatagramPacket p=new DatagramPacket(buf,buf.length); s.receive(p); s.close(); return Arrays.copyOf(buf,p.getLength());
        } catch(Exception e) { return null; }
    }
    private byte[] makePacket(byte[] req,int ihl,byte[] dns) throws Exception {
        int total=ihl+8+dns.length; byte[] r=new byte[total];
        System.arraycopy(req,0,r,0,ihl+8); System.arraycopy(dns,0,r,ihl+8,dns.length);
        for(int i=0;i<4;i++){r[12+i]=req[16+i]; r[16+i]=req[12+i];}
        r[ihl+2]=req[ihl]; r[ihl+3]=req[ihl+1]; r[ihl]=req[ihl+2]; r[ihl+1]=req[ihl+3];
        r[2]=(byte)(total>>8); r[3]=(byte)total; r[6]=0; r[7]=0; r[10]=0; r[11]=0;
        r[ihl+6]=0; r[ihl+7]=0;
        int udp=8+dns.length; r[ihl+4]=(byte)(udp>>8); r[ihl+5]=(byte)udp;
        return r;
    }
    @Override public void onDestroy(){ running.set(false); try{if(tun!=null)tun.close();}catch(Exception e){} super.onDestroy(); }
}
