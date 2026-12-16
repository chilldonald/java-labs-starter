package edu.course.lab08;

public final class StatsCalculator {

    private StatsCalculator() {
    }

    public static DatasetStats compute(double[] part) {
        if (part == null) {
            throw new IllegalArgumentException("Часть набора данных не задана");
        }
        if (part.length == 0) {
            throw new IllegalArgumentException("Часть набора данных пуста");
        }
        double sum = 0;
        for (int i = 0; i < part.length; i++) {
            if (!Double.isFinite(part[i])) {
                throw new IllegalArgumentException("Некорректное число в позиции " + i);
            }
            sum += part[i];
        }
        return new DatasetStats(sum, sum / part.length);
    }
}