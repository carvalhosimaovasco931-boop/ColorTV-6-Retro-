
package pt.retrogames.colortvgame6

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import kotlin.math.abs
import kotlin.math.min
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE

        setContentView(ConsoleView(this))
    }
}

private enum class Game {
    TENNIS, VOLLEYBALL, HOCKEY
}

private enum class Mode {
    SINGLES, DOUBLES
}

private class CtG6Engine {
    var game = Game.TENNIS
    var mode = Mode.SINGLES
    var running = false

    var leftScore = 0
    var rightScore = 0

    var leftY = .5f
    var rightY = .5f
    var leftY2 = .5f
    var rightY2 = .5f

    var ballX = .5f
    var ballY = .5f
    var vx = .43f
    var vy = .17f

    fun select(g: Game = game, m: Mode = mode) {
        game = g
        mode = m

        leftScore = 0
        rightScore = 0

        leftY = .5f
        rightY = .5f
        leftY2 = .5f
        rightY2 = .5f

        running = false
        serve()
    }

    fun toggle() {
        running = !running
    }

    private fun serve(
        dir: Float = if (Random.nextBoolean()) 1f else -1f
    ) {
        ballX = .5f
        ballY = .5f

        vx = dir * (.40f + Random.nextFloat() * .08f)
        vy = (Random.nextFloat() - .5f) * .32f
    }

    fun setPaddle(player: Int, y: Float) {
        val v = y.coerceIn(.08f, .92f)

        when (player) {
            0 -> leftY = v
            1 -> rightY = v
            2 -> leftY2 = v
            3 -> rightY2 = v
        }
    }

    fun tick(raw: Float) {
        if (!running) return

        val dt = raw.coerceIn(0f, .035f)

        ballX += vx * dt
        ballY += vy * dt

        if (ballY < .035f) {
            ballY = .035f
            vy = abs(vy)
        }

        if (ballY > .965f) {
            ballY = .965f
            vy = -abs(vy)
        }

        if (game == Game.VOLLEYBALL &&
            abs(ballX - .5f) < .012f
        ) {
            ballX = if (vx > 0) .515f else .485f
            vx = -vx * .88f
            vy += (Random.nextFloat() - .5f) * .16f
        }

        val goalHalf =
            if (game == Game.HOCKEY) .19f else .49f

        val batHalf = .105f

        if (ballX < .085f && vx < 0f) {
            val hit =
                abs(ballY - leftY) < batHalf ||
                (mode == Mode.DOUBLES &&
                    abs(ballY - leftY2) < batHalf)

            if (hit) {
                ballX = .085f
                vx = abs(vx) * 1.025f

                val py =
                    if (abs(ballY - leftY) <
                        abs(ballY - leftY2)
                    ) leftY else leftY2

                vy += (ballY - py) * .65f

            } else if (
                game == Game.HOCKEY &&
                abs(ballY - .5f) > goalHalf
            ) {
                ballX = .09f
                vx = abs(vx)
            } else {
                rightScore++
                serve(1f)
            }
        }

        if (ballX > .915f && vx > 0f) {
            val hit =
                abs(ballY - rightY) < batHalf ||
                (mode == Mode.DOUBLES &&
                    abs(ballY - rightY2) < batHalf)

            if (hit) {
                ballX = .915f
                vx = -abs(vx) * 1.025f

                val py =
                    if (abs(ballY - rightY) <
                        abs(ballY - rightY2)
                    ) rightY else rightY2

                vy += (ballY - py) * .65f

            } else if (
                game == Game.HOCKEY &&
                abs(ballY - .5f) > goalHalf
            ) {
                ballX = .91f
                vx = -abs(vx)
            } else {
                leftScore++
                serve(-1f)
            }
        }

        vy = vy.coerceIn(-.85f, .85f)
    }
}

private class ConsoleView(context: Context) : View(context) {

    private val emu = CtG6Engine()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    private val body = Color.rgb(215, 119, 43)
    private val screen = Color.rgb(204, 218, 164)
    private val ink = Color.rgb(38, 57, 42)
    private val cream = Color.rgb(246, 224, 179)

    private var last = 0L
    private var dragging = mutableMapOf<Int, Int>()
    private var intro = true

    override fun onDraw(c: Canvas) {
        super.onDraw(c)

        val s = min(width / 960f, height / 540f)
        val ox = (width - 960f * s) / 2f
        val oy = (height - 540f * s) / 2f

        c.save()
        c.translate(ox, oy)
        c.scale(s, s)

        c.drawColor(Color.rgb(20, 27, 23))

        p.color = body
        c.drawRoundRect(
            RectF(18f, 15f, 942f, 525f),
            30f, 30f, p
        )

        p.color = Color.rgb(47, 51, 40)
        c.drawRoundRect(
            RectF(48f, 42f, 912f, 498f),
            17f, 17f, p
        )

        label(c, "NINTENDO", 75f, 75f, 17f, cream, true)

        label(
            c, "COLOR TV-GAME 6",
            480f, 76f, 25f, cream, true,
            Paint.Align.CENTER
        )

        label(
            c, "CTG-6", 886f, 75f,
            14f, cream, true, Paint.Align.RIGHT
        )

        button(
            c, RectF(75f, 91f, 330f, 130f),
            "TENNIS", emu.game == Game.TENNIS
        )

        button(
            c, RectF(352f, 91f, 608f, 130f),
            "VOLLEYBALL", emu.game == Game.VOLLEYBALL
        )

        button(
            c, RectF(630f, 91f, 885f, 130f),
            "HOCKEY", emu.game == Game.HOCKEY
        )

        button(
            c, RectF(260f, 140f, 465f, 174f),
            "SINGLES", emu.mode == Mode.SINGLES
        )

        button(
            c, RectF(495f, 140f, 700f, 174f),
            "DOUBLES", emu.mode == Mode.DOUBLES
        )

        p.color = screen
        c.drawRoundRect(
            RectF(75f, 188f, 885f, 414f),
            8f, 8f, p
        )

        p.color = ink
        p.strokeWidth = 2f

        if (emu.game == Game.VOLLEYBALL) {
            c.drawRect(474f, 196f, 486f, 406f, p)

        } else if (emu.game == Game.TENNIS) {
            for (y in 198..404 step 18) {
                c.drawRect(
                    478f, y.toFloat(),
                    482f, y + 9f, p
                )
            }

        } else {
            c.drawRect(75f, 260f, 93f, 342f, p)
            c.drawRect(867f, 260f, 885f, 342f, p)
        }

        label(
            c, emu.leftScore.toString(),
            395f, 225f, 28f, ink, true,
            Paint.Align.CENTER
        )

        label(
            c, emu.rightScore.toString(),
            565f, 225f, 28f, ink, true,
            Paint.Align.CENTER
        )

        paddle(c, 105f, emu.leftY)
        paddle(c, 855f, emu.rightY)

        if (emu.mode == Mode.DOUBLES) {
            paddle(c, 132f, emu.leftY2)
            paddle(c, 828f, emu.rightY2)
        }

        c.drawCircle(
            480f + (emu.ballX - .5f) * 770f,
            301f + (emu.ballY - .5f) * 194f,
            6f, p
        )

        p.color = Color.argb(24, 20, 35, 22)

        for (y in 190..412 step 4) {
            c.drawRect(
                76f, y.toFloat(),
                884f, y + 1f, p
            )
        }

        if (!emu.running) {
            p.color = Color.argb(185, 20, 31, 23)

            c.drawRoundRect(
                RectF(275f, 255f, 685f, 355f),
                12f, 12f, p
            )

            label(
                c,
                if (intro) "EMULADOR CTG-6" else "PAUSA",
                480f, 292f, 22f, cream, true,
                Paint.Align.CENTER
            )

            label(
                c, "TOQUE NA AREA DE JOGO",
                480f, 326f, 13f, cream, true,
                Paint.Align.CENTER
            )
        }

        button(
            c, RectF(75f, 430f, 462f, 480f),
            "CONTROLO ESQ.  ▲ / ▼", false
        )

        button(
            c, RectF(498f, 430f, 885f, 480f),
            "CONTROLO DIR.  ▲ / ▼", false
        )

        label(
            c,
            "ARRASTE NA BARRA PARA POSICIONAR AS RAQUETES",
            480f, 500f, 11f, cream, false,
            Paint.Align.CENTER
        )

        c.restore()

        val now = System.nanoTime()

        if (last != 0L) {
            emu.tick((now - last) / 1_000_000_000f)
        }

        last = now
        postInvalidateOnAnimation()
    }

    private fun paddle(c: Canvas, x: Float, y: Float) {
        val py = 301f + (y - .5f) * 194f

        p.color = ink

        c.drawRoundRect(
            RectF(x - 5f, py - 24f, x + 5f, py + 24f),
            3f, 3f, p
        )
    }

    private fun button(
        c: Canvas,
        r: RectF,
        t: String,
        active: Boolean
    ) {
        p.color =
            if (active) cream else Color.rgb(76, 83, 65)

        c.drawRoundRect(r, 8f, 8f, p)

        label(
            c, t,
            r.centerX(), r.centerY() + 5f,
            14f,
            if (active) ink else cream,
            true, Paint.Align.CENTER
        )
    }

    private fun label(
        c: Canvas,
        t: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        bold: Boolean,
        align: Paint.Align = Paint.Align.LEFT
    ) {
        p.color = color
        p.textSize = size
        p.textAlign = align

        p.typeface = android.graphics.Typeface.create(
            "monospace",
            if (bold) 1 else 0
        )

        p.style = Paint.Style.FILL
        c.drawText(t, x, y, p)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val s = min(width / 960f, height / 540f)

        val ox = (width - 960f * s) / 2f
        val oy = (height - 540f * s) / 2f

        fun gx(x: Float) = (x - ox) / s
        fun gy(y: Float) = (y - oy) / s

        when (e.actionMasked) {

            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_POINTER_DOWN -> {

                val i = e.actionIndex
                val x = gx(e.getX(i))
                val y = gy(e.getY(i))

                when {
                    y in 90f..135f -> {
                        emu.select(
                            when {
                                x < 340f -> Game.TENNIS
                                x < 620f -> Game.VOLLEYBALL
                                else -> Game.HOCKEY
                            },
                            emu.mode
                        )

                        intro = false
                    }

                    y in 138f..180f -> {
                        emu.select(
                            emu.game,
                            if (x < 480f)
                                Mode.SINGLES
                            else
                                Mode.DOUBLES
                        )

                        intro = false
                    }

                    y in 188f..414f -> {
                        emu.toggle()
                        intro = false
                    }

                    y > 425f -> {
                        val player =
                            if (x < 480f) 0 else 1

                        dragging[e.getPointerId(i)] = player

                        setPaddle(player, gy(e.getY(i)))
                    }
                }

                invalidate()
            }

            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until e.pointerCount) {
                    val player =
                        dragging[e.getPointerId(i)]

                    if (player != null) {
                        setPaddle(player, gy(e.getY(i)))
                    }
                }
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_POINTER_UP,
            MotionEvent.ACTION_CANCEL -> {
                dragging.remove(
                    e.getPointerId(e.actionIndex)
                )
            }
        }

        return true
    }

    private fun setPaddle(player: Int, y: Float) {
        val v = ((y - 430f) / 50f).coerceIn(.08f, .92f)

        if (player == 0) {
            emu.setPaddle(0, v)
        } else {
            emu.setPaddle(1, v)
        }
    }
}
