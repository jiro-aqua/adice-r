package jp.gr.aqua.adice.model

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.FileSystem
import okio.IOException
import okio.Path
import okio.buffer
import okio.source
import java.io.InputStream
import java.util.Locale
import java.util.zip.ZipInputStream

class DownloadRepository {
    private val fileSystem = FileSystem.SYSTEM

    private val STORAGE: Path by lazy { ContextModel.filesDir }

    private fun getName(path: String): String {
        val patharr = path.split("/".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        return patharr[patharr.size - 1]
    }

    suspend fun downloadDicfile(url: String): String? {
        return withContext(Dispatchers.IO){
            val client = OkHttpClient()
            val request = Request.Builder()
                    .url(url)
                    .build()

            client.newCall(request).execute().use { response ->
                val body = response.body.byteStream()

                if (url.endsWith(".dic")) {
                    val dst = STORAGE / getName(url)
                    body.use { input ->
                        fileSystem.sink(dst).buffer().use { sink ->
                            sink.writeAll(input.source())
                        }
                    }
                    dst.toString()
                } else if (url.endsWith(".zip")) {
                    extractZip(body)
                }else{
                    null
                }
            }
        }
    }

    private fun extractZip(inst: InputStream): String? {
        var ret: String? = null
        val zis: ZipInputStream
        try {
            zis = ZipInputStream(inst)
            while (ret == null ) {
                val ze = zis.nextEntry?:break
                val name = ze.name
                if (name.lowercase(locale = Locale.US).endsWith(".dic")) {
                    val nf = STORAGE / getName(name)
                    fileSystem.sink(nf).buffer().use { sink ->
                        sink.writeAll(zis.source())
                    }
                    ret = nf.toString()
                }
                zis.closeEntry()
            }
            zis.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return ret
    }
}
