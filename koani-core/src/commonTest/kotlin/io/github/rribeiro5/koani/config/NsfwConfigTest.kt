package io.github.rribeiro5.koani.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NsfwConfigTest {

    private fun createSubject(initialValue: Boolean? = null) = NsfwConfig(initialValue = initialValue)

    @Test
    fun `nsfwEnabled should return initial value when initialized with null`() {
        val config = createSubject(initialValue = null)

        assertNull(config.nsfwEnabled)
    }

    @Test
    fun `nsfwEnabled should return initial value when initialized with true`() {
        val config = createSubject(initialValue = true)

        assertEquals(true, config.nsfwEnabled)
    }

    @Test
    fun `nsfwEnabled should return initial value when initialized with false`() {
        val config = createSubject(initialValue = false)

        assertEquals(false, config.nsfwEnabled)
    }

    @Test
    fun `nsfwEnabled setter should update property value`() {
        val config = createSubject(initialValue = null)

        config.nsfwEnabled = true
        assertEquals(true, config.nsfwEnabled)

        config.nsfwEnabled = false
        assertEquals(false, config.nsfwEnabled)

        config.nsfwEnabled = null
        assertNull(config.nsfwEnabled)
    }
}
