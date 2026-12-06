// SPDX-License-Identifier: Apache-2.0
// Dash interoperability reference: cotton1234/tripper a33d83085d3585d20473823ed5d5c88f74cd0d83.
// Java implementation for this project; see THIRD_PARTY_NOTICES.md.
package local.re.screenoff;
import java.util.*;
import java.io.ByteArrayOutputStream;

/** Annex-B access-unit handling and RFC 6184 FU-A framing for the Dash. */
final class DashVideoProtocol {
    private byte[] sps,pps;private int sequence;private final int ssrc;
    DashVideoProtocol(int sequence,int ssrc){this.sequence=sequence&65535;this.ssrc=ssrc;}
    static List<byte[]> split(byte[] data){
        List<byte[]> out=new ArrayList<>();int start=-1;
        for(int i=0;i<data.length;){int n=0;
            if(i+3<data.length&&data[i]==0&&data[i+1]==0&&data[i+2]==0&&data[i+3]==1)n=4;
            else if(i+2<data.length&&data[i]==0&&data[i+1]==0&&data[i+2]==1)n=3;
            if(n==0){i++;continue;}if(start>=0&&i>start)out.add(Arrays.copyOfRange(data,start,i));start=i+n;i+=n;
        }
        if(start>=0&&start<data.length)out.add(Arrays.copyOfRange(data,start,data.length));return out;
    }
    List<byte[]> encode(byte[] annexB,long timestamp){
        List<byte[]> units=new ArrayList<>();
        for(byte[] nal:split(annexB)){
            int type=nal[0]&31;
            if(type==7){sps=nal.clone();if(sps.length>=4&&sps[1]==0x42&&sps[3]==0x29)sps[2]=0;}
            else if(type==8)pps=nal.clone();
            else if(type==5){
                if(sps==null||pps==null)throw new IllegalStateException("IDR_WITHOUT_SPS_PPS");
                ByteArrayOutputStream b=new ByteArrayOutputStream();b.write(sps,0,sps.length);b.write(new byte[]{0,0,0,1},0,4);b.write(pps,0,pps.length);b.write(new byte[]{0,0,0,1},0,4);b.write(nal,0,nal.length);units.add(b.toByteArray());
            }else if(type>=1&&type<=4)units.add(nal);
        }
        List<byte[]> packets=new ArrayList<>();for(int i=0;i<units.size();i++)packetize(units.get(i),timestamp,i==units.size()-1,packets);return packets;
    }
    private void packetize(byte[] nal,long ts,boolean marker,List<byte[]> out){
        if(nal.length<=1380){out.add(packet(nal,ts,marker));return;}
        for(int offset=1;offset<nal.length;){int count=Math.min(1378,nal.length-offset);boolean last=offset+count==nal.length;
            byte[] payload=new byte[count+2];payload[0]=(byte)((nal[0]&224)|28);payload[1]=(byte)((offset==1?128:0)|(last?64:0)|(nal[0]&31));System.arraycopy(nal,offset,payload,2,count);out.add(packet(payload,ts,marker&&last));offset+=count;
        }
    }
    private byte[] packet(byte[] payload,long ts,boolean marker){byte[] out=new byte[12+payload.length];out[0]=(byte)128;out[1]=(byte)(96|(marker?128:0));out[2]=(byte)(sequence>>8);out[3]=(byte)sequence++;sequence&=65535;
        for(int i=0;i<4;i++){out[4+i]=(byte)(ts>>(24-8*i));out[8+i]=(byte)(ssrc>>(24-8*i));}System.arraycopy(payload,0,out,12,payload.length);return out;}
}
