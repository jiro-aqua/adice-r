package jp.sblo.pandora.dice

import com.google.gson.GsonBuilder
import java.io.File
import java.time.OffsetDateTime

object DiceDumpMain {
    @JvmStatic
    fun main(args: Array<String>) {
        val outputDirPath = args.firstOrNull() ?: "../dictionaries/dumps"
        val outputDir = File(outputDirPath)
        outputDir.mkdirs()

        val dictionaries = listOf(
            "PDEJ2005U.dic",
            "EIJI-1448.dic",
//            "WAEI-121.DIC"
        )
        val dir = dictionariesDir(dictionaries)

        val gson = GsonBuilder().setPrettyPrinting().create()
        dictionaries.forEach { name ->
            val path = File(dir, name).absolutePath
            val (dice, dicNum, index) = openDictionary(path)
            try {
                index.SetSearchMax(1000)
                val dumpEntries = ArrayList<DiceIndexDumpEntry>()

                fun collectEntries(): List<DiceIndexDumpEntry> {
                    val entries = ArrayList<DiceIndexDumpEntry>()
                    fun addResult(result: IdicResult) {
                        val count = result.count
                        for (i in 0 until count) {
                            val index = result.getIndex(i) ?: continue
                            if (index.isBlank()) continue
                            entries.add(
                                DiceIndexDumpEntry(
                                    index = index,
                                    trans = result.getTrans(i) ?: "",
                                    phone = result.getPhone(i) ?: "",
                                    sample = result.getSample(i) ?: "",
                                    disp = result.getDisp(i) ?: "",
                                )
                            )
                        }
                    }

                    addResult(dice.getResult(dicNum))
                    while (dice.hasMoreResult(dicNum)) {
                        addResult(dice.getMoreResult(dicNum))
                    }
                    return entries
                }

                for (first in 'a'..'z') {
                    for (second in 'a'..'z') {
                        val word = "$first$second"
                        dice.search(dicNum, word)
                        dice.isMatch(dicNum)
                        val entries = collectEntries()
                        dumpEntries.addAll(entries)
                    }
                }

                val dump = DiceIndexDump(
                    version = 1,
                    generatedAt = OffsetDateTime.now().toString(),
                    dictionary = name,
                    entries = dumpEntries
                )

                val outputFile = File(outputDir, "${name}_indexdump.json")
                outputFile.writer().use { writer ->
                    gson.toJson(dump, writer)
                }
            } finally {
                closeDictionary(dice, index)
            }
        }
    }

    private fun dictionariesDir(dictionaries: List<String>): File {
        val moduleDir = File(System.getProperty("user.dir")!!)
        val fromModule = File(moduleDir, "dictionaries")
        val fromRoot = File(moduleDir.parentFile ?: moduleDir, "dictionaries")
        return when {
            dictionaries.any { File(fromModule, it).exists() } -> fromModule
            dictionaries.any { File(fromRoot, it).exists() } -> fromRoot
            else -> fromRoot
        }
    }

    private fun openDictionary(path: String): Triple<Idice, Int, Index> {
        val dice = DiceFactory.getInstance()
        val info = dice.open(path)
        requireNotNull(info) { "open failed: $path" }
        val ok = info.readIndexBlock(null)
        require(ok) { "readIndexBlock failed: $path" }
        val dicNum = (0 until dice.dicNum).firstOrNull {
            dice.getDicInfo(it).GetFilename() == path
        } ?: error("dic index not found: $path")
        return Triple(dice, dicNum, info as Index)
    }

    private fun closeDictionary(dice: Idice, index: Index) {
        dice.close(index)
    }

}

data class DiceIndexDump(
    val version: Int,
    val generatedAt: String,
    val dictionary: String,
    val entries: List<DiceIndexDumpEntry>
)

data class DiceIndexDumpEntry(
    val index: String,
    val trans: String,
    val phone: String,
    val sample: String,
    val disp: String,
)
