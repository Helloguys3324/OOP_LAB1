package lab3;

import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public interface Sink extends AutoCloseable {
    void write(String line);
    @Override default void close() {}
}

class ConsoleSink implements Sink {
    @Override
    public void write(String line) {
        System.out.println(line);
    }
}

class FileSink implements Sink {
    private PrintWriter out;

    FileSink(String path) throws IOException {
        this.out = new PrintWriter(new FileWriter(path, true), true);
    }

    @Override
    public synchronized void write(String line) {
        out.println(line);
    }

    @Override
    public synchronized void close() {
        out.flush();
        out.close();
    }
}

class MultiSink implements Sink {
    private List<Sink> sinks;

    MultiSink(List<Sink> sinks) {
        this.sinks = new ArrayList<>(sinks);
    }

    @Override
    public void write(String line) {
        for (Sink sink : sinks) sink.write(line);
    }

    @Override
    public void close() {
        for (Sink sink : sinks) sink.close();
    }
}

// bonus: writes logs on a background thread
class AsyncSink implements Sink {
    private Sink target;
    private BlockingQueue<String> queue = new LinkedBlockingQueue<>();
    private volatile boolean running = true;
    private Thread worker;

    AsyncSink(Sink target) {
        this.target = target;
        this.worker = new Thread(() -> {
            while (running || !queue.isEmpty()) {
                try {
                    String line = queue.poll(20, TimeUnit.MILLISECONDS);
                    if (line != null) target.write(line);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        worker.start();
    }

    @Override
    public void write(String line) {
        if (running && line != null) queue.add(line);
    }

    @Override
    public void close() {
        running = false;
        try {
            worker.join(); // wait for remaining lines to finish writing
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        target.close();
    }
}
