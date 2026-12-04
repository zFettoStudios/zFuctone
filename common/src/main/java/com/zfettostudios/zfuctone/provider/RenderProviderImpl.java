package com.zfettostudios.zfuctone.provider;

import lombok.Getter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.platform.render.ActionBarRender;
import com.zfettostudios.zfuctone.platform.render.ActionBarRenderImpl;
import com.zfettostudios.zfuctone.platform.render.BossBarRender;
import com.zfettostudios.zfuctone.platform.render.BossBarRenderImpl;
import com.zfettostudios.zfuctone.platform.render.BrandRender;
import com.zfettostudios.zfuctone.platform.render.BrandRenderImpl;
import com.zfettostudios.zfuctone.platform.render.TabListRender;
import com.zfettostudios.zfuctone.platform.render.TabListRenderImpl;
import com.zfettostudios.zfuctone.platform.render.TitleRender;
import com.zfettostudios.zfuctone.platform.render.TitleRenderImpl;
import com.zfettostudios.zfuctone.platform.render.ToastRender;
import com.zfettostudios.zfuctone.platform.render.ToastRenderImpl;

@Getter
@Accessors(fluent = true)
public class RenderProviderImpl implements RenderProvider {
    private final ActionBarRender actionBarRender = new ActionBarRenderImpl();
    private final BossBarRender bossBarRender = new BossBarRenderImpl();
    private final BrandRender brandRender = new BrandRenderImpl();
    private final TitleRender titleRender = new TitleRenderImpl();
    private final TabListRender tabListRender = new TabListRenderImpl();
    private final ToastRender toastRender = new ToastRenderImpl();
}