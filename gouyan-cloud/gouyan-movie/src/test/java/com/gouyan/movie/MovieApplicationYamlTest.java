package com.gouyan.movie;

import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;

class MovieApplicationYamlTest {

    @Test
    void loadsBaseAndInstanceProfilesWithoutDuplicateKeys() throws IOException {
        YamlPropertySourceLoader loader = new YamlPropertySourceLoader();
        for (String filename : new String[]{"application.yml", "application-movie-a.yml", "application-movie-b.yml"}) {
            assertFalse(loader.load(filename, new ClassPathResource(filename)).isEmpty(), filename);
        }
    }
}
