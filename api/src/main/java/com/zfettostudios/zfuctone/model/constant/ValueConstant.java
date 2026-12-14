package com.zfettostudios.zfuctone.model.constant;

import lombok.experimental.UtilityClass;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.util.Utils;

@UtilityClass
public class ValueConstant {
    public final double[] TPS_EMPTY = new double[0];
    public final String HTTP_USER_AGENT = Utils.format("zFuctone/{} {}", BuildConstant.PROJECT_VERSION, BuildConstant.PROJECT_WEBSITE);
    public final String GLOBAL_CLASS_LOADER_NAME = "global";
    public final String MINECRAFT_BRAND = "minecraft:brand";
    public final String LEGACY_RESET_STYLE = "§r";
    public final String[] EMPTY_ARRAY_STRING = new String[0];
    public final PlatformPlayer[] EMPTY_ARRAY_PLAYER = new PlatformPlayer[0];
}
