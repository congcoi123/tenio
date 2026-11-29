/*
The MIT License

Copyright (c) 2016-2026 kong <congcoi123@gmail.com>

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in
all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.
*/

package com.tenio.client.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

/**
 * Bounded synchronous HTTP helper; call off the render/UI thread. HTTPS uses platform validation.
 */
public final class HttpClient {

    private static final int RESPONSE_BUFFER_BYTES = 4096;


    private HttpClient() {
    }

    /**
     * Performs a bounded synchronous GET or POST with connect/read timeouts and no automatic
     * redirects. Call off UI/render threads. HTTPS retains the platform trust and hostname checks.
     *
     * @param method        GET or POST
     * @param uri           target URI; must use the scheme supported by this operation
     * @param body          optional POST request body, or null for no body; GET bodies are rejected
     * @param contentType   request media type, or null for application/octet-stream
     * @param timeoutMillis positive connect/read timeout in milliseconds; does not bound platform DNS
     *                      resolution
     * @param maximumBytes  maximum accepted output/payload size in bytes
     * @return the HTTP status and detached response body
     * @throws IOException              if encoding, protocol validation, size bounds or network I/O fails
     * @throws IllegalArgumentException if method, URI, limits or body placement is invalid
     */
    public static Response request(String method, URI uri, byte[] body, String contentType, int timeoutMillis, int maximumBytes) throws IOException {
        if (!("GET".equals(method) || "POST".equals(method))
                || !("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))
                || uri.getUserInfo() != null
                || timeoutMillis < 1
                || maximumBytes < 1
                || (body != null && (!"POST".equals(method) || body.length > maximumBytes))) {
            throw new IllegalArgumentException("HTTP request");
        }
        HttpURLConnection c = (HttpURLConnection) uri.toURL().openConnection();
        c.setConnectTimeout(timeoutMillis);
        c.setReadTimeout(timeoutMillis);
        c.setInstanceFollowRedirects(false);
        c.setRequestMethod(method);
        try {
            if (body != null) {
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", contentType == null ? "application/octet-stream" : contentType);
                c.setFixedLengthStreamingMode(body.length);
                OutputStream out = c.getOutputStream();
                try {
                    out.write(body);
                } finally {
                    out.close();
                }
            }
            int status = c.getResponseCode();
            InputStream in = status >= HttpURLConnection.HTTP_BAD_REQUEST ? c.getErrorStream() : c.getInputStream();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            if (in != null) {
                try {
                    byte[] block = new byte[RESPONSE_BUFFER_BYTES];
                    int n;
                    while ((n = in.read(block)) != -1) {
                        if (n > maximumBytes - bytes.size()) {
                            throw new IOException("HTTP response exceeds limit");
                        }
                        bytes.write(block, 0, n);
                    }
                } finally {
                    in.close();
                }
            }
            return new Response(status, bytes.toByteArray());
        } finally {
            c.disconnect();
        }
    }

    /**
     * Immutable HTTP status and bounded response bytes.
     */
    public static final class Response {

        private final int status;
        private final byte[] body;

        Response(int status, byte[] body) {
            this.status = status;
            this.body = body;
        }

        /**
         * Returns the HTTP response code.
         *
         * @return the HTTP status code
         */
        public int getStatus() {
            return status;
        }

        /**
         * Copies the response bytes so callers cannot mutate retained content.
         *
         * @return a detached response body
         */
        public byte[] getBody() {
            return body.clone();
        }

        /**
         * Decodes the response bytes using UTF-8.
         *
         * @return the response text
         */
        public String getBodyAsUtf8() {
            return new String(body, StandardCharsets.UTF_8);
        }
    }
}
