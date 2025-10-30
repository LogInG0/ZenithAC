package wtf.pawlend.zenithac.util;

import java.util.List;

public class StatisticUtil {

    public static double getStandardDeviation(List<Double> values) {
        double mean = getAverage(values);
        double standardDeviation = 0.0;
        for (double num : values) {
            standardDeviation += Math.pow(num - mean, 2);
        }
        return Math.sqrt(standardDeviation / values.size());
    }

    public static double getJerk(List<Double> values) {
        if (values.size() < 2) return 0;
        double totalJerk = 0;
        for (int i = 1; i < values.size(); i++) {
            totalJerk += Math.abs(values.get(i) - values.get(i - 1));
        }
        return totalJerk / (values.size() - 1);
    }

    public static double getAverage(List<Double> values) {
        return values.stream().mapToDouble(val -> val).average().orElse(0.0);
    }
}
