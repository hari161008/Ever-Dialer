package com.coolappstore.everdialer.by.svhp.controller.util

import android.content.ContentProviderOperation
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

/**
 * Exports and imports device contacts in popular standalone formats (VCF, CSV, JSON)
 * via Android's [ContactsContract] and Storage Access Framework URIs.
 */
object ContactsBackupHelper {

    enum class Format(val extension: String, val mimeType: String, val label: String, val description: String) {
        VCF("vcf", "text/x-vcard", "vCard (.vcf)", "Standard format compatible with Android, iOS & Google Contacts"),
        CSV("csv", "text/csv", "CSV (.csv)", "Spreadsheet format compatible with Excel & Google Sheets"),
        JSON("json", "application/json", "JSON (.json)", "Structured backup preserving all contact fields")
    }

    data class ContactEntry(
        val name: String,
        val phones: List<String>,
        val emails: List<String>,
        val organization: String = "",
        val title: String = "",
        val note: String = ""
    )

    fun exportContacts(context: Context, uri: Uri, format: Format): Int {
        val contacts = readAllContacts(context)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            OutputStreamWriter(out, Charsets.UTF_8).use { writer ->
                when (format) {
                    Format.VCF -> writeVcf(contacts, writer)
                    Format.CSV -> writeCsv(contacts, writer)
                    Format.JSON -> writeJson(contacts, writer)
                }
            }
        } ?: error("Unable to open output stream")
        return contacts.size
    }

    fun importContacts(context: Context, uri: Uri): Int {
        val rawText = context.contentResolver.openInputStream(uri)?.use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
        } ?: error("Unable to open input stream")

        val trimmed = rawText.trimStart()
        val entries = when {
            trimmed.startsWith("BEGIN:VCARD", ignoreCase = true) -> parseVcf(rawText)
            trimmed.startsWith("[") || trimmed.startsWith("{") -> parseJson(rawText)
            else -> parseCsv(rawText)
        }

        var imported = 0
        for (entry in entries) {
            if (entry.name.isBlank() && entry.phones.isEmpty() && entry.emails.isEmpty()) continue
            if (insertContact(context, entry)) {
                imported++
            }
        }
        return imported
    }

    private fun readAllContacts(context: Context): List<ContactEntry> {
        val cr = context.contentResolver
        val names = mutableMapOf<Long, String>()
        val phones = mutableMapOf<Long, MutableList<String>>()
        val emails = mutableMapOf<Long, MutableList<String>>()
        val orgs = mutableMapOf<Long, Pair<String, String>>()
        val notes = mutableMapOf<Long, String>()

        cr.query(
            ContactsContract.Contacts.CONTENT_URI,
            arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.DISPLAY_NAME_PRIMARY),
            null,
            null,
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY + " ASC"
        )?.use { c ->
            val idIdx = c.getColumnIndex(ContactsContract.Contacts._ID)
            val nameIdx = c.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
            while (c.moveToNext()) {
                val id = c.getLong(idIdx)
                val name = c.getString(nameIdx).orEmpty()
                names[id] = name
            }
        }

        cr.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.CONTACT_ID, ContactsContract.CommonDataKinds.Phone.NUMBER),
            null,
            null,
            null
        )?.use { c ->
            val idIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
            val numIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (c.moveToNext()) {
                val id = c.getLong(idIdx)
                val num = c.getString(numIdx)?.trim().orEmpty()
                if (num.isNotEmpty()) {
                    val list = phones.getOrPut(id) { mutableListOf() }
                    if (num !in list) list.add(num)
                }
            }
        }

        cr.query(
            ContactsContract.CommonDataKinds.Email.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Email.CONTACT_ID, ContactsContract.CommonDataKinds.Email.ADDRESS),
            null,
            null,
            null
        )?.use { c ->
            val idIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Email.CONTACT_ID)
            val addrIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Email.ADDRESS)
            while (c.moveToNext()) {
                val id = c.getLong(idIdx)
                val addr = c.getString(addrIdx)?.trim().orEmpty()
                if (addr.isNotEmpty()) {
                    val list = emails.getOrPut(id) { mutableListOf() }
                    if (addr !in list) list.add(addr)
                }
            }
        }

        cr.query(
            ContactsContract.Data.CONTENT_URI,
            arrayOf(
                ContactsContract.Data.CONTACT_ID,
                ContactsContract.Data.MIMETYPE,
                ContactsContract.CommonDataKinds.Organization.COMPANY,
                ContactsContract.CommonDataKinds.Organization.TITLE,
                ContactsContract.CommonDataKinds.Note.NOTE
            ),
            "${ContactsContract.Data.MIMETYPE} IN (?, ?)",
            arrayOf(
                ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE,
                ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE
            ),
            null
        )?.use { c ->
            val idIdx = c.getColumnIndex(ContactsContract.Data.CONTACT_ID)
            val mimeIdx = c.getColumnIndex(ContactsContract.Data.MIMETYPE)
            val compIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Organization.COMPANY)
            val titleIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Organization.TITLE)
            val noteIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Note.NOTE)
            while (c.moveToNext()) {
                val id = c.getLong(idIdx)
                when (c.getString(mimeIdx)) {
                    ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE -> {
                        val comp = c.getString(compIdx).orEmpty()
                        val title = c.getString(titleIdx).orEmpty()
                        if (comp.isNotEmpty() || title.isNotEmpty()) orgs[id] = comp to title
                    }
                    ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE -> {
                        val note = c.getString(noteIdx).orEmpty()
                        if (note.isNotEmpty()) notes[id] = note
                    }
                }
            }
        }

        return names.map { (id, name) ->
            val (org, title) = orgs[id] ?: ("" to "")
            ContactEntry(
                name = name,
                phones = phones[id].orEmpty(),
                emails = emails[id].orEmpty(),
                organization = org,
                title = title,
                note = notes[id].orEmpty()
            )
        }
    }

    private fun writeVcf(contacts: List<ContactEntry>, writer: OutputStreamWriter) {
        for (c in contacts) {
            writer.append("BEGIN:VCARD\r\n")
            writer.append("VERSION:3.0\r\n")
            writer.append("FN:${escapeVcf(c.name)}\r\n")
            writer.append("N:;${escapeVcf(c.name)};;;\r\n")
            for (phone in c.phones) {
                writer.append("TEL;TYPE=CELL:${escapeVcf(phone)}\r\n")
            }
            for (email in c.emails) {
                writer.append("EMAIL;TYPE=INTERNET:${escapeVcf(email)}\r\n")
            }
            if (c.organization.isNotEmpty()) {
                writer.append("ORG:${escapeVcf(c.organization)}\r\n")
            }
            if (c.title.isNotEmpty()) {
                writer.append("TITLE:${escapeVcf(c.title)}\r\n")
            }
            if (c.note.isNotEmpty()) {
                writer.append("NOTE:${escapeVcf(c.note)}\r\n")
            }
            writer.append("END:VCARD\r\n")
        }
    }

    private fun escapeVcf(value: String): String =
        value.replace("\\", "\\\\")
            .replace("\r\n", "\\n")
            .replace("\n", "\\n")
            .replace(";", "\\;")
            .replace(",", "\\,")

    private fun unescapeVcf(value: String): String =
        value.replace("\\n", "\n")
            .replace("\\N", "\n")
            .replace("\\;", ";")
            .replace("\\,", ",")
            .replace("\\\\", "\\")

    private fun writeCsv(contacts: List<ContactEntry>, writer: OutputStreamWriter) {
        writer.append("Name,Phone,Email,Organization,Job Title,Notes\r\n")
        for (c in contacts) {
            val row = listOf(
                c.name,
                c.phones.joinToString("; "),
                c.emails.joinToString("; "),
                c.organization,
                c.title,
                c.note
            ).joinToString(",") { escapeCsv(it) }
            writer.append(row).append("\r\n")
        }
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    private fun writeJson(contacts: List<ContactEntry>, writer: OutputStreamWriter) {
        val arr = JSONArray()
        for (c in contacts) {
            val obj = JSONObject().apply {
                put("name", c.name)
                put("phones", JSONArray(c.phones))
                put("emails", JSONArray(c.emails))
                if (c.organization.isNotEmpty()) put("organization", c.organization)
                if (c.title.isNotEmpty()) put("title", c.title)
                if (c.note.isNotEmpty()) put("note", c.note)
            }
            arr.put(obj)
        }
        writer.write(arr.toString(2))
    }

    private fun parseVcf(raw: String): List<ContactEntry> {
        // Unfold RFC 2426 / 6350 folded lines
        val unfolded = raw.replace("\r\n ", "").replace("\r\n\t", "").replace("\n ", "").replace("\n\t", "")
        val result = mutableListOf<ContactEntry>()
        var inCard = false
        var name = ""
        val phones = mutableListOf<String>()
        val emails = mutableListOf<String>()
        var org = ""
        var title = ""
        var note = ""

        for (line in unfolded.lineSequence()) {
            val trimmed = line.trim()
            when {
                trimmed.equals("BEGIN:VCARD", ignoreCase = true) -> {
                    inCard = true
                    name = ""
                    phones.clear()
                    emails.clear()
                    org = ""
                    title = ""
                    note = ""
                }
                trimmed.equals("END:VCARD", ignoreCase = true) -> {
                    if (inCard) {
                        result.add(ContactEntry(name, phones.toList(), emails.toList(), org, title, note))
                    }
                    inCard = false
                }
                inCard -> {
                    val colonIdx = trimmed.indexOf(':')
                    if (colonIdx <= 0) continue
                    val prop = trimmed.substring(0, colonIdx).uppercase()
                    val value = unescapeVcf(trimmed.substring(colonIdx + 1).trim())
                    val propName = prop.substringBefore(';')
                    when (propName) {
                        "FN" -> if (value.isNotEmpty()) name = value
                        "N" -> if (name.isEmpty()) {
                            val parts = value.split(';').filter { it.isNotBlank() }
                            if (parts.isNotEmpty()) name = parts.reversed().joinToString(" ")
                        }
                        "TEL" -> if (value.isNotEmpty()) phones.add(value)
                        "EMAIL" -> if (value.isNotEmpty()) emails.add(value)
                        "ORG" -> org = value.replace(';', ' ').trim()
                        "TITLE" -> title = value
                        "NOTE" -> note = value
                    }
                }
            }
        }
        return result
    }

    private fun parseJson(raw: String): List<ContactEntry> {
        val trimmed = raw.trim()
        val arr = if (trimmed.startsWith("[")) JSONArray(trimmed) else JSONObject(trimmed).optJSONArray("contacts") ?: return emptyList()
        val result = mutableListOf<ContactEntry>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val phonesArr = obj.optJSONArray("phones")
            val emailsArr = obj.optJSONArray("emails")
            val phones = buildList {
                if (phonesArr != null) {
                    for (j in 0 until phonesArr.length()) {
                        val p = phonesArr.optString(j).trim()
                        if (p.isNotEmpty()) add(p)
                    }
                } else {
                    val single = obj.optString("phone").trim()
                    if (single.isNotEmpty()) add(single)
                }
            }
            val emails = buildList {
                if (emailsArr != null) {
                    for (j in 0 until emailsArr.length()) {
                        val e = emailsArr.optString(j).trim()
                        if (e.isNotEmpty()) add(e)
                    }
                } else {
                    val single = obj.optString("email").trim()
                    if (single.isNotEmpty()) add(single)
                }
            }
            result.add(
                ContactEntry(
                    name = obj.optString("name"),
                    phones = phones,
                    emails = emails,
                    organization = obj.optString("organization"),
                    title = obj.optString("title"),
                    note = obj.optString("note")
                )
            )
        }
        return result
    }

    private fun parseCsv(raw: String): List<ContactEntry> {
        val rows = parseCsvRows(raw)
        if (rows.isEmpty()) return emptyList()
        val header = rows.first().map { it.trim().lowercase() }
        val hasHeader = header.any { it.contains("name") || it.contains("phone") || it.contains("tel") || it.contains("mobile") || it.contains("email") }
        val dataRows = if (hasHeader) rows.drop(1) else rows

        val nameIdx = if (hasHeader) header.indexOfFirst { it == "name" || it.contains("display") || it.contains("first") }.takeIf { it >= 0 } ?: 0 else 0
        val phoneIdx = if (hasHeader) header.indexOfFirst { it.contains("phone") || it.contains("mobile") || it.contains("tel") || it.contains("number") }.takeIf { it >= 0 } ?: 1 else 1
        val emailIdx = if (hasHeader) header.indexOfFirst { it.contains("email") || it.contains("mail") } else 2
        val orgIdx = if (hasHeader) header.indexOfFirst { it.contains("org") || it.contains("company") } else 3
        val titleIdx = if (hasHeader) header.indexOfFirst { it.contains("title") || it.contains("role") } else 4
        val noteIdx = if (hasHeader) header.indexOfFirst { it.contains("note") } else 5

        return dataRows.mapNotNull { cols ->
            if (cols.all { it.isBlank() }) return@mapNotNull null
            val name = cols.getOrNull(nameIdx)?.trim().orEmpty()
            val phoneRaw = cols.getOrNull(phoneIdx)?.trim().orEmpty()
            val phones = phoneRaw.split(';', '|').map { it.trim() }.filter { it.isNotEmpty() }
            val emailRaw = if (emailIdx >= 0) cols.getOrNull(emailIdx)?.trim().orEmpty() else ""
            val emails = emailRaw.split(';', '|').map { it.trim() }.filter { it.isNotEmpty() }
            val org = if (orgIdx >= 0) cols.getOrNull(orgIdx)?.trim().orEmpty() else ""
            val title = if (titleIdx >= 0) cols.getOrNull(titleIdx)?.trim().orEmpty() else ""
            val note = if (noteIdx >= 0) cols.getOrNull(noteIdx)?.trim().orEmpty() else ""
            ContactEntry(name, phones, emails, org, title, note)
        }
    }

    private fun parseCsvRows(raw: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val cell = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < raw.length) {
            val ch = raw[i]
            when {
                inQuotes -> {
                    if (ch == '"') {
                        if (i + 1 < raw.length && raw[i + 1] == '"') {
                            cell.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        cell.append(ch)
                    }
                }
                ch == '"' -> inQuotes = true
                ch == ',' -> {
                    currentRow.add(cell.toString())
                    cell.clear()
                }
                ch == '\r' -> {
                    if (i + 1 < raw.length && raw[i + 1] == '\n') i++
                    currentRow.add(cell.toString())
                    cell.clear()
                    rows.add(currentRow.toList())
                    currentRow.clear()
                }
                ch == '\n' -> {
                    currentRow.add(cell.toString())
                    cell.clear()
                    rows.add(currentRow.toList())
                    currentRow.clear()
                }
                else -> cell.append(ch)
            }
            i++
        }
        if (cell.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(cell.toString())
            rows.add(currentRow.toList())
        }
        return rows
    }

    private fun insertContact(context: Context, entry: ContactEntry): Boolean {
        return try {
            val ops = ArrayList<ContentProviderOperation>()
            ops.add(
                ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                    .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
                    .build()
            )
            if (entry.name.isNotBlank()) {
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                        .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                        .withValue(ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME, entry.name)
                        .build()
                )
            }
            for (phone in entry.phones) {
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                        .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                        .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phone)
                        .withValue(ContactsContract.CommonDataKinds.Phone.TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)
                        .build()
                )
            }
            for (email in entry.emails) {
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                        .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE)
                        .withValue(ContactsContract.CommonDataKinds.Email.ADDRESS, email)
                        .withValue(ContactsContract.CommonDataKinds.Email.TYPE, ContactsContract.CommonDataKinds.Email.TYPE_HOME)
                        .build()
                )
            }
            if (entry.organization.isNotBlank() || entry.title.isNotBlank()) {
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                        .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE)
                        .withValue(ContactsContract.CommonDataKinds.Organization.COMPANY, entry.organization)
                        .withValue(ContactsContract.CommonDataKinds.Organization.TITLE, entry.title)
                        .build()
                )
            }
            if (entry.note.isNotBlank()) {
                ops.add(
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                        .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE)
                        .withValue(ContactsContract.CommonDataKinds.Note.NOTE, entry.note)
                        .build()
                )
            }
            context.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
