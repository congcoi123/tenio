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

package com.tenio.client.tools;

import com.tenio.client.ClientOptions;
import com.tenio.client.ClientStatistics;
import com.tenio.client.TenioClient;
import com.tenio.client.codec.WireFormat;
import com.tenio.client.data.DataMap;
import com.tenio.client.http.HttpClient;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * Small typed debug-command language shared by console and Swing.
 */
public final class ToolCommands {

    private static final int COMMAND_INDEX = 0;
    private static final int FIRST_ARGUMENT_INDEX = 1;
    private static final int SECOND_ARGUMENT_INDEX = 2;
    private static final int ONE_ARGUMENT_WORD_COUNT = FIRST_ARGUMENT_INDEX + 1;
    private static final int TWO_ARGUMENT_WORD_COUNT = SECOND_ARGUMENT_INDEX + 1;
    private static final int HEX_RADIX = 16;
    private static final int HEX_DIGITS_PER_BYTE = 2;
    private static final int MAX_COMMAND_CHARACTERS = 16 * 1024;
    private static final int EXAMPLE_COMMAND_CODE = 1;

    private final TenioClient client;

    /**
     * Creates a command interpreter for an existing client; no connection is opened.
     *
     * @param client client whose lifecycle and queues are controlled by the tool
     */
    public ToolCommands(TenioClient client) {
        this.client = client;
    }

    /**
     * Returns the typed command language and available debugging actions.
     *
     * @return formatted command usage
     */
    public static String help() {
        return "connect <tcp://host:port|tls://host:port|ws://host:port/path|wss://host/path>"
                + " [zero|msgpack]\n"
                + "login <name> [field=name] (showcase convention)\n"
                + "send <key:type=value> ...\n"
                + "command <short-code> <key:type=value> ...\n"
                + "udp-open <host> <port> | udp-register <fields> | udp-convey <id>\n"
                + "udp-send <fields> | udp-close | disconnect | stats | clear | help | quit\n"
                + "http <http(s)://host:port/path>\n"
                + "Types: string, boolean, byte, short, int, long, float, double, null, hex\n"
                + "Example: command " + EXAMPLE_COMMAND_CODE + " text:string=\"Hello SDK\"";
    }

    private static String admitted(boolean value) {
        return value
                ? "Queued locally (not a server acknowledgement)"
                : "Rejected: outbound queue is full";
    }

    private static void require(boolean value) {
        if (!value) {
            throw new IllegalArgumentException("Invalid arguments; enter help");
        }
    }

    static DataMap fields(List<String> words, int start) {
        DataMap data = new DataMap();
        for (int i = start; i < words.size(); i++) {
            String field = words.get(i);
            int colon = field.indexOf(':'), equals = field.indexOf('=', colon + 1);
            require(colon > 0 && equals > colon);
            String key = field.substring(0, colon),
                    type = field.substring(colon + 1, equals),
                    value = field.substring(equals + 1);
            Object v;
            if ("string".equals(type)) {
                v = value;
            } else if ("boolean".equals(type)) {
                require("true".equals(value) || "false".equals(value));
                v = Boolean.valueOf(value);
            } else if ("byte".equals(type)) {
                v = Byte.valueOf(value);
            } else if ("short".equals(type)) {
                v = Short.valueOf(value);
            } else if ("int".equals(type)) {
                v = Integer.valueOf(value);
            } else if ("long".equals(type)) {
                v = Long.valueOf(value);
            } else if ("float".equals(type)) {
                v = Float.valueOf(value);
            } else if ("double".equals(type)) {
                v = Double.valueOf(value);
            } else if ("null".equals(type)) {
                v = null;
            } else if ("hex".equals(type)) {
                require(value.length() % HEX_DIGITS_PER_BYTE == 0);
                byte[] b = new byte[value.length() / HEX_DIGITS_PER_BYTE];
                for (int j = 0; j < b.length; j++) {
                    b[j] = (byte) Integer.parseInt(value.substring(j * HEX_DIGITS_PER_BYTE, j * HEX_DIGITS_PER_BYTE + HEX_DIGITS_PER_BYTE), HEX_RADIX);
                }
                v = b;
            } else {
                throw new IllegalArgumentException("Unknown field type");
            }
            data.put(key, v);
        }
        return data;
    }

    static List<String> words(String line) {
        require(line.length() <= MAX_COMMAND_CHARACTERS);
        List<String> result = new ArrayList<>();
        StringBuilder word = new StringBuilder();
        boolean quote = false, escape = false, started = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escape) {
                word.append(c);
                escape = false;
                started = true;
            } else if (c == '\\') {
                escape = true;
            } else if (c == '"') {
                quote = !quote;
                started = true;
            } else if (Character.isWhitespace(c) && !quote) {
                if (started) {
                    result.add(word.toString());
                    word.setLength(0);
                    started = false;
                }
            } else {
                word.append(c);
                started = true;
            }
        }
        require(!quote && !escape);
        if (started) {
            result.add(word.toString());
        }
        return result;
    }

    /**
     * Parses and executes one local debug command. Connection establishment and queued sends remain
     * asynchronous; UDP setup and HTTP requests must run off the Swing event thread.
     *
     * @param line typed local command line; at most 16384 characters
     * @return a bounded status/usage response, or the clear/quit action token
     * @throws Exception if command arguments, protocol checks or the walkthrough fail
     */
    public String execute(String line) throws Exception {
        List<String> words = words(line);
        if (words.isEmpty()) {
            return "";
        }
        String command = words.get(COMMAND_INDEX);
        if ("help".equals(command)) {
            return help();
        }
        if ("connect".equals(command)) {
            require(words.size() == ONE_ARGUMENT_WORD_COUNT || words.size() == TWO_ARGUMENT_WORD_COUNT);
            require(words.size() < TWO_ARGUMENT_WORD_COUNT || "zero".equals(words.get(SECOND_ARGUMENT_INDEX)) || "msgpack".equals(words.get(SECOND_ARGUMENT_INDEX)));
            WireFormat format = words.size() == TWO_ARGUMENT_WORD_COUNT && "msgpack".equals(words.get(SECOND_ARGUMENT_INDEX))
                            ? WireFormat.MESSAGE_PACK
                            : WireFormat.ZERO;
            client.connect(ClientOptions.Builder.newInstance(words.get(FIRST_ARGUMENT_INDEX)).setWireFormat(format).build());
            return "Connecting";
        }
        if ("disconnect".equals(command)) {
            client.disconnect();
            return "Disconnected";
        }
        if ("login".equals(command)) {
            require(words.size() == ONE_ARGUMENT_WORD_COUNT || words.size() == TWO_ARGUMENT_WORD_COUNT);
            return admitted(client.send(new DataMap().putString(words.size() == TWO_ARGUMENT_WORD_COUNT ? words.get(SECOND_ARGUMENT_INDEX) : "name", words.get(FIRST_ARGUMENT_INDEX))));
        }
        if ("send".equals(command)) {
            return admitted(client.send(fields(words, FIRST_ARGUMENT_INDEX)));
        }
        if ("command".equals(command)) {
            require(words.size() >= ONE_ARGUMENT_WORD_COUNT);
            return admitted(client.sendCommand(Short.parseShort(words.get(FIRST_ARGUMENT_INDEX)), fields(words, SECOND_ARGUMENT_INDEX)));
        }
        if ("udp-open".equals(command)) {
            require(words.size() == TWO_ARGUMENT_WORD_COUNT);
            client.openUdp(words.get(FIRST_ARGUMENT_INDEX), Integer.parseInt(words.get(SECOND_ARGUMENT_INDEX)));
            return "UDP opened";
        }
        if ("udp-register".equals(command)) {
            return admitted(client.sendUdpRegistration(fields(words, FIRST_ARGUMENT_INDEX)));
        }
        if ("udp-convey".equals(command)) {
            require(words.size() == ONE_ARGUMENT_WORD_COUNT);
            client.setUdpConvey(Integer.parseInt(words.get(FIRST_ARGUMENT_INDEX)));
            return "UDP convey selected";
        }
        if ("udp-send".equals(command)) {
            return admitted(client.sendUdp(fields(words, FIRST_ARGUMENT_INDEX)));
        }
        if ("udp-close".equals(command)) {
            client.closeUdp();
            return "UDP closed";
        }
        if ("stats".equals(command)) {
            ClientStatistics s = client.getStatistics();
            return "Connected: "
                    + client.isConnected()
                    + "; sent/received packets: "
                    + s.getSentPackets()
                    + "/"
                    + s.getReceivedPackets()
                    + "; bytes: "
                    + s.getSentBytes()
                    + "/"
                    + s.getReceivedBytes()
                    + "; rejected sends: "
                    + s.getRejectedSends()
                    + "; event overflows: "
                    + s.getEventOverflows();
        }
        if ("http".equals(command)) {
            require(words.size() == ONE_ARGUMENT_WORD_COUNT);
            HttpClient.Response response = HttpClient.request("GET", URI.create(words.get(FIRST_ARGUMENT_INDEX)), null, null, ToolDefaults.HTTP_TIMEOUT_MILLIS, ToolDefaults.MAX_HTTP_RESPONSE_BYTES);
            return "HTTP " + response.getStatus() + " " + response.getBodyAsUtf8();
        }
        if ("clear".equals(command) || "quit".equals(command)) {
            return command;
        }
        throw new IllegalArgumentException("Unknown command. Enter help.");
    }
}
