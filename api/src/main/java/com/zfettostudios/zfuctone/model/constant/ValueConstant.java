package com.zfettostudios.zfuctone.model.constant;

import lombok.experimental.UtilityClass;

import com.zfettostudios.zfuctone.util.StringUtil;

@UtilityClass
public class ValueConstant {
    public final double[] TPS_EMPTY = new double[0];
    public final String HTTP_USER_AGENT = StringUtil.format("zFuctone/{} {}", BuildConstant.PROJECT_VERSION, BuildConstant.PROJECT_WEBSITE);
    public final String GLOBAL_CLASS_LOADER_NAME = "global";
}
