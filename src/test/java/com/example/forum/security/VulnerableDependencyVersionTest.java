package com.example.forum.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** FORUMS-2: the runtime classpath must carry the fixed versions of the vulnerable Maven packages. */
class VulnerableDependencyVersionTest {

    private static int[] parse(String v) {
        Matcher m = Pattern.compile("(\\d+)(?:\\.(\\d+))?(?:\\.(\\d+))?").matcher(v);
        if (!m.find()) throw new IllegalArgumentException(v);
        int[] r = new int[3];
        for (int i = 0; i < 3; i++) r[i] = m.group(i + 1) == null ? 0 : Integer.parseInt(m.group(i + 1));
        return r;
    }

    private static boolean atLeast(String actual, String min) {
        int[] a = parse(actual), b = parse(min);
        for (int i = 0; i < 3; i++) if (a[i] != b[i]) return a[i] > b[i];
        return true;
    }

    private static String versionOf(String className, String artifact) throws Exception {
        File f = new File(Class.forName(className).getProtectionDomain().getCodeSource().getLocation().toURI());
        String name = f.getName();
        assertTrue(name.startsWith(artifact + "-"), "unexpected jar " + name);
        return name.substring(artifact.length() + 1).replaceAll("\\.jar$", "");
    }

    @Test
    void resolvedMavenDependenciesAreAtFixedVersions() throws Exception {
        String[][] checks = {
            {"org.apache.catalina.startup.Tomcat", "tomcat-embed-core", "10.1.58"},
            {"org.springframework.web.servlet.DispatcherServlet", "spring-webmvc", "6.1.14"},
            {"org.springframework.web.client.RestTemplate", "spring-web", "6.1.21"},
            {"org.springframework.context.ApplicationContext", "spring-context", "6.1.20"},
            {"org.springframework.security.web.FilterChainProxy", "spring-security-web", "6.2.7"},
            {"org.springframework.security.core.Authentication", "spring-security-core", "6.2.8"},
            {"org.springframework.security.crypto.password.PasswordEncoder", "spring-security-crypto", "6.2.10"},
            {"com.fasterxml.jackson.databind.ObjectMapper", "jackson-databind", "2.18.11"},
            {"com.fasterxml.jackson.core.JsonParser", "jackson-core", "2.18.11"},
            {"ch.qos.logback.core.Appender", "logback-core", "1.5.34"},
            {"org.postgresql.Driver", "postgresql", "42.7.11"},
            // FORUMS-6: aligned with Spring Boot 3.3 / graphql-java 22
            {"org.springdoc.core.configuration.SpringDocConfiguration", "springdoc-openapi-starter-common", "2.6.0"},
            {"graphql.scalars.ExtendedScalars", "graphql-java-extended-scalars", "22.0"},
            {"graphql.GraphQL", "graphql-java", "22.0"},
        };
        List<String> stale = new ArrayList<>();
        for (String[] c : checks) {
            String actual = versionOf(c[0], c[1]);
            if (!atLeast(actual, c[2])) stale.add(c[1] + " " + actual + " < " + c[2]);
        }
        assertTrue(stale.isEmpty(), "vulnerable dependency versions still resolved: " + stale);
    }
}
