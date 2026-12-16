package edu.course.lab08;

public final class TaskResult<R> {
    private final int index;
    private final R value;
    private final Throwable error;

    private TaskResult(int index, R value, Throwable error) {
        this.index = index;
        this.value = value;
        this.error = error;
    }

    public static <R> TaskResult<R> success(int index, R value) {
        return new TaskResult<>(index, value, null);
    }

    public static <R> TaskResult<R> failure(int index, Throwable error) {
        return new TaskResult<>(index, null, error);
    }

    public int index() {
        return index;
    }

    public R value() {
        return value;
    }

    public Throwable error() {
        return error;
    }

    public boolean isSuccess() {
        return error == null;
    }
}