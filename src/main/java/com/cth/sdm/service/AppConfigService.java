package com.cth.sdm.service;

import com.cth.sdm.model.AppConfig;
import com.cth.sdm.repository.AppConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AppConfigService {

    @Autowired
    private AppConfigRepository configRepository;

    public String get(String key, String defaultValue) {
        Optional<AppConfig> config = configRepository.findById(key);
        return config.map(AppConfig::getConfigValue).orElse(defaultValue);
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String val = get(key, String.valueOf(defaultValue));
        return Boolean.parseBoolean(val);
    }

    public void set(String key, String value, String description) {
        AppConfig config = new AppConfig(key, value, description);
        configRepository.save(config);
    }

    public Map<String, String> getAllConfigs() {
        List<AppConfig> configs = configRepository.findAll();
        Map<String, String> map = new HashMap<>();
        for (AppConfig c : configs) {
            map.put(c.getConfigKey(), c.getConfigValue());
        }
        return map;
    }

    public void saveAllConfigs(Map<String, String> updates) {
        for (Map.Entry<String, String> entry : updates.entrySet()) {
            Optional<AppConfig> existing = configRepository.findById(entry.getKey());
            String desc = existing.map(AppConfig::getDescription).orElse("");
            configRepository.save(new AppConfig(entry.getKey(), entry.getValue(), desc));
        }
    }
}
