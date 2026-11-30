package com.zfettostudios.zfuctone.library.relocation;

import com.alessiodp.libby.relocation.Relocation;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RelocationRules {
    private static final Pattern VERSIONED_PATH = Pattern.compile("(META-INF/versions/\\d+/)(.*)");

    private final List<Rule> rules;

    public RelocationRules(Collection<Relocation> relocations) {
        this.rules = relocations.stream().map(Rule::new).toList();
    }

    public Optional<String> relocateInternalName(String internalName) {
        return rules.stream()
            .filter(rule -> rule.matches(internalName))
            .findFirst()
            .map(rule -> rule.relocate(internalName));
    }

    public String relocatePath(String path) {
        Matcher versioned = VERSIONED_PATH.matcher(path);
        if (versioned.matches()) {
            return versioned.group(1) + relocateInternalName(versioned.group(2)).orElse(versioned.group(2));
        }

        return relocateInternalName(path).orElse(path);
    }

    private record Rule(String from, String to, List<Pattern> includes, List<Pattern> excludes) {

        Rule(Relocation relocation) {
            this(toPath(relocation.getPattern()), toPath(relocation.getRelocatedPattern()),
                compile(relocation.getIncludes()), compile(relocation.getExcludes()));
        }

        Rule {
            if (from.isEmpty()) throw new IllegalArgumentException("Relocation pattern must not be empty");
        }

        boolean matches(String name) {
            if (!name.equals(from) && !name.startsWith(from + '/')) return false;
            if (!includes.isEmpty() && includes.stream().noneMatch(pattern -> pattern.matcher(name).matches())) return false;

            return excludes.stream().noneMatch(pattern -> pattern.matcher(name).matches());
        }

        String relocate(String name) {
            return to + name.substring(from.length());
        }

        private static String toPath(String dotted) {
            String path = dotted.replace('.', '/');
            return path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        }

        private static List<Pattern> compile(Collection<String> antPatterns) {
            return antPatterns.stream().map(Rule::antToRegex).toList();
        }

        private static Pattern antToRegex(String antPattern) {
            String path = toPath(antPattern);
            StringBuilder regex = new StringBuilder();

            int index = 0;
            while (index < path.length()) {
                char current = path.charAt(index);
                if (current == '*' && index + 1 < path.length() && path.charAt(index + 1) == '*') {
                    boolean directories = index + 2 < path.length() && path.charAt(index + 2) == '/';
                    regex.append(directories ? "(?:.*/)?" : ".*");
                    index += directories ? 3 : 2;
                } else if (current == '*') {
                    regex.append("[^/]*");
                    index++;
                } else if (current == '?') {
                    regex.append("[^/]");
                    index++;
                } else {
                    regex.append(Pattern.quote(String.valueOf(current)));
                    index++;
                }
            }

            return Pattern.compile(regex.toString());
        }
    }
}
