package com.noctuasilens.centinela.core.rewards

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExifCleanerTest {

    @Test
    fun calculateInSampleSize_smallOrExactImage_returnsOne() {
        assertEquals(1, ExifCleaner.calculateInSampleSize(1080, 1920, maxDim = 4096))
        assertEquals(1, ExifCleaner.calculateInSampleSize(4096, 4096, maxDim = 4096))
    }

    @Test
    fun calculateInSampleSize_slightlyAboveMax_doublesToTwo() {
        assertEquals(2, ExifCleaner.calculateInSampleSize(4097, 2000, maxDim = 4096))
        assertEquals(2, ExifCleaner.calculateInSampleSize(2000, 4097, maxDim = 4096))
        assertEquals(2, ExifCleaner.calculateInSampleSize(8192, 4096, maxDim = 4096))
    }

    @Test
    fun calculateInSampleSize_largePanorama_returnsPowerOfTwo() {
        assertEquals(4, ExifCleaner.calculateInSampleSize(8193, 2000, maxDim = 4096))
        assertEquals(4, ExifCleaner.calculateInSampleSize(16384, 16384, maxDim = 4096))
    }

    @Test
    fun calculateInSampleSize_hugeImage_fitsWithinMaxDim() {
        val sample = ExifCleaner.calculateInSampleSize(30000, 20000, maxDim = 4096)
        assertEquals(8, sample)
        assertTrue(30000 / sample <= 4096)
        assertTrue(20000 / sample <= 4096)
    }

    @Test
    fun calculateInSampleSize_nonPositiveInputs_returnsOne() {
        assertEquals(1, ExifCleaner.calculateInSampleSize(0, 0, maxDim = 4096))
        assertEquals(1, ExifCleaner.calculateInSampleSize(-100, 5000, maxDim = 4096))
        assertEquals(1, ExifCleaner.calculateInSampleSize(5000, -1, maxDim = 4096))
        assertEquals(1, ExifCleaner.calculateInSampleSize(5000, 5000, maxDim = 0))
    }

    @Test
    fun calculateInSampleSize_extremeWidthWithSmallMax_doesNotOverflow() {
        val sample = ExifCleaner.calculateInSampleSize(Int.MAX_VALUE, 10, maxDim = 1)
        assertTrue(sample >= 1)
    }
}
