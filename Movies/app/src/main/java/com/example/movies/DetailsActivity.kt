package com.example.movies

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.movies.databinding.ActivityDetailsBinding

class DetailsActivity : AppCompatActivity() {

    // companion object – то, что принадлежит классу целиком, а не конкретному экрану
    companion object {
        const val EXTRA_MOVIE_ID = "movie_id"
    }

    private lateinit var binding: ActivityDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Передаём только id, а сам фильм находим в общем хранилище
        val id = intent.getIntExtra(EXTRA_MOVIE_ID, -1)
        val movie = MovieRepository.findById(id)

        if (movie == null) {
            finish() // фильма нет – закрываем экран
            return
        }

        binding.tvEmoji.text = movie.emoji
        binding.tvTitle.text = movie.title
        binding.tvInfo.text = "${movie.year} · ${movie.genre} · ★ ${movie.rating}"
        binding.tvDescription.text = movie.description

        binding.btnBack.setOnClickListener { finish() }
    }
}