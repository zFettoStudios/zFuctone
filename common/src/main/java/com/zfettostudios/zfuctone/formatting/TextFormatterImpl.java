package com.zfettostudios.zfuctone.formatting;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.formatting.minimessage.MiniMessageParser;
import com.zfettostudios.zfuctone.model.constant.EmptyConstant;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.model.context.TagContext;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;
import com.zfettostudios.zfuctone.module.integration.miniplaceholders.MiniPlaceholdersModule;
import com.zfettostudios.zfuctone.module.integration.placeholderapi.PlaceholderAPIModule;
import com.zfettostudios.zfuctone.platform.registry.PlaceholderRegistry;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class TextFormatterImpl implements TextFormatter {
    private final LazyInstance<PlaceholderAPIModule> placeholderAPI = LazyInstance.build(PlaceholderAPIModule.class,
        core -> core.moduleController().get(PlaceholderAPIModule.class));
    private final LazyInstance<MiniPlaceholdersModule> miniPlaceholders = LazyInstance.build(MiniPlaceholdersModule.class,
        core -> core.moduleController().get(MiniPlaceholdersModule.class));
    private final LazyInstance<PlaceholderRegistry> placeholderRegistry = LazyInstance.build(PlaceholderRegistry.class,
        ZFuctone::placeholderRegistry);

    @Override
    public @NonNull Component format(@NonNull FormattingContext context) {
        requireNonNull(context, "context");

        ListOrString text = processPlaceholders(context);
        if (text.isEmpty()) return Component.empty();

        return MiniMessageParser.parse(text);
    }

    @Override
    public @NonNull ListOrString formatOnlyPlaceholders(@NonNull FormattingContext context) {
        requireNonNull(context, "context");

        return processPlaceholders(context);
    }

    private ListOrString processPlaceholders(FormattingContext context) {
        ListOrString listOrString = context.getRawText();
        if (listOrString == null || listOrString.isEmpty()) return ListOrString.empty();

        return listOrString.replaceAll(line -> {
            // Processing PlaceholderAPI placeholders
            line = placeholderAPI.get().setPlaceholders(context.getSender(), line);

            // Processing MiniPlaceholders placeholders
            line = line;

            // Processing PlaceholderRegistry placeholders
            line = process(line, context, placeholderRegistry.get().getPlaceholders());

            return line;
        });
    }

    private String process(String input, FormattingContext context,
                           Map<String, Function<TagContext, String>> placeholders) {
        if (input == null || input.isEmpty()) return "";
        if (placeholders.isEmpty()) return input;

        int open = input.indexOf('<');
        if (open == -1) return input;

        int length = input.length();
        int lastAppend = 0;
        int[] argBounds = null;
        StringBuilder out = null;

        while (open != -1) {
            int pos = open + 1;
            int nameStart = pos;

            while (pos < length) {
                char c = input.charAt(pos);
                if (c == ':' || c == '>' || c == '<') break;
                pos++;
            }

            if (pos >= length) break;

            char stop = input.charAt(pos);
            if (stop == '<') {
                open = pos;
                continue;
            }

            if (pos == nameStart) {
                open = input.indexOf('<', pos + 1);
                continue;
            }

            String name = input.substring(nameStart, pos);
            Function<TagContext, String> handler = placeholders.get(name);
            if (handler == null) {
                open = input.indexOf('<', pos + 1);
                continue;
            }

            int argCount = 0;
            boolean closed = stop == '>';

            while (!closed && pos < length && input.charAt(pos) == ':') {
                pos++;
                if (pos >= length) break;

                int argStart;
                int argEnd;
                boolean argEscaped = false;
                char first = input.charAt(pos);

                if (first == '"' || first == '\'') {
                    pos++;
                    argStart = pos;

                    while (pos < length && input.charAt(pos) != first) {
                        if (input.charAt(pos) == '\\' && pos + 1 < length) {
                            argEscaped = true;
                            pos++;
                        }
                        pos++;
                    }

                    if (pos >= length) break;
                    argEnd = pos;
                    pos++;
                }
                else {
                    argStart = pos;

                    while (pos < length) {
                        char c = input.charAt(pos);
                        if (c == ':' || c == '>') break;
                        pos++;
                    }

                    argEnd = pos;
                }

                if (argBounds == null) argBounds = new int[16];
                else if ((argCount << 1) + 1 >= argBounds.length)
                    argBounds = Arrays.copyOf(argBounds, argBounds.length << 1);

                int idx = argCount << 1;
                argBounds[idx] = argEscaped ? ~argStart : argStart;
                argBounds[idx + 1] = argEnd;
                argCount++;

                if (pos < length && input.charAt(pos) == '>') closed = true;
            }

            if (!closed) {
                open = input.indexOf('<', open + 1);
                continue;
            }

            String[] args = extractArgs(input, argBounds, argCount);
            String replacement = handler.apply(new TagContext(context, name, args));

            if (replacement != null) {
                if (out == null) out = new StringBuilder(length + Math.max(16, replacement.length()));

                out.append(input, lastAppend, open).append(replacement);
                lastAppend = pos + 1;
            }

            open = input.indexOf('<', pos + 1);
        }

        if (out == null) return input;
        return out.append(input, lastAppend, length).toString();
    }

    private String[] extractArgs(String input, int[] bounds, int count) {
        if (count == 0) return EmptyConstant.ARRAY_STRING;

        String[] args = new String[count];
        for (int k = 0; k < count; k++) {
            int idx = k << 1;
            int start = bounds[idx];
            int end = bounds[idx + 1];

            args[k] = start < 0 ? unescape(input, ~start, end) : input.substring(start, end);
        }
        return args;
    }

    private String unescape(String input, int start, int end) {
        StringBuilder sb = new StringBuilder(end - start);

        for (int i = start; i < end; i++) {
            char c = input.charAt(i);

            if (c == '\\' && i + 1 < end) sb.append(input.charAt(++i));
            else sb.append(c);
        }

        return sb.toString();
    }
}
