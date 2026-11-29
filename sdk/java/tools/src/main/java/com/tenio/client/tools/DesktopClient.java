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

import com.tenio.client.ClientEvent;
import com.tenio.client.ClientListener;
import com.tenio.client.ClientStatistics;
import com.tenio.client.TenioClient;
import com.tenio.client.util.DebugText;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Native-look Swing test window, separate from the framework-independent SDK artifact.
 */
public final class DesktopClient {

    private static final int WINDOW_WIDTH_PIXELS = 1000;
    private static final int WINDOW_HEIGHT_PIXELS = 720;
    private static final int CONNECTION_GAP_PIXELS = 6;
    private static final int OUTPUT_FONT_POINTS = 12;
    private static final double STATISTICS_SPLIT_RATIO = 0.25;
    private static final int MAX_COMMAND_HISTORY = 50;
    private static final int REFRESH_INTERVAL_MILLIS = 50;
    private static final int MAX_OUTPUT_CHARACTERS = 64 * 1024;

    private final TenioClient client = new TenioClient();
    private final ToolCommands commands = new ToolCommands(client);
    private final JFrame frame = new JFrame("TenIO Client SDK");
    private final JTextArea output = new JTextArea();
    private final JTextField input = new JTextField();
    private final DefaultTableModel statistics = new DefaultTableModel(new Object[]{"Metric", "Value"}, 0) {
        private static final long serialVersionUID = 5919009749205649289L;

        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final ExecutorService worker = Executors.newSingleThreadExecutor(
            new ThreadFactory() {
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "tenio-debug-commands");
                    t.setDaemon(true);
                    return t;
                }
            }
    );
    private final List<String> history = new ArrayList<>();
    private int position;
    private String draft = "";
    private Timer timer;

    private DesktopClient() {
    }

    /**
     * Starts the documented console, desktop or finite showcase entry point. Network event listeners
     * are registered explicitly and no annotation scanning is performed.
     *
     * @param args command-line arguments described in the README; use an empty array for defaults
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                new Runnable() {
                    public void run() {
                        try {
                            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                        } catch (Exception ignored) {
                        }
                        new DesktopClient().open();
                    }
                }
        );
    }

    private void open() {
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setSize(WINDOW_WIDTH_PIXELS, WINDOW_HEIGHT_PIXELS);
        frame.setLocationByPlatform(true);
        JPanel connection = new JPanel(new BorderLayout(CONNECTION_GAP_PIXELS, CONNECTION_GAP_PIXELS));
        final JTextField address = new JTextField(ToolDefaults.SERVER_ADDRESS);
        JPanel buttons = new JPanel();
        final JComboBox<String> format = new JComboBox<String>(new String[]{"zero", "msgpack"});
        JButton connect = new JButton("Connect"), disconnect = new JButton("Disconnect");
        buttons.add(format);
        buttons.add(connect);
        buttons.add(disconnect);
        connection.add(address, BorderLayout.CENTER);
        connection.add(buttons, BorderLayout.EAST);
        connect.addActionListener(new ActionListener() {
                                      public void actionPerformed(ActionEvent e) {
                                          execute("connect " + address.getText() + " " + format.getSelectedItem());
                                      }
                                  }
        );
        disconnect.addActionListener(new ActionListener() {
                                         public void actionPerformed(ActionEvent e) {
                                             execute("disconnect");
                                         }
                                     }
        );
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, OUTPUT_FONT_POINTS));
        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(new JTable(statistics)),
                new JScrollPane(output));
        split.setResizeWeight(STATISTICS_SPLIT_RATIO);
        JPanel command = new JPanel(new BorderLayout());
        command.add(new JLabel("help | stats | connect | login | command | udp-open | udp-register | udp-send | http | clear"), BorderLayout.NORTH);
        command.add(input, BorderLayout.CENTER);
        frame.add(connection, BorderLayout.NORTH);
        frame.add(split, BorderLayout.CENTER);
        frame.add(command, BorderLayout.SOUTH);
        input.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = input.getText();
                input.setText("");
                if (text.trim().isEmpty()) {
                    return;
                }
                String lower = text.toLowerCase(Locale.ROOT);
                if (!(lower.contains("token")
                        || lower.contains("password")
                        || lower.contains("secret"))) {
                    history.add(text);
                    if (history.size() > MAX_COMMAND_HISTORY) {
                        history.remove(0);
                    }
                }
                position = history.size();
                draft = "";
                execute(text);
            }
        });
        input.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_UP && position > 0) {
                    if (position == history.size()) {
                        draft = input.getText();
                    }
                    input.setText(history.get(--position));
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN && position < history.size()) {
                    position++;
                    input.setText(position == history.size() ? draft : history.get(position));
                    e.consume();
                }
            }
        });
        for (ClientEvent.Type type : ClientEvent.Type.values()) {
            client.addEventListener(
                    type,
                    new ClientListener() {
                        public void onEvent(ClientEvent e) {
                            append(e
                                    + (e.getMessage() == null
                                    ? ""
                                    : " " + DebugText.format(e.getMessage().getData())));
                        }
                    }
            );
        }
        timer = new Timer(REFRESH_INTERVAL_MILLIS, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                client.pollEvents(ToolDefaults.EVENT_POLL_BATCH_SIZE);
                ClientStatistics s = client.getStatistics();
                statistics.setRowCount(0);
                row("Connected", client.isConnected());
                row("Connection ID", client.getConnectionId());
                row("Packets sent / received", String.format(Locale.ROOT, "%,d / %,d", s.getSentPackets(), s.getReceivedPackets()));
                row("Bytes sent / received", String.format(Locale.ROOT, "%,d / %,d", s.getSentBytes(), s.getReceivedBytes()));
                row("Sends rejected by local queue", s.getRejectedSends());
                row("Event queue overflows", s.getEventOverflows());
            }
        });
        timer.start();
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) {
                timer.stop();
                client.close();
                worker.shutdownNow();
            }
        });
        append(ToolCommands.help());
        frame.setVisible(true);
        split.setDividerLocation(STATISTICS_SPLIT_RATIO);
        input.requestFocusInWindow();
    }

    private void row(String metric, Object value) {
        statistics.addRow(new Object[]{metric, value});
    }

    private void execute(final String command) {
        if ("clear".equals(command.trim())) {
            output.setText("");
            return;
        }
        worker.execute(new Runnable() {
            public void run() {
                try {
                    final String result = commands.execute(command);
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            if ("quit".equals(result)) {
                                frame.dispose();
                            } else {
                                append(result);
                            }
                        }
                    });
                } catch (final Exception failure) {
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            append("Command failed: "
                                    + failure.getClass().getSimpleName()
                                    + " (check fields and connection state)"
                            );
                        }
                    });
                }
            }
        });
    }

    private void append(String text) {
        output.append(text + "\n");
        int excess = output.getDocument().getLength() - MAX_OUTPUT_CHARACTERS;
        if (excess > 0) {
            output.replaceRange("", 0, excess);
        }
        output.setCaretPosition(output.getDocument().getLength());
    }
}
