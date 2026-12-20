/**
 * Tencent is pleased to support the open source community by making Tars available.
 *
 * Copyright (C) 2016 THL A29 Limited, a Tencent company. All rights reserved.
 *
 * Licensed under the BSD 3-Clause License (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * https://opensource.org/licenses/BSD-3-Clause
 *
 * Unless required by applicable law or agreed to in writing, software distributed
 * under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR
 * CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 */
package com.qq.tars.maven.gensrc;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class JavaSourceEscaperTest {

    private static final String UNICODE_ESCAPE = "\\" + "u";

    @Test
    public void encodesUnicodeDelimitersAsStringContent() {
        String literal = "\"prefix" + UNICODE_ESCAPE + "0022" + UNICODE_ESCAPE + "003bsuffix\"";

        String encoded = JavaSourceEscaper.literal(literal);

        assertEquals("\"prefix\\\";suffix\"", encoded);
        assertFalse(hasEligibleUnicodeEscape(encoded));
    }

    @Test
    public void encodesUnicodeAndPhysicalNewlines() {
        String escapedNewline = "\"line" + UNICODE_ESCAPE + "000abreak\"";

        assertEquals("\"line\\nbreak\"", JavaSourceEscaper.literal(escapedNewline));
        assertEquals("\"line\\nbreak\"", JavaSourceEscaper.literal("\"line\nbreak\""));
    }

    @Test
    public void preventsBackslashParityBypasses() {
        String literal = "\"" + UNICODE_ESCAPE + "005cuuuu0022\"";

        String encoded = JavaSourceEscaper.literal(literal);

        assertEquals("\"\\\\uuuu0022\"", encoded);
        assertFalse(hasEligibleUnicodeEscape(encoded));
    }

    @Test
    public void preservesOrdinaryLiteralValues() {
        assertEquals("\"plain text\"", JavaSourceEscaper.literal("\"plain text\""));
        assertEquals("\"tab\\tquote\\\"slash\\\\apostrophe'\"",
                JavaSourceEscaper.literal("\"tab\\tquote\\\"slash\\\\apostrophe\\'\""));
        assertEquals("\"A\"", JavaSourceEscaper.literal("\"\\101\""));
        assertEquals("42", JavaSourceEscaper.literal("42"));
        assertEquals("true", JavaSourceEscaper.literal("true"));
    }

    @Test
    public void neutralizesDocumentationDelimiters() {
        String doc = "/** close " + "\\" + "uuuu002a" + UNICODE_ESCAPE + "002f text */";

        String encoded = JavaSourceEscaper.documentation(doc);

        assertEquals("/** close &#92;uuuu002a&#92;u002f text */", encoded);
        assertFalse(hasEligibleUnicodeEscape(encoded));
        assertEquals("/** before *&#47; after */",
                JavaSourceEscaper.documentation("/** before */ after */"));
    }

    @Test
    public void preservesOrdinaryDocumentation() {
        String doc = "/**\n * Description.\n */";

        assertEquals(doc, JavaSourceEscaper.documentation(doc));
    }

    private static boolean hasEligibleUnicodeEscape(String source) {
        int backslashes = 0;
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == '\\') {
                backslashes++;
            } else {
                if (c == 'u' && (backslashes & 1) == 1) {
                    return true;
                }
                backslashes = 0;
            }
        }
        return false;
    }
}
