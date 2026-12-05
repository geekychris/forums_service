package com.example.forum.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** FORUMS-2: further transitive Maven packages (netty, graphql-java, commons, ...) must be at fixed versions. */
class VulnerableTransitiveDependencyVersionTest {

    /** Parses up to four numeric components; a trailing ".Final" qualifier is ignored. */
    private static int[] parse(String v) {
        Matcher m = Pattern.compile("^(\\d+)(?:\\.(\\d+))?(?:\\.(\\d+))?(?:\\.(\\d+))?").matcher(v);
        if (!m.find()) throw new IllegalArgumentException(v);
        int[] r = new int[4];
        for (int i = 0; i < 4; i++) r[i] = m.group(i + 1) == null ? 0 : Integer.parseInt(m.group(i + 1));
        return r;
    }

    private static boolean atLeast(String actual, String min) {
        int[] a = parse(actual), b = parse(min);
        for (int i = 0; i < 4; i++) if (a[i] != b[i]) return a[i] > b[i];
        return true;
    }

    private static String versionOf(String className, String artifact) throws Exception {
        File f = new File(Class.forName(className).getProtectionDomain().getCodeSource().getLocation().toURI());
        String name = f.getName();
        assertTrue(name.startsWith(artifact + "-"), "unexpected jar " + name);
        return name.substring(artifact.length() + 1).replaceAll("\\.jar$", "");
    }

    @Test
    void transitiveDependenciesAreAtFixedVersions() throws Exception {
        String[][] checks = {
            {"io.netty.handler.ssl.SslHandler", "netty-handler", "4.1.137"},
            {"io.netty.handler.codec.http.HttpObjectDecoder", "netty-codec-http", "4.1.137"},
            {"io.netty.handler.codec.http2.Http2FrameCodec", "netty-codec-http2", "4.1.136"},
            {"io.netty.handler.codec.ByteToMessageDecoder", "netty-codec", "4.1.136"},
            {"io.netty.handler.codec.dns.DnsRecord", "netty-codec-dns", "4.1.136"},
            {"io.netty.resolver.dns.DnsNameResolver", "netty-resolver-dns", "4.1.135"},
            {"io.netty.util.internal.PlatformDependent", "netty-common", "4.1.118"},
            {"io.netty.handler.proxy.HttpProxyHandler", "netty-handler-proxy", "4.1.133"},
            {"graphql.GraphQL", "graphql-java", "21.5"},
            {"net.minidev.json.JSONValue", "json-smart", "2.5.2"},
            {"org.apache.commons.lang3.StringUtils", "commons-lang3", "3.18.0"},
            {"org.apache.logging.log4j.Logger", "log4j-api", "2.25.5"},
            {"org.assertj.core.api.Assertions", "assertj-core", "3.27.7"},
            {"org.xmlunit.builder.DiffBuilder", "xmlunit-core", "2.10.0"},
        };
        List<String> stale = new ArrayList<>();
        for (String[] c : checks) {
            String actual = versionOf(c[0], c[1]);
            if (!atLeast(actual, c[2])) stale.add(c[1] + " " + actual + " < " + c[2]);
        }
        assertTrue(stale.isEmpty(), "vulnerable dependency versions still resolved: " + stale);
    }
}
