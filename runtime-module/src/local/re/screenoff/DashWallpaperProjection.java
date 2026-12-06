// SPDX-License-Identifier: Apache-2.0
// Dash interoperability reference: cotton1234/tripper a33d83085d3585d20473823ed5d5c88f74cd0d83.
// Java implementation for this project; see THIRD_PARTY_NOTICES.md.
package local.re.screenoff;
import android.content.Context;
import android.graphics.*;
import android.net.*;
import android.os.*;
import java.io.InputStream;
import java.net.*;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.XC_MethodHook;

/** Isolated, bounded idle projection. Never starts RE's shared encoder/queue. */
final class DashWallpaperProjection {
    private static volatile boolean running,cancel;private static volatile String phase="IDLE";private static volatile long progress;private static long consumed;private static volatile long controlsArmedAt;private static volatile Object activeTransport;private static volatile boolean entryAcknowledged;
    static void installControls(Context context,ClassLoader loader){
        if(HookTargets.version!=196)return;
        XposedHelpers.findAndHookMethod("bluconnect.xfm",loader,"k",DatagramPacket.class,new XC_MethodHook(){
            @Override protected void beforeHookedMethod(MethodHookParam p){
                if(!running)return;DatagramPacket packet=(DatagramPacket)p.args[0];
                if(packet.getAddress()!=null&&"192.168.1.1".equals(packet.getAddress().getHostAddress()))inspectControl(context,packet.getData(),packet.getOffset()+8,packet.getOffset()+packet.getLength());
            }
        });
        XposedHelpers.findAndHookMethod("bluconnect.yfm",loader,"Q",String.class,new XC_MethodHook(){
            @Override protected void beforeHookedMethod(MethodHookParam p){
                if(!running)return;String tlv=(String)p.args[0];
                if(tlv!=null&&tlv.matches("(?i)09000001[0-9a-f]{2}"))button(context,"PARSED",Integer.parseInt(tlv.substring(8),16));
            }
        });
        final long traceUntil=SystemClock.elapsedRealtime()+120000;
        XposedHelpers.findAndHookMethod("bluconnect.ck1",loader,"m",byte[].class,new XC_MethodHook(){
            @Override protected void beforeHookedMethod(MethodHookParam p){
                if(!running&&SystemClock.elapsedRealtime()>traceUntil)return;byte[] data=(byte[])p.args[0];
                // Record only packet shape, never raw Bluetooth data/contact content.
                if(data!=null&&data.length>0)event(context,"DASH_SCREEN_TRACE_BLE_TYPE_"+(data[0]&255)+"_LEN_"+data.length);
            }
        });
    }
    private static void inspectControl(Context context,byte[] data,int start,int end){
        for(int i=start;i+4<=end;){int type=data[i]&255,sub=data[i+1]&255,length=((data[i+2]&255)<<8)|(data[i+3]&255);i+=4;if(length>end-i)return;
            if(type==9){event(context,"WALLPAPER_UDP_EVENT_SUB_"+sub+"_LEN_"+length);if(sub==0&&length==1)button(context,"UDP",data[i]&255);}i+=length;
        }
    }
    private static void button(Context context,String path,int code){
        event(context,"WALLPAPER_BUTTON_"+path+"_CODE_"+code);
        if(code==0x0B){
            Object transport=activeTransport;
            if(transport!=null&&!entryAcknowledged){entryAcknowledged=true;try{control(transport,"068000010B");event(context,"WALLPAPER_ENTRY_ACK_SENT");}catch(Throwable error){entryAcknowledged=false;Diagnostics.error("WALLPAPER_ENTRY_ACK_FAILED",error);}}
            return;
        }
        if(controlsArmedAt>0&&SystemClock.elapsedRealtime()>=controlsArmedAt){cancel=true;event(context,"WALLPAPER_YIELD_TO_BUTTON");}
    }
    static synchronized void update(Context context,ClassLoader loader,Bundle state){
        long request=state.getLong("wallpaperUntil");
        if(running){if(request<=SystemClock.elapsedRealtime()||RuntimeHooks.navigationActive()||!state.getString("call","").isEmpty())cancel=true;return;}
        if(request<=SystemClock.elapsedRealtime()||request==consumed)return;consumed=request;entryAcknowledged=false;cancel=false;controlsArmedAt=0;running=true;progress=SystemClock.elapsedRealtime();
        Handler watchdog=new Handler(Looper.getMainLooper());watchdog.postDelayed(new Runnable(){public void run(){
            if(!running||consumed!=request)return;
            if(SystemClock.elapsedRealtime()-progress>15000){cancel=true;event(context,"WALLPAPER_WORKER_STALLED_AT_"+phase);return;}
            watchdog.postDelayed(this,5000);
        }},5000);
        Thread thread=new Thread(()->run(context,loader,request),"DashWallpaperTest");thread.setDaemon(true);thread.start();
    }
    private static void event(Context c,String name){try{c.getContentResolver().call(BridgeProvider.URI,"event",name,null);}catch(Exception ignored){}}
    private static void control(Object transport,String suffix){String hex="0016000200000000020100054B31472000"+suffix;byte[] bytes=new byte[hex.length()/2];for(int i=0;i<bytes.length;i++)bytes[i]=(byte)Integer.parseInt(hex.substring(i*2,i*2+2),16);XposedHelpers.callMethod(transport,"o",bytes);}
    private static void run(Context c,ClassLoader loader,long until){
        DashWallpaperEncoder encoder=null;Bitmap image=null;DatagramSocket socket=null;Object transport=null;boolean opened=false;PowerManager.WakeLock wake=null;int frames=0,packets=0;String reason="TIMEOUT";
        try{
            phase="VALIDATING";
            if(RuntimeHooks.navigationActive())throw new IllegalStateException("NAVIGATION_ACTIVE");
            Object manager=XposedHelpers.callStaticMethod(XposedHelpers.findClass(HookTargets.manager(),loader),HookTargets.singleton());
            if(XposedHelpers.callMethod(manager,HookTargets.device())!=XposedHelpers.getStaticObjectField(XposedHelpers.findClass(HookTargets.manager()+"$b",loader),HookTargets.dash()))throw new IllegalStateException("DASH_NOT_SELECTED");
            transport=XposedHelpers.callMethod(manager,HookTargets.transport());activeTransport=transport;if(transport==null||XposedHelpers.getObjectField(transport,"b")==null)throw new IllegalStateException("DASH_TRANSPORT_MISSING");
            ConnectivityManager cm=(ConnectivityManager)c.getSystemService(Context.CONNECTIVITY_SERVICE);Network dash=null;
            for(Network n:cm.getAllNetworks()){NetworkCapabilities caps=cm.getNetworkCapabilities(n);LinkProperties links=cm.getLinkProperties(n);if(caps==null||links==null||!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))continue;
                for(LinkAddress a:links.getLinkAddresses())if(a.getAddress().getHostAddress().startsWith("192.168.1."))dash=n;
            }
            if(dash==null)throw new IllegalStateException("DASH_WIFI_NETWORK_MISSING");
            try(InputStream in=c.getContentResolver().openInputStream(Uri.withAppendedPath(BridgeProvider.URI,"wallpaper"))){image=BitmapFactory.decodeStream(in);}if(image==null)throw new IllegalStateException("WALLPAPER_IMAGE_MISSING");
            socket=new DatagramSocket();dash.bindSocket(socket);socket.connect(InetAddress.getByName("192.168.1.1"),5000);
            phase="CODEC_START";encoder=new DashWallpaperEncoder();encoder.start();
            wake=((PowerManager)c.getSystemService(Context.POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"tripper:wallpaper-test");wake.acquire(Math.max(1000,Math.min(until-SystemClock.elapsedRealtime()+5000,8*60*60*1000L+5000)));
            control(transport,"060C000130");event(c,"WALLPAPER_ZOOM_CONTROL_STATE_SENT");Thread.sleep(40);
            control(transport,"0556000155");opened=true;Thread.sleep(60);control(transport,"0605000155");Thread.sleep(40);
            event(c,"WALLPAPER_ENCODER_READY_DISPLAY_UNVERIFIED");
            long deadline=Math.min(until,SystemClock.elapsedRealtime()+8*60*60*1000L);long lastCheck=0,lastReport=SystemClock.elapsedRealtime();
            phase="STREAMING";
            while(!cancel&&!RuntimeHooks.navigationActive()&&SystemClock.elapsedRealtime()<deadline){
                long tick=SystemClock.elapsedRealtime();progress=tick;
                if(tick-lastCheck>1000){lastCheck=tick;if(cm.getNetworkCapabilities(dash)==null||XposedHelpers.getObjectField(transport,"b")==null||XposedHelpers.callMethod(manager,HookTargets.device())!=XposedHelpers.getStaticObjectField(XposedHelpers.findClass(HookTargets.manager()+"$b",loader),HookTargets.dash())){reason="DISCONNECTED";break;}}
                if(tick-lastReport>10000){lastReport=tick;event(c,"WALLPAPER_PROGRESS_FRAMES_"+frames+"_PACKETS_"+packets);}
                control(transport,"0556000155");
                for(byte[] packet:encoder.frame(image)){if(cancel||RuntimeHooks.navigationActive())break;socket.send(new DatagramPacket(packet,packet.length,InetAddress.getByName("192.168.1.1"),5000));packets++;}frames++;if(packets>0&&controlsArmedAt==0)controlsArmedAt=SystemClock.elapsedRealtime()+1000;
                long pause=250-(SystemClock.elapsedRealtime()-tick);if(pause>0)Thread.sleep(pause);
            }
            if(RuntimeHooks.navigationActive())reason="NAVIGATION_TAKEOVER";else if(cancel)reason="CANCELLED";
            event(c,"WALLPAPER_"+reason+"_FRAMES_"+frames+"_PACKETS_"+packets);
            if(packets==0&&!cancel&&!RuntimeHooks.navigationActive())throw new IllegalStateException("NO_ENCODED_RTP_PACKETS");
        }catch(Throwable error){Diagnostics.error("WALLPAPER_PROJECTION_FAILED",error);String detail=error.getMessage();if(detail!=null&&detail.matches("[A-Z_]{1,50}"))event(c,"WALLPAPER_FAILED_"+detail);event(c,"WALLPAPER_FAILED_"+error.getClass().getSimpleName().toUpperCase(java.util.Locale.US));
        }finally{
            // Do not send an off command over a newly started navigation session.
            if(opened&&!RuntimeHooks.navigationActive())try{control(transport,"05560001AA");control(transport,"06050001AA");}catch(Throwable e){Diagnostics.error("WALLPAPER_CONTROL_CLEANUP_FAILED",e);}
            if(socket!=null)socket.close();if(wake!=null&&wake.isHeld())wake.release();
            phase="CODEC_CLOSE";try{if(encoder!=null)encoder.close();}catch(Throwable error){Diagnostics.error("WALLPAPER_ENCODER_CLEANUP_FAILED",error);}
            if(image!=null)image.recycle();controlsArmedAt=0;activeTransport=null;running=false;event(c,"WALLPAPER_WORKER_FINISHED");
        }
    }
}
