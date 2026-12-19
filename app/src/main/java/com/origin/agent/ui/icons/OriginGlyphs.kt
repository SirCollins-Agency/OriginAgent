package com.origin.agent.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Origin Glyph System — original, geometric, next-generation iconography.
 * No third-party icon family. Each glyph is a deliberate vector constructed for Origin.
 */
object OriginGlyphs {
    private fun glyph(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(name = "Origin.$name", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f).apply(block).build()

    val Origin = glyph("Origin") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f); arcTo(10f,10f,0f,false,true,22f,12f); arcTo(10f,10f,0f,true,true,12f,2f); close()
            moveTo(12f,6.2f); arcTo(5.8f,5.8f,0f,true,false,12f,17.8f); arcTo(5.8f,5.8f,0f,false,false,12f,6.2f); close()
        }
        path(fill = SolidColor(Color.Black)) { moveTo(12f,9f); lineTo(14.6f,12f); lineTo(12f,15f); lineTo(9.4f,12f); close() }
    }

    val Explore = glyph("Explore") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(3f,12f); lineTo(7f,7f); lineTo(12f,10f); lineTo(17f,5f); lineTo(21f,9f)
            moveTo(3f,18f); lineTo(8f,13f); lineTo(12f,16f); lineTo(16f,12f); lineTo(21f,15f)
        }
        path(fill = SolidColor(Color.Black)) { moveTo(17f,5f); moveTo(15.8f,5f); arcTo(1.2f,1.2f,0f,true,true,18.2f,5f); arcTo(1.2f,1.2f,0f,true,true,15.8f,5f); close() }
    }

    val Spaces = glyph("Spaces") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round) {
            moveTo(4f,4f); lineTo(10.5f,4f); lineTo(10.5f,10.5f); lineTo(4f,10.5f); close()
            moveTo(13.5f,4f); lineTo(20f,4f); lineTo(20f,10.5f); lineTo(13.5f,10.5f); close()
            moveTo(4f,13.5f); lineTo(10.5f,13.5f); lineTo(10.5f,20f); lineTo(4f,20f); close()
        }
        path(fill = SolidColor(Color.Black)) { moveTo(14.5f,14.5f); lineTo(20f,14.5f); lineTo(20f,16.2f); lineTo(16.2f,16.2f); lineTo(16.2f,20f); lineTo(14.5f,20f); close() }
    }

    val Projects = glyph("Projects") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(5f,19f); lineTo(5f,8f); lineTo(12f,4f); lineTo(19f,8f); lineTo(19f,19f)
            moveTo(9f,19f); lineTo(9f,13f); lineTo(15f,13f); lineTo(15f,19f)
            moveTo(5f,8f); lineTo(12f,12f); lineTo(19f,8f)
        }
    }

    val Settings = glyph("Settings") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round) {
            moveTo(12f,3f); lineTo(12f,6f); moveTo(12f,18f); lineTo(12f,21f)
            moveTo(4.2f,7.5f); lineTo(6.8f,9f); moveTo(17.2f,15f); lineTo(19.8f,16.5f)
            moveTo(4.2f,16.5f); lineTo(6.8f,15f); moveTo(17.2f,9f); lineTo(19.8f,7.5f)
        }
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f) {
            moveTo(12f,8f); arcTo(4f,4f,0f,true,true,12f,16f); arcTo(4f,4f,0f,true,true,12f,8f); close()
        }
    }

    val Library = glyph("Library") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(6f,4f); lineTo(6f,20f); moveTo(10f,4f); lineTo(10f,20f)
            moveTo(14f,5f); lineTo(18.5f,19f); moveTo(4f,20f); lineTo(20f,20f)
        }
    }

    val Files = glyph("Files") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round) {
            moveTo(7f,3f); lineTo(15f,3f); lineTo(19f,7f); lineTo(19f,21f); lineTo(7f,21f); close()
            moveTo(15f,3f); lineTo(15f,7f); lineTo(19f,7f)
        }
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
            moveTo(10f,12f); lineTo(16f,12f); moveTo(10f,16f); lineTo(14.5f,16f)
        }
    }

    val Folders = glyph("Folders") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round) {
            moveTo(3f,7f); lineTo(9f,7f); lineTo(11f,5f); lineTo(21f,5f); lineTo(21f,19f); lineTo(3f,19f); close()
            moveTo(3f,10f); lineTo(21f,10f)
        }
    }

    val Models = glyph("Models") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round) {
            moveTo(12f,3f); lineTo(20f,7.5f); lineTo(12f,12f); lineTo(4f,7.5f); close()
            moveTo(4f,7.5f); lineTo(4f,16.5f); lineTo(12f,21f); lineTo(20f,16.5f); lineTo(20f,7.5f)
            moveTo(12f,12f); lineTo(12f,21f)
        }
    }

    val Connect = glyph("Connect") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round) {
            moveTo(7f,7f); lineTo(17f,17f); moveTo(8f,16f); lineTo(16f,8f)
        }
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f) {
            moveTo(5f,4f); arcTo(2f,2f,0f,true,true,5f,8f); arcTo(2f,2f,0f,true,true,5f,4f); close()
            moveTo(19f,4f); arcTo(2f,2f,0f,true,true,19f,8f); arcTo(2f,2f,0f,true,true,19f,4f); close()
            moveTo(5f,16f); arcTo(2f,2f,0f,true,true,5f,20f); arcTo(2f,2f,0f,true,true,5f,16f); close()
            moveTo(19f,16f); arcTo(2f,2f,0f,true,true,19f,20f); arcTo(2f,2f,0f,true,true,19f,16f); close()
        }
    }

    val Skills = glyph("Skills") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round) {
            moveTo(12f,2.5f); lineTo(13.2f,5.2f); lineTo(16f,5.6f); lineTo(14f,7.8f); lineTo(14.6f,10.6f); lineTo(12f,9.1f); lineTo(9.4f,10.6f); lineTo(10f,7.8f); lineTo(8f,5.6f); lineTo(10.8f,5.2f); close()
        }
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(12f,11f); lineTo(12f,14f); moveTo(8f,21f); lineTo(9.5f,14.5f); lineTo(14.5f,14.5f); lineTo(16f,21f)
            moveTo(7f,17f); lineTo(17f,17f)
        }
    }

    val Workflow = glyph("Workflow") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(5f,5f); lineTo(9f,5f); lineTo(9f,9f); lineTo(5f,9f); close()
            moveTo(15f,15f); lineTo(19f,15f); lineTo(19f,19f); lineTo(15f,19f); close()
            moveTo(9f,7f); lineTo(12f,7f); lineTo(12f,17f); lineTo(15f,17f)
        }
        path(fill = SolidColor(Color.Black)) { moveTo(11.2f,12f); arcTo(0.8f,0.8f,0f,true,true,12.8f,12f); arcTo(0.8f,0.8f,0f,true,true,11.2f,12f); close() }
    }

    val Media = glyph("Media") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round) {
            moveTo(3.5f,7f); lineTo(20.5f,7f); lineTo(20.5f,19f); lineTo(3.5f,19f); close()
        }
        path(fill = SolidColor(Color.Black)) { moveTo(10f,10.5f); lineTo(15f,13f); lineTo(10f,15.5f); close() }
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Round) {
            moveTo(7f,5f); lineTo(9f,7f); moveTo(12f,4.5f); lineTo(13f,7f); moveTo(17f,5f); lineTo(15.5f,7f)
        }
    }

    val Remote = glyph("Remote") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round) {
            moveTo(3f,9f); arcTo(12f,12f,0f,false,true,21f,9f)
            moveTo(6f,12f); arcTo(8f,8f,0f,false,true,18f,12f)
            moveTo(9.5f,15f); arcTo(3.5f,3.5f,0f,false,true,14.5f,15f)
        }
        path(fill = SolidColor(Color.Black)) { moveTo(11.2f,18f); arcTo(0.9f,0.9f,0f,true,true,13f,18f); arcTo(0.9f,0.9f,0f,true,true,11.2f,18f); close() }
    }

    val Customize = glyph("Customize") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round) {
            moveTo(5f,6f); lineTo(19f,6f); moveTo(5f,12f); lineTo(19f,12f); moveTo(5f,18f); lineTo(19f,18f)
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(8f,4.8f); arcTo(1.2f,1.2f,0f,true,true,8f,7.2f); arcTo(1.2f,1.2f,0f,true,true,8f,4.8f); close()
            moveTo(15f,10.8f); arcTo(1.2f,1.2f,0f,true,true,15f,13.2f); arcTo(1.2f,1.2f,0f,true,true,15f,10.8f); close()
            moveTo(10f,16.8f); arcTo(1.2f,1.2f,0f,true,true,10f,19.2f); arcTo(1.2f,1.2f,0f,true,true,10f,16.8f); close()
        }
    }

    val Trust = glyph("Trust") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round) {
            moveTo(12f,3f); lineTo(19f,6f); lineTo(19f,11f); curveTo(19f,15.5f,16f,18.5f,12f,21f); curveTo(8f,18.5f,5f,15.5f,5f,11f); lineTo(5f,6f); close()
        }
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(9f,12f); lineTo(11f,14f); lineTo(15.5f,9.5f)
        }
    }

    val Updates = glyph("Updates") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(12f,3f); lineTo(12f,14f); moveTo(8.5f,10.5f); lineTo(12f,14f); lineTo(15.5f,10.5f)
            moveTo(5f,17f); lineTo(5f,20f); lineTo(19f,20f); lineTo(19f,17f)
        }
    }

    val About = glyph("About") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f) {
            moveTo(12f,3f); arcTo(9f,9f,0f,true,true,12f,21f); arcTo(9f,9f,0f,true,true,12f,3f); close()
        }
        path(fill = SolidColor(Color.Black)) { moveTo(11.2f,7f); arcTo(0.9f,0.9f,0f,true,true,13f,7f); arcTo(0.9f,0.9f,0f,true,true,11.2f,7f); close() }
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round) {
            moveTo(12f,10.5f); lineTo(12f,16.5f)
        }
    }

    val Search = glyph("Search") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round) {
            moveTo(11f,4f); arcTo(6f,6f,0f,true,true,11f,16f); arcTo(6f,6f,0f,true,true,11f,4f); close()
            moveTo(15.5f,15.5f); lineTo(20f,20f)
        }
    }

    val Send = glyph("Send") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round, strokeLineCap = StrokeCap.Round) {
            moveTo(3f,11.5f); lineTo(21f,3f); lineTo(14f,21f); lineTo(11f,13f); close()
            moveTo(11f,13f); lineTo(21f,3f)
        }
    }

    val Mic = glyph("Mic") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round) {
            moveTo(12f,4f); lineTo(12f,4f); arcTo(2.5f,2.5f,0f,false,true,14.5f,6.5f); lineTo(14.5f,11f); arcTo(2.5f,2.5f,0f,true,true,9.5f,11f); lineTo(9.5f,6.5f); arcTo(2.5f,2.5f,0f,false,true,12f,4f); close()
            moveTo(7f,11f); arcTo(5f,5f,0f,false,false,17f,11f)
            moveTo(12f,16f); lineTo(12f,20f); moveTo(9f,20f); lineTo(15f,20f)
        }
    }

    val Plus = glyph("Plus") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round) {
            moveTo(12f,5f); lineTo(12f,19f); moveTo(5f,12f); lineTo(19f,12f)
        }
    }

    val Copy = glyph("Copy") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round) {
            moveTo(9f,9f); lineTo(20f,9f); lineTo(20f,20f); lineTo(9f,20f); close()
            moveTo(6f,15f); lineTo(4f,15f); lineTo(4f,4f); lineTo(15f,4f); lineTo(15f,6f)
        }
    }

    val Edit = glyph("Edit") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round, strokeLineCap = StrokeCap.Round) {
            moveTo(4f,17f); lineTo(16f,5f); lineTo(19f,8f); lineTo(7f,20f); lineTo(3f,21f); close()
            moveTo(13f,8f); lineTo(16f,11f)
        }
    }

    val Save = glyph("Save") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round) {
            moveTo(5f,4f); lineTo(17f,4f); lineTo(20f,7f); lineTo(20f,20f); lineTo(4f,20f); lineTo(4f,4f); close()
            moveTo(8f,4f); lineTo(8f,9f); lineTo(15f,9f); lineTo(15f,4f)
            moveTo(8f,20f); lineTo(8f,14f); lineTo(16f,14f); lineTo(16f,20f)
        }
    }

    val Resend = glyph("Resend") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(7f,8f); lineTo(4f,11f); lineTo(7f,14f)
            moveTo(4f,11f); lineTo(14f,11f); arcTo(4f,4f,0f,false,true,14f,19f); lineTo(12f,19f)
        }
    }

    val Close = glyph("Close") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round) {
            moveTo(6f,6f); lineTo(18f,18f); moveTo(18f,6f); lineTo(6f,18f)
        }
    }

    val Check = glyph("Check") {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(5f,12.5f); lineTo(9.5f,17f); lineTo(19f,7f)
        }
    }

    val Bolt = glyph("Bolt") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(13f,2f); lineTo(5f,13.5f); lineTo(11f,13.5f); lineTo(9.5f,22f); lineTo(19f,9.5f); lineTo(12.5f,9.5f); close()
        }
    }

    val Bubble = glyph("Bubble") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f,2.5f); arcTo(8.5f,8.5f,0f,true,true,6.2f,17.8f); lineTo(3.5f,20.5f); lineTo(4.2f,16.5f); arcTo(8.5f,8.5f,0f,false,true,12f,2.5f); close()
        }
        path(fill = SolidColor(Color(0xFFF2EEE3))) {
            moveTo(8.2f,11f); arcTo(0.9f,0.9f,0f,true,true,10f,11f); arcTo(0.9f,0.9f,0f,true,true,8.2f,11f); close()
            moveTo(11.1f,11f); arcTo(0.9f,0.9f,0f,true,true,12.9f,11f); arcTo(0.9f,0.9f,0f,true,true,11.1f,11f); close()
            moveTo(14f,11f); arcTo(0.9f,0.9f,0f,true,true,15.8f,11f); arcTo(0.9f,0.9f,0f,true,true,14f,11f); close()
        }
    }
}
