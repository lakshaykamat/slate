package com.example.slate.data.documents

/** Parses CSV records, including quoted commas, escaped quotes, and quoted line breaks. */
object CsvDocuments {
    fun parse(content: String): List<List<String>> {
        if (content.isEmpty()) return emptyList()

        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var index = 0

        while (index < content.length) {
            val char = content[index]
            if (inQuotes) {
                when (char) {
                    '"' -> {
                        if (index + 1 < content.length && content[index + 1] == '"') {
                            field.append('"')
                            index++
                        } else {
                            inQuotes = false
                        }
                    }
                    else -> field.append(char)
                }
            } else {
                when (char) {
                    '"' -> if (field.isEmpty()) inQuotes = true else field.append(char)
                    ',' -> {
                        row.add(field.toString())
                        field.setLength(0)
                    }
                    '\n' -> {
                        row.add(field.toString())
                        rows.add(row)
                        row = mutableListOf()
                        field.setLength(0)
                    }
                    '\r' -> {
                        row.add(field.toString())
                        rows.add(row)
                        row = mutableListOf()
                        field.setLength(0)
                        if (index + 1 < content.length && content[index + 1] == '\n') index++
                    }
                    else -> field.append(char)
                }
            }
            index++
        }

        require(!inQuotes) { "This CSV file has an unterminated quoted field." }
        if (field.isNotEmpty() || row.isNotEmpty() || content.last() != '\n' && content.last() != '\r') {
            row.add(field.toString())
            rows.add(row)
        }
        return rows
    }
}
