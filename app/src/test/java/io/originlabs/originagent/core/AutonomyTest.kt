package io.originlabs.originagent.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutonomyTest {

    private val memories = listOf(Memory("m1", "the launch is Friday", 1_000L))
    private val spaces = listOf(Space("s1", "Work", "Launch work.", 900L))

    @Test
    fun `planner writes visible steps for a launch`() {
        val plan = Planner.plan("Help me plan the launch", memories, spaces)

        assertTrue(plan.steps.size >= 5)
        assertEquals(StepKind.RECALL, plan.steps.first().kind)
        assertEquals(PlanStatus.DRAFT, plan.status)
        assertTrue(plan.steps.all { it.title.isNotBlank() && it.detail.isNotBlank() })
        assertTrue(plan.steps.any { it.kind == StepKind.VERIFY })
        assertEquals(0f, plan.progress)
    }

    @Test
    fun `planner covers research and organisation`() {
        val research = Planner.plan("research local models", memories, spaces)
        val organise = Planner.plan("organise my folders", memories, spaces)

        assertTrue(research.steps.any { it.detail.contains("questions") })
        assertTrue(organise.steps.any { it.kind == StepKind.ORGANISE })
    }

    @Test
    fun `goal detection separates tasks from small talk`() {
        assertTrue(Planner.looksLikeGoal("help me plan the launch"))
        assertTrue(Planner.looksLikeGoal("I need to organise my notes"))
        assertFalse(Planner.looksLikeGoal("hi"))
        assertFalse(Planner.looksLikeGoal("what's the weather"))
    }

    @Test
    fun `automation cadence is due then waits`() {
        val automation = Automation.new("Morning brief", "Summarise today.", Cadence.DAILY)

        assertTrue(automation.isDue(now = 1_000L))
        val ran = automation.afterRun(now = 1_000L)
        assertEquals(1, ran.runs)
        assertEquals(1_000L + Cadence.DAILY.intervalMs, ran.nextRun)
        assertFalse(ran.isDue(now = 2_000L))
        assertTrue(ran.isDue(now = ran.nextRun))
        assertTrue(Automation.new("Open brief", "x", Cadence.ON_OPEN).isDue(now = 5L))
    }

    @Test
    fun `skills declare their permissions`() {
        val recall = SkillRegistry.find("recall")
        val qvac = SkillRegistry.find("qvac-check")

        assertEquals(SkillPermission.READ_LOCAL, recall?.permission)
        assertEquals(SkillPermission.NETWORK, qvac?.permission)
        assertTrue(SkillRegistry.all.all { it.name.isNotBlank() && it.category.isNotBlank() })
    }

    @Test
    fun `ring catalogue names all four rings in order`() {
        assertEquals(4, RingCatalog.rings.size)
        assertEquals(listOf(0, 1, 2, 3), RingCatalog.rings.map { it.index })
        assertTrue(RingCatalog.rings.all { it.capabilities.isNotEmpty() })
        assertTrue(RingCatalog.rings[2].name.contains("Autonomous"))
        assertTrue(RingCatalog.rings[3].name.contains("Universal"))
    }

    @Test
    fun `subagents cover the four working roles`() {
        val names = SubagentCatalog.all.map { it.name }
        assertTrue(names.containsAll(listOf("Researcher", "Planner", "Librarian", "Connector")))
        assertTrue(SubagentCatalog.all.all { it.description.isNotBlank() })
    }

    @Test
    fun `brief composes from local material`() {
        val items = listOf(
            LibraryItem.new("Launch brief", "Promise, proof, timeline.", LibraryKind.BRIEF),
        )
        val brief = BriefComposer.brief(
            memories = memories,
            spaces = spaces,
            items = items,
            automations = listOf(Automation.new("Morning brief", "x", Cadence.DAILY)),
        )

        assertTrue(brief.contains("Origin brief"))
        assertTrue(brief.contains("1 memory"))
        assertTrue(brief.contains("Launch brief"))
        assertTrue(brief.contains("composed on-device"))
    }

    @Test
    fun `digest names relevant memories or admits none`() {
        val digest = BriefComposer.digest(memories, "launch", spaces)
        assertTrue(digest.contains("launch"))
        assertTrue(digest.contains("Composed locally"))

        val empty = BriefComposer.digest(emptyList(), "launch", emptyList())
        assertTrue(empty.contains("no saved memory"))
    }
}
