package local.re.screenoff;
import android.graphics.Bitmap;
/** Native SDKs may recycle their metadata image; retain independent overlay ownership. */
final class ArtworkDelivery {
    static Bitmap nativeCopy(Bitmap source){return source==null||source.isRecycled()?null:source.copy(Bitmap.Config.ARGB_8888,false);}
    static boolean needsLoad(long wanted,long loaded,Bitmap bitmap){return wanted!=loaded||bitmap==null||bitmap.isRecycled();}
}
