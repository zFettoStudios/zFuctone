package com.zfettostudios.zfuctone.model.constant;

import lombok.experimental.UtilityClass;

import com.zfettostudios.zfuctone.platform.user.PlatformUser;

import java.util.List;

@UtilityClass
public class EmptyConstant {
    public final String[] ARRAY_STRING = new String[0];
    public final PlatformUser[] ARRAY_USER = new PlatformUser[0];
    public final double[] ARRAY_DOUBLE_PRIMITIVE = new double[0];
    public final List<String> LIST_STRING = List.of();
}
