package visualizer.font;

public class FontMatcher
{
    public static boolean isMatches(String candidate, String fam)
    {
        String base = fam.replaceAll("(?i)-?(regular|book|roman|light|medium|bold|heavy|black|ultralight|thin|semibold|demibold)$", "");
        String candidateBase = candidate.replaceAll("(?i)-?(regular|book|roman|light|medium|bold|heavy|black|ultralight|thin|semibold|demibold)$", "");

        return fam.equalsIgnoreCase(candidate)
                || base.equalsIgnoreCase(candidateBase)
                || fam.startsWith(candidateBase)
                || (fam.equals(".AppleSystemUIFont") && candidate.equals(".AppleSystemUIFont"));
    }
}
