package com.zfettostudios.zfuctone.model.value.destination;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
@AllArgsConstructor
@NoArgsConstructor
public class ActionBar implements Destination {
    private @NonNull Times times = new Times();

    @Override
    public @NonNull Type type() {
        return Type.ACTION_BAR;
    }
}
