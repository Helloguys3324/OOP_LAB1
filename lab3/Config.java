package lab3;

import java.io.*;
import java.nio.file.*;
import java.util.*;

class ConfigException extends Exception {
    ConfigException(String msg) { super(msg); }
}

public class Config {
    private Map<String, String> map = new LinkedHashMap<>();
    Path filePath;

    public static Config load(String path) throws IOException {
        Path p = Path.of(path);
        if (!Files.exists(p) || Files.isDirectory(p)) {
            throw new FileNotFoundException("Config file not found: " + path);
        }
        Config cfg = new Config();
        cfg.filePath = p;
        for (String raw : Files.readAllLines(p)) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int eq = line.indexOf('=');
            if (eq == -1) continue;
            cfg.map.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
        }
        return cfg;
    }

    public String get(String key) { return map.get(key); }

    public String getOr(String key, String def) {
        String v = map.get(key);
        return (v == null || v.isEmpty()) ? def : v;
    }

    public Map<String, String> getByPrefix(String prefix) {
        Map<String, String> res = new LinkedHashMap<>();
        for (var e : map.entrySet()) {
            if (e.getKey().startsWith(prefix)) res.put(e.getKey(), e.getValue());
        }
        return res;
    }
}
