package com.zfettostudios.zfuctone.model.value.action;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.constant.type.LifecycleType;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class CoreComponentAction implements Action {
    private boolean enable;
    private LifecycleType lifecycleType;
    private ComponentType componentType;
    private ListOrString argument;

    @Override
    public Type type() {
        return Type.CORE_COMPONENT;
    }

    public static class CoreComponentActionBuilder {
        public @NonNull CoreComponentAction build() {
            if (lifecycleType == null) lifecycleType = LifecycleType.RELOAD;
            if (componentType == null) componentType = ComponentType.ALL;
            if (argument == null) argument = ListOrString.empty();

            return new CoreComponentAction(enable, lifecycleType, componentType, argument);
        }
    }

    public enum ComponentType {
        ALL,
        FILE,
        COMMAND,
        MODULE
    }
}
