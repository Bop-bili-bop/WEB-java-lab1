package com.example.spacecatsmarket.feature;

import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.mock.env.MockEnvironment;
import static org.assertj.core.api.Assertions.*;

class FeatureToggleTest {
    @ParameterizedTest
    @ValueSource(booleans={true,false})
    void checksTheEnvironmentBeforeCallingTheService(boolean enabled) {
        var environment = new MockEnvironment().withProperty("feature.cosmoCats.enabled", String.valueOf(enabled));
        var factory = new AspectJProxyFactory(new CosmoCatService());
        factory.addAspect(new FeatureToggleAspect(new FeatureToggleService(environment)));
        CosmoCatService cats = factory.getProxy();
        if (enabled) assertThat(cats.getCosmoCats()).isEqualTo(List.of("Luna", "Orion"));
        else assertThatThrownBy(cats::getCosmoCats).isInstanceOf(FeatureNotAvailableException.class);
    }
}
