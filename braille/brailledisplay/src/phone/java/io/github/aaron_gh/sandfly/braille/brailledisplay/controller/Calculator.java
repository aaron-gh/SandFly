/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */
package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import androidx.annotation.Nullable;
import java.math.BigDecimal;
import java.math.MathContext;

/**
 * Works out a calculation typed as text: numbers, + - * / (also x, ×, ÷), ^ for powers, % of a
 * hundred, and parentheses. A comma is a decimal separator when there is no point.
 */
final class Calculator {
  private static final int MAX_LENGTH = 500;
  private static final int MAX_DEPTH = 50;
  private final String text;
  private int position;
  private int depth;

  private Calculator(String text) {
    this.text = text;
  }

  /** The result as text, or null if {@code expression} isn't a calculation. */
  @Nullable
  static String evaluate(String expression) {
    if (expression == null || expression.length() > MAX_LENGTH) {
      return null;
    }
    String text = expression.replace(" ", "").replace('×', '*').replace('÷', '/');
    text = text.replace('x', '*').replace('X', '*');
    if (text.indexOf('.') < 0) {
      text = text.replace(',', '.');
    }
    if (text.isEmpty()) {
      return null;
    }
    try {
      Calculator calculator = new Calculator(text);
      double result = calculator.sum();
      if (calculator.position != text.length() || Double.isNaN(result)) {
        return null;
      }
      if (Double.isInfinite(result)) {
        return null;
      }
      return format(result);
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  static String format(double value) {
    if (value == 0) {
      return "0";
    }
    BigDecimal decimal = new BigDecimal(value).round(new MathContext(12)).stripTrailingZeros();
    if (decimal.scale() < 0 && decimal.precision() - decimal.scale() <= 15) {
      decimal = decimal.setScale(0);
    }
    return decimal.abs().compareTo(new BigDecimal("1e15")) >= 0
        ? decimal.toString()
        : decimal.toPlainString();
  }

  private double sum() {
    double value = product();
    while (position < text.length()) {
      char c = text.charAt(position);
      if (c == '+') {
        position++;
        value += product();
      } else if (c == '-' || c == '−') {
        position++;
        value -= product();
      } else {
        break;
      }
    }
    return value;
  }

  private double product() {
    double value = power();
    while (position < text.length()) {
      char c = text.charAt(position);
      if (c == '*') {
        position++;
        value *= power();
      } else if (c == '/') {
        position++;
        double divisor = power();
        if (divisor == 0) {
          throw new IllegalArgumentException("Division by zero");
        }
        value /= divisor;
      } else {
        break;
      }
    }
    return value;
  }

  private double power() {
    double base = unary();
    if (position < text.length() && text.charAt(position) == '^') {
      position++;
      return Math.pow(base, power());
    }
    return base;
  }

  private double unary() {
    if (position < text.length()) {
      char c = text.charAt(position);
      if (c == '-' || c == '−') {
        position++;
        return -unary();
      }
      if (c == '+') {
        position++;
        return unary();
      }
    }
    double value = primary();
    if (position < text.length() && text.charAt(position) == '%') {
      position++;
      value /= 100;
    }
    return value;
  }

  private double primary() {
    if (position >= text.length()) {
      throw new IllegalArgumentException("Missing number");
    }
    if (text.charAt(position) == '(') {
      if (++depth > MAX_DEPTH) {
        throw new IllegalArgumentException("Too deep");
      }
      position++;
      double value = sum();
      if (position >= text.length() || text.charAt(position) != ')') {
        throw new IllegalArgumentException("Missing )");
      }
      position++;
      depth--;
      return value;
    }
    int start = position;
    while (position < text.length()
        && (Character.isDigit(text.charAt(position)) || text.charAt(position) == '.')) {
      position++;
    }
    if (start == position) {
      throw new IllegalArgumentException("Missing number");
    }
    return Double.parseDouble(text.substring(start, position));
  }
}
