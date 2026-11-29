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

import java.util.Arrays;

/**
 * Launch with --console, --showcase [address http-url format], or no arguments for Swing.
 */
public final class Launcher {

    private static final int MODE_ARGUMENT_INDEX = 0;
    private static final int ENTRY_POINT_ARGUMENT_START = MODE_ARGUMENT_INDEX + 1;

    private Launcher() {
    }

    /**
     * Starts the documented console, desktop or finite showcase entry point. Network event listeners
     * are registered explicitly and no annotation scanning is performed.
     *
     * @param args command-line arguments described in the README; use an empty array for defaults
     * @throws Exception if command arguments, protocol checks or the walkthrough fail
     */
    public static void main(String[] args) throws Exception {
        if (args.length > MODE_ARGUMENT_INDEX && "--console".equals(args[MODE_ARGUMENT_INDEX])) {
            ConsoleClient.main(Arrays.copyOfRange(args, ENTRY_POINT_ARGUMENT_START, args.length));
        } else if (args.length > MODE_ARGUMENT_INDEX && "--showcase".equals(args[MODE_ARGUMENT_INDEX])) {
            ShowcaseClient.main(Arrays.copyOfRange(args, ENTRY_POINT_ARGUMENT_START, args.length));
        } else {
            DesktopClient.main(args);
        }
    }
}
