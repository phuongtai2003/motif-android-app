package dev.taiphuong.motif.core.render.code.compose

data class ComposeCode(val library: String?, val imports: List<String>, val body: String) {
    private val libraryLine: String? = library?.let { "// Blur: $it" }

    val shown: String
        get() = listOfNotNull(libraryLine, body).joinToString("\n\n")

    val file: String
        get() = listOfNotNull(libraryLine, imports.joinToString("\n") { "import $it" }, body).joinToString("\n\n")
}
