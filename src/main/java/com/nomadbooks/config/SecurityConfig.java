package com.nomadbooks.config;

import org.apache.catalina.Context;
import org.apache.catalina.connector.Connector;
import org.apache.coyote.http11.Http11NioProtocol;
import org.apache.tomcat.util.descriptor.web.SecurityCollection;
import org.apache.tomcat.util.descriptor.web.SecurityConstraint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.Nullable;

@Configuration
public class SecurityConfig {
	@Nullable
	@Value("${tomcat.connector.port}")
	Integer tomcatConnectorPort;

	@Value("${tomcat.ajp.enabled}")
	boolean tomcatAJPEnabled;

	@Value("${tomcat.tls.force}")
	boolean tomcatForceTLS;

	@Nullable
	@Value("${tomcat.tls.port}")
	Integer tomcatTLSPort;

	@Bean
	public ServletWebServerFactory servletContainer() {
		TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();

		if (tomcatForceTLS) {
			tomcat = new TomcatServletWebServerFactory() {
				@Override
				protected void postProcessContext(Context context) {
					SecurityConstraint securityConstraint = new SecurityConstraint();
					securityConstraint.setUserConstraint("CONFIDENTIAL");
					SecurityCollection collection = new SecurityCollection();
					collection.addPattern("/*");
					securityConstraint.addCollection(collection);
					context.addConstraint(securityConstraint);
				}
			};
			tomcat.addAdditionalTomcatConnectors(createTLSConnector());
			tomcat.addAdditionalTomcatConnectors(createTLSRedirectConnector());
		} else if (tomcatAJPEnabled)
			tomcat.addAdditionalTomcatConnectors(createAJPConnector());

		return tomcat;
	}

	private Connector createAJPConnector() {
		final Connector ajpConnector = new Connector("AJP/1.3");

		// ajpConnector.setProtocol("AJP/1.3");
		ajpConnector.setScheme("http");
		ajpConnector.setPort(tomcatConnectorPort);
		ajpConnector.setSecure(false);
		ajpConnector.setAllowTrace(false);

		return ajpConnector;
	}

	private Connector createTLSRedirectConnector() {
		final Connector redirectConnector = new Connector("org.apache.coyote.http11.Http11NioProtocol");

		redirectConnector.setScheme("http");
		redirectConnector.setPort(tomcatConnectorPort);
		redirectConnector.setSecure(false);
		redirectConnector.setRedirectPort(tomcatTLSPort);

		return redirectConnector;
	}

	private Connector createTLSConnector() {
		final Connector tlsConnector = new Connector("org.apache.coyote.http11.Http11NioProtocol");

		Http11NioProtocol protocol = (Http11NioProtocol) tlsConnector.getProtocolHandler();
		// URL keystore = ResourceUtils.getURL("keystore");
		// URL truststore = ResourceUtils.getURL("truststore");
		tlsConnector.setScheme("https");
		tlsConnector.setSecure(true);
		tlsConnector.setPort(tomcatTLSPort);

		protocol.setSSLEnabled(true);
		// protocol.setKeystoreFile(keystore.toString());
		// protocol.setKeystorePass("changeit");
		// protocol.setTruststoreFile(truststore.toString());
		// protocol.setTruststorePass("changeit");
		// protocol.setKeyAlias("apitester");
		
		return tlsConnector;
	}
}