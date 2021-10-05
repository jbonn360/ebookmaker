package com.nomadbooks.config;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.valves.rewrite.RewriteValve;
import org.apache.coyote.http11.Http11NioProtocol;
import org.apache.tomcat.util.descriptor.web.SecurityCollection;
import org.apache.tomcat.util.descriptor.web.SecurityConstraint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.lang.Nullable;

@Configuration
public class SecurityConfig {
	private final ResourceLoader resourceLoader;

	@Nullable
	@Value("${tomcat.connector.port:#{null}}")
	private Integer tomcatConnectorPort;

	@Value("${tomcat.tls.force}")
	private boolean tomcatForceTLS;

	@Nullable
	@Value("${tomcat.tls.port:#{null}}")
	private Integer tomcatTLSPort;

	@Nullable
	// @Value("${server.ssl.key-store:#{null}}")
	private String tlsKeyStoreURL;

	@Nullable
	@Value("${server.ssl.key-store-password:#{null}}")
	private String tlsKeyStorePassword;

	@Nullable
	@Value("${server.ssl.key-store-type:#{null}}")
	private String tlsKeyStoreType;

	@Autowired
	public SecurityConfig(@Nullable @Value("${server.ssl.key-store:#{null}}") String tlsKeyStoreURL,
			ResourceLoader resourceLoader) {
		this.resourceLoader = resourceLoader;

		if (tlsKeyStoreURL != null)
			this.tlsKeyStoreURL = processTLSKeystoreDirectory(tlsKeyStoreURL);
	}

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

		// potentially fixes Google search issues wherein IP shows up where
		// domain name should be
		tomcat.addContextValves(constructRewriteValve());

		return tomcat;
	}

	private RewriteValve constructRewriteValve() {
		final RewriteValve rewriteValve = new RewriteValve() {

			@Override
			protected synchronized void startInternal() throws LifecycleException {
				super.startInternal();

				try {
					InputStream resource = new ClassPathResource("rewrite.config").getInputStream();

					InputStreamReader resourceReader = new InputStreamReader(resource);
					BufferedReader buffer = new BufferedReader(resourceReader);

					parse(buffer);

				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		};
		
		rewriteValve.setEnabled(true);
		
		return rewriteValve;
	}

	// from
	// https://stackoverflow.com/questions/39493444/spring-boot-tomcat-rewritevalve
//	@Bean
//	public ServletWebServerFactory servletContainerFactory() {
//		TomcatServletWebServerFactory factory = new TomcatServletWebServerFactory();
//		factory.setPort(8080);
//		factory.addContextValves(new RewriteValve());
//		return factory;
//	}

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
		protocol.setKeystoreFile(tlsKeyStoreURL);
		protocol.setKeystorePass(tlsKeyStorePassword);
		protocol.setKeystoreType(tlsKeyStoreType);

		return httpsConnector;
	}

	private String processTLSKeystoreDirectory(String url) {
		String result = url;

		if (!new File(url).isAbsolute()) {
			try {
				result = resourceLoader.getResource(url).getURL().toString();
			} catch (IOException e) {
				System.out.printf("Failed to load TLS keystore from configured value '%s' in application.properties",
						tlsKeyStoreURL);
			}
		}

		return result;
	}
}