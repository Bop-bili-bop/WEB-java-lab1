package com.example.spacecatsmarket.feature;

import java.util.Map;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration(proxyBeanMethods=false)
public class FeatureToggleService {
    public record Flag(boolean enabled) {}
    private final Map<String, Flag> flags;

    public FeatureToggleService(Environment environment) {
        flags = Binder.get(environment).bind("feature", Bindable.mapOf(String.class, Flag.class)).orElse(Map.of());
    }

    public boolean enabled(String name) {
        return flags.getOrDefault(name, new Flag(false)).enabled();
    }
}
