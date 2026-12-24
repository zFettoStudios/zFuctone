package com.zfettostudios.zfuctone.annotation.config;

import com.zfettostudios.zfuctone.model.constant.path.DirectoryType;
import com.zfettostudios.zfuctone.model.constant.path.ExtensionType;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface FilePath {
    @NonNull String path();
    @NonNull ExtensionType extension() default ExtensionType.YAML;
    @NonNull DirectoryType directory() default DirectoryType.ROOT;
}