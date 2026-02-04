package jp.sblo.pandora.dice

import java.lang.ref.SoftReference
import java.util.LinkedHashMap

class BlockCache : LinkedHashMap<Int, SoftReference<ByteArray>>() {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, SoftReference<ByteArray>>?): Boolean {
        return size > CACHESIZE
    }

    fun getBuff(key: Int): ByteArray? {
        val ref = get(key)
        return ref?.get()
    }

    fun putBuff(key: Int, data: ByteArray) {
        put(key, SoftReference(data))
    }

    private companion object {
        private const val serialVersionUID = -1140373677231662504L
        private const val CACHESIZE = 1000
    }
}
