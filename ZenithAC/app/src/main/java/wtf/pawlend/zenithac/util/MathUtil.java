package wtf.pawlend.zenithac.util;

public class MathUtil {

    public static long gcd(long a, long b) {
        return b == 0 ? a : gcd(b, a % b);
    }
}
