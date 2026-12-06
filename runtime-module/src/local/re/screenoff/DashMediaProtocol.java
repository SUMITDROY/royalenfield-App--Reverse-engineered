package local.re.screenoff;
/** RE music-presence flag, separate from playback state or display confirmation. */
final class DashMediaProtocol {
    static byte[] availability(boolean available){return new byte[]{0,22,0,2,0,0,0,0,2,1,0,5,0x4b,0x31,0x47,0x20,0,5,0x17,0,1,(byte)(available?0x55:0xaa)};}
}
