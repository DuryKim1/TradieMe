package nz.ac.canterbury.seng302.homehelper.service;

import org.springframework.scheduling.annotation.Scheduled;

import java.util.function.Function;

public class TenMinDatabaseCleaner<T, R> {

    private static final long TEN_MINUTES = 10000; // in milliseconds

    private final Function<T, R> cleanFunction;
    private final T target;


    public TenMinDatabaseCleaner(Function<T, R> cleanFunction, T target) {
        this.cleanFunction = cleanFunction;
        this.target = target;
        cleanDatabase();
    }

    @Scheduled(fixedDelay = TEN_MINUTES)
    public void cleanDatabase() {
        cleanFunction.apply(target);
    }
}
