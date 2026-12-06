package local.re.screenoff;
import java.util.*;
import java.io.*;
public class DashVideoProtocolTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        DashVideoProtocol p=new DashVideoProtocol(65535,0x12345678);
        check(DashVideoProtocol.split(new byte[]{0,0,1,7,2,0,0,0,1,8,3}).size()==2,"Mixed Annex B prefixes");
        byte[] config={0,0,0,1,0x67,0x42,(byte)0xc0,0x29,1,0,0,1,0x68,2};
        check(p.encode(config,0).isEmpty(),"Parameter sets must be cached");
        byte[] idr=new byte[4005];Arrays.fill(idr,(byte)3);idr[0]=0;idr[1]=0;idr[2]=0;idr[3]=1;idr[4]=0x65;
        List<byte[]> packets=p.encode(idr,90000);check(packets.size()>1,"Large IDR needs FU A");
        ByteArrayOutputStream joined=new ByteArrayOutputStream();
        for(int i=0;i<packets.size();i++){byte[] b=packets.get(i);check(b.length<=1392,"MTU exceeded");check((b[0]&255)==128,"RTP version");check(((b[1]&128)!=0)==(i==packets.size()-1),"Marker only on last fragment");check(((b[2]&255)*256+(b[3]&255))==((65535+i)&65535),"Sequence wrap");check(b[4]==0&&b[5]==1&&(b[6]&255)==95&&(b[7]&255)==144,"90k timestamp");if(i==0){check((b[13]&128)!=0,"First FU start");joined.write((b[12]&224)|(b[13]&31));}joined.write(b,14,b.length-14);}
        byte[] nal=joined.toByteArray();check(nal[0]==0x67&&nal[2]==0,"SPS normalized");check(nal[15]==0x65,"IDR bundled after SPS and PPS");
        boolean rejected=false;try{new DashVideoProtocol(0,0).encode(idr,0);}catch(IllegalStateException e){rejected=true;}check(rejected,"Reject IDR without config");
        check(p.encode(new byte[]{0,0,1,6,1},0).isEmpty(),"Discard SEI");
        System.out.println("PASS: Annex B, SPS/PPS bundling, RTP timestamp, sequence wrap, FU A, marker, MTU, missing-config guard");
    }
}
