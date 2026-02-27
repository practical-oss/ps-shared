package dev.ps.shared.text.utilities.text;

import java.io.IOException;

@FunctionalInterface
public interface IORunnable {

    void run() throws IOException;
}
