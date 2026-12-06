// SPDX-License-Identifier: Apache-2.0
// Dash interoperability reference: cotton1234/tripper a33d83085d3585d20473823ed5d5c88f74cd0d83.
// Java implementation for this project; see THIRD_PARTY_NOTICES.md.
package local.re.screenoff;
import android.graphics.*;
import android.media.*;
import android.view.Surface;
import java.nio.ByteBuffer;
import java.util.*;

/** Owns one encoder; no RE global queues or threads. Call only on its worker. */
final class DashWallpaperEncoder implements AutoCloseable {
    private MediaCodec codec;private Surface surface;
    private final DashVideoProtocol protocol=new DashVideoProtocol(new Random().nextInt(65536),new Random().nextInt());
    void start()throws Exception{
        MediaFormat format=MediaFormat.createVideoFormat("video/avc",526,300);format.setInteger(MediaFormat.KEY_COLOR_FORMAT,MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);format.setInteger(MediaFormat.KEY_BIT_RATE,200000);format.setInteger(MediaFormat.KEY_FRAME_RATE,4);format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,1);format.setInteger(MediaFormat.KEY_PROFILE,MediaCodecInfo.CodecProfileLevel.AVCProfileBaseline);format.setInteger(MediaFormat.KEY_LEVEL,MediaCodecInfo.CodecProfileLevel.AVCLevel41);
        codec=MediaCodec.createEncoderByType("video/avc");codec.configure(format,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE);surface=codec.createInputSurface();codec.start();
    }
    List<byte[]> frame(Bitmap image){
        Canvas canvas=surface.lockHardwareCanvas();try{canvas.drawColor(Color.BLACK);float fit=Math.max(526f/image.getWidth(),300f/image.getHeight());float w=image.getWidth()*fit,h=image.getHeight()*fit;canvas.drawBitmap(image,null,new RectF((526-w)/2,(300-h)/2,(526+w)/2,(300+h)/2),new Paint(Paint.FILTER_BITMAP_FLAG));}finally{surface.unlockCanvasAndPost(canvas);}
        List<byte[]> packets=new ArrayList<>();MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
        for(int drained=0;drained<32;drained++){int index=codec.dequeueOutputBuffer(info,10000);if(index==MediaCodec.INFO_TRY_AGAIN_LATER)break;if(index<0)continue;
            try{ByteBuffer data=codec.getOutputBuffer(index);if(data!=null&&info.size>0){data.position(info.offset);data.limit(info.offset+info.size);byte[] bytes=new byte[info.size];data.get(bytes);packets.addAll(protocol.encode(bytes,info.presentationTimeUs*90/1000));}}finally{codec.releaseOutputBuffer(index,false);}
        }
        return packets;
    }
    @Override public void close(){try{if(codec!=null)codec.stop();}catch(Throwable ignored){}finally{try{if(codec!=null)codec.release();}finally{codec=null;if(surface!=null)surface.release();surface=null;}}}
}
