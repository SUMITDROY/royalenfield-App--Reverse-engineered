package local.re.screenoff;
import android.graphics.*;
import android.os.Bundle;

/** Draws a bounded card on a copy; never mutates the original navigation frame. */
public final class OverlayRenderer {
    private static String fit(String s,Paint p,float width){
        if(p.measureText(s)<=width)return s;String suffix="…";
        while(!s.isEmpty()&&p.measureText(s+suffix)>width){int end=s.offsetByCodePoints(s.length(),-1);s=s.substring(0,end);}return s+suffix;
    }
    private static void text(Canvas c,Paint p,String value,float x,float y,float width,float size,int color,boolean bold){
        p.setColor(color);p.setTextSize(size);p.setTypeface(bold?Typeface.create("sans-serif",Typeface.BOLD):Typeface.DEFAULT);c.drawText(fit(value,p,width),x,y,p);
    }
    private static void action(Canvas c,Paint p,String label,float x,float y,float width,float scale,int color,boolean selected){
        p.setColor(Color.argb(selected?190:65,Color.red(color),Color.green(color),Color.blue(color)));c.drawRoundRect(x,y,x+width,y+24*scale,6*scale,6*scale,p);
        if(selected){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(scale);p.setColor(color);c.drawRoundRect(x,y,x+width,y+24*scale,6*scale,6*scale,p);p.setStyle(Paint.Style.FILL);}
        text(c,p,(selected?"› ":"")+label,x+7*scale,y+16*scale,width-14*scale,10*scale,Color.WHITE,true);
    }
    public static Bitmap render(Bitmap source,Bundle b,Bitmap image){
        String call=b.getString("call",""),alert=b.getString("alert",""),title=b.getString("title",""),health=b.getString("health","");
        if(source==null||source.isRecycled()||(call.isEmpty()&&alert.isEmpty()&&title.isEmpty()&&health.isEmpty()))return source;
        if(source.getWidth()<200||source.getHeight()<120||source.getWidth()>2048||source.getHeight()>2048)return source;
        Bitmap copy=source.copy(Bitmap.Config.ARGB_8888,true);if(copy==null)return source;
        Canvas canvas=new Canvas(copy);Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        boolean music=call.isEmpty()&&alert.isEmpty()&&!title.isEmpty();
        float scale=source.getWidth()/526f,pad=8*scale,height=((call.isEmpty()?(music?66:60):100)+(health.isEmpty()?0:18))*scale,width=Math.min(source.getWidth()*.45f,240*scale);
        float x=b.getBoolean("overlayLeft")?pad:source.getWidth()-width-pad,y=Math.max(pad,source.getHeight()-height-16*scale);
        int base=b.getInt("overlayColor",0xDE101216),opacity=Math.max(80,Math.min(220,b.getInt("overlayOpacity",156)));
        paint.setColor(Color.argb(opacity,Color.red(base),Color.green(base),Color.blue(base)));canvas.drawRoundRect(x,y,x+width,y+height,10*scale,10*scale,paint);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(scale);paint.setColor(0x38FFFFFF);canvas.drawRoundRect(x,y,x+width,y+height,10*scale,10*scale,paint);paint.setStyle(Paint.Style.FILL);
        float textX=x+pad;
        if(!call.isEmpty()){
            String phase=b.getString("callPhase","");
            String status=phase.equals("active")?"CALL CONNECTED":phase.equals("held")?"CALL ON HOLD":phase.equals("outgoing")?"CALLING…":"INCOMING CALL";
            int accent=phase.equals("held")?0xFFFFCC70:0xFF69E0BD;
            float cx=x+pad+19*scale,cy=y+pad+19*scale,r=19*scale;
            paint.setColor(0x4DFFFFFF);canvas.drawCircle(cx,cy,r,paint);
            if(b.getBoolean("callerPhoto")&&image!=null&&!image.isRecycled()){
                int saved=canvas.save();Path circle=new Path();circle.addCircle(cx,cy,r,Path.Direction.CW);canvas.clipPath(circle);paint.setColor(Color.WHITE);canvas.drawBitmap(image,null,new RectF(cx-r,cy-r,cx+r,cy+r),paint);canvas.restoreToCount(saved);
            }else{
                String initial=new String(Character.toChars(call.codePointAt(0))).toUpperCase(java.util.Locale.ROOT);
                paint.setColor(Color.WHITE);paint.setTextSize(18*scale);paint.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));canvas.drawText(initial,cx-paint.measureText(initial)/2,cy+6*scale,paint);
            }
            textX=x+pad+46*scale;
            text(canvas,paint,status,textX,y+18*scale,x+width-pad-textX,8*scale,accent,true);
            text(canvas,paint,call,textX,y+38*scale,x+width-pad-textX,15*scale,Color.WHITE,true);
            String positive=b.getString("positiveLabel",""),negative=b.getString("negativeLabel","");
            int selected=CallActionGate.selection(b.getInt("selectedAction",positive.isEmpty()?1:0),positive,negative);
            float actionY=y+53*scale,available=width-pad*2;
            if(!positive.isEmpty()&&!negative.isEmpty()){
                float half=(available-6*scale)/2;action(canvas,paint,positive,x+pad,actionY,half,scale,0xFF238765,selected==0);action(canvas,paint,negative,x+pad+half+6*scale,actionY,half,scale,0xFFBE4F61,selected==1);
            }else if(!positive.isEmpty()||!negative.isEmpty())action(canvas,paint,positive.isEmpty()?negative:positive,x+pad,actionY,available,scale,positive.isEmpty()?0xFFBE4F61:0xFF238765,true);
            String hint=positive.isEmpty()&&negative.isEmpty()?"Remote controls unavailable":!positive.isEmpty()&&!negative.isEmpty()?"Press to confirm · Next/prev to select":"Press bike button to confirm";
            text(canvas,paint,hint,x+pad,y+91*scale,available,8*scale,0xFFE1E7EC,false);
        }else{
            if(alert.isEmpty()&&image!=null&&!image.isRecycled()){
                paint.setColor(Color.WHITE);canvas.drawBitmap(image,null,new RectF(x+pad,y+pad,x+pad+44*scale,y+pad+44*scale),paint);textX+=52*scale;
            }
            if(music)text(canvas,paint,b.getBoolean("playing")?"NOW PLAYING":"PAUSED",textX,y+13*scale,x+width-pad-textX,8*scale,0xFF69E0D3,true);
            text(canvas,paint,!alert.isEmpty()?"iPhone notification":title.isEmpty()?health:title,textX,y+(music?31:24)*scale,x+width-pad-textX,13*scale,Color.WHITE,true);
            text(canvas,paint,!alert.isEmpty()?alert:title.isEmpty()?"Android phone status":b.getString("artist",""),textX,y+(music?49:43)*scale,x+width-pad-textX,11*scale,0xFFE1E7EC,false);
        }
        if(!health.isEmpty())text(canvas,paint,health,x+pad,y+height-5*scale,width-pad*2,9*scale,0xFFD3DEE7,false);
        return copy;
    }
}
