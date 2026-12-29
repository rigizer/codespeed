package com.d208.codespeed.util.gallery

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class CopyWithinTest {

    @Test
    fun `제한과 같은 크기는 모두 복사한다`() {
        val source = ByteArray(20_000) { it.toByte() }
        val target = ByteArrayOutputStream()

        assertTrue(source.inputStream().copyWithin(target, 20_000))
        assertArrayEquals(source, target.toByteArray())
    }

    @Test
    fun `제한보다 크면 복사하지 않는다`() {
        val target = ByteArrayOutputStream()

        assertFalse(ByteArray(20_001).inputStream().copyWithin(target, 20_000))
        assertTrue(target.size() <= 20_000)
    }
}
