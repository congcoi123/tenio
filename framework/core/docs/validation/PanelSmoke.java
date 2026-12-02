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

package com.tenio.core.admin;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class PanelSmoke {

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("tenio-panel-smoke");
        var history = new PerformanceHistory(dir, false);
        long now = System.currentTimeMillis();
        for (int i = 0; i < 60; i++) {
            history.record(
                    new PerformanceHistory.Sample(
                            now - (60 - i) * 15_000L,
                            history.bootId(),
                            i / 8,
                            1,
                            i / 7,
                            i,
                            1_000_000,
                            5,
                            i * 100,
                            i * 200,
                            0,
                            0,
                            0)
            );
        }
        history.close();
        var loaded = new CountDownLatch(1);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var ref = new PerformancePanel[1];
            SwingUtilities.invokeAndWait(
                    () -> {
                        ref[0] = new PerformancePanel(
                                history,
                                action -> executor.execute(() -> {
                                    if (SwingUtilities.isEventDispatchThread()) {
                                        throw new AssertionError("Archive I/O on EDT");
                                    }
                                    try {
                                        action.run();
                                    } finally {
                                        loaded.countDown();
                                    }
                                })
                        );
                        var controls = (JPanel) ref[0].getComponent(0);
                        for (var child : controls.getComponents()) {
                            if (child instanceof JButton button) {
                                button.doClick();
                            }
                        }
                    }
            );
            if (!loaded.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("History load stalled");
            }
            SwingUtilities.invokeAndWait(() -> {
                        var panel = ref[0];
                        panel.setSize(800, 420);
                        panel.doLayout();
                        for (var child : panel.getComponents()) {
                            if (child instanceof java.awt.Container container) {
                                container.doLayout();
                            }
                        }
                        var image = new BufferedImage(800, 420, BufferedImage.TYPE_INT_RGB);
                        var graphics = image.createGraphics();
                        panel.paint(graphics);
                        graphics.dispose();
                        try {
                            ImageIO.write(image, "png", Path.of(args[0]).toFile());
                        } catch (Exception failure) {
                            throw new RuntimeException(failure);
                        }
                    }
            );
        }
        System.out.println("Offscreen history panel loaded and painted; archive I/O ran off EDT");
    }
}
