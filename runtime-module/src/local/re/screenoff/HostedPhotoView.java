package local.re.screenoff;
import android.content.Context;
import android.graphics.*;
import android.os.*;
import android.net.Uri;
import java.io.InputStream;
import de.robv.android.xposed.*;
/** Replaces pixels only. Opens no socket and sends no projection/mode command. */
final class HostedPhotoView {
    private static volatile long request,blocked;private static volatile Bitmap photo;
    private static Context context;private static Handler worker;private static boolean shown;
    static void install(Context c,ClassLoader loader,Handler handler){
        context=c;worker=handler;if(HookTargets.version!=196)return;
        XposedHelpers.findAndHookMethod("bluconnect.yfm",loader,"Q",String.class,new XC_MethodHook(){
            @Override protected void beforeHookedMethod(MethodHookParam p){
                String value=(String)p.args[0];if(active()&&value!=null&&value.matches("(?i)09000001[0-9a-f]{2}")&&!value.endsWith("0B")&&!value.endsWith("0b"))stop("BUTTON_EXIT");
                // Preserve RE acknowledgement and original navigation action.
            }
        });
    }
    private static void event(String name){if(worker!=null)worker.post(()->{try{context.getContentResolver().call(BridgeProvider.URI,"event","HOSTED_PHOTO_"+name,null);}catch(Exception ignored){}});}
    static boolean active(){return request>SystemClock.elapsedRealtime()&&request!=blocked&&photo!=null;}
    static void stop(String reason){long current=request;if(current==0||current==blocked)return;blocked=current;photo=null;event(reason);if(worker!=null)worker.post(()->{try{Bundle b=new Bundle();b.putLong("request",current);context.getContentResolver().call(BridgeProvider.URI,"stopPhotoView",null,b);}catch(Exception ignored){}});}
    static void update(Bundle b){
        long next=b.getLong("photoViewUntil");
        if(next<=SystemClock.elapsedRealtime()||HookTargets.version!=196){if(request!=0)stop("EXPIRED_OR_STOPPED");request=0;photo=null;return;}
        if(next!=request){request=next;shown=false;photo=null;if(next==blocked)return;
            if(!RuntimeHooks.navigationActive()){stop("OFFICIAL_PROJECTION_REQUIRED");return;}
            try(InputStream in=context.getContentResolver().openInputStream(Uri.withAppendedPath(BridgeProvider.URI,"wallpaper"))){
                BitmapFactory.Options bounds=new BitmapFactory.Options(); // Importer bounds the saved private PNG to 1600 pixels.
                Bitmap loaded=BitmapFactory.decodeStream(in,null,bounds);if(loaded==null||loaded.getWidth()>1600||loaded.getHeight()>1600){stop("INVALID_IMAGE");return;}photo=loaded;event("READY");
            }catch(Exception|OutOfMemoryError e){stop("IMAGE_LOAD_FAILED");Diagnostics.error("HOSTED_PHOTO_IMAGE_FAILED",e);}
        }
        if(!RuntimeHooks.navigationActive()||!b.getString("call","").isEmpty())stop("NAVIGATION_ENDED_OR_CALL");
    }
    static Bitmap frame(Bitmap source){if(!active())return source;Bitmap out=PhotoFrameRenderer.render(source,photo);if(out!=source&&!shown){shown=true;event("FRAME_SUBMITTED");}return out;}
}
