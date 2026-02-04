package jp.sblo.pandora.dice

import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream

interface IIndexCacheFile {
    @Throws(FileNotFoundException::class)
    fun getInput(): FileInputStream

    @Throws(FileNotFoundException::class)
    fun getOutput(): FileOutputStream
}
