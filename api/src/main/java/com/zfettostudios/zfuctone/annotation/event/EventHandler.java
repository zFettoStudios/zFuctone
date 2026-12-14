package com.zfettostudios.zfuctone.annotation.event;

import com.zfettostudios.zfuctone.model.event.Event;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface EventHandler {
    @NonNull Event.Priority priority() default Event.Priority.NORMAL;
    boolean ignoreCancelled() default false;
}