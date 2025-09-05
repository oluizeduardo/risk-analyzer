package com.riskanalyzer.ruleengine.core;

import com.riskanalyzer.ruleengine.rules.RiskRule;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class PluginLoader {

    private final Path pluginsDir;

    public PluginLoader(String pluginsDir) {
        this.pluginsDir = Paths.get(pluginsDir);
    }

    public Map<String, List<RiskRule>> loadRulesByClient() throws IOException {

        Map<String, List<RiskRule>> rulesByClient = new HashMap<>();

        if (!Files.exists(pluginsDir)) {
            throw new IOException("Plugin directory not found: " + pluginsDir.toAbsolutePath());
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(pluginsDir, "*.jar")) {
            for (Path jar : stream) {
                String client = jar.getFileName().toString().replace("-rules.jar", "");
                List<RiskRule> rules = loadRulesFromJar(jar);
                rulesByClient.put(client, rules);
            }
        }

        return rulesByClient;
    }

    private List<RiskRule> loadRulesFromJar(Path jar) {
        List<RiskRule> rules = new ArrayList<>();
        try {
            URL[] urls = {jar.toUri().toURL()};
            try (URLClassLoader loader = new URLClassLoader(urls, this.getClass().getClassLoader())) {
                ServiceLoader<RiskRule> serviceLoader = ServiceLoader.load(RiskRule.class, loader);
                for (RiskRule rule : serviceLoader) {
                    rules.add(rule);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rules;
    }
}
