package io.jaconi.morp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.aot.hint.predicate.RuntimeHintsPredicates.reflection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.TypeReference;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.AuthenticationMethod;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

import java.lang.reflect.Method;

import io.jaconi.morp.predicates.GatewayPredicates;
import io.jaconi.morp.oauth.ClientRegistrationActuator;

class MorpRuntimeHintsTests {

    @Test
    void shouldRegisterHints() {
        RuntimeHints hints = new RuntimeHints();
        new MorpRuntimeHints().registerHints(hints, getClass().getClassLoader());

        assertThat(reflection().onType(GatewayPredicates.class)).accepts(hints);
    }

    @ParameterizedTest
    @ValueSource(classes = {
            ClientRegistration.class,
            ClientRegistration.ProviderDetails.class,
            ClientRegistration.ProviderDetails.UserInfoEndpoint.class,
            ClientRegistration.ClientSettings.class,
            AuthenticationMethod.class,
            AuthorizationGrantType.class,
            ClientAuthenticationMethod.class
    })
    void shouldRegisterClientRegistrationSerializationHints(Class<?> type) {
        RuntimeHints hints = new RuntimeHints();
        // Spring Security conditions these types on authentication; the actuator also needs them before login.
        hints.reflection().registerType(type, builder -> builder.onReachableType(OAuth2AuthenticationToken.class));
        new MorpRuntimeHints().registerHints(hints, getClass().getClassLoader());

        assertThat(hints.reflection().getTypeHint(type).getReachableType())
                .isEqualTo(TypeReference.of(ClientRegistrationActuator.class));

        for (Method method : type.getMethods()) {
            if (method.getDeclaringClass() != Object.class && method.getParameterCount() == 0
                    && (method.getName().startsWith("get") || method.getName().startsWith("is"))) {
                assertThat(reflection().onMethodInvocation(method))
                        .as("Serialization access to %s", method)
                        .accepts(hints);
            }
        }
    }
}
