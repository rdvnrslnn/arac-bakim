package com.rdvnrslnn.aracbakim.ui.common

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class KmCheckTest {
    @Test
    fun normalKmSorulmaz() {
        assertNull(currentKmWarning(200_000, 200_000))
        assertNull(currentKmWarning(200_000, 205_000))
    }

    @Test
    fun fazlaBuyukYaDaKucukKmSorulur() {
        assertNotNull(currentKmWarning(200_000, 2_000_000))
        assertNotNull(currentKmWarning(200_000, 199_999))
    }

    @Test
    fun eskiBakimdaKucukKmNormaldir() {
        assertNull(bigJumpWarning(200_000, 120_000))
    }
}
