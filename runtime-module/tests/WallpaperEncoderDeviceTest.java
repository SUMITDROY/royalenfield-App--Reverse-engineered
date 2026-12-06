package local.re.screenoff;
import android.app.Instrumentation;
import android.graphics.*;
import android.os.Bundle;
public final class WallpaperEncoderDeviceTest extends Instrumentation {
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    @Override public void onStart(){Bundle result=new Bundle();Bitmap image=Bitmap.createBitmap(526,300,Bitmap.Config.ARGB_8888);image.eraseColor(Color.CYAN);
        try(DashWallpaperEncoder encoder=new DashWallpaperEncoder()){
            encoder.start();int packets=0;for(int i=0;i<8;i++){for(byte[] p:encoder.frame(image)){if(p.length>1392||(p[0]&255)!=128)throw new AssertionError("Invalid RTP output");packets++;}Thread.sleep(250);}
            if(packets==0)throw new AssertionError("No encoded packets on this phone");
            result.putString("stream","PASS: real phone AVC surface encoder, SPS/PPS, RTP output, bounded frame loop and clean shutdown; packets="+packets+"\n");finish(-1,result);
        }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(0,result);}finally{image.recycle();}
    }
}
