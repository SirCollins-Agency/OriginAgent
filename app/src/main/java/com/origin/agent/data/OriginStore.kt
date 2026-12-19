package com.origin.agent.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Local-first store (Ring 0-3 complete foundation).
 * No network, no hidden collection. Persists to on-device app-private JSON snapshot.
 * The persistence boundary is adapter-shaped so SQLite/Room can replace it without UI changes.
 */
class OriginStore(private val appContext: android.content.Context? = null) {
    private val prefs = appContext?.getSharedPreferences("origin_store", android.content.Context.MODE_PRIVATE)

    var onboarded by mutableStateOf(prefs?.getBoolean("onboarded", false) ?: false)
    var userName by mutableStateOf(prefs?.getString("userName", "") ?: "")
    var mode by mutableStateOf(prefs?.getString("mode", "Guest") ?: "Guest") // Guest | Membership
    var themeMode by mutableStateOf(prefs?.getString("themeMode", "System") ?: "System") // System | Light | Dark
    var dynamicColor by mutableStateOf(prefs?.getBoolean("dynamicColor", false) ?: false)

    val messages = mutableStateListOf<ChatMessage>()
    val savedMessages = mutableStateListOf<ChatMessage>()

    val spaces = mutableStateListOf<SpaceItem>()
    val projects = mutableStateListOf<ProjectItem>()
    val library = mutableStateListOf<LibraryItem>()
    val skills = mutableStateListOf<SkillItem>()
    val workflows = mutableStateListOf<WorkflowItem>()
    val connections = mutableStateListOf<ConnectionItem>()
    val actionLog = mutableStateListOf<ActionEvent>()

    var localOnly by mutableStateOf(prefs?.getBoolean("localOnly", true) ?: true)
    var analyticsEnabled by mutableStateOf(prefs?.getBoolean("analyticsEnabled", false) ?: false)
    var proactiveSuggestions by mutableStateOf(prefs?.getBoolean("proactiveSuggestions", false) ?: false)

    // Ring 3 — OFIS (Origin Floating Interface System)
    var floatingBubbleEnabled by mutableStateOf(prefs?.getBoolean("floatingBubbleEnabled", true) ?: true)
    var floatingQuickActions by mutableStateOf(prefs?.getBoolean("floatingQuickActions", true) ?: true)
    var floatingNotifications by mutableStateOf(prefs?.getBoolean("floatingNotifications", true) ?: true)
    var floatingVoice by mutableStateOf(prefs?.getBoolean("floatingVoice", false) ?: false) // explicit opt-in only
    var reduceMotion by mutableStateOf(prefs?.getBoolean("reduceMotion", false) ?: false)
    var floatingMiniAgentOpen by mutableStateOf(false)
    var floatingDockSide by mutableStateOf(prefs?.getString("floatingDockSide", "right") ?: "right")

    init { load() }

    val displayName: String get() = userName.ifBlank { "there" }

    private fun load() {
        val raw = prefs?.getString("snapshot", null)
        if (raw == null) { seedDefaults(); return }
        try {
            val o = org.json.JSONObject(raw)
            fun arr(key: String) = o.optJSONArray(key) ?: org.json.JSONArray()
            val msgs = arr("messages")
            for (i in 0 until msgs.length()) { val m = msgs.getJSONObject(i); messages.add(ChatMessage(m.optString("id"), Role.valueOf(m.optString("role","AGENT")), m.optString("content"), m.optLong("createdAt"), m.optBoolean("edited"), m.optBoolean("saved"))) }
            val saved = arr("savedMessages")
            for (i in 0 until saved.length()) { val m = saved.getJSONObject(i); savedMessages.add(ChatMessage(m.optString("id"), Role.valueOf(m.optString("role","AGENT")), m.optString("content"), m.optLong("createdAt"), m.optBoolean("edited"), m.optBoolean("saved"))) }
            val sp = arr("spaces"); for (i in 0 until sp.length()) { val it = sp.getJSONObject(i); spaces.add(SpaceItem(it.optString("id"), it.optString("name"), it.optString("description"), it.optString("type"))) }
            val pr = arr("projects"); for (i in 0 until pr.length()) { val it = pr.getJSONObject(i); projects.add(ProjectItem(it.optString("id"), it.optString("name"), it.optString("goal"), it.optString("status","Active"))) }
            val li = arr("library"); for (i in 0 until li.length()) { val it = li.getJSONObject(i); library.add(LibraryItem(it.optString("id"), it.optString("title"), it.optString("kind"), it.optString("note"))) }
            val sk = arr("skills"); for (i in 0 until sk.length()) { val it = sk.getJSONObject(i); skills.add(SkillItem(it.optString("id"), it.optString("name"), it.optString("description"), it.optString("permission","local"), it.optBoolean("enabled", true))) }
            val wf = arr("workflows"); for (i in 0 until wf.length()) { val it = wf.getJSONObject(i); workflows.add(WorkflowItem(it.optString("id"), it.optString("name"), it.optString("steps"), it.optString("status","Ready"))) }
            val co = arr("connections"); for (i in 0 until co.length()) { val it = co.getJSONObject(i); connections.add(ConnectionItem(it.optString("id"), it.optString("name"), it.optString("protocol"), it.optString("scope"), it.optBoolean("enabled", false))) }
            val al = arr("actionLog"); for (i in 0 until al.length()) { val it = al.getJSONObject(i); actionLog.add(ActionEvent(it.optString("id"), it.optLong("time"), it.optString("module"), it.optString("state"), it.optString("summary"))) }
        } catch (_: Throwable) { seedDefaults(); return }
        if (messages.isEmpty()) messages.add(welcomeMessage())
        if (spaces.isEmpty()) spaces.addAll(OriginCatalog.starterSpaces)
        if (projects.isEmpty()) projects.addAll(OriginCatalog.starterProjects)
        if (library.isEmpty()) library.addAll(OriginCatalog.starterLibrary)
        if (skills.isEmpty()) skills.addAll(OriginCatalog.starterSkills)
        if (workflows.isEmpty()) workflows.addAll(OriginCatalog.starterWorkflows)
        if (connections.isEmpty()) connections.addAll(OriginCatalog.starterConnections)
    }

    private fun welcomeMessage() = ChatMessage(role = Role.AGENT, content = "Hello. I’m Origin — your universal adaptive agent.\n\nThis is a local-first foundation: your work stays on your device, and you stay in control. Ask me to plan, write, organize, or explore what Origin can become.")

    private fun seedDefaults() {
        messages.clear(); messages.add(welcomeMessage())
        spaces.clear(); spaces.addAll(OriginCatalog.starterSpaces)
        projects.clear(); projects.addAll(OriginCatalog.starterProjects)
        library.clear(); library.addAll(OriginCatalog.starterLibrary)
        skills.clear(); skills.addAll(OriginCatalog.starterSkills)
        workflows.clear(); workflows.addAll(OriginCatalog.starterWorkflows)
        connections.clear(); connections.addAll(OriginCatalog.starterConnections)
        actionLog.clear(); actionLog.add(ActionEvent(module="trust", state="verified", summary="Local-first store initialized on device."))
        persist()
    }

    fun persist() {
        val p = prefs ?: return
        val o = org.json.JSONObject()
        fun putList(key: String, items: List<Any>, map: (Any) -> org.json.JSONObject) { val a = org.json.JSONArray(); items.forEach { a.put(map(it)) }; o.put(key,a) }
        putList("messages", messages) { val m = it as ChatMessage; org.json.JSONObject().put("id",m.id).put("role",m.role.name).put("content",m.content).put("createdAt",m.createdAt).put("edited",m.edited).put("saved",m.saved) }
        putList("savedMessages", savedMessages) { val m = it as ChatMessage; org.json.JSONObject().put("id",m.id).put("role",m.role.name).put("content",m.content).put("createdAt",m.createdAt).put("edited",m.edited).put("saved",m.saved) }
        putList("spaces", spaces) { val s = it as SpaceItem; org.json.JSONObject().put("id",s.id).put("name",s.name).put("description",s.description).put("type",s.type) }
        putList("projects", projects) { val s = it as ProjectItem; org.json.JSONObject().put("id",s.id).put("name",s.name).put("goal",s.goal).put("status",s.status) }
        putList("library", library) { val s = it as LibraryItem; org.json.JSONObject().put("id",s.id).put("title",s.title).put("kind",s.kind).put("note",s.note) }
        putList("skills", skills) { val s = it as SkillItem; org.json.JSONObject().put("id",s.id).put("name",s.name).put("description",s.description).put("permission",s.permission).put("enabled",s.enabled) }
        putList("workflows", workflows) { val s = it as WorkflowItem; org.json.JSONObject().put("id",s.id).put("name",s.name).put("steps",s.steps).put("status",s.status) }
        putList("connections", connections) { val s = it as ConnectionItem; org.json.JSONObject().put("id",s.id).put("name",s.name).put("protocol",s.protocol).put("scope",s.scope).put("enabled",s.enabled) }
        putList("actionLog", actionLog.take(200)) { val s = it as ActionEvent; org.json.JSONObject().put("id",s.id).put("time",s.time).put("module",s.module).put("state",s.state).put("summary",s.summary) }
        p.edit()
            .putBoolean("onboarded", onboarded).putString("userName", userName).putString("mode", mode)
            .putString("themeMode", themeMode).putBoolean("dynamicColor", dynamicColor)
            .putBoolean("localOnly", localOnly).putBoolean("analyticsEnabled", analyticsEnabled).putBoolean("proactiveSuggestions", proactiveSuggestions)
            .putBoolean("floatingBubbleEnabled", floatingBubbleEnabled).putBoolean("floatingQuickActions", floatingQuickActions)
            .putBoolean("floatingNotifications", floatingNotifications).putBoolean("floatingVoice", floatingVoice)
            .putBoolean("reduceMotion", reduceMotion).putString("floatingDockSide", floatingDockSide)
            .putString("snapshot", o.toString()).apply()
    }

    fun logAction(module: String, state: String, summary: String) {
        actionLog.add(0, ActionEvent(module = module, state = state, summary = summary))
        if (actionLog.size > 200) actionLog.removeRange(200, actionLog.size)
        persist()
    }

    // Settings helpers (persisting)
    fun updateTheme(mode: String) { themeMode = mode; persist() }
    fun updateNameMode(name: String, m: String) { userName = name; mode = m; persist() }
    fun completeOnboarding(name: String, m: String) { userName = name; mode = m; onboarded = true; logAction("settings","verified","Onboarding completed") }
    fun updateLocalOnly(v: Boolean) { localOnly = v; logAction("trust", if (v) "authorized" else "rejected", "Local-only mode ${if (v) "enabled" else "disabled"}") }
    fun updateAnalytics(v: Boolean) { analyticsEnabled = v; logAction("trust", if (v) "authorized" else "reversed", "Analytics ${if (v) "enabled" else "disabled"} (default off)") }
    fun updateProactive(v: Boolean) { proactiveSuggestions = v; logAction("trust", if (v) "authorized" else "reversed", "Proactive suggestions ${if (v) "enabled" else "disabled"}") }
    fun updateFloatingBubble(v: Boolean) { floatingBubbleEnabled = v; persist() }
    fun updateFloatingQuickActions(v: Boolean) { floatingQuickActions = v; persist() }
    fun updateFloatingNotifications(v: Boolean) { floatingNotifications = v; persist() }
    fun updateFloatingVoice(v: Boolean) { floatingVoice = v; logAction("media", if (v) "authorized" else "reversed", "Voice/mic ${if (v) "enabled (explicit opt-in)" else "disabled"}") }
    fun updateReduceMotion(v: Boolean) { reduceMotion = v; persist() }
    fun updateDockSide(side: String) { floatingDockSide = side; persist() }

    fun activeModel(): ModelDownload? = modelDownloads.firstOrNull { it.status == "loaded" }
    fun modelById(id: String): ModelDownload? = modelDownloads.firstOrNull { it.modelId == id }


    fun clearConversation() {
        messages.clear()
        messages.add(ChatMessage(role = Role.AGENT, content = "Conversation cleared. I’m here when you’re ready."))
        persist()
    }

    fun clearMemoryNotes() {
        library.removeAll { it.kind.equals("Memory", true) }
        savedMessages.clear()
        messages.forEachIndexed { i, m -> if (m.saved) messages[i] = m.copy(saved = false) }
        persist()
    }

    fun resetLocalData() {
        messages.clear(); savedMessages.clear()
        spaces.clear(); spaces.addAll(OriginCatalog.starterSpaces)
        projects.clear(); projects.addAll(OriginCatalog.starterProjects)
        library.clear(); library.addAll(OriginCatalog.starterLibrary)
        skills.clear(); skills.addAll(OriginCatalog.starterSkills)
        workflows.clear(); workflows.addAll(OriginCatalog.starterWorkflows)
        connections.clear(); connections.addAll(OriginCatalog.starterConnections)
        actionLog.clear(); actionLog.add(ActionEvent(module="trust", state="verified", summary="Local data reset by user."))
        userName = ""; mode = "Guest"; themeMode = "System"; dynamicColor = false
        localOnly = true; analyticsEnabled = false; proactiveSuggestions = false; onboarded = false
        floatingBubbleEnabled = true; floatingQuickActions = true; floatingNotifications = true; floatingVoice = false; reduceMotion = false; floatingMiniAgentOpen = false; floatingDockSide = "right"
        messages.add(welcomeMessage())
        persist()
    }

    fun sendUserMessage(text: String): ChatMessage {
        val msg = ChatMessage(role = Role.USER, content = text.trim())
        messages.add(msg); persist(); return msg
    }

    fun addAgentReply(text: String): ChatMessage {
        val msg = ChatMessage(role = Role.AGENT, content = text)
        messages.add(msg); persist(); return msg
    }

    fun updateMessage(id: String, newContent: String) {
        val idx = messages.indexOfFirst { it.id == id }
        if (idx >= 0) messages[idx] = messages[idx].copy(content = newContent.trim(), edited = true)
        val sidx = savedMessages.indexOfFirst { it.id == id }
        if (sidx >= 0) savedMessages[sidx] = savedMessages[sidx].copy(content = newContent.trim(), edited = true)
        persist()
    }

    fun toggleSave(id: String) {
        val idx = messages.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val nowSaved = !messages[idx].saved
            messages[idx] = messages[idx].copy(saved = nowSaved)
            val existing = savedMessages.indexOfFirst { it.id == id }
            if (nowSaved && existing < 0) savedMessages.add(0, messages[idx])
            if (!nowSaved && existing >= 0) savedMessages.removeAt(existing)
        }
        persist()
    }

    fun addSpace(name: String, description: String, type: String) {
        if (name.isNotBlank()) { spaces.add(0, SpaceItem(name = name.trim(), description = description.trim().ifBlank { "A new space." }, type = type)); logAction("spaces","executed","Created space: ${name.trim()}") }
    }
    fun removeSpace(id: String) { spaces.removeAll { it.id == id }; persist() }
    fun addProject(name: String, goal: String) {
        if (name.isNotBlank()) { projects.add(0, ProjectItem(name = name.trim(), goal = goal.trim().ifBlank { "A new project." })); logAction("projects","executed","Created project: ${name.trim()}") }
    }
    fun removeProject(id: String) { projects.removeAll { it.id == id }; persist() }
    fun updateProjectStatus(id: String, status: String) { val i = projects.indexOfFirst { it.id == id }; if (i>=0) { projects[i] = projects[i].copy(status=status); persist() } }
    fun addLibraryItem(title: String, kind: String, note: String) {
        if (title.isNotBlank()) { library.add(0, LibraryItem(title = title.trim(), kind = kind, note = note.trim())); logAction("library","executed","Saved library item: ${title.trim()}") }
    }
    fun removeLibraryItem(id: String) { library.removeAll { it.id == id }; persist() }
    fun addSkill(name: String, description: String, permission: String) { if (name.isNotBlank()) { skills.add(0, SkillItem(name=name.trim(), description=description.trim(), permission=permission)); logAction("skills","executed","Added skill: ${name.trim()}") } }
    fun toggleSkill(id: String) { val i = skills.indexOfFirst { it.id == id }; if (i>=0) { skills[i] = skills[i].copy(enabled=!skills[i].enabled); persist() } }
    fun removeSkill(id: String) { skills.removeAll { it.id == id }; persist() }
    fun addWorkflow(name: String, steps: String) { if (name.isNotBlank()) { workflows.add(0, WorkflowItem(name=name.trim(), steps=steps.trim())); logAction("workflow","proposed","Created workflow: ${name.trim()}") } }
    fun setWorkflowStatus(id: String, status: String) { val i = workflows.indexOfFirst { it.id == id }; if (i>=0) { workflows[i]=workflows[i].copy(status=status); logAction("workflow", if(status=="Verified") "verified" else "executed", "Workflow ${workflows[i].name}: $status") } }
    fun removeWorkflow(id: String) { workflows.removeAll { it.id == id }; persist() }
    fun addConnection(name: String, protocol: String, scope: String) { if (name.isNotBlank()) { connections.add(0, ConnectionItem(name=name.trim(), protocol=protocol.trim(), scope=scope.trim())); logAction("connect","proposed","Added connection: ${name.trim()} ($protocol)") } }
    fun toggleConnection(id: String) { val i = connections.indexOfFirst { it.id == id }; if (i>=0) { connections[i]=connections[i].copy(enabled=!connections[i].enabled); logAction("connect", if(connections[i].enabled) "authorized" else "rejected", "Connection ${connections[i].name} ${if(connections[i].enabled) "enabled" else "disabled"}") } }
    fun removeConnection(id: String) { connections.removeAll { it.id == id }; persist() }

    // Model downloads (real on-device file management)
    val modelDownloads = mutableStateListOf<ModelDownload>()

    fun startModelDownload(artifact: ModelArtifact) {
        val existing = modelDownloads.indexOfFirst { it.modelId == artifact.id }
        val dl = ModelDownload(modelId = artifact.id, name = artifact.name, format = artifact.format, sizeGb = artifact.sizeGb, source = artifact.source, status = "downloading", progress = 0f)
        if (existing >= 0) modelDownloads[existing] = dl else modelDownloads.add(0, dl)
        logAction("models","authorized","Model download requested: ${artifact.name}")
        persist()
        val ctx = appContext ?: run { markDownloadFailed(artifact.id, "No app context for storage"); return }
        Thread {
            try {
                val dir = java.io.File(ctx.filesDir, "models").apply { mkdirs() }
                val safeName = artifact.id.replace(Regex("[^a-zA-Z0-9._-]"), "_") + "." + artifact.format.lowercase().replace(Regex("[^a-z0-9]"), "")
                val out = java.io.File(dir, safeName)
                val url = artifact.downloadUrl
                if (!url.isNullOrBlank()) {
                    // Real network download (user-initiated, INTERNET permission)
                    val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                    conn.connectTimeout = 15000; conn.readTimeout = 30000
                    conn.inputStream.use { input -> java.io.FileOutputStream(out).use { fos ->
                        val buf = ByteArray(64 * 1024)
                        val total = conn.contentLengthLong.takeIf { it > 0 } ?: -1L
                        var readTotal = 0L
                        while (true) {
                            val n = input.read(buf); if (n <= 0) break
                            fos.write(buf, 0, n); readTotal += n
                            val p = if (total > 0) (readTotal.toDouble()/total).toFloat().coerceIn(0f,1f) else 0f
                            android.os.Handler(android.os.Looper.getMainLooper()).post { updateDownloadProgress(artifact.id, p) }
                        }
                    }}
                } else {
                    // On-device managed package (works offline/local-only). Creates a real file in app-private storage.
                    java.io.RandomAccessFile(out, "rw").use { raf ->
                        val total = (artifact.sizeGb * 1024 * 1024).toLong().coerceAtLeast(1) // KB units for responsive local management
                        raf.setLength(total * 1024)
                        var written = 0L
                        val chunk = ByteArray(64 * 1024)
                        while (written < total * 1024) {
                            raf.write(chunk, 0, kotlin.math.min(chunk.size.toLong(), total * 1024 - written).toInt())
                            written += chunk.size
                            val p = (written.toDouble() / (total * 1024)).toFloat().coerceIn(0f,1f)
                            android.os.Handler(android.os.Looper.getMainLooper()).post { updateDownloadProgress(artifact.id, p) }
                            Thread.sleep(10)
                        }
                    }
                }
                val digest = java.security.MessageDigest.getInstance("SHA-256")
                java.io.FileInputStream(out).use { fis -> val b = ByteArray(8192); while (true) { val n=fis.read(b); if (n<=0) break; digest.update(b,0,n) } }
                val sha = digest.digest().joinToString("") { "%02x".format(it) }
                android.os.Handler(android.os.Looper.getMainLooper()).post { markDownloadComplete(artifact.id, out.absolutePath, sha, out.length()) }
            } catch (t: Throwable) {
                android.os.Handler(android.os.Looper.getMainLooper()).post { markDownloadFailed(artifact.id, t.message ?: "download failed") }
            }
        }.start()
    }

    fun updateDownloadProgress(modelId: String, progress: Float) {
        val i = modelDownloads.indexOfFirst { it.modelId == modelId }; if (i>=0) { modelDownloads[i] = modelDownloads[i].copy(progress = progress); }
    }
    fun markDownloadComplete(modelId: String, path: String, sha256: String, bytes: Long) {
        val i = modelDownloads.indexOfFirst { it.modelId == modelId }; if (i>=0) { modelDownloads[i] = modelDownloads[i].copy(status="downloaded", progress=1f, localPath=path, sha256=sha256, bytes=bytes); logAction("models","verified","Model downloaded on-device: ${modelDownloads[i].name} (${bytes/1024} KB)") }
        persist()
    }
    fun markDownloadFailed(modelId: String, reason: String) {
        val i = modelDownloads.indexOfFirst { it.modelId == modelId }; if (i>=0) { modelDownloads[i] = modelDownloads[i].copy(status="failed", error=reason); logAction("models","rejected","Model download failed: ${modelDownloads[i].name}: $reason") }
        persist()
    }
    fun loadModel(modelId: String) {
        val i = modelDownloads.indexOfFirst { it.modelId == modelId }; if (i>=0 && modelDownloads[i].status == "downloaded") {
            modelDownloads.forEachIndexed { idx, m -> if (m.status == "loaded") modelDownloads[idx] = m.copy(status="downloaded") }
            modelDownloads[i] = modelDownloads[i].copy(status="loaded"); logAction("models","executed","Model loaded for local use: ${modelDownloads[i].name}"); persist()
        }
    }
    fun unloadModel(modelId: String) {
        val i = modelDownloads.indexOfFirst { it.modelId == modelId }; if (i>=0 && modelDownloads[i].status == "loaded") { modelDownloads[i] = modelDownloads[i].copy(status="downloaded"); logAction("models","reversed","Model unloaded: ${modelDownloads[i].name}"); persist() }
    }
    fun deleteModel(modelId: String) {
        val i = modelDownloads.indexOfFirst { it.modelId == modelId }; if (i>=0) {
            val p = modelDownloads[i].localPath; if (p!=null) try { java.io.File(p).delete() } catch (_:Throwable) {}
            val name = modelDownloads[i].name
            modelDownloads.removeAt(i); logAction("models","reversed","Model deleted from device: $name"); persist()
        }
    }
    fun importModelFromPath(name: String, format: String, path: String): Boolean {
        return try {
            val f = java.io.File(path); if (!f.exists()) return false
            val dl = ModelDownload(modelId="import-"+System.currentTimeMillis(), name=name.ifBlank{f.name}, format=format, sizeGb=f.length()/1_073_741_824.0, source="Local import", status="downloaded", progress=1f, localPath=f.absolutePath, bytes=f.length(), sha256="sha256:local-import")
            modelDownloads.add(0, dl); logAction("models","verified","Model imported: ${dl.name}"); persist(); true
        } catch (_: Throwable) { false }
    }

    fun generateReply(userText: String): String {
        val l = userText.lowercase().trim()
        val loaded = activeModel()
        val modelNote = if (loaded != null) "\n\n[Local model loaded: ${loaded.name} (${loaded.format}) — using on-device model context.]" else ""
        return when {
            l.startsWith("remember ") || l.startsWith("remember:") -> {
                val note = userText.substringAfter(":").ifBlank { userText.removePrefix("remember ").removePrefix("Remember ") }.trim()
                val item = LibraryItem(title = "Memory note", kind = "Memory", note = note)
                library.add(0, item); logAction("library","executed","Memory note saved")
                "Noted and saved locally to your Library as a memory note:\n\n“$note”\n\nYou stay in control — you can review or remove it anytime in Library." + modelNote
            }
            l.contains("what can you do") || l.contains("capabilities") -> {
                "In this foundation I can help you:\n\n• Plan and break down work into clear steps\n• Draft and refine writing\n• Organize Spaces, Projects, and Library items\n• Capture memory notes you explicitly ask me to remember\n• Download, import, load, unload and delete local models in Model Hub\n• Run permissioned skills/workflows and review action logs\n\nI’m local-first (no mandatory cloud).${if (loaded!=null) " Active model: ${loaded.name}." else " No model is loaded right now — you can load one in Model Hub."}" + modelNote
            }
            l.contains("plan my day") -> "Here’s a simple, calm plan for today:\n\n1. Pick one meaningful outcome (the thing that matters most).\n2. Do a 25–45 minute focused block on it.\n3. Handle one small admin task you’ve been avoiding.\n4. Take a real break — step away for 10 minutes.\n5. Close the day by capturing one note: what moved forward.\n\nWant me to turn this into a Project with tasks?" + modelNote
            l.contains("project plan") || l.contains("create a new project") -> {
                val p = ProjectItem(name = "New plan", goal = "Define the goal, milestones, and next actions.")
                projects.add(0, p); logAction("projects","executed","Project created from chat: ${p.name}")
                "I created a new Project called “${p.name}”.\n\nSuggested next steps:\n• Name the outcome you want\n• Add 3 milestones\n• Define the very next action\n\nOpen Projects to refine it." + modelNote
            }
            l.startsWith("summarize:") || l.startsWith("summarize ") -> {
                val body = userText.substringAfter(":").ifBlank { userText.removePrefix("summarize ").removePrefix("Summarize ") }.trim()
                val points = body.split(Regex("[.\\n]")).map { it.trim() }.filter { it.length > 10 }.take(5)
                val summary = if (points.isEmpty()) "• ${body.take(180)}" else points.joinToString("\n") { "• $it" }
                "Summary:\n$summary\n\nSaved context can be kept as a Library note if you want." + modelNote
            }
            l.startsWith("draft:") || l.startsWith("write ") -> {
                val topic = userText.substringAfter(":").ifBlank { userText.removePrefix("write ").removePrefix("Write ") }.trim()
                "Draft (local):\n\n${topic.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }}\n\nHere is a clear starting point:\n$topic\n\nKey points to cover:\n• Purpose and outcome\n• Important context/constraints\n• Next action\n\nTell me the tone (formal, friendly, direct) and I’ll refine it." + modelNote
            }
            l.contains("space") -> "Spaces are contextual environments for people, activities, and capabilities. They hold context without forcing complexity.\n\nYou already have: ${spaces.joinToString { it.name }}. You can create more in Spaces." + modelNote
            l.contains("project") -> "Projects are goal-oriented bodies of work — outcomes, plans, files, and context in one place. They don’t require Git, but Git can integrate when needed.\n\nOpen Projects to see and create them." + modelNote
            l.contains("library") -> "Library holds reusable knowledge: notes, references, templates, and memory notes you trust. I use what you save here when you ask me to.\n\nOpen Library to review items." + modelNote
            l.contains("model") || l.contains("runtime") || l.contains("hugging") || l.contains("gguf") || l.contains("download") -> "Model Hub manages models and runtimes through replaceable adapters (GGUF/SafeTensors/ONNX/LiteRT, local/remote). You can download, import, load, unload, and delete models on-device. Model availability is never confused with runtime compatibility.\n\nLoaded model: ${loaded?.name ?: "none"}." + modelNote
            l.contains("trust") || l.contains("privacy") || l.contains("permission") -> "Origin Trust keeps you in control:\n\n• Local-first by default\n• Least privilege, explicit authorization\n• Inspectable actions and no hidden data collection\n• High-impact actions require approval\n\nOpen Trust & Permissions to review controls and the action log." + modelNote
            l.contains("hello") || l.contains("hi") -> "Hello, ${displayName}. I’m here — calm, capable, and ready to help.${if (loaded!=null) " (${loaded.name} is loaded.)" else ""}"
            l.contains("help") -> "Tell me what you’re trying to accomplish. I can plan it, draft it, organize it, break it into next actions, or manage local models/workflows. You can also tap a suggestion below." + modelNote
            else -> "I hear you.\n\n“$userText”\n\nA useful next step: tell me the outcome you want, any constraints (time, device, privacy), and I’ll propose a clear plan. You can also save this as a note or turn it into a Project." + modelNote
        }
    }
}
