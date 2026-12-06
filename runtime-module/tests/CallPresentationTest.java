package local.re.screenoff;
public class CallPresentationTest {
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    public static void main(String[] args){
        check(CallPresentation.projected(true,true,true,false,10000,9500,0,false),"Allow first frame grace");
        check(CallPresentation.projected(true,true,true,false,10000,5000,9900,true),"Use recent matching call frame");
        check(!CallPresentation.projected(true,true,true,false,10000,5000,8000,true),"Stalled renderer must restore native call");
        check(!CallPresentation.projected(true,true,true,false,10000,5000,9900,false),"Other call frame is insufficient");
        check(!CallPresentation.projected(false,true,true,false,10000,9500,9900,true),"Native card outside navigation");
        check(!CallPresentation.projected(true,false,true,false,10000,9500,9900,true),"Native card when overlay disabled");
        check(!CallPresentation.projected(true,true,false,false,10000,9500,9900,true),"Stopped bridge cannot suppress native");
        check(!CallPresentation.projected(true,true,true,true,10000,9500,9900,true),"Failed renderer cannot suppress native");
        System.out.println("PASS: single call surface, first-frame grace, stale/mismatched-frame fallback, navigation/overlay/bridge guards");
    }
}
