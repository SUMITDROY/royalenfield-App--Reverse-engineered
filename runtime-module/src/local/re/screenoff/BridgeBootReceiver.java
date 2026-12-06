package local.re.screenoff;
import android.content.*;
public final class BridgeBootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent i){
        if(i==null||(!Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())&&!Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction()))||!c.getSharedPreferences("bridge",0).getBoolean("enabled",false))return;
        try{c.startForegroundService(new Intent(c,BridgeService.class));}catch(Exception e){BridgeState.init(c);BridgeState.log("RESTART_START_FAILED_OPEN_BRIDGE",e);}
    }
}
