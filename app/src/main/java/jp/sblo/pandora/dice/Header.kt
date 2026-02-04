package jp.sblo.pandora.dice

import java.nio.BufferUnderflowException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

internal class Header {
    private val L_HEADERNAME = 100
    private val L_DICTITLE = 40

    var headername: String = ""
    var dictitle: String = ""
    var version: Short = 0
    var lword: Short = 0
    var ljapa: Short = 0
    var block_size: Short = 0
    var index_block: Short = 0
    var header_size: Short = 0
    var index_size: Short = 0

    var empty_block: Short = 0
    var nindex: Short = 0
    var nblock: Short = 0
    var nword: Int = 0

    var dicorder: Byte = 0
    var dictype: Byte = 0

    var attrlen: Byte = 0
    var os: Byte = 0
    var olenumber: Int = 0
    var lid_word: Short = 0

    var lid_japa: Short = 0
    var lid_exp: Short = 0
    var lid_pron: Short = 0
    var lid_other: Short = 0
    var index_blkbit: Boolean = false
    var extheader: Int = 0
    var empty_block2: Int = 0
    var nindex2: Int = 0
    var nblock2: Int = 0

    var update_count: Int = 0
    var dicident: String = ""

    fun load(header_block: ByteBuffer): Int {
        var ret = 0
        val charset: Charset = StandardCharsets.UTF_8

        val headernamebuff = ByteArray(L_HEADERNAME)
        val dictitlebuff = ByteArray(L_DICTITLE)

        try {
            header_block.flip()
            header_block.order(ByteOrder.LITTLE_ENDIAN)
            header_block.get(headernamebuff)
            headername = charset.decode(ByteBuffer.wrap(headernamebuff)).toString()
            header_block.get(dictitlebuff)
            dictitle = charset.decode(ByteBuffer.wrap(dictitlebuff)).toString()
            version = header_block.short
            if (version.toInt() and 0xFF00 == 0x0500 || version.toInt() and 0xFF00 == 0x0600) {
                lword = header_block.short
                ljapa = header_block.short

                block_size = header_block.short
                index_block = header_block.short
                header_size = header_block.short
                index_size = header_block.short
                empty_block = header_block.short
                nindex = header_block.short
                nblock = header_block.short

                nword = header_block.int

                dicorder = header_block.get()
                dictype = header_block.get()
                attrlen = header_block.get()
                os = header_block.get()

                olenumber = header_block.int
                lid_word = header_block.short

                lid_japa = header_block.short
                lid_exp = header_block.short
                lid_pron = header_block.short
                lid_other = header_block.short
                index_blkbit = header_block.get().toInt() != 0
                header_block.get() // dummy0
                extheader = header_block.int
                empty_block2 = header_block.int
                nindex2 = header_block.int
                nblock2 = header_block.int

                // 固定部分チェック
                if (attrlen.toInt() == 1) {
                    ret = (version.toInt() shr 8)
                }
            } else if (version.toInt() and 0xFF00 == 0x0400) {
                lword = header_block.short
                ljapa = header_block.short

                block_size = header_block.short
                index_block = header_block.short
                header_size = header_block.short
                index_size = header_block.short
                empty_block = header_block.short
                nindex = header_block.short
                nblock = header_block.short

                nword = header_block.int

                dicorder = header_block.get()
                dictype = header_block.get()
                attrlen = header_block.get()

                olenumber = header_block.int
                os = header_block.get()

                lid_word = header_block.short
                lid_japa = header_block.short
                lid_exp = header_block.short
                lid_pron = header_block.short
                lid_other = header_block.short
                extheader = header_block.int
                empty_block2 = header_block.int
                nindex2 = header_block.int
                nblock2 = header_block.int
                index_blkbit = header_block.get().toInt() != 0
                // 固定部分チェック
                if (block_size.toInt() == 0x100 &&
                    header_size.toInt() == 0x100 &&
                    attrlen.toInt() == 1
                ) {
                    ret = (version.toInt() shr 8)
                }
            } else {
                // not support
            }
        } catch (_: BufferUnderflowException) {
            // アンダーフロー
        }
        return ret
    }
}
