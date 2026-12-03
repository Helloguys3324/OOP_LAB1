package lab3;

import java.io.IOException;
import java.util.*;

public class LoggerFactory implements AutoCloseable {
    private LogLevel level;
    private Formatter formatter;
    private Sink sink;

    public LoggerFactory(Config config) throws ConfigException {
        List<String> warnings = new ArrayList<>();

        String rawLevel = config.get("log.level");
        if (rawLevel == null || rawLevel.isEmpty()) {
            warnings.add("log.level missing, using default INFO");
            level = LogLevel.INFO;
        } else {
            try {
                level = LogLevel.valueOf(rawLevel.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new ConfigException("Bad log.level: " + rawLevel);
            }
        }

        String rawFormat = config.get("log.format");
        if (rawFormat == null || rawFormat.isEmpty()) {
            warnings.add("log.format missing, using default pattern");
            rawFormat = "pattern";
        }
        if (rawFormat.equalsIgnoreCase("pattern")) {
            String pattern = config.get("log.pattern");
            if (pattern == null || pattern.isEmpty()) {
                warnings.add("log.pattern missing, using default [%t] [%l] %n: %m");
                pattern = "[%t] [%l] %n: %m";
            }
            formatter = new PatternFormatter(pattern);
        } else if (rawFormat.equalsIgnoreCase("json") || rawFormat.equalsIgnoreCase("structured")) {
            formatter = new JsonFormatter();
        } else {
            throw new ConfigException("Bad log.format: " + rawFormat);
        }

        String rawSinks = config.get("log.sinks");
        if (rawSinks == null || rawSinks.isEmpty()) {
            warnings.add("log.sinks missing, using default console");
            rawSinks = "console";
        }

        List<Sink> sinkList = new ArrayList<>();
        for (String part : rawSinks.split(",")) {
            String sinkName = part.trim().toLowerCase();
            if (sinkName.isEmpty()) continue;
            if (sinkName.equals("console")) {
                sinkList.add(new ConsoleSink());
            } else if (sinkName.equals("file")) {
                String logFile = config.get("log.file");
                if (logFile == null || logFile.isEmpty()) {
                    throw new ConfigException("log.sinks has file, but no log.file");
                }
                try {
                    sinkList.add(new FileSink(logFile));
                } catch (IOException e) {
                    throw new ConfigException("Can't open log.file " + logFile);
                }
            } else {
                throw new ConfigException("Unknown sink: " + sinkName);
            }
        }
        if (sinkList.isEmpty()) throw new ConfigException("No sinks in config");

        Sink baseSink = sinkList.size() == 1 ? sinkList.get(0) : new MultiSink(sinkList);
        if ("true".equalsIgnoreCase(config.get("log.async"))) {
            sink = new AsyncSink(baseSink);
        } else {
            sink = baseSink;
        }

        if (!warnings.isEmpty()) {
            Logger factoryLog = create("LoggerFactory");
            for (String warning : warnings) factoryLog.warn(warning);
        }
    }

    public Logger create(String name) {
        return new Logger(name, level, formatter, sink);
    }

    @Override
    public void close() {
        sink.close();
    }
}
