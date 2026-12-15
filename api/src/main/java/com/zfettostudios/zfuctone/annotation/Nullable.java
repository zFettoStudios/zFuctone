package com.zfettostudios.zfuctone.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE_USE, ElementType.METHOD, ElementType.PARAMETER, ElementType.FIELD,
    ElementType.RECORD_COMPONENT, ElementType.LOCAL_VARIABLE})
@Repeatable(Nullable.List.class)
public @interface Nullable {

    @Documented
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE_USE, ElementType.METHOD, ElementType.PARAMETER, ElementType.FIELD,
        ElementType.RECORD_COMPONENT, ElementType.LOCAL_VARIABLE})
    @interface List {
        Nullable[] value();
    }
}
