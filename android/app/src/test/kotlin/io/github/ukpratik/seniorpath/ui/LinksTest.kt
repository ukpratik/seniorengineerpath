package io.github.ukpratik.seniorpath.ui

import com.google.common.truth.Truth.assertThat
import io.github.ukpratik.seniorpath.ui.links.lessonUrl
import org.junit.Test

class LinksTest {
    @Test
    fun `lesson links point at the GitHub Pages site, with one slash`() {
        assertThat(lessonUrl("llm-fundamentals")).isEqualTo("https://ukpratik.github.io/seniorengineerpath/learn/llm-fundamentals")
    }
}
