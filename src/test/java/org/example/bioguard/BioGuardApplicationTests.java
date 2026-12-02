
package org.example.bioguard;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BioGuardApplicationTests {

    @Test
    void applicationClassHasSpringBootConfigurationAnnotation() {

        assertTrue(
                BioGuardApplication.class.isAnnotationPresent(
                        SpringBootApplication.class
                )
        );
    }
}
