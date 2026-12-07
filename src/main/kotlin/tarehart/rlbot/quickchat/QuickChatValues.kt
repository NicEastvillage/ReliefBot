package tarehart.rlbot.quickchat

enum class QuickChatValues(val displayMsg: String) {
    I_GOT_IT("I got it!"),
    ALL_YOURS("All yours."),
    GO_FOR_IT("Go for it!"),
    NOOOO("Noooo!"),
    IN_POSITION("In position."),
    INCOMING("Incoming!"),
    DEMOING("Demoing!"),
    MY_FAULT("My fault."),
    SKILL_NOT_FOUND_404("404: Your skill not found"),
    DEALLOCATE_YOURSELF("De-Allocate Yourself"),
    NICE_BLOCK("Nice block!"),
    SIIIICK("Siiiick!"),
    SAVAGE("Savage!"),
    CALCULATED("Calculated."),
    OOPS("Oops!"),
    THAT_WAS_FUN("That's was fun!"),
    GIT_GUD("git gud"),
    WASTE_OF_CPU("Waste of CPU cycles"),
    GG("gg"),
    WHAT_A_PLAY("What play!"),
    REMATCH("Rematch!")
    ; // TODO: The rest

    companion object {
        fun fromString(s: String): QuickChatValues? {
            return QuickChatValues.entries.firstOrNull { it.displayMsg == s }
        }
    }
}