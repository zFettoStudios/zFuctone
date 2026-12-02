package com.zfettostudios.zfuctone.library.configuration;

import com.alessiodp.libby.Library;

import java.util.List;

public record LibraryConfiguration(List<String> repositories, List<Library> libraries) {
}
