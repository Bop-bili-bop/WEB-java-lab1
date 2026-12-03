package com.example.spacecatsmarket.feature;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CosmoCatService {
    @RequireFeature("cosmoCats")
    public List<String> getCosmoCats() { return List.of("Luna", "Orion"); }
}
