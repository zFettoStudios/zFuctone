package com.zfettostudios.zfuctone.model.value.destination;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(fluent = true)
@AllArgsConstructor
@NoArgsConstructor
public class Times {
    private long fadeIn = 5;
    private long stay = 20;
    private long fadeOut = 5;
}
