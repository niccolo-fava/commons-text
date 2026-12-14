/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements. See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache license, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the license for the specific language governing permissions and
 * limitations under the license.
 */
package org.apache.commons.text.lookup;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import org.apache.commons.text.StringSubstitutor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests {@link StringLookupFactory}.
 */
public class StringLookupFactoryTest {

    public static void assertDefaultKeys(final Map<String, StringLookup> stringLookupMap) {
        Assertions.assertEquals(new HashSet<>(Arrays.asList("base64", "base64decoder", "base64encoder", "const",
            "date", "env", "file", "java", "localhost", "properties", "resourcebundle", "sys", "urldecoder",
            "urlencoder", "xml")), stringLookupMap.keySet());
    }

    @Test
    public void testCreateInterpolatorUsesSafeDefaults() {
        final StringSubstitutor substitutor = StringSubstitutor.createInterpolator();
        final InterpolatorStringLookup lookup = (InterpolatorStringLookup) substitutor.getStringLookup();
        // Check the registry first so a regression cannot invoke any of these lookups.
        assertDefaultKeys(lookup.getStringLookupMap());
        final String unresolved = "${dns:unused} ${url:unused} ${script:unused}";
        Assertions.assertEquals("Hello Hello " + unresolved,
            substitutor.replace("${BASE64:SGVsbG8=} ${base64Decoder:SGVsbG8=} " + unresolved));
    }

    @Test
    public void testConfiguredDefaultStringLookups() {
        final Map<String, StringLookup> lookups =
            StringLookupFactory.createDefaultStringLookups(" DnS, URL script, base64_decoder ");
        Assertions.assertEquals(new HashSet<>(Arrays.asList("dns", "url", "script", "base64decoder", "base64")),
            lookups.keySet());
        Assertions.assertSame(DnsStringLookup.INSTANCE, lookups.get("dns"));
        Assertions.assertSame(UrlStringLookup.INSTANCE, lookups.get("url"));
        Assertions.assertSame(ScriptStringLookup.INSTANCE, lookups.get("script"));
        Assertions.assertSame(StringLookupFactory.INSTANCE.base64DecoderStringLookup(), lookups.get("base64"));
    }

    @Test
    public void testEmptyAndInvalidDefaultStringLookups() {
        Assertions.assertTrue(StringLookupFactory.createDefaultStringLookups("").isEmpty());
        Assertions.assertTrue(StringLookupFactory.createDefaultStringLookups(" \t ").isEmpty());
        Assertions.assertThrows(IllegalArgumentException.class,
            () -> StringLookupFactory.createDefaultStringLookups("BASE64_ENCODER, unknown"));
    }

    @Test
    public void testAddDefaultStringLookupsMap() {
        final Map<String, StringLookup> stringLookupMap = new HashMap<>();
        StringLookupFactory.INSTANCE.addDefaultStringLookups(stringLookupMap);
        assertDefaultKeys(stringLookupMap);
    }

    @Test
    public void testAddDefaultStringLookupsNull() {
        StringLookupFactory.INSTANCE.addDefaultStringLookups(null);
    }

    /**
     * Tests that we return the singleton.
     */
    @Test
    public void testSingletons() {
        final StringLookupFactory stringLookupFactory = StringLookupFactory.INSTANCE;
        Assertions.assertSame(StringLookupFactory.INSTANCE_BASE64_DECODER,
            stringLookupFactory.base64DecoderStringLookup());
        Assertions.assertSame(StringLookupFactory.INSTANCE_BASE64_ENCODER,
            stringLookupFactory.base64EncoderStringLookup());
        Assertions.assertSame(ConstantStringLookup.INSTANCE, stringLookupFactory.constantStringLookup());
        Assertions.assertSame(DateStringLookup.INSTANCE, stringLookupFactory.dateStringLookup());
        Assertions.assertSame(DnsStringLookup.INSTANCE, stringLookupFactory.dnsStringLookup());
        Assertions.assertSame(StringLookupFactory.INSTANCE_ENVIRONMENT_VARIABLES,
            stringLookupFactory.environmentVariableStringLookup());
        Assertions.assertSame(InterpolatorStringLookup.INSTANCE, stringLookupFactory.interpolatorStringLookup());
        Assertions.assertSame(JavaPlatformStringLookup.INSTANCE, stringLookupFactory.javaPlatformStringLookup());
        Assertions.assertSame(LocalHostStringLookup.INSTANCE, stringLookupFactory.localHostStringLookup());
        Assertions.assertSame(StringLookupFactory.INSTANCE_NULL, stringLookupFactory.nullStringLookup());
        Assertions.assertSame(ResourceBundleStringLookup.INSTANCE, stringLookupFactory.resourceBundleStringLookup());
        Assertions.assertSame(ScriptStringLookup.INSTANCE, stringLookupFactory.scriptStringLookup());
        Assertions.assertSame(StringLookupFactory.INSTANCE_SYSTEM_PROPERTIES,
            stringLookupFactory.systemPropertyStringLookup());
        Assertions.assertSame(UrlDecoderStringLookup.INSTANCE, stringLookupFactory.urlDecoderStringLookup());
        Assertions.assertSame(UrlEncoderStringLookup.INSTANCE, stringLookupFactory.urlEncoderStringLookup());
        Assertions.assertSame(UrlStringLookup.INSTANCE, stringLookupFactory.urlStringLookup());
        Assertions.assertSame(XmlStringLookup.INSTANCE, stringLookupFactory.xmlStringLookup());
    }
}
