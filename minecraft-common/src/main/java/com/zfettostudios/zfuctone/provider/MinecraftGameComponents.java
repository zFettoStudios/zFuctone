package com.zfettostudios.zfuctone.provider;

import lombok.Getter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.platform.GameComponents;
import com.zfettostudios.zfuctone.platform.render.ActionBarRender;
import com.zfettostudios.zfuctone.platform.render.BossBarRender;
import com.zfettostudios.zfuctone.platform.render.BrandRender;
import com.zfettostudios.zfuctone.platform.render.ChatRender;
import com.zfettostudios.zfuctone.platform.render.HeadTextRender;
import com.zfettostudios.zfuctone.platform.render.MinecraftActionBarRender;
import com.zfettostudios.zfuctone.platform.render.MinecraftBossBarRender;
import com.zfettostudios.zfuctone.platform.render.MinecraftBrandRender;
import com.zfettostudios.zfuctone.platform.render.MinecraftChatRender;
import com.zfettostudios.zfuctone.platform.render.MinecraftHeadTextRender;
import com.zfettostudios.zfuctone.platform.render.MinecraftScreenTextRender;
import com.zfettostudios.zfuctone.platform.render.MinecraftTabListRender;
import com.zfettostudios.zfuctone.platform.render.MinecraftTitleRender;
import com.zfettostudios.zfuctone.platform.render.MinecraftToastRender;
import com.zfettostudios.zfuctone.platform.render.ScreenTextRender;
import com.zfettostudios.zfuctone.platform.render.TabListRender;
import com.zfettostudios.zfuctone.platform.render.TitleRender;
import com.zfettostudios.zfuctone.platform.render.ToastRender;

@Getter
@Accessors(fluent = true)
public class MinecraftGameComponents implements GameComponents {
    private final ChatRender chatRender = new MinecraftChatRender();
    private final ActionBarRender actionBarRender = new MinecraftActionBarRender();
    private final BossBarRender bossBarRender = new MinecraftBossBarRender();
    private final TitleRender titleRender = new MinecraftTitleRender();
    private final ToastRender toastRender = new MinecraftToastRender();
    private final TabListRender tabListRender = new MinecraftTabListRender();
    private final BrandRender brandRender = new MinecraftBrandRender();
    private final HeadTextRender headTextRender = new MinecraftHeadTextRender();
    private final ScreenTextRender screenTextRender = new MinecraftScreenTextRender();
}
