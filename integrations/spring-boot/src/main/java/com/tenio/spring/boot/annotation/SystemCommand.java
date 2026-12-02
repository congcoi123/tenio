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

package com.tenio.spring.boot.annotation;

import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Registers a Spring bean with TenIO as a {@link com.tenio.core.bootstrap.annotation.SystemCommand}.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Component
@com.tenio.core.bootstrap.annotation.SystemCommand
public @interface SystemCommand {

    /**
     * @return TenIO startup profiles that admit the registration
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.SystemCommand.class, attribute = "profile")
    String[] profile() default {};

    /**
     * @return the system command label
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.SystemCommand.class, attribute = "label")
    String label() default "";

    /**
     * @return the command usage hints
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.SystemCommand.class, attribute = "usage")
    String[] usage() default {""};

    /**
     * @return the command description
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.SystemCommand.class, attribute = "description")
    String description() default "";

    /**
     * @return whether the command runs in the background
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.SystemCommand.class, attribute = "isBackgroundRunning")
    boolean isBackgroundRunning() default false;
}
