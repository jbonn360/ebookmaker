package com.nomadbooks.config;

import java.io.IOException;

import org.apache.catalina.Context;
import org.apache.catalina.connector.Connector;
import org.apache.coyote.http11.Http11NioProtocol;
import org.apache.tomcat.util.descriptor.web.SecurityCollection;
import org.apache.tomcat.util.descriptor.web.SecurityConstraint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;
import org.springframework.lang.Nullable;

@Configuration
public class SecurityConfig {
	@Autowired
	private ResourceLoader resourceLoader;

	@Nullable
	@Value("${tomcat.connector.port:#{null}}")
	Integer tomcatConnectorPort;

	@Value("${tomcat.tls.force}")
	boolean tomcatForceTLS;

	@Nullable
	@Value("${tomcat.tls.port:#{null}}")
	Integer tomcatTLSPort;

	@Nullable
	@Value("${server.ssl.key-store:#{null}}")
	String tlsKeyStoreURL;

	@Nullable
	@Value("${server.ssl.key-store-password:#{null}}")
	String tlsKeyStorePassword;

	@Nullable
	@Value("${server.ssl.key-store-type:#{null}}")
	String tlsKeyStoreType;

	// generate self signed certificate
//	openssl req -x509 -days 9999 -newkey rsa:3076 -keyout cert.pem -out server-cert.pem
//	openssl pkcs12 -export -in server-cert.pem -inkey cert.pem -out cert.pfx

	@Bean
	public ServletWebServerFactory servletContainer() {
		TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();

		if (tomcatForceTLS) {
			if (tomcatConnectorPort == null) {
				System.out.print("Tomcat connector port is null but TLS enforcement is on.");
				System.out.println(" Defaulting to port 80");
				tomcatConnectorPort = 80;
			}

			if (tomcatTLSPort == null) {
				System.out.print("Tomcat TLS connector port is null but TLS enforcement is on.");
				System.out.println(" Defaulting to port 443");
				tomcatConnectorPort = 443;
			}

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
			tomcat.addAdditionalTomcatConnectors(createHTTPSConnector());
			tomcat.addAdditionalTomcatConnectors(createHTTPSRedirectConnector());
		} else if (tomcatConnectorPort != null)
			tomcat.addAdditionalTomcatConnectors(createHTTPConnector());

		return tomcat;
	}

	private Connector createHTTPConnector() {
		final Connector httpConnector = new Connector("org.apache.coyote.http11.Http11NioProtocol");

		httpConnector.setScheme("http");
		httpConnector.setPort(tomcatConnectorPort);
		httpConnector.setSecure(false);
		httpConnector.setAllowTrace(false);

		return httpConnector;
	}

	private Connector createHTTPSRedirectConnector() {
		final Connector redirectConnector = new Connector("org.apache.coyote.http11.Http11NioProtocol");

		redirectConnector.setScheme("http");
		redirectConnector.setPort(tomcatConnectorPort);
		redirectConnector.setSecure(false);
		redirectConnector.setRedirectPort(tomcatTLSPort);

		return redirectConnector;
	}

	private Connector createHTTPSConnector() {
		final Connector httpsConnector = new Connector("org.apache.coyote.http11.Http11NioProtocol");
		final Http11NioProtocol protocol = (Http11NioProtocol) httpsConnector.getProtocolHandler();

		httpsConnector.setScheme("https");
		httpsConnector.setSecure(true);
		httpsConnector.setPort(tomcatTLSPort);

		protocol.setSSLEnabled(true);

		try {
			protocol.setKeystoreFile(resourceLoader.getResource(tlsKeyStoreURL).getURL().toString());
			protocol.setKeystorePass(tlsKeyStorePassword);
			protocol.setKeystoreType(tlsKeyStoreType);
		} catch (IOException e) {
			System.out.printf("Failed to load TLS keystore from configured value '%s' in application.properties",
					tlsKeyStoreURL);
		}

		return httpsConnector;
	}
}