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

package com.tenio.spring.boot;

import com.tenio.core.bootstrap.injector.ComponentAnnotations;
import org.springframework.core.annotation.MergedAnnotation;
import org.springframework.core.annotation.MergedAnnotations;

import java.lang.annotation.Annotation;
import java.util.HashMap;
import java.util.Map;

/**
 * Resolves and caches Spring-composed TenIO registration metadata per class.
 */
final class SpringComponentAnnotations implements ComponentAnnotations {

    private final ClassValue<Map<Class<? extends Annotation>, Annotation>> registrations =
            new ClassValue<>() {
                @Override
                protected Map<Class<? extends Annotation>, Annotation> computeValue(Class<?> type) {
                    var merged = MergedAnnotations.from(type, MergedAnnotations.SearchStrategy.INHERITED_ANNOTATIONS);
                    var found = new HashMap<Class<? extends Annotation>, Annotation>();
                    for (var candidate : TYPES) {
                        var annotation = type.getAnnotation(candidate);
                        if (annotation != null) {
                            found.put(candidate, annotation);
                        } else {
                            merged.get(candidate).synthesize(MergedAnnotation::isPresent)
                                    .ifPresent(value -> found.put(candidate, value));
                        }
                    }
                    return Map.copyOf(found);
                }
            };

    @Override
    public <A extends Annotation> A find(Class<?> type, Class<A> annotation) {
        return annotation.cast(registrations.get(type).get(annotation));
    }
}
