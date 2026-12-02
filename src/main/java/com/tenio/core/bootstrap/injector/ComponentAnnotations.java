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

package com.tenio.core.bootstrap.injector;

import com.tenio.core.bootstrap.annotation.BeanFactory;
import com.tenio.core.bootstrap.annotation.ClientCommand;
import com.tenio.core.bootstrap.annotation.Component;
import com.tenio.core.bootstrap.annotation.EventHandler;
import com.tenio.core.bootstrap.annotation.RestController;
import com.tenio.core.bootstrap.annotation.Setting;
import com.tenio.core.bootstrap.annotation.SystemCommand;

import java.lang.annotation.Annotation;
import java.util.List;

/**
 * Resolves TenIO registration annotations on component classes.
 */
public interface ComponentAnnotations {

    /**
     * Registration annotations recognized during component discovery.
     */
    List<Class<? extends Annotation>> TYPES = List.of(
            Component.class,
            EventHandler.class,
            Setting.class,
            BeanFactory.class,
            RestController.class,
            ClientCommand.class,
            SystemCommand.class
    );

    /**
     * Uses Java reflection to resolve directly declared and inherited annotations.
     */
    ComponentAnnotations REFLECTION = Class::getAnnotation;

    /**
     * Finds the registration annotation for a component.
     *
     * @param type       component class
     * @param annotation registration annotation type
     * @param <A>        annotation type
     * @return the annotation, or null when absent
     */
    <A extends Annotation> A find(Class<?> type, Class<A> annotation);
}
