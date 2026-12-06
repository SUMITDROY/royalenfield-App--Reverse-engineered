package local.re.screenoff;
import android.graphics.*;
/** Photo only in a frame already owned by RE; never modifies the map bitmap. */
public final class PhotoFrameRenderer {
    public static Bitmap render(Bitmap source,Bitmap photo){
        if(source==null||photo==null||source.isRecycled()||photo.isRecycled()||source.getWidth()<200||source.getHeight()<120||source.getWidth()>2048||source.getHeight()>2048)return source;
        Bitmap out=Bitmap.createBitmap(source.getWidth(),source.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(out);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        float scale=Math.max(out.getWidth()/(float)photo.getWidth(),out.getHeight()/(float)photo.getHeight()),w=photo.getWidth()*scale,h=photo.getHeight()*scale;
        c.drawBitmap(photo,null,new RectF((out.getWidth()-w)/2,(out.getHeight()-h)/2,(out.getWidth()+w)/2,(out.getHeight()+h)/2),p);
        float s=out.getWidth()/526f;p.setColor(0xD9101820);c.drawRoundRect(8*s,8*s,262*s,34*s,6*s,6*s,p);p.setColor(Color.WHITE);p.setTextSize(10*s);c.drawText("PHOTO VIEW · Press joystick to return to map",15*s,25*s,p);
        return out;
    }
}
