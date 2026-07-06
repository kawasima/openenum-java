package net.unit8.openenum.example;

import net.unit8.openenum.jackson.OpenEnumModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires the open enum into Jackson. The {@link OpenEnumModule} bean is auto-detected by
 * Spring Boot and registered on the application's Jackson {@code ObjectMapper}, so
 * {@code @RequestBody}/{@code @ResponseBody} handle {@link PaymentStatusCode} without any
 * annotations on the domain type.
 *
 * <p>The MyBatis side needs no wiring here: each mapper statement names the
 * {@link PaymentStatusCodeTypeHandler} directly (see {@code PaymentMapper}).
 */
@Configuration
public class OpenEnumConfig {

    @Bean
    public OpenEnumModule openEnumModule() {
        return new OpenEnumModule()
                .register(PaymentStatusCode.class, PaymentStatusCode.CODES, String.class);
    }
}
