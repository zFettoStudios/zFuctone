package com.zfettostudios.zfuctone.model.value.action;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
@Setter
@Accessors(fluent = true)
public class Actions {
    private boolean enable;
    private final @NonNull List<Action> actions = new CopyOnWriteArrayList<>();
}
