package jp.sblo.pandora.dice

import kotlin.collections.LinkedHashMap

class BlockCache : LinkedHashMap<Int, ByteArray>(DEFAULT_CAPACITY, DEFAULT_LOAD_FACTOR, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, ByteArray>?): Boolean {
        return size > CACHESIZE
    }

    fun getBuff(key: Int): ByteArray? {
        return get(key)
    }

    fun putBuff(key: Int, data: ByteArray) {
        put(key, data)
    }

    private companion object {
        private const val serialVersionUID = -1140373677231662504L
        private const val CACHESIZE = 1000
        private const val DEFAULT_CAPACITY = 128
        private const val DEFAULT_LOAD_FACTOR = 0.75f
    }
}
