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

package com.tenio.examples.example4.configuration;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Pattern;

/**
 * This class is used for configuration loader.
 */
public abstract class FileLoaderBase {

  private BufferedReader file;
  private String line;
  private boolean flagGoodFile;

  public FileLoaderBase(String filename) {
    line = "";
    flagGoodFile = true;
    try {
      file = new BufferedReader(new FileReader(filename));
    } catch (FileNotFoundException ex) {
      flagGoodFile = false;
    }
  }

  // removes any commenting from a line of text
  public static String removeCommentingFromLine(String line) {
    // search for any comment and remove
    int idx = line.indexOf("//");

    if (idx != -1) {
      // cut out the comment
      return line.substring(0, idx);
    }
    return line;
  }

  private String getParameterValueAsString(String line) {
    // define some delimiters
    final String delims = "[ ;=,]";
    final Pattern pattern = Pattern.compile(delims);
    var s = pattern.split(line);
    if (s.length > 0) {
      return s[s.length - 1];
    }
    return "";
  }

  private String getNextParameter() throws IOException {
    // this will be the string that holds the next parameter
    String line;

    line = file.readLine();

    line = removeCommentingFromLine(line);

    // if the line is of zero length, get the next line from
    // the file
    if (line.isEmpty()) {
      return getNextParameter();
    }

    line = getParameterValueAsString(line);
    return line;
  }

  private String getNextToken() throws IOException {
    // strip the line of any commenting
    while (line.isEmpty()) {
      line = file.readLine();
      line = removeCommentingFromLine(line);
    }

    // find beginning of parameter description
    int begIdx = line.length();
    int endIdx = line.length();

    // define some delimiters
    final String delims = "[ ;=,]+";
    var pattern = Pattern.compile(delims);
    var matcher = pattern.matcher(line);

    // find the end of the parameter description
    if (matcher.find()) {
      begIdx = matcher.end();
      if (matcher.find()) {
        endIdx = matcher.start();
      } else {
        endIdx = line.length();
      }
    }

    String s = line.substring(begIdx, endIdx);

    if (endIdx != line.length()) {
      // strip the token from the line
      line = line.substring(endIdx + 1);
    } else {
      line = "";
    }

    return s;
  }

  // helper methods. They convert the next parameter value found into the
  // relevant type
  public double getNextParameterDouble() throws IOException {
    if (flagGoodFile) {
      return Double.parseDouble(getNextParameter());
    }
    throw new RuntimeException("bad file");
  }

  public float getNextParameterFloat() throws IOException {
    if (flagGoodFile) {
      return Float.parseFloat(getNextParameter());
    }
    throw new RuntimeException("bad file");
  }

  public int getNextParameterInt() throws IOException {
    if (flagGoodFile) {
      return Integer.parseInt(getNextParameter());
    }
    throw new RuntimeException("bad file");
  }

  public boolean getNextParameterBool() throws IOException {
    if (flagGoodFile) {
      return 0 != Integer.parseInt(getNextParameter());
    }
    throw new RuntimeException("bad file");
  }

  public double getNextTokenAsDouble() throws IOException {
    if (flagGoodFile) {
      return Double.parseDouble(getNextToken());
    }
    throw new RuntimeException("bad file");
  }

  public float getNextTokenAsFloat() throws IOException {
    if (flagGoodFile) {
      return Float.parseFloat(getNextToken());
    }
    throw new RuntimeException("bad file");
  }

  public int getNextTokenAsInt() throws IOException {
    if (flagGoodFile) {
      return Integer.parseInt(getNextToken());
    }
    throw new RuntimeException("bad file");
  }

  public String getNextTokenAsString() throws IOException {
    if (flagGoodFile) {
      return getNextToken();
    }
    throw new RuntimeException("bad file");
  }

  public boolean isEOF() throws IOException {
    if (flagGoodFile) {
      return !file.ready();
    }
    throw new RuntimeException("bad file");
  }

  public boolean isFileIsGood() {
    return flagGoodFile;
  }
}
