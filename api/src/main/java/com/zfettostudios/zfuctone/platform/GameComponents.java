package com.zfettostudios.zfuctone.platform;

import com.zfettostudios.zfuctone.model.constant.type.PlatformType;
import com.zfettostudios.zfuctone.platform.player.SoundPlayer;
import com.zfettostudios.zfuctone.platform.render.ActionBarRender;
import com.zfettostudios.zfuctone.platform.render.BossBarRender;
import com.zfettostudios.zfuctone.platform.render.BrandRender;
import com.zfettostudios.zfuctone.platform.render.ChatRender;
import com.zfettostudios.zfuctone.platform.render.HeadTextRender;
import com.zfettostudios.zfuctone.platform.render.ScreenTextRender;
import com.zfettostudios.zfuctone.platform.render.TabListRender;
import com.zfettostudios.zfuctone.platform.render.TitleRender;
import com.zfettostudios.zfuctone.platform.render.ToastRender;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface GameComponents {
    @NonNull PlatformType platformType();

    @NonNull ActionBarRender actionBarRender();
    @NonNull BossBarRender bossBarRender();
    @NonNull BrandRender brandRender();
    @NonNull TitleRender titleRender();
    @NonNull TabListRender tabListRender();
    @NonNull ToastRender toastRender();
    @NonNull ChatRender chatRender();
    @NonNull HeadTextRender headTextRender();
    @NonNull ScreenTextRender screenTextRender();
    @NonNull SoundPlayer soundPlayer();
}