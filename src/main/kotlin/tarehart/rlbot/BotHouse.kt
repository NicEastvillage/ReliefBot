package tarehart.rlbot

import rlbot.commons.agents.BotManager
import rlbot.commons.protocol.RLBotInterface
import tarehart.rlbot.bots.BaseBot
import tarehart.rlbot.ui.DisplayFlags
import tarehart.rlbot.ui.ScreenResolution
import java.awt.BorderLayout
import java.awt.Component.CENTER_ALIGNMENT
import java.awt.Font
import java.awt.Toolkit
import java.awt.event.ActionListener
import javax.swing.*
import javax.swing.border.EmptyBorder


object BotHouse {

    private val bots: MutableMap<Int, BaseBot> = mutableMapOf()
    val rlbot = RLBotInterface()
    val botManager = BotManager(rlbot, "tarehart/reliefbot", ReliefFamilyFactory)
    var debugMode = false
    var disableDriving = false

    fun init() {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
        } catch (e: Exception) {
            e.printStackTrace()
        }

        ScreenResolution.init()
        DisplayFlags.init()

        Thread { botManager.run() }.start()

        startWindow()
    }

    private fun startWindow() {
        val frame = JFrame("ReliefBot")
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE

        val panel = JPanel()
        val font = Font("Sans", Font.PLAIN, 12)
        panel.border = EmptyBorder(10, 10, 10, 20)
        val borderLayout = BorderLayout()
        panel.layout = borderLayout
        val dataPanel = JPanel()
        dataPanel.alignmentY = CENTER_ALIGNMENT
        dataPanel.layout = BoxLayout(dataPanel, BoxLayout.Y_AXIS)
        dataPanel.border = EmptyBorder(20, 10, 0, 0)

        val stayOpenLabel = JLabel("I'm the thing controlling ReliefBot, keep me open :)")
        stayOpenLabel.font = font
        stayOpenLabel.border = EmptyBorder(0, 0, 10, 0)
        dataPanel.add(stayOpenLabel)

        val botsRunning = JLabel("Bots running: ")
        botsRunning.font = font
        dataPanel.add(botsRunning)

        val debugCheckbox = JCheckBox("Draw debug lines")
        debugCheckbox.font = font
        debugCheckbox.addActionListener { debugMode = debugCheckbox.isSelected }
        dataPanel.add(debugCheckbox)

        val disableDrivingCheckbox = JCheckBox("Disable driving")
        disableDrivingCheckbox.font = font
        disableDrivingCheckbox.addActionListener { disableDriving = disableDrivingCheckbox.isSelected }
        dataPanel.add(disableDrivingCheckbox)

        panel.add(dataPanel, BorderLayout.CENTER)
        frame.add(panel)

        val url = BaseBot::class.java.classLoader.getResource("icon.png")
        val image = Toolkit.getDefaultToolkit().createImage(url)
        panel.add(JLabel(ImageIcon(image)), BorderLayout.WEST)
        frame.iconImage = image

        frame.pack()
        frame.isVisible = true

        val myListener = ActionListener {
            val botsStr: String
            botsStr = if (bots.isEmpty()) {
                "None"
            } else {
                bots.map { (index, bot) -> "${bot.name} (#$index)" }.joinToString("\n")
            }
            botsRunning.text = "Bots running: $botsStr"
        }

        Timer(1000, myListener).start()
    }

    fun registerBot(newBot: BaseBot) {
        bots.put(newBot.playerIndex, newBot)
    }

    fun unregisterBot(newBot: BaseBot) {
        bots.remove(newBot.playerIndex)
    }
}
