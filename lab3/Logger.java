package lab3;

enum LogLevel {
    TRACE, INFO, WARN, ERROR
}

public class Logger {
    private String name;
    private LogLevel level;
    private Formatter formatter;
    private Sink sink;

    public Logger(String name, LogLevel level, Formatter formatter, Sink sink) {
        this.name = name;
        this.level = level;
        this.formatter = formatter;
        this.sink = sink;
    }

    public void log(LogLevel lvl, String msg) {
        if (lvl.ordinal() < level.ordinal()) return;
        sink.write(formatter.format(lvl, name, msg));
    }

    public void log(LogLevel lvl, String tpl, Object... args) {
        if (lvl.ordinal() < level.ordinal()) return;
        if (args == null || args.length == 0) {
            sink.write(formatter.format(lvl, name, tpl));
            return;
        }
        StringBuilder res = new StringBuilder();
        int idx = 0;
        for (int i = 0; i < tpl.length(); i++) {
            char c = tpl.charAt(i);
            if (c == '%') {
                if (i + 1 < tpl.length() && tpl.charAt(i + 1) == '%') {
                    res.append('%');
                    i++;
                } else if (idx < args.length) {
                    res.append(args[idx++]);
                } else {
                    res.append('%');
                }
            } else {
                res.append(c);
            }
        }
        sink.write(formatter.format(lvl, name, res.toString()));
    }

    public void trace(String m, Object... a) { log(LogLevel.TRACE, m, a); }
    public void info(String m, Object... a)  { log(LogLevel.INFO, m, a); }
    public void warn(String m, Object... a)  { log(LogLevel.WARN, m, a); }
    public void error(String m, Object... a) { log(LogLevel.ERROR, m, a); }
}
