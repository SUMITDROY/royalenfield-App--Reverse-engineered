package local.re.screenoff;
import android.app.Instrumentation;
import android.os.Bundle;
import android.graphics.*;
public final class ArtworkDeviceTest extends Instrumentation {
    private void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    @Override public void onCreate(Bundle b){super.onCreate(b);start();}
    @Override public void onStart(){Bundle result=new Bundle();try{
        check(ArtworkDelivery.needsLoad(7,7,null),"Missing bitmap must retry even for same version");
        Bitmap overlay=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);overlay.eraseColor(Color.RED);
        check(!ArtworkDelivery.needsLoad(7,7,overlay),"Successful current cache should not reload");check(ArtworkDelivery.needsLoad(8,7,overlay),"New version reloads");
        Bitmap nativeImage=ArtworkDelivery.nativeCopy(overlay);check(nativeImage!=overlay&&nativeImage.getPixel(20,20)==Color.RED,"Native path receives independent pixels");
        nativeImage.recycle();check(!overlay.isRecycled()&&overlay.getPixel(20,20)==Color.RED,"SDK recycling must not invalidate overlay artwork");
        overlay.recycle();check(ArtworkDelivery.needsLoad(7,7,overlay),"Recycled cache retries");check(ArtworkDelivery.nativeCopy(overlay)==null,"Ignore recycled source");
        result.putString("stream","PASS: artwork retry after unavailable/recycled cache and native-SDK bitmap ownership isolation\n");finish(-1,result);
    }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(0,result);}}
}
