package com.example.dualspaceapp

import com.example.dualspaceapp.data.Space
import org.junit.Assert.assertEquals
import org.junit.Test

class SpaceTest {

    @Test
    fun spaceOfReturnsMainForZero() {
        val space = Space.of(Space.SPACE_MAIN)
        assertEquals(Space.SPACE_MAIN, space.id)
        assertEquals("Main Space", space.name)
    }

    @Test
    fun spaceOfReturnsPrivateOtherwise() {
        val space = Space.of(Space.SPACE_SECONDARY)
        assertEquals(Space.SPACE_SECONDARY, space.id)
        assertEquals("Private Space", space.name)
    }
}
