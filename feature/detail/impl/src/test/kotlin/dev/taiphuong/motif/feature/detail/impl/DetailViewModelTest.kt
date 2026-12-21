package dev.taiphuong.motif.feature.detail.impl

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.FakeDesignRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import org.junit.Rule
import org.junit.Test

class DetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeDesignRepository(listOf(Design(DesignId(1), "Tidal Glass")))

    @Test
    fun `the state shows the design from the nav key`() {
        val viewModel = DetailViewModel(repository, DetailNavKey(DesignId(1)))

        assertEquals("Tidal Glass", viewModel.state.value.design?.title)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `an unknown design id shows no design`() {
        val viewModel = DetailViewModel(repository, DetailNavKey(DesignId(99)))

        assertNull(viewModel.state.value.design)
        assertFalse(viewModel.state.value.isLoading)
    }
}
