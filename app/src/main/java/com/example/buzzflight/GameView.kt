package com.example.buzzflight

import android.content.Context
import android.graphics.*
import android.media.SoundPool
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var level = "medium"
    private var gameStarted = false
    private var gameOver = false
    private var isPaused = false

    private var score = 0
    private var highScore = 0

    // Load your actual images
    private val background = BitmapFactory.decodeResource(resources, R.drawable.background)
    private val ground = BitmapFactory.decodeResource(resources, R.drawable.ground)
    private val beeFrames = arrayOf(
        BitmapFactory.decodeResource(resources, R.drawable.bee1),
        BitmapFactory.decodeResource(resources, R.drawable.bee2),
        BitmapFactory.decodeResource(resources, R.drawable.bee3),
        BitmapFactory.decodeResource(resources, R.drawable.bee4),
        BitmapFactory.decodeResource(resources, R.drawable.bee5),
        BitmapFactory.decodeResource(resources, R.drawable.bee6),
        BitmapFactory.decodeResource(resources, R.drawable.bee7),
        BitmapFactory.decodeResource(resources, R.drawable.bee8)
    )
    private val pipeTop = BitmapFactory.decodeResource(resources, R.drawable.pipe_top)
    private val pipeBottom = BitmapFactory.decodeResource(resources, R.drawable.pipe_bottom)

    // Scrolling variables
    private var backgroundX1 = 0f
    private var backgroundX2 = 0f
    private var groundX1 = 0f
    private var groundX2 = 0f
    private val backgroundSpeed = 1f // Slower for parallax effect
    private val groundSpeed = 3f // Faster to match game speed

    // Scaled bitmaps for better performance
    private var scaledBackground1: Bitmap? = null
    private var scaledBackground2: Bitmap? = null
    private var scaledGround1: Bitmap? = null
    private var scaledGround2: Bitmap? = null

    // Bee animation
    private var beeFrameIndex = 0
    private var lastFrameTime = System.currentTimeMillis()
    private val frameInterval = 150L // Animation speed

    // Simple game elements - kid-friendly physics
    private var beeY = 500f
    private var beeVelocity = 0f
    private val beeX = 200f
    private val gravity = 0.4f // Reduced from 0.8f - much gentler fall
    private val jumpStrength = -8f // Reduced from -12f - gentler jumps

    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 45f // Reduced from 60f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
        typeface = Typeface.DEFAULT_BOLD
    }

    // Sound system
    private val soundPool: SoundPool?
    private val soundPoint: Int
    private val soundHit: Int
    private var backgroundMusic: MediaPlayer? = null

    init {
        // Load high score from SharedPreferences
        loadHighScore()

        // Initialize sound system
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = try {
            SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build()
        } catch (e: Exception) {
            Log.w("BuzzFlight", "Could not initialize SoundPool: ${e.message}")
            null
        }

        // Load sound effects
        soundPoint = try {
            soundPool?.load(context, R.raw.point, 1) ?: -1
        } catch (e: Exception) {
            Log.w("BuzzFlight", "Could not load point sound - make sure point.wav is in res/raw/")
            -1
        }

        soundHit = try {
            soundPool?.load(context, R.raw.hit, 1) ?: -1
        } catch (e: Exception) {
            Log.w("BuzzFlight", "Could not load hit sound - make sure hit.wav is in res/raw/")
            -1
        }

        // Initialize background music
        try {
            backgroundMusic = MediaPlayer.create(context, R.raw.background_music)
            backgroundMusic?.isLooping = true
            backgroundMusic?.setVolume(0.3f, 0.3f) // Quieter background music
        } catch (e: Exception) {
            Log.w("BuzzFlight", "Could not load background music - make sure background_music.mp3 is in res/raw/")
        }
    }

    // Simple pipes list
    private val pipes = mutableListOf<SimplePipe>()
    private var lastPipeSpawn = 0L
    private var pipeSpawnInterval = 2500L // Default spawn interval

    // Game difficulty settings - kid-friendly values
    private var gapSize = 400f
    private var pipeSpeed = 2.5f
    private var minPipeDistance = 800f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // Initialize scrolling backgrounds when we know the screen size
        initScrollingBackgrounds()
    }

    private fun initScrollingBackgrounds() {
        if (width > 0 && height > 0) {
            // Create two copies of scaled background for seamless scrolling
            scaledBackground1 = Bitmap.createScaledBitmap(background, width, height, false)
            scaledBackground2 = Bitmap.createScaledBitmap(background, width, height, false)

            // Create two copies of scaled ground for seamless scrolling
            scaledGround1 = Bitmap.createScaledBitmap(ground, width, ground.height, false)
            scaledGround2 = Bitmap.createScaledBitmap(ground, width, ground.height, false)

            // Position the second images to the right of the first ones
            backgroundX1 = 0f
            backgroundX2 = width.toFloat()
            groundX1 = 0f
            groundX2 = width.toFloat()
        }
    }

    private fun updateScrolling() {
        if (gameStarted && !gameOver && !isPaused) {
            // Update background positions (slower for parallax effect)
            backgroundX1 -= backgroundSpeed
            backgroundX2 -= backgroundSpeed

            // Reset background positions when they go off screen
            if (backgroundX1 <= -width) {
                backgroundX1 = backgroundX2 + width
            }
            if (backgroundX2 <= -width) {
                backgroundX2 = backgroundX1 + width
            }

            // Update ground positions (faster to match game speed)
            groundX1 -= groundSpeed
            groundX2 -= groundSpeed

            // Reset ground positions when they go off screen
            if (groundX1 <= -width) {
                groundX1 = groundX2 + width
            }
            if (groundX2 <= -width) {
                groundX2 = groundX1 + width
            }
        }
    }

    private fun loadHighScore() {
        val prefs = context.getSharedPreferences("game_prefs", Context.MODE_PRIVATE)
        highScore = prefs.getInt("highscore", 0)
    }

    private fun saveHighScore() {
        if (score > highScore) {
            highScore = score
            val prefs = context.getSharedPreferences("game_prefs", Context.MODE_PRIVATE)
            prefs.edit().putInt("highscore", highScore).apply()
            Log.d("BuzzFlight", "New high score saved: $highScore")
        }
    }

    fun setLevel(lvl: String) {
        level = lvl
        // Kid-friendly difficulty progression
        when(lvl) {
            "easy" -> {
                pipeSpawnInterval = 5000L // 5 seconds between pipes
                gapSize = 450f // Very large gap
                pipeSpeed = 2f // Very slow
                minPipeDistance = 900f // Lots of horizontal space
            }
            "medium" -> {
                pipeSpawnInterval = 4000L // 4 seconds between pipes
                gapSize = 400f // Large gap
                pipeSpeed = 2.5f // Slow
                minPipeDistance = 800f // Good horizontal space
            }
            "hard" -> {
                pipeSpawnInterval = 3500L // 3.5 seconds between pipes
                gapSize = 350f // Still generous gap
                pipeSpeed = 3f // Moderate speed
                minPipeDistance = 700f // Decent horizontal space
            }
            else -> {
                pipeSpawnInterval = 4000L
                gapSize = 400f
                pipeSpeed = 2.5f
                minPipeDistance = 800f
            }
        }
    }

    fun pauseGame() {
        // Only allow pausing if game is running and not over
        if (gameStarted && !gameOver) {
            isPaused = true
            backgroundMusic?.pause()
            invalidate()
        }
    }

    fun resumeGame() {
        // Only allow resuming if game is paused
        if (isPaused && gameStarted && !gameOver) {
            isPaused = false
            backgroundMusic?.start()
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        // Update scrolling positions
        updateScrolling()

        // Draw scrolling background
        scaledBackground1?.let { canvas.drawBitmap(it, backgroundX1, 0f, null) }
        scaledBackground2?.let { canvas.drawBitmap(it, backgroundX2, 0f, null) }

        if (isPaused) {
            textPaint.color = Color.YELLOW
            canvas.drawText("GAME PAUSED", width / 2f, height / 2f + 200f, textPaint)
            return
        }

        val currentTime = System.currentTimeMillis()

        if (gameStarted && !gameOver) {
            // Update bee physics
            beeVelocity += gravity
            beeY += beeVelocity

            // Keep bee on screen
            if (beeY < 0) beeY = 0f
            if (beeY > height - ground.height - beeFrames[0].height) { // Ground collision with actual ground height
                gameOver = true
                backgroundMusic?.pause() // Stop music on game over
                playSound(soundHit) // Play hit sound on ground collision
                saveHighScore() // Save high score when game ends
            }

            // Spawn pipes with much better spacing
            if (currentTime - lastPipeSpawn > pipeSpawnInterval) {
                // Only spawn if there's enough distance from the last pipe
                val canSpawn = pipes.isEmpty() || pipes.last().x < width - minPipeDistance
                if (canSpawn) {
                    pipes.add(SimplePipe(width.toFloat(), height))
                    lastPipeSpawn = currentTime
                }
            }

            // Update and draw pipes
            val iterator = pipes.iterator()
            while (iterator.hasNext()) {
                val pipe = iterator.next()
                pipe.update()

                // Check collision with actual bee dimensions
                if (pipe.collidesWith(beeX, beeY, beeFrames[0].width.toFloat(), beeFrames[0].height.toFloat())) {
                    gameOver = true
                    backgroundMusic?.pause() // Stop music on pipe collision
                    playSound(soundHit) // Play hit sound on pipe collision
                    saveHighScore() // Save high score when game ends
                }

                // Remove off-screen pipes and score
                if (pipe.x < -pipeTop.width) {
                    iterator.remove()
                    score++
                    playSound(soundPoint) // Play point sound when scoring
                }
            }
        }

        // Animate bee wings
        if (currentTime - lastFrameTime > frameInterval) {
            beeFrameIndex = (beeFrameIndex + 1) % beeFrames.size
            lastFrameTime = currentTime
        }

        // Draw pipes
        for (pipe in pipes) {
            pipe.draw(canvas)
        }

        // Draw scrolling ground
        val groundY = height - ground.height.toFloat()
        scaledGround1?.let { canvas.drawBitmap(it, groundX1, groundY, null) }
        scaledGround2?.let { canvas.drawBitmap(it, groundX2, groundY, null) }

        // Draw bee with current animation frame - ONLY if game is not over
        if (!gameOver) {
            canvas.drawBitmap(beeFrames[beeFrameIndex], beeX, beeY, null)
        }

        // Draw score - make it more visible with reduced size
        textPaint.color = Color.WHITE
        textPaint.textSize = 55f // Reduced from 70f
        textPaint.setShadowLayer(4f, 2f, 2f, Color.BLACK) // Add shadow for better visibility
        canvas.drawText("Score: $score", width / 2f, 100f, textPaint)

        // Draw high score indicator if current score is close to or beating high score
        if (score >= highScore - 2 && highScore > 0) {
            textPaint.color = if (score > highScore) Color.YELLOW else Color.CYAN
            textPaint.textSize = 40f // Reduced from 50f
            canvas.drawText("High: $highScore", width / 2f, 150f, textPaint)
        }

        textPaint.clearShadowLayer() // Clear shadow for other text

        // Draw game state messages with better visibility
        textPaint.textSize = 60f
        if (gameOver) {
            textPaint.color = Color.RED
            canvas.drawText("GAME OVER!", width / 2f, height / 2f - 80f, textPaint)

            // Show high score achievement
            if (score > 0) {
                textPaint.color = if (score > highScore) Color.YELLOW else Color.WHITE
                textPaint.textSize = 40f
                val message = if (score >= highScore) "NEW HIGH SCORE: $score!" else "Score: $score (Best: $highScore)"
                canvas.drawText(message, width / 2f, height / 2f - 20f, textPaint)
            }

            textPaint.color = Color.BLUE
            textPaint.textSize = 50f
            canvas.drawText("Tap to Restart", width / 2f, height / 2f + 40f, textPaint)
        } else if (!gameStarted) {
            // Enhanced visibility for start screen text
            textPaint.color = Color.WHITE
            textPaint.setShadowLayer(6f, 3f, 3f, Color.BLACK) // Add stronger shadow
            textPaint.textSize = 60f
            canvas.drawText("TAP TO START", width / 2f, height / 2f - 40f, textPaint)

            textPaint.color = Color.CYAN
            textPaint.textSize = 45f
            canvas.drawText("Level: $level", width / 2f, height / 2f + 20f, textPaint)

            if (highScore > 0) {
                textPaint.textSize = 40f
                textPaint.color = Color.YELLOW
                canvas.drawText("Best Score: $highScore", width / 2f, height / 2f + 70f, textPaint)
            }

            textPaint.clearShadowLayer() // Clear shadow
        }

        // Continue animation
        if (!isPaused) {
            invalidate()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (!gameStarted || gameOver) {
                // Start/restart game
                gameStarted = true
                gameOver = false
                isPaused = false // Reset pause state
                beeY = height / 2f
                beeVelocity = 0f
                pipes.clear()
                score = 0
                lastPipeSpawn = System.currentTimeMillis()

                // Reset scrolling positions
                backgroundX1 = 0f
                backgroundX2 = width.toFloat()
                groundX1 = 0f
                groundX2 = width.toFloat()

                // Reload high score in case it was updated elsewhere
                loadHighScore()

                // Start background music
                try {
                    backgroundMusic?.start()
                } catch (e: Exception) {
                    Log.w("BuzzFlight", "Could not start background music: ${e.message}")
                }
            } else if (!isPaused) {
                // Jump - only if game is running and not paused
                beeVelocity = jumpStrength
            }
            return true
        }
        return super.onTouchEvent(event)
    }

    private fun playSound(soundId: Int) {
        if (soundPool != null && soundId != -1) {
            try {
                soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
            } catch (e: Exception) {
                Log.w("BuzzFlight", "Could not play sound: ${e.message}")
            }
        }
    }

    // Simple pipe class using actual pipe images - kid-friendly version
    inner class SimplePipe(var x: Float, screenHeight: Int) {
        private val currentGapSize = gapSize
        private val currentSpeed = pipeSpeed
        // More generous vertical positioning for kids
        private val safeZone = 250 // Safe zone from top and bottom
        private val gapY = (safeZone..screenHeight - ground.height - currentGapSize.toInt() - safeZone).random().toFloat()

        fun update() {
            x -= currentSpeed
        }

        fun draw(canvas: Canvas) {
            // Draw top pipe image
            canvas.drawBitmap(pipeTop, x, gapY - pipeTop.height, null)
            // Draw bottom pipe image
            canvas.drawBitmap(pipeBottom, x, gapY + currentGapSize, null)
        }

        fun collidesWith(beeX: Float, beeY: Float, beeWidth: Float, beeHeight: Float): Boolean {
            val beeRight = beeX + beeWidth
            val beeBottom = beeY + beeHeight
            val pipeRight = x + pipeTop.width

            // More forgiving collision detection for kids
            val collisionBuffer = 5f // Small buffer to make collisions less harsh
            val horizontalOverlap = (beeRight - collisionBuffer) > x && (beeX + collisionBuffer) < pipeRight
            val inPipeArea = (beeY + collisionBuffer) < gapY || (beeBottom - collisionBuffer) > gapY + currentGapSize

            return horizontalOverlap && inPipeArea
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        soundPool?.release()
        backgroundMusic?.release()

        // Clean up scaled bitmaps to prevent memory leaks
        scaledBackground1?.recycle()
        scaledBackground2?.recycle()
        scaledGround1?.recycle()
        scaledGround2?.recycle()
    }
}