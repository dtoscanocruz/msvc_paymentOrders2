package inicio;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

import com.demo.payments.MsvcPaymentOrdersApplication;

// Exclude R2DBC auto-config to avoid requiring a database during test
@SpringBootTest(
    classes = MsvcPaymentOrdersApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.r2dbc.R2dbcAutoConfiguration,org.springframework.boot.autoconfigure.data.r2dbc.R2dbcRepositoriesAutoConfiguration"
    }
)
public class MsvcPaymentOrdersApplicationTest {

    @Test
    void contextLoads() {
        // SpringBootTest will attempt to load the application context; test passes if no exceptions
    }

    @Test
    void mainRuns() {
        // Call main to ensure it can start without throwing (we don't want to actually start a server)
        MsvcPaymentOrdersApplication.main(new String[] {});
    }
}