package com.zfettostudios.zfuctone.library;

import com.alessiodp.libby.Library;

import java.util.List;

record LibraryConfiguration(List<String> repositories, List<Library> libraries) {
}
