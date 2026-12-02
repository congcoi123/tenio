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

package com.tenio.examples.example4.constant;

public enum Behavior {

  NONE(0x00000),
  SEEK(0x00002),
  FLEE(0x00004),
  ARRIVE(0x00008),
  WANDER(0x00010),
  COHESION(0x00020),
  SEPARATION(0x00040),
  ALIGNMENT(0x00080),
  OBSTACLE_AVOIDANCE(0x00100),
  WALL_AVOIDANCE(0x00200),
  FOLLOW_PATH(0x00400),
  PURSUIT(0x00800),
  EVADE(0x01000),
  INTERPOSE(0x02000),
  HIDE(0x04000),
  FLOCK(0x08000),
  OFFSET_PURSUIT(0x10000);

  private final int value;

  Behavior(final int value) {
    this.value = value;
  }

  public int get() {
    return value;
  }

  @Override
  public String toString() {
    return name();
  }
}
