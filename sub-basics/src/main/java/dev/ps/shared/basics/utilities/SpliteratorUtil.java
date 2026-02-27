package dev.ps.shared.basics.utilities;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Spliterator;

public class SpliteratorUtil {

    public static <T> Iterator<T> spliteratorToIterator ( Spliterator<T> spliterator ) {

        return new Iterator<T>() {

            T nextElement;
            boolean hasNext = advance();

            private boolean advance() {
                return spliterator.tryAdvance ( element -> nextElement = element) ;
            }

            @Override
            public boolean hasNext() {
                return hasNext;
            }

            @Override
            public T next() {

                if ( ! hasNext ) throw new NoSuchElementException ( "No more elements." );
                T result = nextElement;
                hasNext = advance();
                return result;
            }
        };
    }
}
