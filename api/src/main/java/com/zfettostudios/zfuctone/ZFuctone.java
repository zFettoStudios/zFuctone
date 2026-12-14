package com.zfettostudios.zfuctone;

import com.zfettostudios.zfuctone.constructor.CommandConstructor;
import com.zfettostudios.zfuctone.dispatcher.MessageDispatcher;
import com.zfettostudios.zfuctone.exception.ReloadException;
import com.zfettostudios.zfuctone.file.FileFacade;
import com.zfettostudios.zfuctone.formatter.TextFormatter;
import com.zfettostudios.zfuctone.handler.ActionsHandler;
import com.zfettostudios.zfuctone.platform.console.Console;
import com.zfettostudios.zfuctone.model.constant.type.PlatformType;
import com.zfettostudios.zfuctone.model.lifecycle.Toggleable;
import com.zfettostudios.zfuctone.module.controller.ModuleController;
import com.zfettostudios.zfuctone.platform.adapter.PlatformPlayerAdapter;
import com.zfettostudios.zfuctone.platform.adapter.PlatformServerAdapter;
import com.zfettostudios.zfuctone.platform.player.SoundPlayer;
import com.zfettostudios.zfuctone.platform.registry.CommandRegistry;
import com.zfettostudios.zfuctone.platform.registry.ListenerRegistry;
import com.zfettostudios.zfuctone.platform.registry.PermissionRegistry;
import com.zfettostudios.zfuctone.platform.registry.PlaceholderRegistry;
import com.zfettostudios.zfuctone.library.LibraryManager;
import com.zfettostudios.zfuctone.provider.RenderProvider;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;
import com.zfettostudios.zfuctone.scheduler.TaskScheduler;
import com.zfettostudios.zfuctone.service.PlatformPlayerService;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface ZFuctone extends Toggleable<ZFuctone> {
    @NonNull <L> L getLoader(Class<L> loaderClass);

    @NonNull Object getLoader();

    @NonNull ZFuctone reload() throws ReloadException;

    @NonNull PlatformType getPlatformType();

    @NonNull Console console();

    @NonNull FileFacade fileFacade();

    @NonNull TaskScheduler taskScheduler();

    @NonNull PlatformPlayerService playerService();

    @NonNull PlatformPlayerAdapter playerAdapter();

    @NonNull PlatformServerAdapter serverAdapter();

    @NonNull MessageDispatcher messageDispatcher();

    @NonNull ReflectionResolver reflectionResolver();

    @NonNull ModuleController moduleController();

    @NonNull LibraryManager libraryManager();

    @NonNull PermissionRegistry permissionRegistry();

    @NonNull PlaceholderRegistry placeholderRegistry();

    @NonNull ListenerRegistry listenerRegistry();

    @NonNull CommandRegistry commandRegistry();

    boolean isEnable();

    @NonNull RenderProvider renderProvider();

    @NonNull SoundPlayer soundPlayer();

    @NonNull CommandConstructor commandConstructor();

    @NonNull TextFormatter textFormatter();

    @NonNull ActionsHandler actionsHandler();
}