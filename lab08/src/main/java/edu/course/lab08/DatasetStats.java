package edu.course.lab08;

public final class DatasetStats {
    private final double sum;
    private final double average;

    public DatasetStats(double sum, double average) {
        this.sum = sum;
        this.average = average;
    }

    public double getSum() {
        return sum;
    }

    public double getAverage() {
        return average;
    }
}