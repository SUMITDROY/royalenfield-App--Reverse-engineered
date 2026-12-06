package local.re.screenoff;
public final class ArtworkMatchTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(ArtworkMatch.matches("Song (Official Music Video)","An Artist","Song","An Artist"));
        check(!ArtworkMatch.matches("Song (Live)","Artist","Song","Artist"));
        check(!ArtworkMatch.matches("Song","Publisher","Song","Different Artist"));
        check(!ArtworkMatch.matches("Song Two","Artist","Song","Artist"));
        check(!ArtworkMatch.matches("","","",""));
        check(ArtworkMatch.matches("হৃদয়","Artist","হৃদয়","Artist"));
        check(ArtworkMatch.region("IN").equals("in")&&ArtworkMatch.region("invalid&query").equals("us"));
        System.out.println("PASS: artwork formatting, edition/artist isolation, Unicode and storefront validation");
    }
}
