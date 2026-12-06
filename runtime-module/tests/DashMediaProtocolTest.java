package local.re.screenoff;
public final class DashMediaProtocolTest {
    public static void main(String[] args){
        byte[] on=DashMediaProtocol.availability(true),off=DashMediaProtocol.availability(false);
        if(on.length!=22||((on[0]&255)*256+(on[1]&255))!=on.length)throw new AssertionError("Packet length");
        for(int i=0;i<21;i++)if(on[i]!=off[i])throw new AssertionError("Only value may differ");
        if(on[17]!=5||on[18]!=0x17||on[20]!=1||(on[21]&255)!=0x55||(off[21]&255)!=0xaa)throw new AssertionError("Availability TLV");
        on[21]=0;if((DashMediaProtocol.availability(true)[21]&255)!=0x55)throw new AssertionError("No shared mutable packet");
        System.out.println("PASS: Dash music-presence command length, TLV, on/off and fresh packet isolation");
    }
}
