package settingdust.lazyyyyy.minecraft.util.pack_resources_cache

import settingdust.lazyyyyy.util.ServiceLoaderUtil
import java.lang.reflect.Method
import java.nio.file.Files
import java.nio.file.Path

interface FileSystemPathAdapter {
    companion object : FileSystemPathAdapter {
        private val implementations by lazy {
            ServiceLoaderUtil.findServices(FileSystemPathAdapter::class.java, false)
        }

        override fun getFileSystemPath(path: Path): Path? {
            for (adapter in implementations) {
                val result = adapter.getFileSystemPath(path)
                if (result != null) {
                    return result
                }
            }
            return null
        }
    }

    fun getFileSystemPath(path: Path): Path?
}

class RegularFilePathAdapter : FileSystemPathAdapter {
    override fun getFileSystemPath(path: Path): Path? {
        if (Files.isRegularFile(path)) return path;
        return null
    }
}

class ZipFileSystemPathAdapter : FileSystemPathAdapter {
    private val ZipFileSystemClass by lazy { Class.forName("jdk.nio.zipfs.ZipFileSystem") }
    private val getZipFileMethod by lazy {
        ZipFileSystemClass.getDeclaredMethod("getZipFile").apply { isAccessible = true }
    }

    override fun getFileSystemPath(path: Path): Path? {
        if (ZipFileSystemClass.isInstance(path.fileSystem)) {
            return getZipFileMethod.invoke(path.fileSystem) as? Path
        }
        return null
    }
}

fun Path.getFileSystemPath(): Path? = FileSystemPathAdapter.getFileSystemPath(this)
