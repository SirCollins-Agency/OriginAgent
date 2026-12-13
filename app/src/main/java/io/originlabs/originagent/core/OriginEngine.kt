package io.originlabs.originagent.core

/**
 * The Ring 1 interaction shell.
 *
 * This is a deterministic, on-device responder: it needs no keys, no network and
 * no model download, so Guest Mode is useful from the first launch. The
 * `ModelHub` contract will let a local or cloud model replace [respond] without
 * changing the UI. Nothing here pretends to be a generative model.
 */
object OriginEngine {

    fun respond(input: String, memories: List<Memory>, spaces: List<Space>): String {
        val text = input.trim()
        val lower = text.lowercase()

        if (text.isEmpty()) return "I'm here. What would you like to work on?"

        return when {
            lower == "help" || lower.contains("what can you do") -> help()
            lower.startsWith("remember ") -> remember(text.removePrefix("remember ").trim())
            lower.contains("how many memories") || lower.contains("memory count") ->
                "You have ${memories.size} ${plural(memories.size, "memory", "memories")} stored on this device."
            lower.contains("my spaces") || lower.contains("list spaces") -> spaceList(spaces)
            lower.contains("ring") -> ringStatus()
            lower.contains("hello") || lower == "hi" || lower == "hey" ->
                "Hello. I'm Origin, running locally on your device. Ask for `help` to see what works in this build."
            lower.startsWith("who are you") || lower.contains("what are you") ->
                "I'm Origin Agent: a local-first personal agent. This build runs the Ring 0 foundation and the Ring 1 interaction shell; cloud models and automation come later."
            lower.startsWith("note ") || lower.startsWith("remember:") ->
                "I can keep that. Say `remember <text>` and it is stored locally; find it in the Library."
            else -> {
                val context = when {
                    memories.isEmpty() && spaces.isEmpty() -> "I don't have any saved memory or Spaces yet."
                    memories.isEmpty() -> "I have ${spaces.size} ${plural(spaces.size, "Space", "Spaces")} but no saved memory yet."
                    else -> "I'm holding ${memories.size} ${plural(memories.size, "memory", "memories")} and ${spaces.size} ${plural(spaces.size, "Space", "Spaces")} locally."
                }
                "I hear you: \"$text\". $context This build answers deterministically on-device; a model adapter will make this generative without changing your data. Try `help`, `remember <text>`, `my spaces`, or `ring`."
            }
        }
    }

    fun welcome(): String =
        "Welcome to Origin Agent. This build is local-first: your conversation, memories and Spaces stay on this device. " +
            "Guest Mode needs no account. Sign in from Settings for membership identity. Type `help` to see what works."

    private fun help(): String = buildString {
        appendLine("Local capabilities in this build:")
        appendLine("• Chat with a deterministic on-device responder")
        appendLine("• `remember <text>` — stores a memory on this device")
        appendLine("• `my spaces` — list your Spaces")
        appendLine("• `ring` — show ring progress")
        appendLine("• Agent, Spaces and Library — keep, group and search local context")
        append("Cloud models, planning and automation arrive in later rings.")
    }

    private fun remember(text: String): String =
        if (text.isBlank()) {
            "Give me something to remember, like `remember the launch date is Friday`."
        } else {
            "Say `remember <text>` and I will store it locally. You can find it in the Library."
        }

    private fun spaceList(spaces: List<Space>): String =
        if (spaces.isEmpty()) {
            "You have no Spaces yet. Create one on the Spaces screen to group context by project or area."
        } else {
            "Your Spaces: " + spaces.joinToString { it.name } + "."
        }

    private fun ringStatus(): String =
        "Ring 0 (trust, contracts, identity, data, recovery) is in place as a local-first baseline. " +
            "Ring 1 now has the interaction shell, Memory and Spaces. Planning, skills, MCP/UTCP and automation are Ring 2 and are not implemented yet."

    private fun plural(count: Int, one: String, many: String): String = if (count == 1) one else many
}
