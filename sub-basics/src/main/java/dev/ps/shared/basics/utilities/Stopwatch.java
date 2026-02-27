package dev.ps.shared.basics.utilities;

import dev.ps.shared.basics.annotations.NotNull;
import dev.ps.shared.basics.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

public class Stopwatch {

    private final Map<String, List<Long>> tasksTimes = new HashMap<>();

    public Long measureTime (
        @Nullable String taskName,
        @NotNull Runnable task ) {

        long microseconds = measureMicroseconds ( task );
        if ( tasksTimes.containsKey ( taskName ) ) {
            tasksTimes.get ( taskName ).add ( microseconds );
        } else {
            List<Long> list = new ArrayList<>();
            list.add ( microseconds );
            tasksTimes.put ( taskName, list );
        }
        return microseconds;
    }

    public void resetTimes() {
        tasksTimes.clear();
    }

    public void createReport() {

        StringBuilder sb = new StringBuilder();
        sb.append ( "Times (microseconds):" ).append ( '\n' );
        Map<String,Long> averages = new HashMap<>();
        for ( Map.Entry<String, List<Long>> entry : tasksTimes.entrySet() ) {
            String taskName = entry.getKey();
            sb.append ( taskName ).append ( ": (" );
            int count = 0;
            long totalTime = 0;
            for ( long time : entry.getValue() ) {
                totalTime += time;
                count++;
                if ( count > 1 ) {
                    sb.append ( " + " );
                }
                sb.append ( time );
            }
            long average = totalTime / count;
            averages.put ( taskName, average );
            sb.append ( ") / " ).append ( count ).append ( " = " ).append ( average );
            sb.append ( '\n' );
        }

        // Ranked List

        LinkedHashMap<String,Long> sortedAverages = averages.entrySet()
            .stream()
            .sorted ( Map.Entry.<String,Long>comparingByValue() )
            .collect ( Collectors.toMap (
                Map.Entry::getKey, Map.Entry::getValue, ( e1, e2) -> e1, LinkedHashMap::new ) );
        sb.append ( '\n' ).append ( "Ranks:" ).append ( '\n' );
        Long winnerTime = null;
        for ( Map.Entry<String,Long> entry : sortedAverages.entrySet() ) {
            String taskName = entry.getKey();
            long averageTime = entry.getValue();
            sb.append ( taskName ).append ( ": " ).append ( averageTime );
            if ( winnerTime != null ) {
                sb.append ( " " ).append ( (float) averageTime / winnerTime );
            } else {
                winnerTime = averageTime;
            }
            sb.append ( '\n' );

        }

        System.out.println ( sb.toString() );
    }

/*
    public static void writeMilliseconds (
        long startNanoseconds,
        @NotNull String label ) {

        long finish = System.nanoTime();
        long nanoSeconds = finish - startNanoseconds;
        long milliseconds = nanoSeconds / 1000 / 1000;
        System.out.println ( label + ": " + milliseconds + " milliseconds");
    }
 */

    public static void writeMilliseconds (
        long startNanoseconds,
        long stopNanoseconds,
        @NotNull String label ) {

        long nanoSeconds = stopNanoseconds - startNanoseconds;
        long milliseconds = nanoSeconds / 1000 / 1000;
        System.out.println ( label + ": " + milliseconds + " milliseconds");
    }


    public static void measureAndWriteMilliseconds (
        @NotNull Runnable runnable,
        @NotNull String label ) {

        long milliseconds = measureMilliseconds ( runnable );
        System.out.println ( label + ": " + milliseconds + " milliseconds");
    }

    public static void measureAndWriteMicroseconds (
        @NotNull Runnable runnable,
        @NotNull String label ) {

        long microseconds = measureMicroseconds ( runnable );
        System.out.println ( label + ": " + microseconds + " microseconds");
    }

    public static long measureMilliseconds ( @NotNull Runnable runnable ) {
        return measureMicroseconds ( runnable ) / 1000;
    }

    public static long measureMicroseconds ( @NotNull Runnable runnable ) {
        return measureNanoseconds ( runnable ) / 1000;
    }

    public static long measureNanoseconds ( @NotNull Runnable runnable ) {

        long start = System.nanoTime();
        runnable.run();
        long finish = System.nanoTime();
        return finish - start;
    }

/*
    public static <T> T measureNanoseconds ( @NotNull Callable<T> callable ) {

        long start = System.nanoTime();
        T result = callable.call();
        long finish = System.nanoTime();
        return finish - start;
    }
 */
}
