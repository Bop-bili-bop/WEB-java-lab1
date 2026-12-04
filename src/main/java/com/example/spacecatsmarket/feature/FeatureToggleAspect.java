package com.example.spacecatsmarket.feature;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class FeatureToggleAspect {
    private final FeatureToggleService flags;

    @Around("@annotation(feature)")
    public Object check(ProceedingJoinPoint call, RequireFeature feature) throws Throwable {
        if (!flags.enabled(feature.value())) throw new FeatureNotAvailableException(feature.value());
        return call.proceed();
    }
}
