package com.example.cleanupfinder

import android.content.Context
import android.content.pm.PackageManager
import android.os.Environment
import java.io.File

data class Leftover(
    val path: String,
    val type: String,
    val sizeBytes: Long
)

object Scanner {

    fun findEmptyDirs(root: File, maxDepth: Int = 8): List<Leftover> {
        val result = ArrayList<Leftover>()
        fun walk(dir: File, depth: Int) {
            if (depth > maxDepth) return
            val children = dir.listFiles() ?: return
            if (children.isEmpty()) {
                result.add(Leftover(dir.absolutePath, "پوشه خالی", 0L))
                return
            }
            children.filter { it.isDirectory }.forEach { walk(it, depth + 1) }
        }
        walk(root, 0)
        return result
    }

    fun findAppLeftovers(context: Context): List<Leftover> {
        val pm = context.packageManager
        val installed = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .map { it.packageName }
            .toHashSet()

        val result = ArrayList<Leftover>()
        val base = Environment.getExternalStorageDirectory()

        listOf("Android/data", "Android/obb").forEach { sub ->
            File(base, sub).listFiles()?.forEach { dir ->
                if (dir.isDirectory && dir.name !in installed) {
                    result.add(Leftover(dir.absolutePath, "باقی‌مانده $sub", dirSize(dir)))
                }
            }
        }
        return result
    }

    fun dirSize(dir: File): Long {
        var total = 0L
        dir.walkTopDown().forEach { if (it.isFile) total += it.length() }
        return total
    }
}
