package game

// dialogue progressiona nd keeps tarck of current dialogue lines
class DialogueManager {
    var currentLineIndex: Int = 0
        private set
    var isDialogueFinished: Boolean = false
        private set
    val currentLine: StoryEvent.Dialogue?
        get() = dialogueLines.getOrNull(currentLineIndex)
    private var dialogueLines: List<StoryEvent.Dialogue> = emptyList()

    suspend fun startDialogue(lines: List<StoryEvent.Dialogue>) {
        dialogueLines = lines
        currentLineIndex = 0
        isDialogueFinished = lines.isEmpty()
    }

    suspend fun advanceDialogue() {
        if (isDialogueFinished)
            return
        currentLineIndex++

        if (currentLineIndex >= dialogueLines.size) {
            isDialogueFinished = true
        }
    }

    fun resetDialogue() {
        currentLineIndex = 0
        isDialogueFinished = false
        dialogueLines = emptyList()
    }
}