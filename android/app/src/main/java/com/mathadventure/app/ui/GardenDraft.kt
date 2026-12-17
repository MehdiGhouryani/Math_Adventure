package com.mathadventure.app.ui

import android.util.AtomicFile
import java.io.File
import java.io.IOException
import java.util.zip.CRC32

/** A single local QA checkpoint. Never a Pilot attempt or a mastery record. */
internal data class GardenDraft(
    val step: GardenStep = GardenStep.STORY,
    val beads: List<String> = emptyList(),
    val marks: Int = 0,
    val help: Int = 0,
    val selectedLeaf: Int = 0,
    val pairs: List<Int> = List(GardenStep.TRANSFER.leaves) { 0 },
) {
    val ready: Boolean get() = step.ready(marks, beads, pairs)

    fun advance(): GardenDraft {
        if (!ready || step == GardenStep.REFLECT) return this
        val next = GardenStep.values()[step.ordinal + 1]
        return copy(
            step = next,
            marks = if (next == GardenStep.SAY) marks else next.initialMarks,
            help = 0,
            selectedLeaf = 0,
        )
    }

    private fun valid(): Boolean {
        if (beads.distinct().size != beads.size || !countingBeadIds.containsAll(beads)) return false
        if (step == GardenStep.STORY && beads.isNotEmpty()) return false
        if (step > GardenStep.TOUCH && beads.size != countingBeadIds.size) return false
        if (help !in 0..2 || (help != 0 && step != GardenStep.MODEL && step != GardenStep.REPAIR)) return false
        val limit = GardenStep.TRANSFER.leaves
        if (pairs.size != limit || pairs.any { it !in 0..limit }) return false
        val placed = pairs.filter { it != 0 }
        if (placed.distinct().size != placed.size || selectedLeaf !in 0..limit || selectedLeaf in placed) return false
        if (step != GardenStep.TRANSFER && selectedLeaf != 0) return false
        if (step < GardenStep.TRANSFER && placed.isNotEmpty()) return false
        if (step == GardenStep.REFLECT && placed.size != limit) return false
        return when (step) {
            GardenStep.MODEL, GardenStep.REPAIR -> marks in 0 until (1 shl step.leaves)
            GardenStep.SAY -> marks == (1 shl step.leaves) - 1
            else -> marks == 0
        }
    }

    fun encode(): String {
        require(valid())
        val payload = listOf(VERSION, step.name, beads.joinToString(","), marks, help,
            selectedLeaf, pairs.joinToString(",")).joinToString("|")
        val checksum = CRC32().apply { update(payload.toByteArray(Charsets.UTF_8)) }.value.toString(16)
        return "$payload|$checksum"
    }

    companion object {
        const val VERSION = "qa.g1-counting-001.v2.draft1"
        const val MAX_BYTES = 192

        fun decode(raw: String): GardenDraft? {
            if (raw.length !in 1..MAX_BYTES) return null
            val parts = raw.split('|')
            if (parts.size != 8 || parts[0] != VERSION) return null
            val draft = GardenDraft(
                step = GardenStep.values().firstOrNull { it.name == parts[1] } ?: return null,
                beads = if (parts[2].isEmpty()) emptyList() else parts[2].split(','),
                marks = parts[3].toIntOrNull() ?: return null,
                help = parts[4].toIntOrNull() ?: return null,
                selectedLeaf = parts[5].toIntOrNull() ?: return null,
                pairs = parts[6].split(',').map { it.toIntOrNull() ?: return null },
            )
            return draft.takeIf { it.valid() && it.encode() == raw }
        }
    }
}

/** Access from Dispatchers.IO only. AtomicFile itself does not serialize callers. */
internal object GardenCheckpoint {
    private fun file(directory: File) = AtomicFile(File(directory, GardenDraft.VERSION))

    @Synchronized
    fun load(directory: File): GardenDraft? {
        val source = file(directory)
        if (!source.baseFile.exists() && !File(directory, GardenDraft.VERSION + ".bak").exists()) return null
        return source.openRead().use { input ->
            if (input.channel.size() !in 1L..GardenDraft.MAX_BYTES.toLong()) throw IOException("Invalid size")
            GardenDraft.decode(input.readBytes().toString(Charsets.UTF_8))
                ?: throw IOException("Invalid garden checkpoint")
        }
    }

    @Synchronized
    fun save(directory: File, draft: GardenDraft) {
        val bytes = draft.encode().toByteArray(Charsets.UTF_8)
        val target = file(directory)
        val stream = target.startWrite()
        try {
            stream.write(bytes)
            target.finishWrite(stream)
        } catch (failure: IOException) {
            target.failWrite(stream)
            throw failure
        }
        if (load(directory) != draft) throw IOException("Checkpoint verification failed")
    }
}
