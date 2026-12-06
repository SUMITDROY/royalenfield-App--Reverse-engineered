package local.re.screenoff;
/** Choose one call surface; retain the native card if custom rendering stalls. */
final class CallPresentation {
    static boolean projected(boolean navigation,boolean overlay,boolean running,boolean disabled,long now,long waitingSince,long frameAt,boolean matchingFrame){
        if(!navigation||!overlay||!running||disabled)return false;
        return (matchingFrame&&frameAt>0&&now>=frameAt&&now-frameAt<1500)
            ||(waitingSince>0&&now>=waitingSince&&now-waitingSince<1500);
    }
}
