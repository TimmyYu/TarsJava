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

final class JavaSourceEscaper {

    private JavaSourceEscaper() {
    }

    static String literal(String value) {
        if (value == null || value.length() < 2 || value.charAt(0) != '"'
                || value.charAt(value.length() - 1) != '"') {
            return value;
        }

        return quoteJavaString(decodeTarsString(value));
    }

    static String documentation(String doc) {
        if (doc == null || !doc.startsWith("/**") || !doc.endsWith("*/")) {
            return "";
        }

        String body = doc.substring(3, doc.length() - 2)
                .replace("\\", "&#92;")
                .replace("*/", "*&#47;");
        return "/**" + body + "*/";
    }

    private static String decodeTarsString(String literal) {
        StringBuilder decoded = new StringBuilder(literal.length() - 2);
        int end = literal.length() - 1;
        for (int i = 1; i < end; i++) {
            char c = literal.charAt(i);
            if (c == '"') {
                throw new IllegalArgumentException("Unescaped quote in Tars string literal");
            }
            if (c != '\\') {
                decoded.append(c);
                continue;
            }
            if (++i >= end) {
                throw new IllegalArgumentException("Incomplete escape in Tars string literal");
            }

            c = literal.charAt(i);
            switch (c) {
                case 'b':
                    decoded.append('\b');
                    break;
                case 't':
                    decoded.append('\t');
                    break;
                case 'n':
                    decoded.append('\n');
                    break;
                case 'f':
                    decoded.append('\f');
                    break;
                case 'r':
                    decoded.append('\r');
                    break;
                case '"':
                    decoded.append('"');
                    break;
                case '\'':
                    decoded.append('\'');
                    break;
                case '\\':
                    decoded.append('\\');
                    break;
                case 'u':
                    if (i + 4 >= end) {
                        throw new IllegalArgumentException("Incomplete Unicode escape in Tars string literal");
                    }
                    int unicode = 0;
                    for (int digitIndex = 1; digitIndex <= 4; digitIndex++) {
                        int digit = Character.digit(literal.charAt(i + digitIndex), 16);
                        if (digit < 0) {
                            throw new IllegalArgumentException("Invalid Unicode escape in Tars string literal");
                        }
                        unicode = (unicode << 4) | digit;
                    }
                    decoded.append((char) unicode);
                    i += 4;
                    break;
                default:
                    if (c < '0' || c > '7') {
                        throw new IllegalArgumentException("Invalid escape in Tars string literal");
                    }
                    int octal = c - '0';
                    int maximumDigits = c <= '3' ? 3 : 2;
                    int digits = 1;
                    while (digits < maximumDigits && i + 1 < end) {
                        char next = literal.charAt(i + 1);
                        if (next < '0' || next > '7') {
                            break;
                        }
                        octal = (octal << 3) | (next - '0');
                        digits++;
                        i++;
                    }
                    decoded.append((char) octal);
                    break;
            }
        }
        return decoded.toString();
    }

    private static String quoteJavaString(String value) {
        StringBuilder quoted = new StringBuilder(value.length() + 2);
        quoted.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\b':
                    quoted.append("\\b");
                    break;
                case '\t':
                    quoted.append("\\t");
                    break;
                case '\n':
                    quoted.append("\\n");
                    break;
                case '\f':
                    quoted.append("\\f");
                    break;
                case '\r':
                    quoted.append("\\r");
                    break;
                case '"':
                    quoted.append("\\\"");
                    break;
                case '\\':
                    quoted.append("\\\\");
                    break;
                default:
                    if (c < 0x20 || c == 0x7f) {
                        appendOctalEscape(quoted, c);
                    } else {
                        quoted.append(c);
                    }
                    break;
            }
        }
        return quoted.append('"').toString();
    }

    private static void appendOctalEscape(StringBuilder output, char c) {
        output.append('\\');
        output.append((char) ('0' + ((c >> 6) & 7)));
        output.append((char) ('0' + ((c >> 3) & 7)));
        output.append((char) ('0' + (c & 7)));
    }
}
