package mn.mobicom.eventmgmt;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;

/**
 * Quarkus application entry point for the TMFC019 Event Producer.
 *
 * <p>In JVM mode Quarkus launches via the generated {@code quarkus-run.jar}.
 * In Native mode GraalVM calls the generated {@code main()} directly.
 * This class is present mainly so IDEs and CI scripts have a concrete
 * main class to reference; Quarkus itself does not require it.
 */
@QuarkusMain
public class EventProducerApplication {

    public static void main(String... args) {
        Quarkus.run(args);
    }
}
