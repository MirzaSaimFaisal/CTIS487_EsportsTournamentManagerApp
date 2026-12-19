package com.example.ctis487_esportstournamentmanagerapp

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ctis487_esportstournamentmanagerapp.classes.Team
import com.example.ctis487_esportstournamentmanagerapp.database.AppDatabase
import com.example.ctis487_esportstournamentmanagerapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    lateinit var bindingMain : ActivityMainBinding
    private lateinit var db: AppDatabase
    lateinit var layoutManager: LinearLayoutManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bindingMain = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(bindingMain.root)

        layoutManager = LinearLayoutManager(this)
        layoutManager.orientation = LinearLayoutManager.VERTICAL

        bindingMain.recyclerMatches.layoutManager  = layoutManager
        bindingMain.recyclerTournaments.layoutManager = layoutManager

        db = AppDatabase.getDB(this)

    }


}