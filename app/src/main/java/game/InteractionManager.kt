
package game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

//msnages inetractive objects and their states
class InteractionManager {

    //register objects and their actions
    private val objects = mutableMapOf<String, GameAction>()

    // State of each inetractive object
    var interactionStates by mutableStateOf(
        emptyMap<String, InteractionState>()
    )
        private set

    var hoveredObjectId by mutableStateOf<String?>(null)
        private set

    var selectedObjectId by mutableStateOf<String?>(null)
        private set


    // register an object
    fun registerObject(
        objectId: String,
        action: GameAction
    ) {
        objects[objectId] = action

        interactionStates = interactionStates +
                (objectId to InteractionState.HIDDEN)
    }


    // makes object available
    fun makeAvailable(objectId: String) {
        if (!objects.containsKey(objectId))
            return

        interactionStates = interactionStates + (objectId to InteractionState.AVAILABLE)
    }


    // Hide an object
    fun hideObject(objectId: String) {

        if (!objects.containsKey(objectId)) return

        if (hoveredObjectId == objectId) {
            hoveredObjectId = null
        }

        if (selectedObjectId == objectId) {
            selectedObjectId = null
        }

        interactionStates = interactionStates + (objectId to InteractionState.HIDDEN)
    }


    //update to object being hovered over
    fun updateHoveredObject(objectId: String?) {

        // Restore the previous hovered object
        hoveredObjectId?.let { previous ->

            if (
                interactionStates[previous] == InteractionState.HOVERED
            ) {
                interactionStates = interactionStates +
                        (previous to InteractionState.AVAILABLE)
            }
        }

        hoveredObjectId = null

        // Check the new object
        if (objectId == null) return

        if (
            interactionStates[objectId] == InteractionState.AVAILABLE
        ) {

            hoveredObjectId = objectId
            interactionStates = interactionStates + (objectId to InteractionState.HOVERED)
        }
    }


    //this is called when a blink is detected
    fun onBlink(): GameAction? {
        val objectId = hoveredObjectId ?: return null

        if (
            interactionStates[objectId] !=
            InteractionState.HOVERED
        ) {
            return null
        }

        selectedObjectId = objectId

        interactionStates = interactionStates +
                (objectId to InteractionState.SELECTED)

        hoveredObjectId = null

        return objects[objectId]
    }


    // return an object to its available state
    fun finishSelection(objectId: String) {
        if (selectedObjectId != objectId)
            return

        interactionStates = interactionStates + (objectId to InteractionState.AVAILABLE)
        selectedObjectId = null
    }


    // Gets the current state of an object
    fun getState(objectId: String): InteractionState {
        return interactionStates[objectId] ?: InteractionState.HIDDEN
    }

    // clear interactions
    fun clear() {
        objects.clear()
        interactionStates = emptyMap()

        hoveredObjectId = null
        selectedObjectId = null
    }
}
