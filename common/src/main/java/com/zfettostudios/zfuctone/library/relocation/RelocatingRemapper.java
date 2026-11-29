package com.zfettostudios.zfuctone.library.relocation;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.Remapper;

import java.util.regex.Pattern;

final class RelocatingRemapper extends Remapper {
    private static final Pattern QUALIFIED_NAME = Pattern.compile(
        "\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*(?:\\.\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*)+"
    );

    private final RelocationRules rules;

    RelocatingRemapper(RelocationRules rules) {
        super(Opcodes.ASM9);
        this.rules = rules;
    }

    @Override
    public String map(String internalName) {
        return rules.relocateInternalName(internalName).orElse(internalName);
    }

    @Override
    public Object mapValue(Object value) {
        if (value instanceof String string && QUALIFIED_NAME.matcher(string).matches()) {
            return rules.relocateInternalName(string.replace('.', '/'))
                .map(relocated -> relocated.replace('/', '.'))
                .orElse(string);
        }

        return super.mapValue(value);
    }
}
