package io.jaconi.morp;

import static org.springframework.aot.hint.MemberCategory.INVOKE_DECLARED_METHODS;
import static org.springframework.aot.hint.MemberCategory.INVOKE_PUBLIC_METHODS;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.TypeReference;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.AuthenticationMethod;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

import io.jaconi.morp.oauth.ClientRegistrationActuator;
import io.jaconi.morp.predicates.GatewayPredicates;

public class MorpRuntimeHints implements RuntimeHintsRegistrar {

	@Override
	public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
		// Register our own predicates
		hints.reflection().registerType(GatewayPredicates.class, INVOKE_DECLARED_METHODS);

		// The actuator serializes these types before login, when Spring Security's authentication hints are inactive.
		hints.reflection().registerTypes(TypeReference.listOf(
				ClientRegistration.class,
				ClientRegistration.ProviderDetails.class,
				ClientRegistration.ProviderDetails.UserInfoEndpoint.class,
				ClientRegistration.ClientSettings.class,
				AuthenticationMethod.class,
				AuthorizationGrantType.class,
				ClientAuthenticationMethod.class),
				builder -> builder.onReachableType(ClientRegistrationActuator.class).withMembers(INVOKE_PUBLIC_METHODS));
	}
}
