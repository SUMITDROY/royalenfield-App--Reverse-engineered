package local.re.screenoff;
import java.util.Locale;
/** Conservative comparison: formatting/explicit edition labels, not fuzzy song guessing. */
final class ArtworkMatch {
    static String normalized(String s){return s==null?"":s.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]","");}
    static String title(String s){return normalized(s==null?"":s.replaceAll("(?i)\\s*[\\[(](?:official (?:music )?(?:video|audio)|lyrics?|lyric video|audio|music video)[\\])]\\s*", " "));}
    static boolean matches(String title,String artist,String candidateTitle,String candidateArtist){
        String t=title(title),a=normalized(artist);
        return !t.isEmpty()&&!a.isEmpty()&&t.equals(title(candidateTitle))&&a.equals(normalized(candidateArtist));
    }
    static String region(String country){String c=country==null?"":country.toLowerCase(Locale.ROOT);return c.matches("[a-z]{2}")?c:"us";}
}
