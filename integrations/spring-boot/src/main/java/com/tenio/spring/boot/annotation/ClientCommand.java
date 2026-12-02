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

import com.tenio.core.command.client.ExecutionMode;
import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Registers a Spring bean with TenIO as a {@link com.tenio.core.bootstrap.annotation.ClientCommand}.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Component
@com.tenio.core.bootstrap.annotation.ClientCommand(0)
public @interface ClientCommand {

    /**
     * @return TenIO startup profiles that admit the registration
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.ClientCommand.class, attribute = "profile")
    String[] profile() default {};

    /**
     * @return the command code
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.ClientCommand.class, attribute = "value")
    short value();

    /**
     * @return the command execution mode
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.ClientCommand.class, attribute = "execution")
    ExecutionMode execution() default ExecutionMode.INLINE;

    /**
     * @return the maximum pending command count per execution lane
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.ClientCommand.class, attribute = "mailboxCapacity")
    int mailboxCapacity() default com.tenio.core.bootstrap.annotation.ClientCommand.DEFAULT_MAILBOX_CAPACITY;

    /**
     * @return the display name for command diagnostics
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.ClientCommand.class, attribute = "name")
    String name() default "";

    /**
     * @return the command description
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.ClientCommand.class, attribute = "description")
    String description() default "";

    /**
     * @return the sustained request rate, with zero disabling the limit
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.ClientCommand.class, attribute = "requestsPerSecond")
    int requestsPerSecond() default 0;

    /**
     * @return the burst capacity, with zero using the configured rate
     */
    @AliasFor(annotation = com.tenio.core.bootstrap.annotation.ClientCommand.class, attribute = "burst")
    int burst() default 0;
}
