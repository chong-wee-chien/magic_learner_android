package com.magiclearner.utils

import com.magiclearner.data.local.database.MagicLearnerDatabase
import com.magiclearner.data.local.entities.Word
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SampleDataSeeder(private val database: MagicLearnerDatabase) {

    fun seedDatabase() {
        CoroutineScope(Dispatchers.IO).launch {
            // Check if data already exists
            val existingWords = database.wordDao().getAllCategoriesSync()
            if (existingWords.isNotEmpty()) {
                return@launch // Data already seeded
            }

            // Seed Animals
            val animals = listOf(
                Word(wordText = "Lion", category = "Animals", difficultyLevel = 1, translations = """{"zh-cn":"狮子","zh-hk":"獅子","ms":"Singa","th":"สิงโต"}"""),
                Word(wordText = "Elephant", category = "Animals", difficultyLevel = 1, translations = """{"zh-cn":"大象","zh-hk":"大象","ms":"Gajah","th":"ช้าง"}"""),
                Word(wordText = "Giraffe", category = "Animals", difficultyLevel = 2, translations = """{"zh-cn":"长颈鹿","zh-hk":"長頸鹿","ms":"Zirafah","th":"ยีราฟ"}"""),
                Word(wordText = "Monkey", category = "Animals", difficultyLevel = 1, translations = """{"zh-cn":"猴子","zh-hk":"猴子","ms":"Monyet","th":"ลิง"}"""),
                Word(wordText = "Zebra", category = "Animals", difficultyLevel = 2, translations = """{"zh-cn":"斑马","zh-hk":"斑馬","ms":"Zebra","th":"ม้าลาย"}"""),
                Word(wordText = "Tiger", category = "Animals", difficultyLevel = 1, translations = """{"zh-cn":"老虎","zh-hk":"老虎","ms":"Harimau","th":"เสือ"}"""),
                Word(wordText = "Bear", category = "Animals", difficultyLevel = 1, translations = """{"zh-cn":"熊","zh-hk":"熊","ms":"Beruang","th":"หมี"}"""),
                Word(wordText = "Rabbit", category = "Animals", difficultyLevel = 1, translations = """{"zh-cn":"兔子","zh-hk":"兔子","ms":"Arnab","th":"กระต่าย"}"""),
                Word(wordText = "Cat", category = "Animals", difficultyLevel = 1, translations = """{"zh-cn":"猫","zh-hk":"貓","ms":"Kucing","th":"แมว"}"""),
                Word(wordText = "Dog", category = "Animals", difficultyLevel = 1, translations = """{"zh-cn":"狗","zh-hk":"狗","ms":"Anjing","th":"สุนัข"}""")
            )

            // Seed Colors
            val colors = listOf(
                Word(wordText = "Red", category = "Colors", difficultyLevel = 1, translations = """{"zh-cn":"红色","zh-hk":"紅色","ms":"Merah","th":"สีแดง"}"""),
                Word(wordText = "Blue", category = "Colors", difficultyLevel = 1, translations = """{"zh-cn":"蓝色","zh-hk":"藍色","ms":"Biru","th":"สีน้ำเงิน"}"""),
                Word(wordText = "Green", category = "Colors", difficultyLevel = 1, translations = """{"zh-cn":"绿色","zh-hk":"綠色","ms":"Hijau","th":"สีเขียว"}"""),
                Word(wordText = "Yellow", category = "Colors", difficultyLevel = 1, translations = """{"zh-cn":"黄色","zh-hk":"黃色","ms":"Kuning","th":"สีเหลือง"}"""),
                Word(wordText = "Orange", category = "Colors", difficultyLevel = 1, translations = """{"zh-cn":"橙色","zh-hk":"橙色","ms":"Oren","th":"สีส้ม"}"""),
                Word(wordText = "Purple", category = "Colors", difficultyLevel = 2, translations = """{"zh-cn":"紫色","zh-hk":"紫色","ms":"Ungu","th":"สีม่วง"}"""),
                Word(wordText = "Pink", category = "Colors", difficultyLevel = 1, translations = """{"zh-cn":"粉色","zh-hk":"粉紅色","ms":"Merah jambu","th":"สีชมพู"}"""),
                Word(wordText = "Brown", category = "Colors", difficultyLevel = 2, translations = """{"zh-cn":"棕色","zh-hk":"棕色","ms":"Coklat","th":"สีน้ำตาล"}"""),
                Word(wordText = "Black", category = "Colors", difficultyLevel = 1, translations = """{"zh-cn":"黑色","zh-hk":"黑色","ms":"Hitam","th":"สีดำ"}"""),
                Word(wordText = "White", category = "Colors", difficultyLevel = 1, translations = """{"zh-cn":"白色","zh-hk":"白色","ms":"Putih","th":"สีขาว"}""")
            )

            // Seed Action Verbs
            val verbs = listOf(
                Word(wordText = "Run", category = "Action Verbs", difficultyLevel = 1, translations = """{"zh-cn":"跑","zh-hk":"跑","ms":"Lari","th":"วิ่ง"}"""),
                Word(wordText = "Jump", category = "Action Verbs", difficultyLevel = 1, translations = """{"zh-cn":"跳","zh-hk":"跳","ms":"Lompat","th":"กระโดด"}"""),
                Word(wordText = "Walk", category = "Action Verbs", difficultyLevel = 1, translations = """{"zh-cn":"走","zh-hk":"走","ms":"Jalan","th":"เดิน"}"""),
                Word(wordText = "Eat", category = "Action Verbs", difficultyLevel = 1, translations = """{"zh-cn":"吃","zh-hk":"吃","ms":"Makan","th":"กิน"}"""),
                Word(wordText = "Drink", category = "Action Verbs", difficultyLevel = 1, translations = """{"zh-cn":"喝","zh-hk":"喝","ms":"Minum","th":"ดื่ม"}"""),
                Word(wordText = "Sleep", category = "Action Verbs", difficultyLevel = 1, translations = """{"zh-cn":"睡觉","zh-hk":"睡覺","ms":"Tidur","th":"นอน"}"""),
                Word(wordText = "Sit", category = "Action Verbs", difficultyLevel = 1, translations = """{"zh-cn":"坐","zh-hk":"坐","ms":"Duduk","th":"นั่ง"}"""),
                Word(wordText = "Stand", category = "Action Verbs", difficultyLevel = 1, translations = """{"zh-cn":"站","zh-hk":"站","ms":"Berdiri","th":"ยืน"}"""),
                Word(wordText = "Swim", category = "Action Verbs", difficultyLevel = 2, translations = """{"zh-cn":"游泳","zh-hk":"游泳","ms":"Berenang","th":"ว่ายน้ำ"}"""),
                Word(wordText = "Dance", category = "Action Verbs", difficultyLevel = 2, translations = """{"zh-cn":"跳舞","zh-hk":"跳舞","ms":"Menari","th":"เต้น"}""")
            )

            // Insert all words
            database.wordDao().insertWords(animals + colors + verbs)
        }
    }
}
