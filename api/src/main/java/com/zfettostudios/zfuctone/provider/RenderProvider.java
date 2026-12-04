package com.zfettostudios.zfuctone.provider;

import com.zfettostudios.zfuctone.platform.render.ActionBarRender;
import com.zfettostudios.zfuctone.platform.render.BossBarRender;
import com.zfettostudios.zfuctone.platform.render.BrandRender;
import com.zfettostudios.zfuctone.platform.render.ChatRender;
import com.zfettostudios.zfuctone.platform.render.TabListRender;
import com.zfettostudios.zfuctone.platform.render.TitleRender;
import com.zfettostudios.zfuctone.platform.render.ToastRender;
import org.jspecify.annotations.NonNull;

public interface RenderProvider {
    @NonNull ActionBarRender actionBarRender();
    @NonNull BossBarRender bossBarRender();
    @NonNull BrandRender brandRender();
    @NonNull TitleRender titleRender();
    @NonNull TabListRender tabListRender();
    @NonNull ToastRender toastRender();
    @NonNull ChatRender chatRender();
}
