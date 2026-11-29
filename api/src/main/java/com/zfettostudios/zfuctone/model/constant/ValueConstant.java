package com.zfettostudios.zfuctone.model.constant;

import lombok.experimental.UtilityClass;

import com.zfettostudios.zfuctone.util.StringUtil;

@UtilityClass
public class ValueConstant {
    public final double[] TPS_EMPTY = new double[0];
    public final String HTTP_USER_AGENT = StringUtil.format("zFuctone/{} (https://github.com/zFettoStudios/zFuctone)",
        BuildConstant.PROJECT_VERSION);
}
