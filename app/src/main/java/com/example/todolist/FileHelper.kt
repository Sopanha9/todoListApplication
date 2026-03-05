package com.example.todolist

import android.content.Context
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.io.ObjectInputStream
import java.io.ObjectOutputStream

class FileHelper {
    val FILENAME = "listinfo.dat"

    fun writeData(item: ArrayList<String>, content: Context) {
        val fos: FileOutputStream = content.openFileOutput(FILENAME, Context.MODE_PRIVATE)
        ObjectOutputStream(fos).use { output ->
            output.writeObject(item)
        }
    }

    fun readData(context: Context): ArrayList<String> {
        return try {
            val fis: FileInputStream = context.openFileInput(FILENAME)
            ObjectInputStream(fis).use { input ->
                @Suppress("UNCHECKED_CAST")
                (input.readObject() as? ArrayList<String>) ?: arrayListOf()
            }
        } catch (_: FileNotFoundException) {
            arrayListOf()
        } catch (_: IOException) {
            arrayListOf()
        } catch (_: ClassNotFoundException) {
            arrayListOf()
        }
    }
}