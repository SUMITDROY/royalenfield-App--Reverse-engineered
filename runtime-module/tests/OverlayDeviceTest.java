package local.re.screenoff.tests;
import android.app.Instrumentation;
import android.graphics.*;
import android.os.Bundle;
import local.re.screenoff.OverlayRenderer;
import local.re.screenoff.PhotoFrameRenderer;

public final class OverlayDeviceTest extends Instrumentation {
    private void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    private void savePreviews()throws Exception{
        Bitmap background=Bitmap.createBitmap(526,300,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(background);c.drawColor(0xFF7C8D91);Paint p=new Paint();p.setColor(0xFF9CA9AA);p.setStrokeWidth(2);
        for(int i=0;i<526;i+=32)c.drawLine(i,0,i,300,p);for(int j=0;j<300;j+=32)c.drawLine(0,j,526,j,p);
        p.setColor(0xFFBDE1D1);p.setStrokeWidth(12);c.drawLine(270,300,270,160,p);c.drawLine(270,160,460,160,p);
        Bundle b=new Bundle();b.putString("title","Midnight Drive");b.putString("artist","Evening Sessions");b.putBoolean("playing",true);
        Bitmap image=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);image.eraseColor(0xFF45627B);
        write("music-glass.png",OverlayRenderer.render(background,b,image));
        b.putString("call","Alex Morgan");b.putString("positiveLabel","Answer");b.putString("negativeLabel","Decline");
        write("incoming-call-glass.png",OverlayRenderer.render(background,b,null));
        b.putString("callPhase","active");b.putString("positiveLabel","");b.putString("negativeLabel","Disconnect");
        write("active-call-glass.png",OverlayRenderer.render(background,b,null));
    }
    private void write(String name,Bitmap bitmap)throws Exception{
        java.io.File dir=getTargetContext().getExternalFilesDir(null);
        try(java.io.OutputStream out=new java.io.FileOutputStream(new java.io.File(dir,name))){bitmap.compress(Bitmap.CompressFormat.PNG,100,out);}
    }
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    @Override public void onStart(){
        Bundle result=new Bundle();try {
            Bitmap map=Bitmap.createBitmap(526,300,Bitmap.Config.ARGB_8888);map.eraseColor(Color.BLUE);
            Bundle state=new Bundle();
            check(OverlayRenderer.render(map,state,null)==map,"Empty state must preserve original frame");
            state.putString("title","Long title 😀 with Unicode — "+new String(new char[100]).replace('\0','x'));state.putString("artist","Artist");
            Bitmap cover=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);cover.eraseColor(Color.RED);
            Bitmap photoFrame=PhotoFrameRenderer.render(map,cover);
            check(photoFrame!=map&&photoFrame.getWidth()==526&&photoFrame.getHeight()==300,"Hosted photo dimensions");
            check(photoFrame.getPixel(400,150)==Color.RED,"Photo must fill official frame");
            check(map.getPixel(400,150)==Color.BLUE,"Hosted photo must preserve source map");
            check(PhotoFrameRenderer.render(map,null)==map,"Missing photo must preserve map");
            check(PhotoFrameRenderer.render(Bitmap.createBitmap(100,100,Bitmap.Config.ARGB_8888),cover).getWidth()==100,"Unexpected photo-frame dimensions must fail open");
            Bitmap rendered=OverlayRenderer.render(map,state,cover);
            check(rendered!=map&&rendered.isMutable(),"Overlay needs a separate mutable bitmap");
            check(map.getPixel(300,235)==Color.BLUE,"Original frame was modified");
            check(rendered.getPixel(10,10)==Color.BLUE,"Map outside card changed");
            check(rendered.getPixel(310,240)==Color.RED,"Cover wasn't drawn");
            int glass=rendered.getPixel(500,260);
            check(Color.blue(glass)>80&&Color.blue(glass)<200,"Tile must blend the map through its background");
            state.putInt("overlayColor",0xFF101216);
            Bitmap legacy=OverlayRenderer.render(map,state,cover);
            check(Color.blue(legacy.getPixel(500,260))>80,"Old opaque colour preference must not defeat translucency");
            state.putBoolean("playing",true);
            Bitmap playing=OverlayRenderer.render(map,state,cover);
            check(playing.getPixel(10,10)==Color.BLUE,"Playback tile must leave map outside its bounds intact");
            state.putBoolean("overlayLeft",true);Bitmap left=OverlayRenderer.render(map,state,cover);
            check(left.getPixel(20,240)==Color.RED,"Left-side cover missing");
            state.putBoolean("overlayLeft",false);
            state.putString("call","Caller");Bitmap call=OverlayRenderer.render(map,state,cover);
            check(call.getPixel(310,240)!=Color.RED,"Call should take precedence over cover");
            state.putBoolean("callerPhoto",true);state.putString("positiveLabel","Answer");state.putString("negativeLabel","Decline");
            Bitmap incoming=OverlayRenderer.render(map,state,cover);
            check(incoming.getPixel(308,211)==Color.RED,"Caller photo must appear in avatar");
            state.putString("callPhase","active");state.putString("positiveLabel","");state.putString("negativeLabel","Disconnect");
            check(OverlayRenderer.render(map,state,cover)!=map,"Active-call card must render");
            savePreviews();
            Bitmap small=Bitmap.createBitmap(100,100,Bitmap.Config.ARGB_8888);
            check(OverlayRenderer.render(small,state,null)==small,"Unexpected dimensions must fail open");
            Bitmap immutable=map.copy(Bitmap.Config.ARGB_8888,false);
            check(OverlayRenderer.render(immutable,state,null)!=immutable,"Immutable inputs must be supported");
            result.putString("stream","PASS: hosted photo fill/dimensions/source preservation/fallback, translucency, legacy colour migration, caller avatar, call phases, overlay bounds, original-frame preservation, cover rendering, Unicode text, call priority, dimension guard, immutable input\n");finish(-1,result);
        }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(0,result);}
    }
}
